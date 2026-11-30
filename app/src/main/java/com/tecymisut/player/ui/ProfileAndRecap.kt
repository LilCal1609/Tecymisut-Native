package com.tecymisut.player.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tecymisut.player.data.CloudUiState
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.SyncStatus
import com.tecymisut.player.data.UpdateUiState
import com.tecymisut.player.model.GENRE_LIST
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.formatListenTotal
import java.io.File
import java.util.Calendar

@Composable
fun AvatarCircle(
    avatarPath: String?,
    name: String,
    size: Dp,
    onClick: (() -> Unit)? = null,
    showCameraBadge: Boolean = false,
) {
    val ctx = LocalContext.current
    val avatarData: Any? = remember(avatarPath) {
        when {
            avatarPath.isNullOrBlank() -> null
            avatarPath.startsWith("http", ignoreCase = true) -> avatarPath
            else -> File(avatarPath).takeIf { it.exists() }
        }
    }
    Box(
        modifier = Modifier
            .size(size)
            .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1B3A30), Color(0xFF141824)))
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.16f), CircleShape),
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
                    fontSize = (size.value * 0.42f).sp,
                    fontWeight = FontWeight.ExtraBold,
                )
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
                    text = "Đăng nhập bằng Google để tự động tải lại bài thích, lịch sử nghe & Recap từ Supabase.",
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    library: LibrarySnapshot,
    cloud: CloudUiState,
    updateState: UpdateUiState,
    onPickAvatar: () -> Unit,
    onRename: (String) -> Unit,
    onChangeUiStyle: (UiStyle) -> Unit,
    onEditGenres: () -> Unit,
    onOpenRecap: () -> Unit,
    onRestoreDisliked: (Track) -> Unit,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val profile = library.profile
    val isGlass = LocalUiStyle.current == UiStyle.LIQUID_GLASS
    var showRenameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.name) { mutableStateOf(profile.name) }

    val joinedLabel = remember(profile.joinedAtMs) {
        val ms = profile.joinedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = ms }
        "tham gia vào Tháng ${cal.get(Calendar.MONTH) + 1}, ${cal.get(Calendar.YEAR)}"
    }
    val memberCode = remember(cloud.session?.userId) {
        cloud.session?.userId?.replace("-", "")?.take(10)?.uppercase() ?: "LOCAL"
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text("Đổi tên hiển thị", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    singleLine = true,
                    placeholder = { Text("Nhập tên của bạn") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(draftName)
                    showRenameDialog = false
                }) {
                    Text("Lưu", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Huỷ", color = OledColors.TextSecondary)
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "title") {
            Text(
                text = "Chào bạn, ${profile.name}!",
                color = OledColors.TextPrimary,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        // Thẻ thành viên kiểu Mochy ("THẺ CỦA ...") + đổi avatar
        item(key = "card_profile") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 22.dp, elevated = true)
                    .padding(18.dp),
            ) {
                // Chữ mờ chạy dọc mép phải đúng chất thẻ Mochy
                Text(
                    text = "THẺ CỦA ${profile.name.uppercase()}",
                    color = Color.White.copy(alpha = 0.08f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .rotate(90f),
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "HỒ SƠ  USR#$memberCode",
                        color = OledColors.TextSecondary.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(
                            avatarPath = profile.avatarPath,
                            name = profile.name,
                            size = 76.dp,
                            onClick = onPickAvatar,
                            showCameraBadge = true,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "THẺ CỦA",
                                color = OledColors.TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.name,
                                    color = OledColors.TextPrimary,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                IconButton(
                                    onClick = {
                                        draftName = profile.name
                                        showRenameDialog = true
                                    },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Đổi tên",
                                        tint = OledColors.TextSecondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Text(
                                text = joinedLabel,
                                color = OledColors.TextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }

        // Tài khoản Google & tự đồng bộ Supabase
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
                            SyncStatus.SYNCING -> Triple(Icons.Rounded.CloudSync, OledColors.Accent, "Đang tự đồng bộ Supabase...")
                            SyncStatus.SYNCED -> Triple(Icons.Rounded.CloudDone, OledColors.Accent, "Đã tự đồng bộ Supabase")
                            SyncStatus.ERROR -> Triple(Icons.Rounded.CloudOff, Color(0xFFFFB74D), "Chưa đồng bộ được — chạm thử lại")
                            SyncStatus.IDLE -> Triple(Icons.Rounded.CloudDone, OledColors.TextSecondary, "Tự động sao lưu Google + Supabase")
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
                            text = "Sao lưu đám mây Supabase",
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

        // Thẻ Phiên bản & Cập nhật đè trực tiếp trong app (kiểu Mochy)
        item(key = "card_update") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 20.dp)
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Phiên bản & Cập nhật",
                            color = OledColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = updateState.currentVersion,
                            color = OledColors.TextPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    val avail = updateState.available
                    Button(
                        onClick = { if (avail != null) onInstallUpdate() else onCheckUpdate() },
                        enabled = !updateState.checking && !updateState.downloading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (avail != null) OledColors.Accent else Color.White.copy(alpha = 0.14f),
                            contentColor = if (avail != null) Color.Black else OledColors.TextPrimary,
                        ),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = when {
                                updateState.downloading -> "${(updateState.progress * 100).toInt()}%"
                                updateState.checking -> "Đang kiểm tra..."
                                avail != null -> "Cập nhật v1.0.${avail.buildNumber}"
                                else -> "Kiểm tra mới"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (updateState.downloading) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { updateState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = OledColors.Accent,
                        trackColor = Color.White.copy(alpha = 0.12f),
                    )
                }
                val note = updateState.error ?: updateState.statusMessage
                if (!note.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = note,
                        color = if (updateState.error != null) Color(0xFFFF7A7A) else OledColors.Accent,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // Chế độ giao diện: Mặc định (OLED) ↔ Liquid Glass
        item(key = "card_ui_style") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(cornerRadius = 20.dp)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Chế độ giao diện",
                    color = OledColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    UiStyle.entries.forEach { style ->
                        val selected = profile.uiStyle == style
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        style == UiStyle.LIQUID_GLASS -> Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.22f),
                                                Color(0xFF1E3A34).copy(alpha = 0.55f),
                                                Color.White.copy(alpha = 0.06f),
                                            )
                                        )
                                        else -> Brush.linearGradient(
                                            listOf(Color(0xFF0A0A0D), Color(0xFF15151C))
                                        )
                                    }
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) OledColors.Accent else Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clickable { onChangeUiStyle(style) }
                                .padding(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = style.label,
                                    color = if (selected) OledColors.Accent else OledColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = OledColors.Accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = style.desc,
                                color = OledColors.TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                            )
                        }
                    }
                }
            }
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
                        Text("Thể loại yêu thích", color = OledColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onEditGenres) {
                            Text("Đổi gu", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (profile.selectedGenres.isEmpty()) {
                        Text(
                            text = "Chưa chọn thể loại nào. Bấm 'Đổi gu' để chọn V-Pop, New Wave, Cloud Rap...",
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

        // Danh sách bài không thích (đã ẩn)
        item(key = "disliked_head") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Icon(Icons.Rounded.Block, contentDescription = null, tint = Color(0xFFFF7A7A), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Đã ẩn / Không thích (${library.disliked.size})",
                    color = OledColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        if (library.disliked.isEmpty()) {
            item(key = "disliked_empty") {
                Text(
                    text = "Chưa có bài nào bị ẩn. Bấm biểu tượng không thích ở bài hát để ẩn khỏi gợi ý và tự bỏ qua khi phát.",
                    color = OledColors.TextSecondary,
                    fontSize = 13.sp,
                )
            }
        } else {
            items(library.disliked, key = { "dis:${it.id}" }) { track ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassSurface(cornerRadius = 14.dp, showBorderInDefault = false),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CoverArt(url = track.highResThumb(120), size = 44.dp, cornerRadius = 8.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        TextButton(onClick = { onRestoreDisliked(track) }) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bỏ ẩn", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecapScreen(
    library: LibrarySnapshot,
    onBack: () -> Unit,
    onPlayTrack: (Track) -> Unit,
) {
    var period by rememberSaveable { mutableStateOf(RecapPeriod.MONTH) }
    val summary = remember(library.listenEvents, period) {
        LibraryStore.buildRecap(library.listenEvents, period)
    }
    val cal = remember { Calendar.getInstance() }
    val subtitle = when (period) {
        RecapPeriod.MONTH -> "Tháng ${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
        RecapPeriod.YEAR -> "Năm ${cal.get(Calendar.YEAR)}"
        RecapPeriod.ALL -> "Từ lúc bắt đầu dùng Tecymisut"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF14352A),
                    0.42f to OledColors.Bg,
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
                Column {
                    Text("Recap âm nhạc", color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Chọn Tháng / Năm / Tất cả
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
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
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nghe trọn bài hát để hiện thống kê $subtitle nhé!",
                            color = OledColors.TextSecondary,
                            fontSize = 14.sp,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "hero") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 20.dp),
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text("TỔNG THỜI GIAN NGHE", color = OledColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(formatListenTotal(data.totalSeconds), color = OledColors.Accent, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                                    Spacer(Modifier.height(14.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        MiniStat("Lượt trọn bài", "${data.totalPlays}")
                                        MiniStat("Bài hát", "${data.uniqueTracks}")
                                        MiniStat("Nghệ sĩ", "${data.uniqueArtists}")
                                    }
                                }
                            }
                        }

                        if (data.topTracks.isNotEmpty()) {
                            item(key = "top_tracks_h") {
                                Text("Nghe nhiều nhất", color = OledColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                            }

                            itemsIndexed(data.topTracks, key = { _, s -> "rt:${s.trackId}" }) { idx, stat ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSurface(cornerRadius = 14.dp, showBorderInDefault = false)
                                        .clickable {
                                            val isLocal = stat.trackId.startsWith("local:")
                                            onPlayTrack(
                                                Track(
                                                    id = stat.trackId,
                                                    title = stat.title,
                                                    artist = stat.artist,
                                                    thumbUrl = stat.thumbUrl,
                                                    source = if (isLocal) TrackSource.LOCAL else TrackSource.YOUTUBE,
                                                )
                                            )
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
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
                                            Text(stat.title, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(stat.artist, color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${stat.playCount} lượt", color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(formatListenTotal(stat.totalSec), color = OledColors.TextSecondary, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        if (data.topArtists.isNotEmpty()) {
                            item(key = "top_artists_h") {
                                Text("Top nghệ sĩ", color = OledColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            }
                            itemsIndexed(data.topArtists, key = { _, a -> "ra:${a.artist}" }) { idx, art ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSurface(cornerRadius = 14.dp, showBorderInDefault = false),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = if (idx < 3) OledColors.Accent else OledColors.TextSecondary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.width(26.dp),
                                        )
                                        Text(art.artist, color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${art.playCount} lượt · ${formatListenTotal(art.totalSec)}", color = OledColors.TextSecondary, fontSize = 12.sp)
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
private fun MiniStat(label: String, value: String) {
    Column {
        Text(value, color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = OledColors.TextSecondary, fontSize = 12.sp)
    }
}
