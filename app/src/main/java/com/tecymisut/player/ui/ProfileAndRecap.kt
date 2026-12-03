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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import com.tecymisut.player.data.PinVerifyResult
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SyncStatus
import com.tecymisut.player.data.UpdateUiState
import com.tecymisut.player.model.GENRE_LIST
import com.tecymisut.player.model.PROFILE_CARD_PALETTE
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
    onPickAvatar: () -> Unit,
    onRename: (String) -> Unit,
    onChangeProfileCardColor: (Long) -> Unit,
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
    var showRenameDialog by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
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
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = str.settings, tint = OledColors.TextPrimary)
                }
            }
        }

        // Thẻ thành viên ("THẺ CỦA ...") + đổi avatar + chọn màu nền thẻ tên
        item(key = "card_profile") {
            val cardTint = Color(profile.profileCardColorHex)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(cardTint, Color(0xFF0C0F15))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (cloud.session != null) "HỒ SƠ THÀNH VIÊN · ĐÃ BẢO MẬT" else "HỒ SƠ KHÁCH",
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
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                .clickable { showColorPicker = !showColorPicker }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = "Đổi màu nền thẻ", tint = OledColors.Accent, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Màu nền",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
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
                            size = 76.dp,
                            onClick = onPickAvatar,
                            showCameraBadge = true,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "THẺ CỦA",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.name,
                                    color = Color.White,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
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
                                        tint = Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Text(
                                text = joinedLabel,
                                color = Color.White.copy(alpha = 0.70f),
                                fontSize = 12.sp,
                            )
                        }
                    }
                    if (showColorPicker) {
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PROFILE_CARD_PALETTE.forEach { (_, hex) ->
                                val selected = profile.profileCardColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) OledColors.Accent else Color.White.copy(alpha = 0.35f),
                                            shape = CircleShape,
                                        )
                                        .clickable { onChangeProfileCardColor(hex) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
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
                            SyncStatus.SYNCING -> Triple(Icons.Rounded.CloudSync, OledColors.Accent, "Đang tự đồng bộ đám mây...")
                            SyncStatus.SYNCED -> Triple(Icons.Rounded.CloudDone, OledColors.Accent, "Đã sao lưu an toàn trên đám mây")
                            SyncStatus.ERROR -> Triple(Icons.Rounded.CloudOff, Color(0xFFFFB74D), "Chưa đồng bộ được — chạm thử lại")
                            SyncStatus.IDLE -> Triple(Icons.Rounded.CloudDone, OledColors.TextSecondary, "Tự động sao lưu đám mây")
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
