package com.tecymisut.player.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.CloudUiState
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.PinVerifyResult
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SyncStatus
import com.tecymisut.player.data.UpdateUiState
import com.tecymisut.player.data.YouTubeSyncState
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticRarity
import com.tecymisut.player.model.GENRE_LIST
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.PROFILE_CARD_PALETTE
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.QuestEngine
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.RecapSummary
import com.tecymisut.player.model.TitleCategory
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.formatListenTotal
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.drawFourPointStar(cx: Float, cy: Float, r: Float, color: Color) {
    val inner = r * 0.28f
    val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + inner, cy - inner)
        lineTo(cx + r, cy)
        lineTo(cx + inner, cy + inner)
        lineTo(cx, cy + r)
        lineTo(cx - inner, cy + inner)
        lineTo(cx - r, cy)
        lineTo(cx - inner, cy - inner)
        close()
    }
    drawPath(path = path, color = color)
}

@Composable
fun AvatarCircle(
    avatarPath: String?,
    name: String,
    size: Dp,
    onClick: (() -> Unit)? = null,
    showCameraBadge: Boolean = false,
    frame: AvatarFrame = AvatarFrame.NONE,
) {
    val ctx = LocalContext.current
    val lowSpec = LocalLowSpecMode.current
    val avatarData: Any? = remember(avatarPath) {
        when {
            avatarPath.isNullOrBlank() -> null
            avatarPath.startsWith("http", ignoreCase = true) -> avatarPath
            else -> File(avatarPath).takeIf { it.exists() }
        }
    }
    val hasFrame = frame != AvatarFrame.NONE
    val ringPad = if (hasFrame) (size * 0.115f).coerceIn(4.dp, 10.dp) else 0.dp

    val phase = if (hasFrame && frame.animated && !lowSpec) {
        val inf = rememberInfiniteTransition(label = "avatarFrameAnim")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (frame) {
                        AvatarFrame.HELLFIRE_VORTEX, AvatarFrame.HADES_FLAME -> 3200
                        AvatarFrame.INK_ECLIPSE, AvatarFrame.SOUL_SYMPHONY -> 4000
                        AvatarFrame.SHARK_FANG -> 2600
                        else -> 5200
                    },
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "avatarFramePhase",
        ).value
    } else 0f

    val angle = phase * 360f
    val pulse = (0.5f + 0.5f * sin(phase * 2f * PI.toFloat()))

    Box(
        modifier = Modifier
            .size(size)
            .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m },
        contentAlignment = Alignment.Center,
    ) {
        // Lớp nền hào quang phía sau avatar
        if (hasFrame) {
            val baseColors = remember(frame) { frame.colors.map { Color(it) } }
            val ringColors = remember(baseColors) { baseColors + baseColors.first() }
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val dim = this.size.minDimension
                val c = Offset(this.size.width / 2f, this.size.height / 2f)
                val sw = (dim * 0.068f).coerceIn(3.5f, 10f)
                val r = (dim - sw * 1.4f) / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(baseColors.first().copy(alpha = 0.28f + 0.14f * pulse), Color.Transparent),
                        center = c,
                        radius = dim * 0.54f,
                    ),
                    radius = dim * 0.54f,
                    center = c,
                )
                drawRotate(degrees = angle) {
                    drawCircle(
                        brush = Brush.sweepGradient(ringColors),
                        radius = r,
                        center = c,
                        style = Stroke(width = sw),
                    )
                }
            }
        }

        // Ảnh đại diện tròn ở giữa
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ringPad)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1B3A30), Color(0xFF141824)))
                )
                .border(
                    width = if (hasFrame) 1.2.dp else 1.5.dp,
                    color = if (hasFrame) Color.Black.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (avatarData != null) {
                AsyncImage(
                    model = ImageRequest.Builder(ctx)
                        .data(avatarData)
                        .crossfade(160)
                        .build(),
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = name.trim().take(1).uppercase().ifEmpty { "T" },
                    color = OledColors.Accent,
                    fontSize = (size.value * 0.36f).sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        // Lớp họa tiết khung động đặc trưng vẽ đè sắc nét lên viền ngoài
        if (hasFrame) {
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val dim = this.size.minDimension
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val r = dim * 0.455f
                val sw = (dim * 0.06f).coerceIn(3f, 8.5f)
                val arcRect = Size(r * 2f, r * 2f)
                val arcTopLeft = Offset(cx - r, cy - r)

                when (frame) {
                    AvatarFrame.EMERALD_NEON -> {
                        drawCircle(
                            color = Color(0xFF1ED760).copy(alpha = 0.55f),
                            radius = r + sw * 0.45f,
                            style = Stroke(
                                width = sw * 0.38f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dim * 0.10f, dim * 0.06f)),
                            ),
                        )
                        drawCircle(color = Color(0xFF69F0AE), radius = sw * 0.6f, center = Offset(cx, cy - r))
                        drawCircle(color = Color(0xFF00E5FF), radius = sw * 0.6f, center = Offset(cx, cy + r))
                    }

                    AvatarFrame.SAKURA_GLOW -> {
                        for (i in 0 until 4) {
                            val rad = ((i * 90f + 35f) * PI / 180.0)
                            val px = cx + (r * cos(rad)).toFloat()
                            val py = cy + (r * sin(rad)).toFloat()
                            drawCircle(color = Color(0xFFFFD1DC), radius = sw * 0.72f, center = Offset(px, py))
                            drawCircle(color = Color(0xFFFF6B9D), radius = sw * 0.36f, center = Offset(px, py))
                        }
                    }

                    AvatarFrame.CYBER_PULSE -> {
                        drawRotate(degrees = -angle) {
                            for (i in 0 until 3) {
                                drawArc(
                                    color = if (i % 2 == 0) Color(0xFF00F5D4) else Color(0xFFC084FC),
                                    startAngle = i * 120f,
                                    sweepAngle = 62f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r * 1.05f, cy - r * 1.05f),
                                    size = Size(r * 2.1f, r * 2.1f),
                                    style = Stroke(width = sw * 0.58f, cap = StrokeCap.Round),
                                )
                            }
                        }
                    }

                    AvatarFrame.GOLD_ROYAL -> {
                        // Vương miện vàng trên đỉnh + sao lấp lánh
                        val cw = dim * 0.24f
                        val ch = dim * 0.12f
                        val topY = cy - r - ch * 0.25f
                        val crown = Path().apply {
                            moveTo(cx - cw * 0.5f, topY + ch)
                            lineTo(cx - cw * 0.55f, topY + ch * 0.2f)
                            lineTo(cx - cw * 0.22f, topY + ch * 0.58f)
                            lineTo(cx, topY)
                            lineTo(cx + cw * 0.22f, topY + ch * 0.58f)
                            lineTo(cx + cw * 0.55f, topY + ch * 0.2f)
                            lineTo(cx + cw * 0.5f, topY + ch)
                            close()
                        }
                        drawPath(crown, color = Color(0xFFFFD54F))
                        drawPath(crown, color = Color(0xFF78350F), style = Stroke(width = 1.6f))
                        drawFourPointStar(cx + r * 0.74f, cy - r * 0.64f, sw * (0.7f + 0.45f * pulse), Color(0xFFFFF59D))
                        drawFourPointStar(cx - r * 0.74f, cy + r * 0.64f, sw * (0.65f + 0.4f * (1f - pulse)), Color(0xFFFFD54F))
                    }

                    AvatarFrame.ETERNAL_FLAME -> {
                        for (i in 0 until 6) {
                            val deg = angle + i * 60f
                            val rad = deg * PI / 180.0
                            val px = cx + (r * 1.02f * cos(rad)).toFloat()
                            val py = cy + (r * 1.02f * sin(rad)).toFloat()
                            drawCircle(
                                color = if (i % 2 == 0) Color(0xFFFFAB00) else Color(0xFFFF3D00),
                                radius = sw * (0.45f + 0.35f * pulse),
                                center = Offset(px, py),
                            )
                        }
                    }

                    AvatarFrame.RAINBOW_HALO -> {
                        drawRotate(degrees = -angle * 0.7f) {
                            for (i in 0 until 4) {
                                val rad = (i * 90.0) * PI / 180.0
                                val px = cx + (r * 1.02f * cos(rad)).toFloat()
                                val py = cy + (r * 1.02f * sin(rad)).toFloat()
                                drawFourPointStar(px, py, sw * (0.85f + 0.35f * pulse), Color.White)
                            }
                        }
                    }

                    // --- 6 KHUNG MỚI LẤY CẢM HỨNG TỪ 6 VIDEO MẪU ---
                    AvatarFrame.MOONLIGHT_CLOUD -> {
                        // Vòng ánh trăng bạc + mây bồng bềnh dưới đáy + sao 4 cánh lấp lánh (mẫu khung_3)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = r,
                            style = Stroke(width = sw * 0.55f),
                        )
                        val drift = sin(phase * 2f * PI.toFloat()) * dim * 0.025f
                        val puffs = listOf(
                            Triple(-0.56f, 0.74f, 0.14f),
                            Triple(-0.34f, 0.86f, 0.16f),
                            Triple(0.0f, 0.90f, 0.17f),
                            Triple(0.36f, 0.85f, 0.16f),
                            Triple(0.58f, 0.72f, 0.13f),
                        )
                        puffs.forEachIndexed { idx, (ox, oy, radF) ->
                            val sign = if (idx % 2 == 0) 1f else -1f
                            val pCenter = Offset(cx + ox * r + drift * sign, cy + oy * r)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFF8FAFC).copy(alpha = 0.92f), Color(0xFFC4B5FD).copy(alpha = 0.52f), Color.Transparent),
                                    center = pCenter,
                                    radius = dim * radF,
                                ),
                                radius = dim * radF,
                                center = pCenter,
                            )
                        }
                        val s1 = sw * (0.8f + 0.55f * pulse)
                        val s2 = sw * (0.75f + 0.55f * (1f - pulse))
                        drawFourPointStar(cx - r * 0.78f, cy - r * 0.62f, s1, Color.White)
                        drawFourPointStar(cx + r * 0.78f, cy - r * 0.56f, s2, Color(0xFFE0E7FF))
                        drawFourPointStar(cx - r * 0.74f, cy + r * 0.68f, s2 * 0.85f, Color.White)
                        drawFourPointStar(cx + r * 0.72f, cy + r * 0.66f, s1 * 0.8f, Color(0xFFC4B5FD))
                    }

                    AvatarFrame.HELLFIRE_VORTEX -> {
                        // Xoáy lửa plasma tím hồng rực cháy (mẫu khung_1 Cerberus)
                        drawRotate(degrees = angle) {
                            drawArc(
                                brush = Brush.sweepGradient(listOf(Color.Transparent, Color(0xFFA855F7), Color(0xFFFF2E93), Color(0xFFFFF1F8))),
                                startAngle = 0f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcRect,
                                style = Stroke(width = sw * 1.35f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(Color.Transparent, Color(0xFF7E22CE), Color(0xFFFF2E93), Color.White)),
                                startAngle = 180f,
                                sweepAngle = 135f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.05f, cy - r * 1.05f),
                                size = Size(r * 2.1f, r * 2.1f),
                                style = Stroke(width = sw * 0.95f, cap = StrokeCap.Round),
                            )
                        }
                        for (i in 0 until 5) {
                            val rad = ((angle * 1.3f + i * 72f) * PI / 180.0)
                            val px = cx + (r * 1.06f * cos(rad)).toFloat()
                            val py = cy + (r * 1.06f * sin(rad)).toFloat()
                            drawCircle(color = if (i % 2 == 0) Color(0xFFFFD1E8) else Color(0xFFD946EF), radius = sw * 0.42f, center = Offset(px, py))
                        }
                    }

                    AvatarFrame.SHARK_FANG -> {
                        // Hàm răng cá mập trắng đen sắc lẹm (mẫu khung_6 Ellen Joe)
                        val chomp = (pulse - 0.5f) * dim * 0.025f
                        fun drawFangArc(isTop: Boolean) {
                            val teethCount = 6
                            val startDeg = if (isTop) 202f else 22f
                            val spanDeg = 136f
                            val step = spanDeg / teethCount
                            val path = Path()
                            for (i in 0 until teethCount) {
                                val a1 = (startDeg + i * step) * PI / 180.0
                                val am = (startDeg + (i + 0.5f) * step) * PI / 180.0
                                val a2 = (startDeg + (i + 1) * step) * PI / 180.0
                                val outerR = r * 1.07f
                                val tipR = r * 0.85f + (if (isTop) chomp else -chomp)
                                val p1 = Offset(cx + (outerR * cos(a1)).toFloat(), cy + (outerR * sin(a1)).toFloat())
                                val pm = Offset(cx + (tipR * cos(am)).toFloat(), cy + (tipR * sin(am)).toFloat())
                                val p2 = Offset(cx + (outerR * cos(a2)).toFloat(), cy + (outerR * sin(a2)).toFloat())
                                if (i == 0) path.moveTo(p1.x, p1.y)
                                path.lineTo(pm.x, pm.y)
                                path.lineTo(p2.x, p2.y)
                            }
                            drawPath(path, color = Color(0xFFF8FAFC))
                            drawPath(path, color = Color(0xFF0B0F17), style = Stroke(width = sw * 0.48f, cap = StrokeCap.Round))
                        }
                        drawFangArc(isTop = true)
                        drawFangArc(isTop = false)
                        drawCircle(color = Color(0xFFFF3B5C), radius = sw * (0.48f + 0.2f * pulse), center = Offset(cx - r * 0.96f, cy))
                        drawCircle(color = Color(0xFFFF3B5C), radius = sw * (0.48f + 0.2f * pulse), center = Offset(cx + r * 0.96f, cy))
                    }

                    AvatarFrame.FROST_KITSUNE -> {
                        // Hồ hỏa băng lam phía trên phải + kiếm khí & khiên bạc dưới đáy (mẫu khung_5 Miyabi)
                        val waveOffset = sin(phase * 2f * PI.toFloat()) * 10f
                        drawArc(
                            brush = Brush.sweepGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38F9FF), Color(0xFFE0F2FE), Color(0xFF38F9FF))),
                            startAngle = -125f + waveOffset,
                            sweepAngle = 155f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 1.05f, cy - r * 1.05f),
                            size = Size(r * 2.1f, r * 2.1f),
                            style = Stroke(width = sw * 1.25f, cap = StrokeCap.Round),
                        )
                        // Đốm mắt linh hồ trên góc phải
                        val foxPos = Offset(cx + r * 0.68f, cy - r * 0.68f)
                        drawCircle(color = Color(0xFF38F9FF).copy(alpha = 0.45f), radius = sw * 1.55f, center = foxPos)
                        drawCircle(color = Color(0xFF0F172A), radius = sw * 1.05f, center = foxPos)
                        drawCircle(color = Color(0xFF38F9FF), radius = sw * 0.55f, center = foxPos)
                        // Thanh bảo vệ kiếm bạc dưới đáy
                        drawArc(
                            color = Color(0xFFE2E8F0),
                            startAngle = 35f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcRect,
                            style = Stroke(width = sw * 1.1f, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = Color(0xFF1E293B),
                            startAngle = 48f,
                            sweepAngle = 84f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcRect,
                            style = Stroke(width = sw * 0.45f, cap = StrokeCap.Round),
                        )
                        drawFourPointStar(cx, cy + r, sw * 0.95f, Color(0xFF38F9FF))
                    }

                    AvatarFrame.INK_ECLIPSE -> {
                        // Thủy mặc đen trắng + vệt nhật thực ánh lam (mẫu khung_4 Trăng Đen)
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFF05070B),
                                startAngle = 0f,
                                sweepAngle = 210f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.03f, cy - r * 1.03f),
                                size = Size(r * 2.06f, r * 2.06f),
                                style = Stroke(width = sw * 1.45f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = 195f,
                                sweepAngle = 145f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcRect,
                                style = Stroke(width = sw * 1.05f, cap = StrokeCap.Round),
                            )
                        }
                        drawRotate(degrees = -angle * 0.6f) {
                            drawArc(
                                color = Color(0xFF67E8F9).copy(alpha = 0.8f),
                                startAngle = 30f,
                                sweepAngle = 95f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.08f, cy - r * 1.08f),
                                size = Size(r * 2.16f, r * 2.16f),
                                style = Stroke(width = sw * 0.35f, cap = StrokeCap.Round),
                            )
                            for (i in 0 until 4) {
                                val rad = (i * 90.0 + 45.0) * PI / 180.0
                                drawCircle(
                                    color = if (i % 2 == 0) Color.White else Color(0xFF090D16),
                                    radius = sw * 0.48f,
                                    center = Offset(cx + (r * 1.07f * cos(rad)).toFloat(), cy + (r * 1.07f * sin(rad)).toFloat()),
                                )
                            }
                        }
                    }

                    AvatarFrame.HADES_FLAME -> {
                        // U hỏa xanh lam bùng 2 bên + 3 ấn ký minh giới phát sáng đáy khung (mẫu khung_2 Hades)
                        val flicker = (0.75f + 0.35f * pulse)
                        drawArc(
                            brush = Brush.verticalGradient(listOf(Color(0xFF99F6E4), Color(0xFF22D3EE), Color(0xFF0369A1))),
                            startAngle = 125f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 1.04f, cy - r * 1.04f),
                            size = Size(r * 2.08f, r * 2.08f),
                            style = Stroke(width = sw * 1.1f * flicker, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.verticalGradient(listOf(Color(0xFF99F6E4), Color(0xFF22D3EE), Color(0xFF0369A1))),
                            startAngle = -55f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 1.04f, cy - r * 1.04f),
                            size = Size(r * 2.08f, r * 2.08f),
                            style = Stroke(width = sw * 1.1f * flicker, cap = StrokeCap.Round),
                        )
                        // 3 ấn ký minh giới dưới đáy
                        val runeAngles = listOf(62.0, 90.0, 118.0)
                        runeAngles.forEachIndexed { idx, deg ->
                            val rad = deg * PI / 180.0
                            val rr = if (idx == 1) sw * 1.18f else sw * 0.88f
                            val rc = Offset(cx + (r * cos(rad)).toFloat(), cy + (r * sin(rad)).toFloat())
                            drawCircle(color = Color(0xFF0F172A), radius = rr, center = rc)
                            drawCircle(color = Color(0xFF22D3EE), radius = rr, center = rc, style = Stroke(width = 1.6f))
                            drawCircle(color = Color(0xFF99F6E4), radius = rr * 0.42f * flicker, center = rc)
                        }
                        // Tia lửa u lam bay lên
                        for (i in 0 until 4) {
                            val side = if (i % 2 == 0) -1f else 1f
                            val lift = ((phase + i * 0.25f) % 1f)
                            val px = cx + side * r * (0.95f - lift * 0.15f)
                            val py = cy + r * 0.35f - lift * r * 1.15f
                            drawCircle(color = Color(0xFF67E8F9).copy(alpha = 1f - lift), radius = sw * 0.42f, center = Offset(px, py))
                        }
                    }

                    // --- 3 KHUNG THẦN THOẠI ĐỘC QUYỀN DANH HIỆU ---
                    AvatarFrame.CHRONO_MASTER -> {
                        // Đồng hồ thiên văn xoay đều với 12 vạch giờ & kim vàng
                        for (i in 0 until 12) {
                            val rad = (i * 30.0) * PI / 180.0
                            val inner = if (i % 3 == 0) r * 0.89f else r * 0.94f
                            val outer = r * 1.06f
                            drawLine(
                                color = if (i % 3 == 0) Color(0xFFFFD54F) else Color(0xFF38BDF8).copy(alpha = 0.75f),
                                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                strokeWidth = if (i % 3 == 0) sw * 0.52f else sw * 0.28f,
                                cap = StrokeCap.Round,
                            )
                        }
                        drawRotate(degrees = angle) {
                            drawFourPointStar(cx, cy - r * 1.04f, sw * 1.05f, Color(0xFFFFD54F))
                            drawFourPointStar(cx, cy + r * 1.04f, sw * 0.85f, Color(0xFF38BDF8))
                        }
                    }

                    AvatarFrame.SOUL_SYMPHONY -> {
                        // Vòng sóng âm thiên hà 20 tia nhảy theo nhịp (1.000 giờ)
                        val bars = 20
                        for (i in 0 until bars) {
                            val rad = (i * (360.0 / bars) + angle * 0.35) * PI / 180.0
                            val wave = 0.5f + 0.5f * sin(phase * 4f * PI.toFloat() + i * 0.9f)
                            val inner = r * 0.94f
                            val outer = r * (1.01f + 0.10f * wave)
                            val col = when (i % 4) {
                                0 -> Color(0xFF1ED760)
                                1 -> Color(0xFFFFD54F)
                                2 -> Color(0xFFFF4D6D)
                                else -> Color(0xFF38BDF8)
                            }
                            drawLine(
                                color = col,
                                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                strokeWidth = sw * 0.45f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    AvatarFrame.ARCANE_MAESTRO -> {
                        // Pháp trận cổ ngữ xoay kép (100 tác phẩm upload)
                        drawRotate(degrees = angle) {
                            drawCircle(
                                color = Color(0xFFC084FC).copy(alpha = 0.85f),
                                radius = r * 1.04f,
                                style = Stroke(
                                    width = sw * 0.38f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dim * 0.08f, dim * 0.05f)),
                                ),
                            )
                            for (i in 0 until 6) {
                                val rad = (i * 60.0) * PI / 180.0
                                drawFourPointStar(
                                    cx + (r * 1.04f * cos(rad)).toFloat(),
                                    cy + (r * 1.04f * sin(rad)).toFloat(),
                                    sw * 0.72f,
                                    if (i % 2 == 0) Color(0xFFFFD54F) else Color(0xFF38F9FF),
                                )
                            }
                        }
                        drawRotate(degrees = -angle * 1.4f) {
                            drawArc(
                                color = Color(0xFFFFD54F),
                                startAngle = 0f,
                                sweepAngle = 70f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcRect,
                                style = Stroke(width = sw * 0.48f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color(0xFF38F9FF),
                                startAngle = 180f,
                                sweepAngle = 70f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcRect,
                                style = Stroke(width = sw * 0.48f, cap = StrokeCap.Round),
                            )
                        }
                    }

                    AvatarFrame.NONE -> Unit
                }
            }
        }

        if (showCameraBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(OledColors.Accent)
                    .border(2.dp, OledColors.Bg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.CameraAlt,
                    contentDescription = "Đổi ảnh đại diện",
                    tint = Color.Black,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
fun StyledProfileName(
    text: String,
    effect: NameEffect,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    maxLines: Int = 1,
    textAlign: TextAlign? = null,
    defaultColor: Color = Color.White,
) {
    val lowSpec = LocalLowSpecMode.current
    if (effect == NameEffect.DEFAULT || effect.colors.size <= 1) {
        Text(
            text = text,
            color = if (effect == NameEffect.DEFAULT) defaultColor else Color(effect.colors.first()),
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            modifier = modifier,
        )
        return
    }
    val colors = remember(effect) { effect.colors.map { Color(it) } }
    val glowShadow = remember(effect, lowSpec) {
        if (lowSpec || effect.glowColorHex == 0L) null
        else Shadow(color = Color(effect.glowColorHex), offset = Offset(0f, 0f), blurRadius = 14f)
    }
    val shift = if (effect.animated && !lowSpec) {
        val inf = rememberInfiniteTransition(label = "nameEffectShift")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 460f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (effect == NameEffect.PRISMATIC_GOD_NAME) 2200 else 3400,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "nameShiftPx",
        ).value
    } else 0f
    val brush = Brush.linearGradient(
        colors = colors,
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 52f),
        tileMode = TileMode.Mirror,
    )
    Text(
        text = text,
        style = TextStyle(
            brush = brush,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign ?: TextAlign.Start,
            shadow = glowShadow,
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun ProfileTitleBadge(
    title: ProfileTitle,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tint = Color(title.colorHex)
    val isMythic = title.category == TitleCategory.MYTHIC
    val bgBrush = if (isMythic) {
        Brush.linearGradient(listOf(tint.copy(alpha = 0.28f), Color(0xFFFFD54F).copy(alpha = 0.18f), tint.copy(alpha = 0.24f)))
    } else {
        Brush.linearGradient(listOf(tint.copy(alpha = 0.22f), tint.copy(alpha = 0.09f)))
    }
    val borderBrush = if (isMythic) {
        Brush.linearGradient(listOf(Color(0xFFFFD54F), tint, Color.White.copy(alpha = 0.85f)))
    } else {
        Brush.linearGradient(listOf(tint.copy(alpha = 0.65f), tint.copy(alpha = 0.25f)))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bgBrush)
            .border(if (isMythic) 1.3.dp else 1.dp, borderBrush, RoundedCornerShape(99.dp))
            .padding(
                horizontal = if (compact) 7.dp else 10.dp,
                vertical = if (compact) 2.dp else 3.5.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title.icon,
            fontSize = if (compact) 10.sp else 12.sp,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = title.badge,
            color = if (isMythic) Color(0xFFFFF8E1) else tint,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PublicProfileDialog(
    showcase: PublicProfileShowcase,
    loading: Boolean,
    isMe: Boolean,
    isFriend: Boolean,
    canSocialAction: Boolean,
    likeCount: Int = 0,
    isProfileLiked: Boolean = false,
    onLikeProfile: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onAddFriend: (() -> Unit)? = null,
    onOpenChat: (() -> Unit)? = null,
) {
    val activeTitle = remember(showcase.titleId) { ProfileTitle.byId(showcase.titleId) }
    val cardTint = Color(showcase.cardColorHex)
    val frameAccent = remember(showcase.avatarFrame) { Color(showcase.avatarFrame.colors.first()) }
    val topPlayableTracks = remember(showcase.topTracks) {
        showcase.topTracks.map {
            Track(
                id = it.trackId,
                title = it.title,
                artist = it.artist,
                thumbUrl = it.thumbUrl,
                source = TrackSource.YOUTUBE,
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 660.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF0E121B))
                .border(
                    1.2.dp,
                    Brush.linearGradient(listOf(frameAccent.copy(alpha = 0.45f), Color.White.copy(alpha = 0.12f))),
                    RoundedCornerShape(26.dp),
                )
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Hero Banner VIP kiểu thẻ thành viên có hào quang
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(cardTint.copy(alpha = 0.95f), Color(0xFF0B0E15)),
                            radius = 520f,
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.28f), frameAccent.copy(alpha = 0.3f), Color.Transparent)),
                        RoundedCornerShape(22.dp),
                    )
                    .padding(16.dp),
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd).size(28.dp),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(18.dp))
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AvatarCircle(
                        avatarPath = showcase.avatarUrl,
                        name = showcase.displayName,
                        size = 86.dp,
                        frame = showcase.avatarFrame,
                    )
                    StyledProfileName(
                        text = if (isMe) "${showcase.displayName} (Bạn)" else showcase.displayName,
                        effect = showcase.nameEffect,
                        fontSize = 21.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (activeTitle != null) {
                        ProfileTitleBadge(title = activeTitle)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = showcase.friendCode,
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (likeCount > 0 || !isMe) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (isProfileLiked) Color(0xFFFF4D6D).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f))
                                    .border(
                                        1.dp,
                                        if (isProfileLiked) Color(0xFFFF4D6D).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                                        RoundedCornerShape(99.dp),
                                    )
                                    .clickable(enabled = !isMe && canSocialAction && onLikeProfile != null) { onLikeProfile?.invoke() }
                                    .padding(horizontal = 9.dp, vertical = 3.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isProfileLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Thích hồ sơ",
                                    tint = if (isProfileLiked) Color(0xFFFF4D6D) else Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = if (isProfileLiked) "Đã thích ($likeCount)" else if (likeCount > 0) "Thích ($likeCount)" else "Thích hồ sơ",
                                    color = if (isProfileLiked) Color(0xFFFF8FA3) else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            // 3 ô chỉ số thời lượng nghe
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(formatListenTotal(showcase.totalSeconds.toInt()), "Tổng nghe", OledColors.Accent),
                    Triple(formatListenTotal(showcase.monthSeconds.toInt()), "Tháng này", Color(0xFF38BDF8)),
                    Triple("${showcase.totalPlays}", "Lượt nghe", Color(0xFFFFD54F)),
                ).forEach { (value, label, col) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, col.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                            .padding(vertical = 9.dp, horizontal = 6.dp),
                    ) {
                        Text(value, color = col, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text(label, color = OledColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }

            if (loading) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                }
            }

            // Top 3 bài hát nghe nhiều nhất
            Text("Top 3 bài hát nghe nhiều nhất", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            if (showcase.topTracks.isEmpty()) {
                Text("Người dùng chưa đồng bộ Top bài hát.", color = OledColors.TextSecondary, fontSize = 12.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    showcase.topTracks.take(3).forEachIndexed { idx, stat ->
                        val playable = topPlayableTracks.getOrNull(idx)
                        val rankColor = when (idx) {
                            0 -> Color(0xFFFFD54F)
                            1 -> Color(0xFFD0D7E2)
                            else -> Color(0xFFE09F67)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, rankColor.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                                .clickable(enabled = playable != null) {
                                    if (playable != null) onPlayTrack(playable, topPlayableTracks)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(rankColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("${idx + 1}", color = rankColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(8.dp))
                            CoverArt(url = stat.thumbUrl, size = 40.dp, cornerRadius = 9.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stat.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${stat.artist} · ${stat.playCount} lượt · ${formatListenTotal(stat.totalSec)}",
                                    color = OledColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Top 3 nghệ sĩ dạng 3 cột nổi bật
            Text("Top 3 nghệ sĩ yêu thích", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            if (showcase.topArtists.isEmpty()) {
                Text("Người dùng chưa đồng bộ Top nghệ sĩ.", color = OledColors.TextSecondary, fontSize = 12.sp)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    showcase.topArtists.take(3).forEachIndexed { idx, a ->
                        val rankColor = when (idx) {
                            0 -> Color(0xFFFFD54F)
                            1 -> Color(0xFFD0D7E2)
                            else -> Color(0xFFE09F67)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, rankColor.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 6.dp, vertical = 9.dp),
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                AvatarCircle(avatarPath = a.thumbUrl, name = a.artist, size = 44.dp)
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(rankColor)
                                        .border(1.5.dp, Color(0xFF0E121B), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${idx + 1}", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Text(a.artist, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            Text("${a.playCount} lượt", color = OledColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }

            // Nút hành động: Chat nhạc / Kết bạn
            if (!isMe && canSocialAction) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (onOpenChat != null) {
                        Button(
                            onClick = onOpenChat,
                            colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Chat nhạc", fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                        }
                    }
                    if (!isFriend && onAddFriend != null) {
                        Button(
                            onClick = onAddFriend,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Kết bạn", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleLoginScreen(
    cloud: CloudUiState,
    onSignInGoogle: () -> Unit,
    onContinueGuest: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF11352A),
                    0.45f to Color(0xFF070C0E),
                    1f to OledColors.Bg,
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(OledColors.Accent, Color(0xFF137A5A)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "TECYMISUT",
                    color = OledColors.Accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.4.sp,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Nghe nhạc siêu mượt,\ntự đồng bộ mọi nơi",
                    color = OledColors.TextPrimary,
                    fontSize = 30.sp,
                    lineHeight = 37.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Đăng nhập bằng Google để tự động tải lại bài thích, lịch sử nghe & Recap trên đám mây.",
                    color = OledColors.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!cloud.authError.isNullOrBlank()) {
                    Text(
                        text = cloud.authError,
                        color = Color(0xFFFF7A7A),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                Button(
                    onClick = onSignInGoogle,
                    enabled = !cloud.authBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black,
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    if (cloud.authBusy) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 2.4.dp,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Đang kết nối Google...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("G", color = Color(0xFF4285F4), fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.width(10.dp))
                        Text("Tiếp tục với Google", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onContinueGuest) {
                    Text("Dùng không cần tài khoản", color = OledColors.TextSecondary, fontSize = 14.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GenreOnboardingScreen(
    initialSelected: List<String>,
    isEditMode: Boolean,
    onSave: (List<String>) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    var picked by remember(initialSelected) { mutableStateOf(initialSelected.toSet()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF0E2B22),
                    0.45f to OledColors.Bg,
                    1f to OledColors.Bg,
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isEditMode) "Sửa gu âm nhạc" else "TECYMISUT",
                    color = OledColors.Accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                )
                if (onCancel != null) {
                    TextButton(onClick = onCancel) {
                        Text(if (isEditMode) "Huỷ" else "Bỏ qua", color = OledColors.TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Bạn hay nghe\nthể loại nào?",
                color = OledColors.TextPrimary,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Chọn vài gu nhạc để trang chủ gợi ý đúng vibe của bạn (có thể đổi lại bất cứ lúc nào trong Hồ sơ).",
                color = OledColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            Spacer(Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GENRE_LIST.forEach { genre ->
                        val selected = genre in picked
                        val bg by animateColorAsState(
                            targetValue = if (selected) OledColors.Accent else OledColors.SurfaceElevated,
                            animationSpec = tween(160),
                            label = "genreBg",
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) Color.Black else OledColors.TextPrimary,
                            animationSpec = tween(160),
                            label = "genreFg",
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(bg)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) OledColors.Accent else OledColors.Divider,
                                    shape = RoundedCornerShape(24.dp),
                                )
                                .clickable {
                                    picked = if (selected) picked - genre else picked + genre
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = genre,
                                color = fg,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            Button(
                onClick = { onSave(picked.toList()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OledColors.Accent,
                    contentColor = Color.Black,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
                    .height(52.dp),
            ) {
                val countSuffix = if (picked.isNotEmpty()) " (${picked.size})" else ""
                Text(
                    text = if (isEditMode) "Lưu thể loại$countSuffix" else "Bắt đầu nghe nhạc$countSuffix",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
fun PinLockScreen(
    profileName: String,
    avatarPath: String?,
    biometricEnabled: Boolean,
    onVerifyPin: (String) -> PinVerifyResult,
    onRequestBiometric: () -> Unit,
    onUnlocked: () -> Unit,
    onSignOut: () -> Unit,
) {
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(biometricEnabled) {
        if (biometricEnabled) onRequestBiometric()
    }

    fun submit(pin: String) {
        when (val r = onVerifyPin(pin)) {
            PinVerifyResult.Success -> {
                errorMsg = null
                onUnlocked()
            }
            is PinVerifyResult.Wrong -> {
                entered = ""
                errorMsg = "Sai mã PIN (còn ${r.attemptsLeft} lần thử)"
            }
            is PinVerifyResult.Locked -> {
                entered = ""
                errorMsg = "Nhập sai quá nhiều — thử lại sau ${r.secondsLeft}s"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF0E2921),
                    0.45f to OledColors.Bg,
                    1f to OledColors.Bg,
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(14.dp))
                AvatarCircle(avatarPath = avatarPath, name = profileName, size = 68.dp)
                Spacer(Modifier.height(12.dp))
                Text("Mở khoá $profileName", color = OledColors.TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text("Nhập mã PIN bảo vệ tài khoản (4–6 số)", color = OledColors.TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(6) { idx ->
                        val filled = idx < entered.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) OledColors.Accent else Color.White.copy(alpha = 0.18f))
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMsg ?: "",
                    color = Color(0xFFFF7A7A),
                    fontSize = 13.sp,
                    modifier = Modifier.height(20.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                )
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        row.forEach { d ->
                            PinKeyButton(label = d) {
                                if (entered.length < 6) {
                                    entered += d
                                    errorMsg = null
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (biometricEnabled) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable(onClick = onRequestBiometric),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Fingerprint, contentDescription = "Vân tay", tint = OledColors.Accent, modifier = Modifier.size(30.dp))
                        }
                    } else {
                        Spacer(Modifier.size(68.dp))
                    }
                    PinKeyButton(label = "0") {
                        if (entered.length < 6) {
                            entered += "0"
                            errorMsg = null
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { if (entered.isNotEmpty()) entered = entered.dropLast(1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Backspace, contentDescription = "Xoá", tint = OledColors.TextPrimary, modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { submit(entered) },
                    enabled = entered.length in 4..6,
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text("Mở khoá", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
                TextButton(onClick = onSignOut) {
                    Text("Đổi tài khoản / Đăng xuất", color = OledColors.TextSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(OledColors.SurfaceElevated)
            .border(1.dp, OledColors.Divider, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = OledColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    library: LibrarySnapshot,
    cloud: CloudUiState,
    ytSyncState: YouTubeSyncState = YouTubeSyncState(),
    onConnectYouTube: () -> Unit = {},
    onOpenCustomize: (initialTab: Int) -> Unit = {},
    onOpenQuests: () -> Unit = {},
    onOpenStore: () -> Unit = {},
    onPlayTrack: (Track, List<Track>) -> Unit = { _, _ -> },
    onEditGenres: () -> Unit,
    onOpenRecap: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenAudioLab: () -> Unit,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    bottomInset: Dp = 16.dp,
) {
    val profile = library.profile
    val str = LocalStrings.current
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS

    val allRecap = remember(library.listenEvents) { LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL) }
    val eligibleTitles = remember(allRecap, library.liked.size, library.playlists.size, library.linkedCollections.size, library.listenEvents.size, profile.economy) {
        ProfileCosmetics.unlockedTitlesFor(
            recap = allRecap,
            likedCount = library.liked.size,
            collectionCount = library.playlists.size + library.linkedCollections.size,
            events = library.listenEvents,
            economy = profile.economy,
        )
    }
    val unclaimedTitlesCount = remember(eligibleTitles, profile.economy.claimedTitleIds) {
        eligibleTitles.count { it.id !in profile.economy.claimedTitleIds }
    }
    val claimableQuestsCount = remember(library.listenEvents.size, profile.economy) {
        val d = QuestEngine.evaluateDailyQuests(library.listenEvents, profile.economy).count { it.canClaim }
        val w = QuestEngine.evaluateWeeklyQuests(library.listenEvents, profile.economy).count { it.canClaim }
        d + w
    }
    val activeTitle = remember(profile.selectedTitleId, profile.economy.claimedTitleIds, eligibleTitles) {
        val chosen = ProfileTitle.byId(profile.selectedTitleId)
        val ok = chosen != null && (chosen.id in profile.economy.claimedTitleIds || (chosen == ProfileTitle.NEWBIE && chosen in eligibleTitles))
        if (ok) chosen else null
    }

    val joinedLabel = remember(profile.joinedAtMs) {
        val ms = profile.joinedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = ms }
        "tham gia vào Tháng ${cal.get(Calendar.MONTH) + 1}, ${cal.get(Calendar.YEAR)}"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomInset),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${str.helloUser} ${profile.name}!",
                    color = OledColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1A2234))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenStore)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("💎", fontSize = 13.sp)
                    Text(
                        text = "${profile.economy.gems}",
                        color = Color(0xFF7DD3FC),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = str.settings, tint = OledColors.TextPrimary)
                }
            }
        }

        // Thẻ thành viên VIP + 1 nút duy nhất "Tùy chỉnh giao diện" (gom toàn bộ Khung/Tên/Danh hiệu/Màu/Ảnh)
        item(key = "card_profile") {
            val cardTint = Color(profile.profileCardColorHex)
            val frameAccent = remember(profile.avatarFrame) { Color(profile.avatarFrame.colors.first()) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(cardTint, Color(0xFF0A0D14)),
                            radius = 650f,
                        )
                    )
                    .border(
                        1.2.dp,
                        Brush.linearGradient(listOf(frameAccent.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f), Color.Transparent)),
                        RoundedCornerShape(24.dp),
                    )
                    .padding(18.dp),
            ) {
                Text(
                    text = "THẺ CỦA ${profile.name.uppercase()}",
                    color = Color.White.copy(alpha = 0.07f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .rotate(90f),
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (cloud.session != null) "HỒ SƠ THÀNH VIÊN · VIP" else "HỒ SƠ KHÁCH",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(OledColors.Accent.copy(alpha = 0.18f))
                                .border(1.dp, OledColors.Accent.copy(alpha = 0.55f), RoundedCornerShape(99.dp))
                                .clickable { onOpenCustomize(0) }
                                .padding(horizontal = 11.dp, vertical = 5.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = "Tùy chỉnh giao diện",
                                tint = OledColors.Accent,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Tùy chỉnh giao diện",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(
                            avatarPath = profile.avatarPath,
                            name = profile.name,
                            size = 86.dp,
                            onClick = { onOpenCustomize(4) },
                            frame = profile.avatarFrame,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "THẺ CỦA",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                            )
                            StyledProfileName(
                                text = profile.name,
                                effect = profile.nameEffect,
                                fontSize = 23.sp,
                            )
                            if (activeTitle != null) {
                                ProfileTitleBadge(title = activeTitle)
                            }
                            Text(
                                text = joinedLabel,
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                }
            }
        }

        // Thanh 3 nút tiện ích: Nhiệm vụ (Gem) · Cửa hàng · Danh hiệu (có chấm đỏ khi có thưởng chưa nhận)
        item(key = "card_gamification_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                @Composable
                fun HubPill(
                    emoji: String,
                    title: String,
                    sub: String,
                    accent: Color,
                    badgeCount: Int,
                    onClick: () -> Unit,
                    modifier: Modifier,
                ) {
                    Box(
                        modifier = modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.16f), Color(0xFF101520))))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .clickable(onClick = onClick)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                    ) {
                        if (badgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color(0xFFFF3B5C))
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                            ) {
                                Text("+$badgeCount", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(emoji, fontSize = 20.sp)
                            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text(sub, color = accent, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                HubPill(
                    emoji = "🎯",
                    title = "Nhiệm vụ",
                    sub = if (claimableQuestsCount > 0) "$claimableQuestsCount chờ nhận" else "Kiếm Gem",
                    accent = Color(0xFF1ED760),
                    badgeCount = claimableQuestsCount,
                    onClick = onOpenQuests,
                    modifier = Modifier.weight(1f),
                )
                HubPill(
                    emoji = "🛍️",
                    title = "Cửa hàng",
                    sub = "${profile.economy.gems} 💎",
                    accent = Color(0xFF38BDF8),
                    badgeCount = 0,
                    onClick = onOpenStore,
                    modifier = Modifier.weight(1f),
                )
                HubPill(
                    emoji = "🏆",
                    title = "Danh hiệu",
                    sub = if (unclaimedTitlesCount > 0) "$unclaimedTitlesCount mới!" else "${profile.economy.claimedTitleIds.size}/${ProfileTitle.entries.size}",
                    accent = Color(0xFFFFD54F),
                    badgeCount = unclaimedTitlesCount,
                    onClick = { onOpenCustomize(2) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Tài khoản Google & tự đồng bộ đám mây (ẩn tên dịch vụ nền)
        item(key = "card_cloud") {
            val session = cloud.session
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 20.dp)
                    .padding(16.dp),
            ) {
                if (session != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val (syncIcon, syncColor, syncLabel) = when (cloud.syncStatus) {
                            SyncStatus.SYNCING -> Triple(Icons.Rounded.CloudSync, OledColors.Accent, "Đang đồng bộ tài khoản giữa các thiết bị...")
                            SyncStatus.SYNCED -> Triple(Icons.Rounded.CloudDone, OledColors.Accent, "Đã đồng bộ an toàn · Chạm để kéo bản mới nhất")
                            SyncStatus.ERROR -> Triple(
                                Icons.Rounded.CloudOff,
                                Color(0xFFFFB74D),
                                cloud.syncError?.takeIf { it.isNotBlank() }?.let { "Lỗi đồng bộ ($it) — chạm thử lại" }
                                    ?: "Chưa đồng bộ được — chạm thử lại",
                            )
                            SyncStatus.IDLE -> Triple(Icons.Rounded.CloudDone, OledColors.TextSecondary, "Tự động đồng bộ đa thiết bị")
                        }
                        Icon(syncIcon, contentDescription = null, tint = syncColor, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onSyncNow),
                        ) {
                            Text(
                                text = session.email.ifBlank { session.displayName },
                                color = OledColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = syncLabel,
                                color = syncColor,
                                fontSize = 12.sp,
                            )
                        }
                        IconButton(onClick = onSignOut) {
                            Icon(
                                Icons.Rounded.Logout,
                                contentDescription = "Đăng xuất",
                                tint = OledColors.TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Sao lưu đám mây",
                            color = OledColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Đăng nhập Google để tự động tải lại bài thích & lịch sử nghe mỗi khi cài app.",
                            color = OledColors.TextSecondary,
                            fontSize = 12.sp,
                        )
                        if (!cloud.authError.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(cloud.authError, color = Color(0xFFFF7A7A), fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onSignInGoogle,
                            enabled = !cloud.authBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (cloud.authBusy) {
                                CircularProgressIndicator(color = Color.Black, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Đăng nhập bằng Google", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Thẻ liên kết nhanh tài khoản YouTube (để bài vừa nghe hiện ngay bên Lịch sử xem YouTube)
        item(key = "card_yt_link") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 20.dp)
                    .clickable(onClick = if (ytSyncState.connected) onOpenSettings else onConnectYouTube)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                YouTubeMusicBrandIcon(size = 36.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (ytSyncState.connected) "Tài khoản YouTube đã liên kết" else "Liên kết tài khoản YouTube",
                        color = OledColors.TextPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (ytSyncState.connected) {
                            val acc = ytSyncState.accountName?.let { "$it · " }.orEmpty()
                            "${acc}Đã đồng bộ ${ytSyncState.syncedPlays} lượt vào Lịch sử YT"
                        } else {
                            "Đăng nhập để bài nghe trên Tecymisut hiện vào Lịch sử YouTube"
                        },
                        color = if (ytSyncState.connected) OledColors.Accent else OledColors.TextSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (ytSyncState.connected) Color.White.copy(alpha = 0.12f) else Color(0xFFFF0033))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = if (ytSyncState.connected) "Quản lý" else "Liên kết",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Thẻ tổng thời gian nghe cỡ lớn kiểu Mochy + mở Recap
        item(key = "card_stats") {
            val statsCardMod = if (isGlass) {
                Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 20.dp, elevated = true, tint = OledColors.Accent)
            } else {
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF132E25), Color(0xFF111520))
                        )
                    )
                    .border(1.dp, OledColors.Accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            }
            Box(
                modifier = statsCardMod.clickable(onClick = onOpenRecap),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = formatListenTotal(library.totalListenSec),
                                color = OledColors.TextPrimary,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Tổng thời gian nghe · ${library.totalCompletedPlays} lượt trọn bài",
                                color = OledColors.TextSecondary,
                                fontSize = 13.sp,
                            )
                        }
                        Icon(
                            Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = OledColors.Accent,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = if (isGlass) 0.12f else 0.08f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Xem thống kê & Recap",
                            color = OledColors.Accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Thẻ Top 3 bài hát & Top 3 nghệ sĩ nghe nhiều nhất ngay trên Hồ sơ
        if (allRecap.topTracks.isNotEmpty() || allRecap.topArtists.isNotEmpty()) {
            item(key = "card_top3_showcase") {
                val top3Tracks = remember(allRecap.topTracks) {
                    allRecap.topTracks.take(3).map {
                        Track(
                            id = it.trackId,
                            title = it.title,
                            artist = it.artist,
                            thumbUrl = it.thumbUrl,
                            source = TrackSource.YOUTUBE,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassSurface(cornerRadius = 20.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Top 3 bài hát nghe nhiều nhất",
                        color = OledColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (allRecap.topTracks.isEmpty()) {
                        Text("Chưa có dữ liệu nghe nhạc.", color = OledColors.TextSecondary, fontSize = 12.sp)
                    } else {
                        allRecap.topTracks.take(3).forEachIndexed { idx, st ->
                            val tr = top3Tracks.getOrNull(idx)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .clickable(enabled = tr != null) {
                                        if (tr != null) onPlayTrack(tr, top3Tracks)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    color = when (idx) {
                                        0 -> Color(0xFFFFD54F)
                                        1 -> Color(0xFFD0D7E2)
                                        else -> Color(0xFFE09F67)
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(26.dp),
                                )
                                CoverArt(url = st.thumbUrl, size = 40.dp, cornerRadius = 8.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.title, color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${st.artist} · ${st.playCount} lượt · ${formatListenTotal(st.totalSec)}",
                                        color = OledColors.TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát", tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    if (allRecap.topArtists.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Top 3 nghệ sĩ nghe nhiều nhất",
                            color = OledColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            allRecap.topArtists.take(3).forEachIndexed { idx, a ->
                                val rankColor = when (idx) {
                                    0 -> Color(0xFFFFD54F)
                                    1 -> Color(0xFFD0D7E2)
                                    else -> Color(0xFFE09F67)
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .border(1.dp, rankColor.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 6.dp, vertical = 9.dp),
                                ) {
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        AvatarCircle(avatarPath = a.thumbUrl, name = a.artist, size = 46.dp)
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(rankColor)
                                                .border(1.5.dp, Color(0xFF0E121B), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("${idx + 1}", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    Text(a.artist, color = OledColors.TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                    Text("${a.playCount} lượt", color = OledColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bảng xếp hạng thời lượng nghe nhạc + các mục tiện ích nổi bật
        item(key = "card_leaderboard") {
            ProfileNavTile(
                icon = Icons.Rounded.EmojiEvents,
                title = "Bảng xếp hạng thời lượng nghe",
                subtitle = "Đua top thời gian nghe nhạc theo tháng, tất cả & cùng bạn bè",
                onClick = onOpenLeaderboard,
            )
        }

        item(key = "card_audio_lab") {
            ProfileNavTile(
                icon = Icons.Rounded.Equalizer,
                title = "Audio Lab · EQ & Bass",
                subtitle = if (profile.audioLab.enabled) "Đang bật · ${profile.audioLab.preset} · Bass ${profile.audioLab.bassBoost}%" else "Chỉnh tần số 5 băng tần, tăng Bass, âm thanh 3D & tốc độ",
                onClick = onOpenAudioLab,
            )
        }

        item(key = "card_community") {
            ProfileNavTile(
                icon = Icons.Rounded.CloudUpload,
                title = "${str.communityMusic} & ${str.beatStore}",
                subtitle = "Đăng nhạc của bạn, kho Beat riêng & khám phá bài nhiều lượt nghe",
                onClick = onOpenCommunity,
            )
        }

        item(key = "card_friends") {
            ProfileNavTile(
                icon = Icons.Rounded.Group,
                title = str.friendsShare,
                subtitle = "Kết bạn qua mã USR# & chia sẻ bài hát, danh sách phát, tuyển tập",
                onClick = onOpenFriends,
            )
        }

        item(key = "card_settings_hub") {
            ProfileNavTile(
                icon = Icons.Rounded.Settings,
                title = str.settings,
                subtitle = "Ngôn ngữ (VI/EN) · Giao diện · Máy yếu · Liên kết nhạc · Sao lưu · Nhạc ẩn (${library.disliked.size})",
                onClick = onOpenSettings,
            )
        }

        // Gu thể loại yêu thích
        item(key = "card_genres") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 20.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Thể loại yêu thích",
                            color = OledColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onEditGenres) {
                            Text("Đổi gu", color = OledColors.Accent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                    if (profile.selectedGenres.isEmpty()) {
                        Text(
                            text = "Chưa chọn thể loại nào. Bấm 'Đổi gu' để chọn V-Pop, R&B Việt, Rap Việt, Indie, Ballad...",
                            color = OledColors.TextSecondary,
                            fontSize = 13.sp,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            profile.selectedGenres.forEach { g ->
                                Text(
                                    text = g,
                                    color = OledColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isGlass) Color.White.copy(alpha = 0.12f) else OledColors.SurfaceElevated)
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileNavTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(cornerRadius = 20.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(OledColors.Accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = OledColors.TextSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun RecapScreen(
    library: LibrarySnapshot,
    onBack: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
) {
    val ctx = LocalContext.current
    var period by rememberSaveable { mutableStateOf(RecapPeriod.MONTH) }
    val availableMonths = remember(library.listenEvents) { LibraryStore.availableRecapMonths(library.listenEvents) }
    val availableYears = remember(library.listenEvents) { LibraryStore.availableRecapYears(library.listenEvents) }

    var selectedMonthIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedYearIndex by rememberSaveable { mutableIntStateOf(0) }
    var storyOpen by rememberSaveable { mutableStateOf(false) }

    val activeMonth = availableMonths.getOrNull(selectedMonthIndex.coerceIn(0, availableMonths.lastIndex))
    val activeYear = availableYears.getOrNull(selectedYearIndex.coerceIn(0, availableYears.lastIndex))

    val summary = remember(library.listenEvents, period, activeMonth, activeYear) {
        when (period) {
            RecapPeriod.MONTH -> LibraryStore.buildRecap(
                events = library.listenEvents,
                period = RecapPeriod.MONTH,
                targetYear = activeMonth?.year,
                targetMonth = activeMonth?.month,
            )
            RecapPeriod.YEAR -> LibraryStore.buildRecap(
                events = library.listenEvents,
                period = RecapPeriod.YEAR,
                targetYear = activeYear,
            )
            RecapPeriod.ALL -> LibraryStore.buildRecap(
                events = library.listenEvents,
                period = RecapPeriod.ALL,
            )
        }
    }
    val subtitle = summary.periodLabel.ifBlank { period.label }
    val topPlaylistTracks = remember(summary.topTracks) {
        summary.topTracks.map { stat ->
            Track(
                id = stat.trackId,
                title = stat.title,
                artist = stat.artist,
                thumbUrl = stat.thumbUrl,
                source = when {
                    stat.trackId.startsWith("local:") -> TrackSource.LOCAL
                    stat.trackId.startsWith("comm:") -> TrackSource.COMMUNITY
                    else -> TrackSource.YOUTUBE
                },
            )
        }
    }

    if (storyOpen && (summary.totalPlays > 0 || summary.totalSeconds > 0)) {
        RecapStoryDialog(
            userName = library.profile.name,
            summary = summary,
            period = period,
            onPlayTopTrack = {
                topPlaylistTracks.firstOrNull()?.let { first ->
                    storyOpen = false
                    onPlayTrack(first, topPlaylistTracks)
                }
            },
            onSharePoster = { shareRecapPoster(ctx, library.profile.name, summary) },
            onDismiss = { storyOpen = false },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF14352A),
                    0.35f to Color(0xFF0E1420),
                    1f to OledColors.Bg,
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Quay lại", tint = OledColors.TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (period == RecapPeriod.YEAR) "Recap & Wrapped" else "Recap âm nhạc",
                        color = OledColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(subtitle, color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                if (summary.totalPlays > 0 || summary.totalSeconds > 0) {
                    IconButton(onClick = { shareRecapPoster(ctx, library.profile.name, summary) }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Chia sẻ thẻ Recap", tint = OledColors.Accent)
                    }
                }
            }

            // Chọn Theo tháng / Theo năm / Tất cả
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .glassSurface(cornerRadius = 14.dp, elevated = true, showBorderInDefault = false)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RecapPeriod.entries.forEach { p ->
                    val selected = p == period
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) OledColors.Accent else Color.Transparent)
                            .clickable { period = p }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = p.label,
                            color = if (selected) Color.Black else OledColors.TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            // Thanh chọn từng tháng cụ thể hoặc từng năm cụ thể (giống YT Music Recap & Spotify Wrapped)
            if (period == RecapPeriod.MONTH && availableMonths.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(availableMonths, key = { _, mk -> "${mk.year}-${mk.month}" }) { idx, mk ->
                        val sel = idx == selectedMonthIndex.coerceIn(0, availableMonths.lastIndex)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) Color(0xFF1DB954) else Color.White.copy(alpha = 0.08f))
                                .border(
                                    1.dp,
                                    if (sel) Color(0xFF1DB954) else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(99.dp),
                                )
                                .clickable { selectedMonthIndex = idx }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = mk.label,
                                color = if (sel) Color.Black else OledColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            } else if (period == RecapPeriod.YEAR && availableYears.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(availableYears, key = { _, yr -> "yr_$yr" }) { idx, yr ->
                        val sel = idx == selectedYearIndex.coerceIn(0, availableYears.lastIndex)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) Color(0xFFFF4D8D) else Color.White.copy(alpha = 0.08f))
                                .border(
                                    1.dp,
                                    if (sel) Color(0xFFFF4D8D) else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(99.dp),
                                )
                                .clickable { selectedYearIndex = idx }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "Năm $yr",
                                color = if (sel) Color.Black else OledColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = summary,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "recapContent",
                modifier = Modifier.weight(1f),
            ) { data ->
                if (data.totalPlays == 0 && data.totalSeconds == 0) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nghe trọn bài hát để hiện thống kê & Recap Story cho $subtitle nhé!",
                            color = OledColors.TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // 1. Thẻ mở Recap Story 6 trang (kiểu Spotify Wrapped & YT Music Recap)
                        item(key = "story_banner") {
                            val bannerBrush = if (period == RecapPeriod.YEAR) {
                                Brush.linearGradient(listOf(Color(0xFF7B2FF7), Color(0xFFF107A3), Color(0xFFFF6B35)))
                            } else {
                                Brush.linearGradient(listOf(Color(0xFF1DB954), Color(0xFF0E7C66), Color(0xFF132F4C)))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(bannerBrush)
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                                    .clickable { storyOpen = true }
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.26f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (period == RecapPeriod.YEAR) "Mở Wrapped $subtitle" else "Mở Recap Story · $subtitle",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "6 thẻ câu chuyện · Gu nhạc · Top #1 · Chia sẻ ảnh",
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }

                        // 2. Hero tổng thời gian + Gu âm nhạc (Persona) + Chuỗi ngày + Nút phát Top
                        item(key = "hero") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 20.dp)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "TỔNG THỜI GIAN NGHE · ${subtitle.uppercase()}",
                                            color = OledColors.TextSecondary,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.1.sp,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = formatListenTotal(data.totalSeconds),
                                            color = OledColors.Accent,
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                    if (topPlaylistTracks.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(OledColors.Accent)
                                                .clickable { onPlayTrack(topPlaylistTracks.first(), topPlaylistTracks) }
                                                .padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("Phát Top", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    MiniStat("Lượt trọn bài", "${data.totalPlays}")
                                    MiniStat("Ngày nghe", "${data.activeDays}")
                                    MiniStat("Chuỗi dài nhất", "${data.longestStreakDays} ngày")
                                    MiniStat("Nghệ sĩ", "${data.uniqueArtists}")
                                }

                                if (data.personaTitle.isNotBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .border(1.dp, OledColors.Accent.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Gu nghe của bạn: ${data.personaTitle}",
                                                color = OledColors.TextPrimary,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                            Text(
                                                text = data.personaDesc,
                                                color = OledColors.TextSecondary,
                                                fontSize = 12.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Biểu đồ nhịp nghe (12 tháng cho Năm / 7 ngày trong tuần cho Tháng) + Khung giờ vàng
                        if (data.breakdownLabels.isNotEmpty() && data.breakdownSeconds.any { it > 0 }) {
                            item(key = "rhythm_chart") {
                                RecapRhythmCard(
                                    title = if (period == RecapPeriod.MONTH) "Nhịp nghe theo thứ trong tuần" else "Nhịp nghe theo 12 tháng",
                                    labels = data.breakdownLabels,
                                    seconds = data.breakdownSeconds,
                                    peakHour = data.peakHour,
                                    todSeconds = data.timeOfDaySeconds,
                                )
                            }
                        }

                        // 4. Top bài hát
                        if (data.topTracks.isNotEmpty()) {
                            item(key = "top_tracks_h") {
                                Text("Top bài hát · $subtitle", color = OledColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                            val maxTrackPlays = data.topTracks.first().playCount.coerceAtLeast(1)
                            itemsIndexed(data.topTracks, key = { _, s -> "rt:${s.trackId}" }) { idx, stat ->
                                val ratio = (stat.playCount.toFloat() / maxTrackPlays.toFloat()).coerceIn(0.12f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSurface(cornerRadius = 14.dp, showBorderInDefault = false)
                                        .clickable {
                                            val chosen = topPlaylistTracks.getOrNull(idx) ?: return@clickable
                                            onPlayTrack(chosen, topPlaylistTracks)
                                        },
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "#${idx + 1}",
                                                color = if (idx < 3) OledColors.Accent else OledColors.TextSecondary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.width(30.dp),
                                            )
                                            CoverArt(url = stat.thumbUrl, size = 46.dp, cornerRadius = 8.dp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(stat.title, color = OledColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(stat.artist, color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("${stat.playCount} lượt", color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text(formatListenTotal(stat.totalSec), color = OledColors.TextSecondary, fontSize = 11.sp)
                                            }
                                        }
                                        Spacer(Modifier.height(7.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White.copy(alpha = 0.08f)),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(ratio)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(if (idx == 0) OledColors.Accent else Color(0xFF4CC9F0)),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Top nghệ sĩ kèm ảnh đại diện & % thời lượng
                        if (data.topArtists.isNotEmpty()) {
                            item(key = "top_artists_h") {
                                Text("Top nghệ sĩ · $subtitle", color = OledColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            }
                            val maxArtSec = data.topArtists.first().totalSec.coerceAtLeast(1)
                            itemsIndexed(data.topArtists, key = { _, a -> "ra:${a.artist}" }) { idx, art ->
                                val sharePct = if (data.totalSeconds > 0) ((art.totalSec * 100L) / data.totalSeconds).toInt().coerceIn(1, 100) else 0
                                val barFrac = (art.totalSec.toFloat() / maxArtSec.toFloat()).coerceIn(0.12f, 1f)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSurface(cornerRadius = 14.dp, showBorderInDefault = false)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = if (idx < 3) OledColors.Accent else OledColors.TextSecondary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.width(24.dp),
                                        )
                                        CoverArt(url = art.thumbUrl, size = 40.dp, cornerRadius = 20.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(art.artist, color = OledColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${art.playCount} lượt · ${formatListenTotal(art.totalSec)}", color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                        }
                                        Text(
                                            text = "$sharePct%",
                                            color = if (idx == 0) OledColors.Accent else OledColors.TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                    Spacer(Modifier.height(7.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White.copy(alpha = 0.08f)),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(barFrac)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (idx == 0) Color(0xFFFF4D8D) else OledColors.Accent),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapRhythmCard(
    title: String,
    labels: List<String>,
    seconds: List<Int>,
    peakHour: Int,
    todSeconds: List<Int>,
) {
    val maxSec = seconds.maxOrNull()?.coerceAtLeast(1) ?: 1
    val peakIdx = seconds.indices.maxByOrNull { seconds[it] } ?: 0
    val todLabels = listOf("Sáng", "Chiều", "Tối", "Đêm")
    val todTotal = todSeconds.sum().coerceAtLeast(1)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(cornerRadius = 20.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, color = OledColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            if (peakHour in 0..23) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Giờ vàng ${peakHour}h", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            labels.forEachIndexed { idx, lbl ->
                val sec = seconds.getOrElse(idx) { 0 }
                val frac = (sec.toFloat() / maxSec.toFloat()).coerceIn(0.06f, 1f)
                val isPeak = idx == peakIdx && sec > 0
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height((66f * frac).dp)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                if (isPeak) OledColors.Accent
                                else if (sec > 0) Color.White.copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.08f)
                            ),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = lbl,
                        color = if (isPeak) OledColors.Accent else OledColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (isPeak) FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
        if (todSeconds.size == 4 && todSeconds.any { it > 0 }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                todLabels.forEachIndexed { i, lbl ->
                    val pct = (todSeconds[i] * 100) / todTotal
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("$pct%", color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        Text(lbl, color = OledColors.TextSecondary, fontSize = 10.5.sp)
                    }
                }
            }
        }
    }
}

/**
 * Trình xem Recap Story 6 trang toàn màn hình (lấy cảm hứng từ YouTube Music Recap & Spotify Wrapped):
 * Chạm bên trái để lùi, chạm bên phải để sang trang, kèm nút chia sẻ thẻ Poster PNG.
 */
@Composable
private fun RecapStoryDialog(
    userName: String,
    summary: RecapSummary,
    period: RecapPeriod,
    onPlayTopTrack: () -> Unit,
    onSharePoster: () -> Unit,
    onDismiss: () -> Unit,
) {
    val totalSlides = 6
    var slide by rememberSaveable { mutableIntStateOf(0) }
    val slideGradients = listOf(
        listOf(Color(0xFF0E3B2C), Color(0xFF08141E), Color(0xFF06080D)),
        listOf(Color(0xFF3E1656), Color(0xFF141833), Color(0xFF080A12)),
        listOf(Color(0xFF561830), Color(0xFF1B1228), Color(0xFF090A10)),
        listOf(Color(0xFF10374F), Color(0xFF0C1C2E), Color(0xFF060A11)),
        listOf(Color(0xFF44290E), Color(0xFF1C1310), Color(0xFF08080A)),
        listOf(Color(0xFF124634), Color(0xFF2B1345), Color(0xFF0A0B12)),
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(slideGradients[slide.coerceIn(0, slideGradients.lastIndex)]))
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(totalSlides) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width * 0.32f) {
                            if (slide > 0) slide -= 1
                        } else {
                            if (slide < totalSlides - 1) slide += 1 else onDismiss()
                        }
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
            ) {
                // Thanh tiến độ 6 trang kiểu Story
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    repeat(totalSlides) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (idx <= slide) Color.White else Color.White.copy(alpha = 0.24f)
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "TECYMISUT RECAP",
                            color = OledColors.Accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.8.sp,
                        )
                        Text(
                            text = "${summary.periodLabel} · $userName",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }

                // Nội dung từng trang Story
                AnimatedContent(
                    targetState = slide,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                    label = "recapSlide",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) { cur ->
                    when (cur) {
                        0 -> {
                            val totalMin = (summary.totalSeconds / 60).coerceAtLeast(1)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("Trong ${summary.periodLabel}, bạn đã nghe", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(14.dp))
                                Text(formatListenTotal(summary.totalSeconds), color = OledColors.Accent, fontSize = 48.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(6.dp))
                                Text("($totalMin phút đắm chìm trong âm nhạc)", color = Color.White.copy(alpha = 0.72f), fontSize = 14.sp)
                                Spacer(Modifier.height(28.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(18.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    MiniStat("Lượt trọn bài", "${summary.totalPlays}")
                                    MiniStat("Ngày nghe", "${summary.activeDays}")
                                    MiniStat("Chuỗi dài nhất", "${summary.longestStreakDays}d")
                                }
                            }
                        }

                        1 -> {
                            val todNames = listOf("Sáng (5–11h)", "Chiều (12–17h)", "Tối (18–21h)", "Đêm (22–4h)")
                            val todSum = summary.timeOfDaySeconds.sum().coerceAtLeast(1)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("CHÂN DUNG GU ÂM NHẠC", color = Color(0xFFE0A3FF), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = summary.personaTitle.ifBlank { "Người Yêu Nhạc" },
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    lineHeight = 38.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = summary.personaDesc,
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(24.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    todNames.forEachIndexed { i, label ->
                                        val pct = (summary.timeOfDaySeconds.getOrElse(i) { 0 } * 100) / todSum
                                        Column {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(label, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                                Text("$pct%", color = OledColors.Accent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            LinearProgressIndicator(
                                                progress = { (pct / 100f).coerceIn(0.03f, 1f) },
                                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                                color = OledColors.Accent,
                                                trackColor = Color.White.copy(alpha = 0.14f),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            val topArt = summary.topArtists.firstOrNull()
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("NGHỆ SĨ #1 CỦA BẠN", color = Color(0xFFFF80AB), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                                Spacer(Modifier.height(16.dp))
                                CoverArt(url = topArt?.thumbUrl, size = 146.dp, cornerRadius = 73.dp)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = topArt?.artist ?: "Chưa có dữ liệu",
                                    color = Color.White,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (topArt != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "${topArt.playCount} lượt · ${formatListenTotal(topArt.totalSec)} · chiếm ${summary.topArtistSharePct}% tổng thời gian",
                                        color = Color.White.copy(alpha = 0.82f),
                                        fontSize = 13.5.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                if (summary.topArtists.size > 1) {
                                    Spacer(Modifier.height(22.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        summary.topArtists.drop(1).take(4).forEachIndexed { idx, a ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("#${idx + 2}  ${a.artist}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Text(formatListenTotal(a.totalSec), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            val topSong = summary.topTracks.firstOrNull()
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("BÀI HÁT CÀY NHIỀU NHẤT", color = Color(0xFF4CC9F0), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                                Spacer(Modifier.height(18.dp))
                                CoverArt(url = topSong?.thumbUrl, size = 186.dp, cornerRadius = 22.dp)
                                Spacer(Modifier.height(18.dp))
                                Text(
                                    text = topSong?.title ?: "Chưa có dữ liệu",
                                    color = Color.White,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (topSong != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(topSong.artist, color = Color.White.copy(alpha = 0.78f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "${topSong.playCount} lượt nghe trọn bài · ${formatListenTotal(topSong.totalSec)}",
                                        color = OledColors.Accent,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    Button(
                                        onClick = onPlayTopTrack,
                                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                        shape = RoundedCornerShape(99.dp),
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Phát bài này ngay", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

                        4 -> {
                            val peakIdx = summary.breakdownSeconds.indices.maxByOrNull { summary.breakdownSeconds[it] } ?: 0
                            val peakLabel = summary.breakdownLabels.getOrElse(peakIdx) { "" }
                            val peakSec = summary.breakdownSeconds.getOrElse(peakIdx) { 0 }
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("NHỊP ĐIỆU ÂM NHẠC", color = Color(0xFFFFB74D), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (period == RecapPeriod.MONTH) "Đỉnh cao vào $peakLabel" else "Tháng bùng nổ nhất: $peakLabel",
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${formatListenTotal(peakSec)} nghe nhạc · Giờ vàng ${if (summary.peakHour >= 0) "${summary.peakHour}:00" else "—"}",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.5.sp,
                                )
                                Spacer(Modifier.height(22.dp))
                                RecapRhythmCard(
                                    title = if (period == RecapPeriod.MONTH) "Thứ 2 → Chủ Nhật" else "Tháng 1 → Tháng 12",
                                    labels = summary.breakdownLabels,
                                    seconds = summary.breakdownSeconds,
                                    peakHour = summary.peakHour,
                                    todSeconds = summary.timeOfDaySeconds,
                                )
                            }
                        }

                        else -> {
                            // Slide 5: Thẻ Poster Tổng kết kiểu Spotify Wrapped / YT Music Recap
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF153B2E), Color(0xFF1C1638), Color(0xFF0E111A))
                                            )
                                        )
                                        .border(1.2.dp, OledColors.Accent.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("TECYMISUT RECAP", color = OledColors.Accent, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                                        Text(summary.periodLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) {
                                            Text("TOP NGHỆ SĨ", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(4.dp))
                                            summary.topArtists.take(5).forEachIndexed { idx, a ->
                                                Text("${idx + 1}. ${a.artist}", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text("TOP BÀI HÁT", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(4.dp))
                                            summary.topTracks.take(5).forEachIndexed { idx, t ->
                                                Text("${idx + 1}. ${t.title}", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            Text("THỜI GIAN NGHE", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text(formatListenTotal(summary.totalSeconds), color = OledColors.Accent, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("GU ÂM NHẠC", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text(summary.personaTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(18.dp))
                                Button(
                                    onClick = onSharePoster,
                                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                    shape = RoundedCornerShape(99.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Chia sẻ ảnh Recap Story", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                // Thanh chỉ dẫn chạm dưới cùng
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (slide > 0) "← Chạm trái để lùi" else "",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 11.5.sp,
                    )
                    Text(
                        text = "${slide + 1}/$totalSlides · ${if (slide < totalSlides - 1) "Chạm phải để tiếp →" else "Chạm để đóng"}",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/** Kết xuất thẻ Poster Recap 1080×1920 sắc nét bằng Canvas và mở hộp thoại chia sẻ Android. */
private fun shareRecapPoster(context: Context, userName: String, summary: RecapSummary) {
    runCatching {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF0E3B2C.toInt(), 0xFF1A1436.toInt(), 0xFF090B11.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2EE6A6.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 36f
            letterSpacing = 0.12f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 72f
        }
        val bigStatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2EE6A6.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 112f
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCCFFFFFF.toInt()
            textSize = 38f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAFFFFFF.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 30f
            letterSpacing = 0.08f
        }
        val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 40f
        }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x1AFFFFFF
        }

        canvas.drawText("TECYMISUT RECAP", 80f, 150f, accentPaint)
        canvas.drawText(summary.periodLabel, 80f, 240f, titlePaint)
        canvas.drawText("Hồ sơ của $userName · ${summary.personaTitle}", 80f, 308f, subPaint)

        // Khung tổng thời gian
        canvas.drawRoundRect(RectF(72f, 370f, w - 72f, 640f), 42f, 42f, cardPaint)
        canvas.drawText("TỔNG THỜI GIAN NGHE", 116f, 440f, labelPaint)
        canvas.drawText(formatListenTotal(summary.totalSeconds), 116f, 558f, bigStatPaint)
        canvas.drawText(
            "${summary.totalPlays} lượt trọn bài  ·  ${summary.activeDays} ngày nghe  ·  Chuỗi ${summary.longestStreakDays} ngày",
            116f, 610f, subPaint.apply { textSize = 32f },
        )

        // Top 5 bài hát
        canvas.drawRoundRect(RectF(72f, 690f, w - 72f, 1180f), 42f, 42f, cardPaint)
        canvas.drawText("TOP BÀI HÁT", 116f, 760f, labelPaint)
        summary.topTracks.take(5).forEachIndexed { idx, t ->
            val y = 838f + idx * 72f
            val line = "${idx + 1}. ${t.title}".take(34)
            canvas.drawText(line, 116f, y, itemPaint)
        }

        // Top 5 nghệ sĩ
        canvas.drawRoundRect(RectF(72f, 1230f, w - 72f, 1710f), 42f, 42f, cardPaint)
        canvas.drawText("TOP NGHỆ SĨ", 116f, 1300f, labelPaint)
        summary.topArtists.take(5).forEachIndexed { idx, a ->
            val y = 1378f + idx * 72f
            val line = "${idx + 1}. ${a.artist}".take(34)
            canvas.drawText(line, 116f, y, itemPaint)
        }

        canvas.drawText("Nghe trên Tecymisut", 80f, 1830f, accentPaint)

        val dir = File(context.cacheDir, "recap").apply { mkdirs() }
        val outFile = File(dir, "tecymisut_recap_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 95, fos) }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Recap âm nhạc ${summary.periodLabel} trên Tecymisut!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ ảnh Recap"))
    }.onFailure {
        Toast.makeText(context, "Không thể tạo ảnh Recap lúc này", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column {
        Text(value, color = OledColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = OledColors.TextSecondary, fontSize = 11.5.sp)
    }
}
