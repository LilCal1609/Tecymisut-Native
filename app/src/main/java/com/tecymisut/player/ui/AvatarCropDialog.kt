package com.tecymisut.player.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Hộp thoại cắt & canh góc ảnh đại diện:
 * hỗ trợ kéo 1 ngón, chụm 2 ngón phóng to/thu nhỏ, thanh kéo zoom và xoay 90° trước khi lưu.
 */
@Composable
fun AvatarCropDialog(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onConfirmCroppedBytes: (ByteArray) -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember(imageUri) { mutableStateOf(false) }
    var rotationQuarter by remember(imageUri) { mutableIntStateOf(0) }
    var zoom by remember(imageUri) { mutableFloatStateOf(1f) }
    var offsetX by remember(imageUri) { mutableFloatStateOf(0f) }
    var offsetY by remember(imageUri) { mutableFloatStateOf(0f) }
    var viewportPx by remember { mutableFloatStateOf(0f) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(imageUri) {
        val bmp = withContext(Dispatchers.IO) { decodeSampledAvatarBitmap(ctx, imageUri, 1600) }
        if (bmp == null) loadFailed = true else sourceBitmap = bmp
    }

    val activeBitmap = remember(sourceBitmap, rotationQuarter) {
        val b = sourceBitmap ?: return@remember null
        if (rotationQuarter % 4 == 0) b
        else {
            val m = Matrix().apply { postRotate((rotationQuarter % 4) * 90f) }
            Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
        }
    }

    fun clampOffsets(rawX: Float, rawY: Float, currentZoom: Float): Pair<Float, Float> {
        val bmp = activeBitmap ?: return 0f to 0f
        if (viewportPx <= 0f) return 0f to 0f
        val baseScale = max(viewportPx / bmp.width.toFloat(), viewportPx / bmp.height.toFloat())
        val maxOffX = ((bmp.width * baseScale * currentZoom - viewportPx) / 2f).coerceAtLeast(0f)
        val maxOffY = ((bmp.height * baseScale * currentZoom - viewportPx) / 2f).coerceAtLeast(0f)
        return rawX.coerceIn(-maxOffX, maxOffX) to rawY.coerceIn(-maxOffY, maxOffY)
    }

    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0E131A))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Canh khung ảnh đại diện",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Kéo để chỉnh góc · Chụm 2 ngón hoặc kéo thanh để phóng to",
                color = Color.White.copy(alpha = 0.64f),
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 300.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black)
                    .onSizeChanged { viewportPx = it.width.toFloat() }
                    .pointerInput(activeBitmap, viewportPx) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val nextZoom = (zoom * gestureZoom).coerceIn(1f, 5f)
                            val (cx, cy) = clampOffsets(offsetX + pan.x, offsetY + pan.y, nextZoom)
                            zoom = nextZoom
                            offsetX = cx
                            offsetY = cy
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                when {
                    loadFailed -> {
                        Text("Không đọc được ảnh này", color = Color(0xFFFF7A7A), fontSize = 13.sp)
                    }
                    activeBitmap == null -> {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                    }
                    else -> {
                        val imgBmp = remember(activeBitmap) { activeBitmap.asImageBitmap() }
                        Image(
                            bitmap = imgBmp,
                            contentDescription = "Ảnh đại diện",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = offsetX
                                    translationY = offsetY
                                },
                        )
                        // Mặt nạ tròn + lưới canh 3x3
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f - 4.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maskPath = Path().apply {
                                fillType = PathFillType.EvenOdd
                                addRect(Rect(0f, 0f, size.width, size.height))
                                addOval(
                                    Rect(
                                        left = center.x - radius,
                                        top = center.y - radius,
                                        right = center.x + radius,
                                        bottom = center.y + radius,
                                    )
                                )
                            }
                            drawPath(maskPath, color = Color.Black.copy(alpha = 0.62f))
                            drawCircle(
                                color = Color.White.copy(alpha = 0.88f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx()),
                            )
                            // Lưới canh góc mờ bên trong vòng tròn
                            val gridColor = Color.White.copy(alpha = 0.22f)
                            val third = (radius * 2f) / 3f
                            val left = center.x - radius
                            val top = center.y - radius
                            for (i in 1..2) {
                                val x = left + third * i
                                val y = top + third * i
                                drawLine(gridColor, Offset(x, top + radius * 0.22f), Offset(x, top + radius * 1.78f), strokeWidth = 1f)
                                drawLine(gridColor, Offset(left + radius * 0.22f, y), Offset(left + radius * 1.78f, y), strokeWidth = 1f)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Thanh kéo Zoom + nút Xoay 90° / Đặt lại
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = String.format("%.1fx", zoom),
                    color = OledColors.Accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
                Slider(
                    value = zoom,
                    onValueChange = { z ->
                        val (cx, cy) = clampOffsets(offsetX, offsetY, z)
                        zoom = z
                        offsetX = cx
                        offsetY = cy
                    },
                    valueRange = 1f..5f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = OledColors.Accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                    ),
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable {
                            rotationQuarter = (rotationQuarter + 1) % 4
                            offsetX = 0f
                            offsetY = 0f
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = "Xoay 90 độ", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable {
                            zoom = 1f
                            offsetX = 0f
                            offsetY = 0f
                            rotationQuarter = 0
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Đặt lại", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(enabled = !saving, onClick = onDismiss) {
                    Text("Hủy", color = Color.White.copy(alpha = 0.72f))
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(OledColors.Accent)
                        .clickable(enabled = !saving && activeBitmap != null && viewportPx > 0f) {
                            val bmp = activeBitmap ?: return@clickable
                            saving = true
                            scope.launch {
                                val bytes = withContext(Dispatchers.Default) {
                                    renderCroppedAvatarJpeg(
                                        bitmap = bmp,
                                        viewportPx = viewportPx,
                                        zoom = zoom,
                                        offsetX = offsetX,
                                        offsetY = offsetY,
                                        outSize = 512,
                                    )
                                }
                                saving = false
                                onConfirmCroppedBytes(bytes)
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (saving) "Đang lưu..." else "Lưu ảnh",
                        color = Color.Black,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

private fun decodeSampledAvatarBitmap(ctx: Context, uri: Uri, maxSide: Int): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(ctx.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val largest = max(w, h)
                if (largest > maxSide) {
                    val scale = maxSide.toFloat() / largest.toFloat()
                    decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / sample > maxSide) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }
    } catch (_: Exception) {
        null
    }
}

private fun renderCroppedAvatarJpeg(
    bitmap: Bitmap,
    viewportPx: Float,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    outSize: Int,
): ByteArray {
    val out = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val bw = bitmap.width.toFloat()
    val bh = bitmap.height.toFloat()
    val baseScale = max(viewportPx / bw, viewportPx / bh)
    val ratio = outSize.toFloat() / viewportPx
    val totalScale = baseScale * zoom * ratio

    val matrix = Matrix().apply {
        postTranslate(-bw / 2f, -bh / 2f)
        postScale(totalScale, totalScale)
        postTranslate(outSize / 2f + offsetX * ratio, outSize / 2f + offsetY * ratio)
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(bitmap, matrix, paint)

    val stream = ByteArrayOutputStream()
    out.compress(Bitmap.CompressFormat.JPEG, 90, stream)
    out.recycle()
    return stream.toByteArray()
}
