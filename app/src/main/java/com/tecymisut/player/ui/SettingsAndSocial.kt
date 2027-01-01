package com.tecymisut.player.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tecymisut.player.data.AuthSession
import com.tecymisut.player.data.CloudUiState
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.PinVerifyResult
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.data.StreamRouteProbe
import com.tecymisut.player.data.SyncStatus
import com.tecymisut.player.data.UpdateUiState
import com.tecymisut.player.data.YouTubeSyncState
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.SearchScope
import com.tecymisut.player.model.StreamSourceMode
import com.tecymisut.player.model.ClockStyle
import com.tecymisut.player.model.CommunityKind
import com.tecymisut.player.model.CommunityUpload
import com.tecymisut.player.model.FriendEntry
import com.tecymisut.player.model.LandscapePlayerStyle
import com.tecymisut.player.model.LYRICS_COLOR_PALETTE
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.model.LeaderboardEntry
import com.tecymisut.player.model.LeaderboardTab
import com.tecymisut.player.model.MUSIC_CHAT_VIBES
import com.tecymisut.player.model.musicChatVibes
import com.tecymisut.player.model.MusicChatMessage
import com.tecymisut.player.model.MusicPlatform
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.NotifArtStyle
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.SharedMusicItem
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackReview
import com.tecymisut.player.model.NavBarStyle
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.UserPlaylist
import com.tecymisut.player.model.formatListenTotal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Đồng hồ nhỏ cho màn Thư viện: chạm để chuyển nhanh giữa đồng hồ tròn treo tường & đồng hồ số điện thoại.
 */
@Composable
fun MiniClockWidget(
    style: ClockStyle,
    onToggleStyle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    if (style == ClockStyle.ANALOG) {
        Box(
            modifier = modifier
                .size(54.dp)
                .clip(CircleShape)
                .glassSurface(cornerRadius = 27.dp, elevated = true)
                .clickable(onClick = onToggleStyle),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension / 2f
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = r,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                for (i in 0 until 12) {
                    val a = (i * 30.0 - 90.0) * PI / 180.0
                    val inner = if (i % 3 == 0) r * 0.76f else r * 0.85f
                    drawLine(
                        color = Color.White.copy(alpha = if (i % 3 == 0) 0.75f else 0.35f),
                        start = Offset(cx + cos(a).toFloat() * inner, cy + sin(a).toFloat() * inner),
                        end = Offset(cx + cos(a).toFloat() * r * 0.96f, cy + sin(a).toFloat() * r * 0.96f),
                        strokeWidth = if (i % 3 == 0) 1.5.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                val hAngle = (((hour % 12) + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
                val mAngle = ((minute + second / 60.0) * 6.0 - 90.0) * PI / 180.0
                val sAngle = (second * 6.0 - 90.0) * PI / 180.0
                drawLine(
                    color = Color.White,
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(hAngle).toFloat() * r * 0.50f, cy + sin(hAngle).toFloat() * r * 0.50f),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.90f),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(mAngle).toFloat() * r * 0.72f, cy + sin(mAngle).toFloat() * r * 0.72f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = OledColors.Accent,
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(sAngle).toFloat() * r * 0.78f, cy + sin(sAngle).toFloat() * r * 0.78f),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(color = OledColors.Accent, radius = 2.dp.toPx(), center = Offset(cx, cy))
            }
        }
    } else {
        Column(
            modifier = modifier
                .glassSurface(cornerRadius = 14.dp, elevated = true)
                .clickable(onClick = onToggleStyle)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = "%02d:%02d".format(hour, minute),
                color = OledColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = ":%02d".format(second),
                color = OledColors.Accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    library: LibrarySnapshot,
    cloud: CloudUiState,
    updateState: UpdateUiState,
    ytSyncState: YouTubeSyncState,
    pinEnabled: Boolean,
    biometricEnabled: Boolean,
    hasNotifPermission: Boolean,
    onBack: () -> Unit,
    onConnectYouTube: () -> Unit,
    onToggleYouTubeSync: (Boolean) -> Unit,
    onCheckYouTubeHistory: () -> Unit,
    onDisconnectYouTube: () -> Unit,
    onConnectSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onRequestNotifPermission: () -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeUiStyle: (UiStyle) -> Unit,
    onChangeNavBarStyle: (NavBarStyle) -> Unit = {},
    onToggleLowSpec: (Boolean) -> Unit,
    onChangeClockStyle: (ClockStyle) -> Unit,
    onChangeNotifArtStyle: (NotifArtStyle) -> Unit,
    onToggleDynamicIsland: (Boolean) -> Unit,
    onChangeLandscapeStyle: (LandscapePlayerStyle) -> Unit,
    onChangeLandscapeLyricsOnLeft: (Boolean) -> Unit,
    onChangeLyricsStyle: (LyricsStyle) -> Unit,
    onChangeLyricsColor: (Long) -> Unit = {},
    onToggleSmoothEndFade: (Boolean) -> Unit,
    onChangeCrossfadeSec: (Int) -> Unit = {},
    onToggleNormalizeVolume: (Boolean) -> Unit = {},
    onOpenLinkPlatform: (MusicPlatform) -> Unit,
    onOpenAudioLab: () -> Unit,
    onOpenStreamSelector: () -> Unit = {},
    onChangeSearchScope: (SearchScope) -> Unit = {},
    onRestoreDisliked: (Track) -> Unit,
    onSyncNow: () -> Unit,
    onSignInGoogle: () -> Unit = {},
    onSignOutAllDevices: () -> Unit,
    onSetPin: (String) -> Boolean,
    onVerifyPin: (String) -> PinVerifyResult,
    onClearPin: (String) -> PinVerifyResult,
    onToggleBiometric: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val str = LocalStrings.current
    val profile = library.profile
    var showPinDialog by remember { mutableStateOf(false) }
    var showSignOutAllDialog by remember { mutableStateOf(false) }
    var showSysInfoPinDialog by remember { mutableStateOf(false) }
    var sysInfoUnlocked by remember { mutableStateOf(false) }
    var sysPinInput by remember { mutableStateOf("") }
    var sysPinErr by remember { mutableStateOf<String?>(null) }
    var pinInput1 by remember { mutableStateOf("") }
    var pinInput2 by remember { mutableStateOf("") }
    var pinErr by remember { mutableStateOf<String?>(null) }

    if (showSysInfoPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showSysInfoPinDialog = false
                sysPinInput = ""
                sysPinErr = null
            },
            containerColor = OledColors.SurfaceElevated,
            title = { Text("Xác minh PIN để xem thông tin hệ thống", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sysPinInput,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) sysPinInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text("Nhập mã PIN hiện tại") },
                    )
                    if (!sysPinErr.isNullOrBlank()) {
                        Text(sysPinErr!!, color = Color(0xFFFF7A7A), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when (val res = onVerifyPin(sysPinInput)) {
                        PinVerifyResult.Success -> {
                            sysInfoUnlocked = true
                            showSysInfoPinDialog = false
                            sysPinInput = ""
                            sysPinErr = null
                        }
                        is PinVerifyResult.Wrong -> sysPinErr = "Sai PIN (còn ${res.attemptsLeft} lần)"
                        is PinVerifyResult.Locked -> sysPinErr = "Khoá tạm ${res.secondsLeft}s"
                    }
                }) {
                    Text("Mở xem", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSysInfoPinDialog = false
                    sysPinInput = ""
                    sysPinErr = null
                }) {
                    Text("Huỷ", color = OledColors.TextSecondary)
                }
            },
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showPinDialog = false
                pinInput1 = ""
                pinInput2 = ""
                pinErr = null
            },
            containerColor = OledColors.SurfaceElevated,
            title = {
                Text(
                    text = if (pinEnabled) "Tắt khoá PIN" else "Đặt mã PIN (4–6 số)",
                    color = OledColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pinInput1,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput1 = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text(if (pinEnabled) "Nhập PIN hiện tại" else "Nhập PIN mới (4–6 số)") },
                    )
                    if (!pinEnabled) {
                        OutlinedTextField(
                            value = pinInput2,
                            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput2 = it },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            placeholder = { Text("Nhập lại mã PIN") },
                        )
                    }
                    if (!pinErr.isNullOrBlank()) {
                        Text(pinErr!!, color = Color(0xFFFF7A7A), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pinEnabled) {
                        when (val res = onClearPin(pinInput1)) {
                            PinVerifyResult.Success -> {
                                showPinDialog = false
                                pinInput1 = ""
                                pinErr = null
                            }
                            is PinVerifyResult.Wrong -> pinErr = "Sai PIN (còn ${res.attemptsLeft} lần)"
                            is PinVerifyResult.Locked -> pinErr = "Khoá tạm ${res.secondsLeft}s"
                        }
                    } else {
                        if (!SecurityManager.isValidPinFormat(pinInput1)) {
                            pinErr = "PIN phải gồm 4 đến 6 chữ số"
                        } else if (pinInput1 != pinInput2) {
                            pinErr = "2 lần nhập PIN chưa khớp"
                        } else if (onSetPin(pinInput1)) {
                            showPinDialog = false
                            pinInput1 = ""
                            pinInput2 = ""
                            pinErr = null
                        }
                    }
                }) {
                    Text(if (pinEnabled) "Tắt PIN" else "Lưu PIN", color = OledColors.Accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPinDialog = false
                    pinInput1 = ""
                    pinInput2 = ""
                    pinErr = null
                }) {
                    Text("Huỷ", color = OledColors.TextSecondary)
                }
            },
        )
    }

    if (showSignOutAllDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutAllDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text("Đăng xuất mọi thiết bị?", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Toàn bộ điện thoại, Windows và iOS đang đăng nhập tài khoản Google này sẽ bị thu hồi phiên ngay lập tức.",
                    color = OledColors.TextSecondary,
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutAllDialog = false
                    onSignOutAllDevices()
                }) {
                    Text("Đăng xuất tất cả", color = Color(0xFFFF7A7A), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutAllDialog = false }) {
                    Text("Huỷ", color = OledColors.TextSecondary)
                }
            },
        )
    }

    val lang = LocalAppLanguage.current
    val isClassicTheme = profile.uiStyle == UiStyle.CLASSIC
    val activePillBg = if (isClassicTheme) OledColors.Accent else OledColors.TextPrimary
    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.Black,
        checkedTrackColor = if (isClassicTheme) OledColors.Accent else OledColors.TextPrimary,
        uncheckedThumbColor = OledColors.TextSecondary,
        uncheckedTrackColor = OledColors.SurfaceElevated,
        uncheckedBorderColor = OledColors.Divider,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header tối giản 1 hàng + đường kẻ mảnh
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                }
                Text(str.settings, color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(OledColors.Divider))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // ---- NHÓM 1: GIAO DIỆN & THEME ----
                item(key = "grp_appearance_h") {
                    SettingsGroupHeader(tr("Giao diện & Theme", "Appearance & Theme"))
                }
                item(key = "set_appearance") {
                    SettingsGroupCard {
                        // 3 lựa chọn Theme: Tối giản · Giao diện cũ · Liquid Glass
                        UiStyle.entries.forEachIndexed { idx, style ->
                            val selected = profile.uiStyle == style
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onChangeUiStyle(style) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = style.label(lang),
                                        color = OledColors.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                    Text(
                                        text = style.desc(lang),
                                        color = OledColors.TextSecondary,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) activePillBg else Color.Transparent)
                                        .border(1.2.dp, if (selected) activePillBg else OledColors.TextSecondary.copy(alpha = 0.45f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            if (idx < UiStyle.entries.lastIndex) SettingsInnerDivider()
                        }

                        SettingsInnerDivider()

                        // Kiểu thanh công cụ đáy (Liquid 3+1 vs Thanh cũ 5 mục nhẹ cho máy yếu)
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column {
                                Text(
                                    text = if (lang == AppLanguage.EN) "Bottom Navigation Bar" else "Thanh công cụ đáy",
                                    color = OledColors.TextPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = if (lang == AppLanguage.EN) "Switch between the new Liquid 3+1 dock and the original 5-tab bar (lighter, no live backdrop blur)" else "Đổi qua lại giữa thanh Liquid 3+1 mới và thanh công cụ cũ 5 mục (nhẹ hơn, không blur nền)",
                                    color = OledColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp,
                                )
                            }
                            SettingsSegmentBar(
                                labels = NavBarStyle.entries.map { it.label(lang) },
                                selectedIndex = NavBarStyle.entries.indexOf(profile.navBarStyle).coerceAtLeast(0),
                                activeColor = activePillBg,
                                onSelect = { onChangeNavBarStyle(NavBarStyle.entries[it]) },
                            )
                        }

                        SettingsInnerDivider()

                        // Ngôn ngữ
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(str.language, color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            SettingsSegmentBar(
                                labels = AppLanguage.entries.map { it.label },
                                selectedIndex = AppLanguage.entries.indexOf(profile.language).coerceAtLeast(0),
                                activeColor = activePillBg,
                                onSelect = { onChangeLanguage(AppLanguage.entries[it]) },
                            )
                        }

                        SettingsInnerDivider()

                        // Chế độ máy yếu
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleLowSpec(!profile.lowSpecMode) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(str.lowSpecMode, color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(str.lowSpecDesc, color = OledColors.TextSecondary, fontSize = 11.5.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Switch(checked = profile.lowSpecMode, onCheckedChange = onToggleLowSpec, colors = switchColors)
                        }

                        if (isClassicTheme) {
                            SettingsInnerDivider()
                            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(str.clockWidget, color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                SettingsSegmentBar(
                                    labels = ClockStyle.entries.map { if (it == ClockStyle.ANALOG) str.clockAnalog else str.clockDigital },
                                    selectedIndex = ClockStyle.entries.indexOf(profile.clockStyle).coerceAtLeast(0),
                                    activeColor = activePillBg,
                                    onSelect = { onChangeClockStyle(ClockStyle.entries[it]) },
                                )
                            }
                        }
                    }
                }

                // ---- NHÓM 2: PHÁT NHẠC & ÂM THANH ----
                item(key = "grp_playback_h") {
                    SettingsGroupHeader(tr("Phát nhạc & Âm thanh", "Playback & Audio"))
                }
                item(key = "set_notif_island") {
                    val settingsCtx = LocalContext.current
                    SettingsGroupCard {
                        // Audio Lab
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAudioLab)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Audio Lab", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    if (profile.audioLab.enabled) "${profile.audioLab.preset} · Bass ${profile.audioLab.bassBoost}%" else tr("EQ, Bass, 3D & Tốc độ phát", "EQ, Bass, 3D & Speed"),
                                    color = if (profile.audioLab.enabled) OledColors.Accent else OledColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                )
                            }
                            Text(if (profile.audioLab.enabled) tr("Bật", "On") else tr("Tắt", "Off"), color = OledColors.TextSecondary, fontSize = 12.sp)
                        }

                        SettingsInnerDivider()

                        // Chọn luồng nghe chất lượng cao & đo ping thấp nhất
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenStreamSelector)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr("Luồng nghe & Đo ping CDN", "Audio Stream & Ping"),
                                    color = OledColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    profile.streamMode.label(lang),
                                    color = OledColors.Accent,
                                    fontSize = 11.5.sp,
                                )
                            }
                            Text(
                                text = profile.streamMode.shortBadge,
                                color = OledColors.TextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }

                        SettingsInnerDivider()

                        // Luồng nguồn nhạc & tìm kiếm (Tất cả / YT Music / YouTube)
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    tr("Luồng nguồn nhạc & Tìm kiếm", "Music & Search Stream"),
                                    color = OledColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = profile.searchScope.label(lang),
                                    color = OledColors.Accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = profile.searchScope.desc(lang),
                                color = OledColors.TextSecondary,
                                fontSize = 11.5.sp,
                            )
                            SettingsSegmentBar(
                                labels = SearchScope.entries.map { it.label(lang) },
                                selectedIndex = SearchScope.entries.indexOf(profile.searchScope).coerceAtLeast(0),
                                activeColor = activePillBg,
                                onSelect = { sel -> onChangeSearchScope(SearchScope.entries[sel]) },
                            )
                        }

                        SettingsInnerDivider()

                        // Chuyển bài siêu mượt (Crossfade chồng âm kiểu Mochy)
                        val cfOptions = listOf(0, 3, 5, 8, 12)
                        val cfLabels = listOf(tr("Tắt", "Off"), "3s", "5s", "8s", "12s")
                        val cfIdx = cfOptions.indexOf(profile.crossfadeSec).let { if (it >= 0) it else if (profile.crossfadeSec > 0) 2 else 0 }
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tr("Crossfade chuyển bài mượt", "Crossfade transition"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = if (profile.crossfadeSec > 0) "${profile.crossfadeSec}s" else tr("Tắt", "Off"),
                                    color = if (profile.crossfadeSec > 0) OledColors.Accent else OledColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = tr("Bài sắp hết mờ dần và lồng thẳng vào âm thanh bài tiếp theo không ngắt quãng", "Smoothly fade out the current song while blending in the next track"),
                                color = OledColors.TextSecondary,
                                fontSize = 11.5.sp,
                            )
                            SettingsSegmentBar(
                                labels = cfLabels,
                                selectedIndex = cfIdx,
                                activeColor = activePillBg,
                                onSelect = { sel ->
                                    val sec = cfOptions[sel]
                                    onChangeCrossfadeSec(sec)
                                    onToggleSmoothEndFade(sec > 0)
                                },
                            )
                        }

                        SettingsInnerDivider()

                        // Cân bằng âm lượng chuẩn EBU R128 (-14 LUFS)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleNormalizeVolume(!profile.normalizeVolume) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Cân bằng âm lượng", "Volume Normalization"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    tr("Giữ âm lượng đồng đều giữa các bài (-14 LUFS), tránh bài quá to hoặc quá nhỏ", "Keep consistent loudness across tracks (-14 LUFS)"),
                                    color = OledColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Switch(checked = profile.normalizeVolume, onCheckedChange = onToggleNormalizeVolume, colors = switchColors)
                        }

                        SettingsInnerDivider()

                        // Thông báo & Dynamic Island
                        if (!hasNotifPermission) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onRequestNotifPermission)
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Chưa bật quyền Thông báo", "Notification permission off"), color = Color(0xFFFFCC80), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                    Text(tr("Cấp quyền để điều khiển nhạc ngoài màn hình", "Allow media controls in shade"), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                }
                                Text(tr("Bật", "Enable"), color = OledColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            SettingsInnerDivider()
                        }

                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr("Ảnh trên thanh thông báo", "Notification artwork"), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            SettingsSegmentBar(
                                labels = NotifArtStyle.entries.map { it.label(lang) },
                                selectedIndex = NotifArtStyle.entries.indexOf(profile.notifArtStyle).coerceAtLeast(0),
                                activeColor = activePillBg,
                                onSelect = { onChangeNotifArtStyle(NotifArtStyle.entries[it]) },
                            )
                        }

                        SettingsInnerDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleDynamicIsland(!profile.dynamicIslandEnabled) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dynamic Island / Live Alerts", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(tr("Gửi tín hiệu đảo động hệ thống (Android 16+, OriginOS, HyperOS)", "Send live activity signal to system island"), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Switch(checked = profile.dynamicIslandEnabled, onCheckedChange = onToggleDynamicIsland, colors = switchColors)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val candidates = listOf(
                                        Intent("com.vivo.musicwidgetmix.WidgetAppEdit"),
                                        Intent("com.vivo.systemui.statusbar.notification.settings.StatusbarSettingActivity"),
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, settingsCtx.packageName)
                                            }
                                        } else {
                                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${settingsCtx.packageName}"))
                                        },
                                    )
                                    for (intent in candidates) {
                                        if (runCatching { settingsCtx.startActivity(intent); true }.getOrDefault(false)) break
                                    }
                                }
                                .padding(start = 14.dp, end = 14.dp, bottom = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(tr("Mở cài đặt thông báo hệ thống →", "Open system notification settings →"), color = OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        SettingsInnerDivider()

                        // Chống tắt nhạc khi tối màn hình / thoát app (bỏ tối ưu pin trên OriginOS, HyperOS, ColorOS, OneUI)
                        val lifecycleOwner = LocalLifecycleOwner.current
                        fun readBatteryExempt(): Boolean = runCatching {
                            val pm = settingsCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
                            pm?.isIgnoringBatteryOptimizations(settingsCtx.packageName) == true
                        }.getOrDefault(false)
                        var isBatteryExempt by remember { mutableStateOf(readBatteryExempt()) }
                        DisposableEffect(lifecycleOwner) {
                            val obs = LifecycleEventObserver { _, event ->
                                if (event == Lifecycle.Event.ON_RESUME) {
                                    isBatteryExempt = readBatteryExempt()
                                }
                            }
                            lifecycleOwner.lifecycle.addObserver(obs)
                            onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val pkgUri = Uri.parse("package:${settingsCtx.packageName}")
                                    val intents = listOf(
                                        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri),
                                        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri),
                                    )
                                    for (intent in intents) {
                                        if (runCatching { settingsCtx.startActivity(intent); true }.getOrDefault(false)) break
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr("Chống tắt nhạc khi tối màn hình", "Keep playing with screen off"),
                                    color = OledColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    if (isBatteryExempt) {
                                        tr("Đã bỏ tối ưu pin · Nhạc chạy nền ổn định", "Battery unrestricted · Stable background playback")
                                    } else {
                                        tr("Bấm để tắt tối ưu pin (OriginOS / HyperOS / Android)", "Tap to disable battery optimization for background play")
                                    },
                                    color = if (isBatteryExempt) OledColors.Accent else Color(0xFFF59E0B),
                                    fontSize = 11.5.sp,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isBatteryExempt) tr("Ổn định", "Active") else tr("Bật ngay →", "Enable →"),
                                color = if (isBatteryExempt) OledColors.Accent else Color(0xFFF59E0B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { launchOemBackgroundSettings(settingsCtx) }
                                .padding(start = 14.dp, end = 14.dp, bottom = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                tr("Mở quyền chạy nền hãng máy (OriginOS · HyperOS · ColorOS · OneUI) →", "Open OEM background / autostart settings →"),
                                color = OledColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        SettingsInnerDivider()

                        // Kiểu hiển thị lời bài hát (Mặc định / Coding IDE) + Bảng màu lời
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr("Kiểu lời bài hát", "Lyrics style"), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            SettingsSegmentBar(
                                labels = LyricsStyle.entries.map { it.label(lang) },
                                selectedIndex = LyricsStyle.entries.indexOf(profile.lyricsStyle).coerceAtLeast(0),
                                activeColor = activePillBg,
                                onSelect = { onChangeLyricsStyle(LyricsStyle.entries[it]) },
                            )
                            val curLyricHex = profile.lyricsColorHex or 0xFF000000L
                            val curLyricName = LYRICS_COLOR_PALETTE.firstOrNull { it.first == curLyricHex }?.second ?: "#${(curLyricHex and 0xFFFFFFL).toString(16).uppercase().padStart(6, '0')}"
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Màu chữ lời bài hát", "Lyrics color"), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(curLyricName, color = Color(curLyricHex), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                items(LYRICS_COLOR_PALETTE, key = { it.first }) { (hex, _) ->
                                    val selected = curLyricHex == hex
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 30.dp else 26.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) OledColors.TextPrimary else Color.White.copy(alpha = 0.25f),
                                                shape = CircleShape,
                                            )
                                            .clickable { onChangeLyricsColor(hex) },
                                    )
                                }
                            }
                        }

                        SettingsInnerDivider()

                        // Xoay ngang (Đĩa & Lyrics)
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr("Xoay ngang (Đĩa & Lyrics)", "Landscape player"), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            SettingsSegmentBar(
                                labels = LandscapePlayerStyle.entries.map { it.label(lang) },
                                selectedIndex = LandscapePlayerStyle.entries.indexOf(profile.landscapeStyle).coerceAtLeast(0),
                                activeColor = activePillBg,
                                onSelect = { onChangeLandscapeStyle(LandscapePlayerStyle.entries[it]) },
                            )
                            SettingsSegmentBar(
                                labels = listOf(tr("Đĩa trái · Lời phải", "Disc Left"), tr("Lời trái · Đĩa phải", "Lyrics Left")),
                                selectedIndex = if (profile.landscapeLyricsOnLeft) 1 else 0,
                                activeColor = activePillBg,
                                onSelect = { onChangeLandscapeLyricsOnLeft(it == 1) },
                            )
                        }
                    }
                }

                // ---- NHÓM 3: KẾT NỐI & NHẬP NHẠC ----
                item(key = "grp_connect_h") {
                    SettingsGroupHeader(tr("Kết nối & Nhập nhạc", "Connections & Import"))
                }
                item(key = "set_yt_watch_sync") {
                    SettingsGroupCard {
                        // YouTube Music
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                YouTubeMusicBrandIcon(size = 30.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("YouTube Music", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (ytSyncState.connected) {
                                            val acc = ytSyncState.accountName?.let { "$it · " }.orEmpty()
                                            "$acc${ytSyncState.syncedPlays} lượt đã tính"
                                        } else tr("Ghi lịch sử & thời gian nghe lên YT", "Sync watch history to YouTube"),
                                        color = if (ytSyncState.connected) OledColors.Accent else OledColors.TextSecondary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (ytSyncState.connected) {
                                    Switch(checked = ytSyncState.enabled, onCheckedChange = onToggleYouTubeSync, colors = switchColors)
                                }
                            }
                            ytSyncState.lastSyncedTitle?.takeIf { ytSyncState.connected }?.let { last ->
                                Text("Gần nhất: $last", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            ytSyncState.lastError?.let { err ->
                                Text(err, color = Color(0xFFFF7A7A), fontSize = 11.5.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (ytSyncState.connected) OledColors.SurfaceElevated else activePillBg)
                                        .clickable(onClick = onConnectYouTube)
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                ) {
                                    Text(
                                        text = if (ytSyncState.connected) tr("Đổi tài khoản", "Switch") else tr("Kết nối", "Connect"),
                                        color = if (ytSyncState.connected) OledColors.TextPrimary else Color.Black,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                if (ytSyncState.connected) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(OledColors.SurfaceElevated)
                                            .clickable(enabled = !ytSyncState.checkingHistory) { onCheckYouTubeHistory() }
                                            .padding(horizontal = 11.dp, vertical = 7.dp),
                                    ) {
                                        Text(
                                            text = if (ytSyncState.checkingHistory) "Đang đọc..." else "Kiểm tra YT",
                                            color = OledColors.TextPrimary,
                                            fontSize = 12.sp,
                                        )
                                    }
                                    TextButton(onClick = onDisconnectYouTube, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                                        Text(tr("Ngắt", "Disconnect"), color = Color(0xFFFF7A7A), fontSize = 12.sp)
                                    }
                                }
                            }
                            if (ytSyncState.connected && ytSyncState.recentHistoryTitles.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    ytSyncState.recentHistoryTitles.forEachIndexed { idx, t ->
                                        Text("${idx + 1}. $t", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        SettingsInnerDivider()

                        // Spotify
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                SpotifyBrandIcon(size = 30.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Spotify", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (ytSyncState.spotifyConnected) tr("Đã kết nối · Nhập tới 200 bài", "Connected · Import up to 200 songs") else tr("Nhập nhanh Playlist / Album từ Spotify", "Import Playlists & Albums"),
                                        color = if (ytSyncState.spotifyConnected) OledColors.Accent else OledColors.TextSecondary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (ytSyncState.spotifyConnected) OledColors.SurfaceElevated else activePillBg)
                                        .clickable(onClick = onConnectSpotify)
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                ) {
                                    Text(
                                        text = if (ytSyncState.spotifyConnected) tr("Đổi tài khoản", "Switch") else tr("Kết nối", "Connect"),
                                        color = if (ytSyncState.spotifyConnected) OledColors.TextPrimary else Color.Black,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                if (ytSyncState.spotifyConnected) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(OledColors.SurfaceElevated)
                                            .clickable { onOpenLinkPlatform(MusicPlatform.SPOTIFY) }
                                            .padding(horizontal = 11.dp, vertical = 7.dp),
                                    ) {
                                        Text(tr("Nhập nhạc", "Import"), color = OledColors.TextPrimary, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = onDisconnectSpotify, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                                        Text(tr("Ngắt", "Disconnect"), color = Color(0xFFFF7A7A), fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        SettingsInnerDivider()

                        // Liên kết nhập Tuyển tập
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(str.linkedPlatforms, color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                MusicPlatform.entries.forEach { plat ->
                                    val cols = library.linkedCollections.filter { it.platform == plat.name }
                                    val linked = cols.isNotEmpty()
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (linked) Color.White.copy(alpha = 0.12f) else OledColors.SurfaceElevated)
                                            .border(1.dp, if (linked) Color.White.copy(alpha = 0.22f) else OledColors.Divider, RoundedCornerShape(9.dp))
                                            .clickable { onOpenLinkPlatform(plat) }
                                            .padding(horizontal = 10.dp, vertical = 6.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (linked) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = if (linked) "${plat.label} (${cols.size})" else plat.label,
                                            color = OledColors.TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = if (linked) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ---- NHÓM 4: BẢO MẬT & CẬP NHẬT ----
                item(key = "grp_security_h") {
                    SettingsGroupHeader(tr("Bảo mật & Cập nhật", "Security & Updates"))
                }
                item(key = "set_security") {
                    SettingsGroupCard {
                        if (cloud.session != null) {
                            val (syncTint, syncLabel) = when (cloud.syncStatus) {
                                SyncStatus.SYNCING -> OledColors.Accent to tr("Đang đồng bộ...", "Syncing...")
                                SyncStatus.SYNCED -> OledColors.Accent to tr("Đã sao lưu đám mây", "Cloud synced")
                                SyncStatus.ERROR -> Color(0xFFFFB74D) to tr("Lỗi đồng bộ · Thử lại", "Sync error · Retry")
                                SyncStatus.IDLE -> OledColors.TextSecondary to tr("Chạm để sao lưu ngay", "Tap to sync")
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onSyncNow)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Đồng bộ đám mây", "Cloud Sync"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(syncLabel, color = syncTint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            SettingsInnerDivider()
                        }

                        // Khoá PIN
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPinDialog = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Khoá ứng dụng bằng PIN", "App PIN Lock"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(if (pinEnabled) tr("Đang bật", "Enabled") else tr("Chưa bật", "Off"), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                            }
                            Text(if (pinEnabled) tr("Tắt", "Disable") else tr("Bật", "Enable"), color = OledColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }

                        if (pinEnabled) {
                            SettingsInnerDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleBiometric(!biometricEnabled) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Mở bằng vân tay / khoá máy", "Biometric unlock"), color = OledColors.TextPrimary, fontSize = 14.sp)
                                Switch(checked = biometricEnabled, onCheckedChange = onToggleBiometric, colors = switchColors)
                            }
                        }

                        SettingsInnerDivider()

                        // Thông tin hệ thống (ẩn sau PIN)
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (sysInfoUnlocked) sysInfoUnlocked = false
                                        else if (!pinEnabled) showPinDialog = true
                                        else showSysInfoPinDialog = true
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Thông tin hệ thống & mã hoá", "System & encryption"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = when {
                                        sysInfoUnlocked -> tr("Ẩn", "Hide")
                                        !pinEnabled -> tr("Đặt PIN", "Set PIN")
                                        else -> tr("Xem", "View")
                                    },
                                    color = OledColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            if (sysInfoUnlocked) {
                                val maskedUid = cloud.session?.userId?.let { "${it.take(6)}••••${it.takeLast(4)}" } ?: "Khách"
                                Text("AES-256-GCM · UID: $maskedUid", color = OledColors.TextSecondary, fontSize = 11.sp)
                            }
                        }

                        SettingsInnerDivider()

                        // Phiên bản & Cập nhật
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(tr("Phiên bản", "Version"), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                    Text(updateState.currentVersion, color = OledColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                val avail = updateState.available
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (avail != null) activePillBg else OledColors.SurfaceElevated)
                                        .clickable(enabled = !updateState.checking && !updateState.downloading) {
                                            if (avail != null) onInstallUpdate() else onCheckUpdate()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.5.dp),
                                ) {
                                    Text(
                                        text = when {
                                            updateState.downloading -> "${(updateState.progress * 100).toInt()}%"
                                            updateState.checking -> tr("Đang kiểm tra...", "Checking...")
                                            avail != null -> "Cập nhật v${avail.versionName}"
                                            else -> tr("Kiểm tra mới", "Check update")
                                        },
                                        color = if (avail != null) Color.Black else OledColors.TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            if (updateState.downloading) {
                                LinearProgressIndicator(
                                    progress = { updateState.progress },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                                    color = activePillBg,
                                    trackColor = Color.White.copy(alpha = 0.10f),
                                )
                            }
                            val note = updateState.error ?: updateState.statusMessage
                            if (!note.isNullOrBlank()) {
                                Text(note, color = if (updateState.error != null) Color(0xFFFF7A7A) else OledColors.TextSecondary, fontSize = 11.5.sp)
                            }
                        }

                        SettingsInnerDivider()
                        if (cloud.session != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showSignOutAllDialog = true }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Đăng xuất khỏi mọi thiết bị", "Sign out all devices"), color = Color(0xFFFF7A7A), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onSignInGoogle)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Đăng nhập bằng Google", "Sign in with Google"), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                Text(tr("Đồng bộ Cloud →", "Sync Cloud →"), color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // ---- NHÓM 5: NHẠC ĐÃ ẨN ----
                item(key = "set_disliked_h") {
                    SettingsGroupHeader("${str.hiddenTracks} (${library.disliked.size})")
                }
                if (library.disliked.isEmpty()) {
                    item(key = "set_disliked_empty") {
                        Text(
                            tr("Chưa có bài hát nào bị ẩn.", "No hidden tracks."),
                            color = OledColors.TextSecondary,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                } else {
                    items(library.disliked, key = { "set_dis:${it.id}" }) { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(OledColors.Surface)
                                .border(1.dp, OledColors.Divider, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CoverArt(url = track.highResThumb(120), size = 40.dp, cornerRadius = 7.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, color = OledColors.TextSecondary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            TextButton(onClick = { onRestoreDisliked(track) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                Text(tr("Bỏ ẩn", "Restore"), color = OledColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = OledColors.TextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val uiStyle = LocalUiStyle.current
    val corner = if (uiStyle.isLiquid26()) 22.dp else 14.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .let { m ->
                if (uiStyle.isAnyGlass()) m.glassSurface(cornerRadius = corner, elevated = false)
                else m.clip(RoundedCornerShape(corner)).background(OledColors.Surface).border(1.dp, OledColors.Divider, RoundedCornerShape(corner))
            },
        content = content,
    )
}

@Composable
private fun SettingsInnerDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(0.5.dp)
            .background(OledColors.Divider),
    )
}

@Composable
private fun SettingsSegmentBar(
    labels: List<String>,
    selectedIndex: Int,
    activeColor: Color,
    onSelect: (Int) -> Unit,
) {
    val lowSpec = LocalLowSpecMode.current
    val isLiquid26 = LocalUiStyle.current.isLiquid26()
    val safeIdx = selectedIndex.coerceIn(0, (labels.size - 1).coerceAtLeast(0))
    val barShape = RoundedCornerShape(if (isLiquid26 || LocalUiStyle.current.isAnyGlass()) 999.dp else 12.dp)
    val pillShape = RoundedCornerShape(if (isLiquid26 || LocalUiStyle.current.isAnyGlass()) 999.dp else 10.dp)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(if (isLiquid26) Color.White.copy(alpha = 0.08f) else OledColors.SurfaceElevated)
            .padding(3.dp),
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val count = labels.size.coerceAtLeast(1)
        val slotW = maxWidth / count
        val slotWPx = with(density) { slotW.toPx().coerceAtLeast(1f) }
        val barHPx = with(density) { 34.dp.toPx() }
        val mainSlot by androidx.compose.animation.core.animateFloatAsState(
            targetValue = safeIdx.toFloat(),
            animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropSpring,
            label = "segDropMain",
        )
        val trail1Slot by androidx.compose.animation.core.animateFloatAsState(
            targetValue = safeIdx.toFloat(),
            animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropTrailSpring,
            label = "segDropTrail1",
        )
        val trail2Slot by androidx.compose.animation.core.animateFloatAsState(
            targetValue = safeIdx.toFloat(),
            animationSpec = if (lowSpec) LiquidMotionSpecs.lowSpecFastTween else LiquidMotionSpecs.waterDropMicroTrailSpring,
            label = "segDropTrail2",
        )
        val deform = LiquidDropPhysics.computeDeform(
            velocityPxPerSec = (mainSlot - trail1Slot) * slotWPx * 5.0f,
            maxVelocityRef = slotWPx * 3.4f,
            horizontal = true,
            lowSpec = lowSpec,
        )
        val mainCx = (mainSlot + 0.5f) * slotWPx
        val drop1Cx = (trail1Slot + 0.5f) * slotWPx
        val drop2Cx = (trail2Slot + 0.5f) * slotWPx
        val radii = LiquidDropPhysics.computeMetaballRadii(
            sep1Px = kotlin.math.abs(mainCx - drop1Cx),
            sep2Px = kotlin.math.abs(mainCx - drop2Cx),
            minHalfExtentPx = minOf(slotWPx * 0.5f, barHPx * 0.5f),
            lowSpec = lowSpec,
        )
        val segRadius = if (isLiquid26 || LocalUiStyle.current.isAnyGlass()) 999.dp else 10.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .let { m ->
                    if (lowSpec) m
                    else m.liquidWaterMetaballField(
                        mainCenterX = mainCx,
                        mainCenterY = barHPx * 0.5f,
                        mainHalfW = (slotWPx * 0.5f) * deform.scaleX,
                        mainHalfH = (barHPx * 0.5f) * deform.scaleY,
                        cornerRadiusDp = segRadius,
                        drop1X = drop1Cx,
                        drop1Y = barHPx * 0.5f,
                        drop1RadiusPx = radii.drop1RadiusPx,
                        drop2X = drop2Cx,
                        drop2Y = barHPx * 0.5f,
                        drop2RadiusPx = radii.drop2RadiusPx,
                        mergeKDp = 12.dp,
                        solid = true,
                        strength = 1f,
                        solidTint = activeColor,
                    )
                },
        ) {
            if (lowSpec) {
                Box(
                    modifier = Modifier
                        .offset(x = slotW * mainSlot)
                        .width(slotW)
                        .height(34.dp)
                        .clip(pillShape)
                        .background(activeColor),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                labels.forEachIndexed { idx, label ->
                    val active = idx == safeIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(pillShape)
                            .liquidPress(scaleDown = 0.94f) { onSelect(idx) }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.Black else OledColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hộp thoại Đánh giá bài hát: bắt buộc chọn sao (1, 1.5, 2, 2.5, ..., 5 ★) rồi mới mở viết bình luận.
 */
@Composable
fun TrackReviewDialog(
    track: Track,
    session: AuthSession?,
    userName: String,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var reviews by remember { mutableStateOf<List<TrackReview>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var selectedRating by remember { mutableFloatStateOf(0f) }
    var comment by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(track.id) {
        loading = true
        reviews = SocialClient.fetchReviews(track.id)
        loading = false
    }

    val avg = remember(reviews) {
        if (reviews.isEmpty()) 0f else reviews.map { it.rating }.average().toFloat()
    }
    val ratingSteps = remember { listOf(1.0f, 1.5f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f, 4.5f, 5.0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OledColors.SurfaceElevated,
        title = {
            Column {
                Text(track.title, color = OledColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val avgText = if (reviews.isNotEmpty()) "★ %.1f (%d đánh giá)".format(avg, reviews.size) else "Chưa có đánh giá nào"
                Text(avgText, color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Chọn số sao trước khi bình luận (1 → 5 ★):", color = OledColors.TextSecondary, fontSize = 12.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ratingSteps.forEach { step ->
                        val active = selectedRating == step
                        val label = if (step % 1f == 0f) "${step.toInt()}★" else "${step}★"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) OledColors.Accent else Color.White.copy(alpha = 0.09f))
                                .clickable { selectedRating = step }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.Black else OledColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (session == null) {
                    Text("Hãy đăng nhập Google để gửi đánh giá & bình luận.", color = Color(0xFFFFB74D), fontSize = 12.sp)
                } else {
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        enabled = selectedRating >= 1.0f && !submitting,
                        placeholder = {
                            Text(
                                if (selectedRating < 1.0f) "Hãy chấm sao ở trên để mở khung bình luận..." else "Cảm nhận của bạn về bài hát này...",
                                fontSize = 13.sp,
                            )
                        },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                submitting = true
                                statusMsg = null
                                val res = SocialClient.submitReview(session, track.id, userName, selectedRating, comment)
                                submitting = false
                                res.onSuccess {
                                    comment = ""
                                    statusMsg = "Đã gửi đánh giá ${selectedRating}★!"
                                    reviews = SocialClient.fetchReviews(track.id)
                                }.onFailure {
                                    statusMsg = it.message
                                }
                            }
                        },
                        enabled = selectedRating >= 1.0f && comment.isNotBlank() && !submitting,
                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (submitting) "Đang gửi..." else "Gửi đánh giá", fontWeight = FontWeight.ExtraBold)
                    }
                }

                if (!statusMsg.isNullOrBlank()) {
                    Text(statusMsg!!, color = OledColors.Accent, fontSize = 12.sp)
                }

                if (loading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    }
                } else if (reviews.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        reviews.forEach { r ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(r.userName, color = OledColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("★ ${r.rating}", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(r.comment, color = OledColors.TextSecondary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
    )
}

/**
 * Trung tâm Cộng đồng: 2 khu vực tách biệt rõ ràng — "Nhạc cộng đồng" & "Kho Beat".
 */
@Composable
fun CommunityHubScreen(
    session: AuthSession?,
    userName: String,
    activeTrackId: String?,
    likedIds: Set<String>,
    pickedAudioUri: Uri?,
    onPickAudio: () -> Unit,
    onClearPickedAudio: () -> Unit,
    onPlay: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onCommunityUploaded: () -> Unit = {},
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val str = LocalStrings.current
    var tab by remember { mutableStateOf(CommunityKind.SONG) }
    var uploads by remember { mutableStateOf<List<CommunityUpload>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var showUploadDialog by remember { mutableStateOf(false) }

    var titleInput by remember { mutableStateOf("") }
    var artistInput by remember(userName) { mutableStateOf(userName) }
    var genreInput by remember { mutableStateOf("New Wave") }
    var bpmInput by remember { mutableStateOf("") }
    var uploading by remember { mutableStateOf(false) }
    var uploadErr by remember { mutableStateOf<String?>(null) }

    fun refresh(kind: CommunityKind) {
        scope.launch {
            loading = true
            uploads = SocialClient.fetchCommunityTracks(kind = kind, limit = 40)
            loading = false
        }
    }

    LaunchedEffect(tab) { refresh(tab) }

    val pickedFileName = remember(pickedAudioUri) {
        pickedAudioUri?.let { uri ->
            runCatching {
                ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull() ?: uri.lastPathSegment
        }
    }

    if (showUploadDialog) {
        AlertDialog(
            onDismissRequest = { if (!uploading) showUploadDialog = false },
            containerColor = OledColors.SurfaceElevated,
            title = {
                Text(
                    text = if (tab == CommunityKind.BEAT) str.uploadBeat else str.uploadSong,
                    color = OledColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (session == null) {
                        Text("Hãy đăng nhập Google để đăng nhạc hoặc beat lên Tecymisut.", color = Color(0xFFFFB74D), fontSize = 13.sp)
                    } else {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            singleLine = true,
                            placeholder = { Text(if (tab == CommunityKind.BEAT) "Tên Beat (vd: New Wave Type Beat)" else "Tên bài hát") },
                        )
                        OutlinedTextField(
                            value = artistInput,
                            onValueChange = { artistInput = it },
                            singleLine = true,
                            placeholder = { Text(if (tab == CommunityKind.BEAT) "Producer" else "Nghệ sĩ") },
                        )
                        OutlinedTextField(
                            value = genreInput,
                            onValueChange = { genreInput = it },
                            singleLine = true,
                            placeholder = { Text("Thể loại (New Wave, Cloud Rap, V-Pop...)") },
                        )
                        if (tab == CommunityKind.BEAT) {
                            OutlinedTextField(
                                value = bpmInput,
                                onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) bpmInput = it },
                                singleLine = true,
                                placeholder = { Text("BPM (vd: 132)") },
                            )
                        }
                        Button(
                            onClick = onPickAudio,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = OledColors.TextPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = pickedFileName ?: "Chọn tệp nhạc (MP3 / M4A / WAV)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!uploadErr.isNullOrBlank()) {
                            Text(uploadErr!!, color = Color(0xFFFF7A7A), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                if (session != null) {
                    TextButton(
                        enabled = !uploading && titleInput.isNotBlank() && pickedAudioUri != null,
                        onClick = {
                            val uri = pickedAudioUri ?: return@TextButton
                            scope.launch {
                                uploading = true
                                uploadErr = null
                                val res = SocialClient.uploadCommunityAudio(
                                    context = ctx,
                                    session = session,
                                    audioUri = uri,
                                    kind = tab,
                                    title = titleInput,
                                    artist = artistInput.ifBlank { userName },
                                    genre = genreInput,
                                    bpm = bpmInput.toIntOrNull(),
                                    uploaderName = userName,
                                )
                                uploading = false
                                res.onSuccess {
                                    titleInput = ""
                                    bpmInput = ""
                                    onClearPickedAudio()
                                    showUploadDialog = false
                                    onCommunityUploaded()
                                    refresh(tab)
                                }.onFailure {
                                    uploadErr = it.message
                                }
                            }
                        },
                    ) {
                        Text(if (uploading) "Đang tải lên..." else "Đăng lên", color = OledColors.Accent, fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            dismissButton = {
                if (!uploading) {
                    TextButton(onClick = { showUploadDialog = false }) {
                        Text("Huỷ", color = OledColors.TextSecondary)
                    }
                }
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                    }
                    Text("${str.communityMusic} & ${str.beatStore}", color = OledColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = { showUploadDialog = true }) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = "Upload", tint = OledColors.Accent)
                }
            }

            // 2 Tab riêng biệt: Nhạc cộng đồng vs Kho Beat
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .glassSurface(cornerRadius = 14.dp, elevated = true)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CommunityKind.entries.forEach { k ->
                    val active = tab == k
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) OledColors.Accent else Color.Transparent)
                            .clickable { tab = k }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (k == CommunityKind.BEAT) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = if (active) Color.Black else OledColors.TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (k == CommunityKind.BEAT) str.beatStore else str.communityMusic,
                            color = if (active) Color.Black else OledColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Text(
                text = "Bài có nhiều lượt nghe nhất sẽ được tự động đề xuất lên Trang chủ cho mọi người.",
                color = OledColors.TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )

            if (loading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                }
            } else if (uploads.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        if (tab == CommunityKind.BEAT) "Chưa có Beat nào — hãy là producer đầu tiên đăng beat!" else "Chưa có bài nhạc cộng đồng nào — bấm nút mây ở góc trên để đăng!",
                        color = OledColors.TextSecondary,
                        fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { showUploadDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    ) {
                        Text(if (tab == CommunityKind.BEAT) str.uploadBeat else str.uploadSong, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                val trackList = remember(uploads) { uploads.map { it.toTrack() } }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    items(uploads, key = { "comm_${it.id}" }) { item ->
                        val t = item.toTrack()
                        TrackRow(
                            track = t,
                            isActive = t.id == activeTrackId,
                            isLiked = t.id in likedIds,
                            playCount = item.playCount,
                            onClick = { onPlay(t, trackList) },
                            onToggleLike = { onToggleLike(t) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Màn Kết bạn qua lại & Hộp thư chia sẻ âm nhạc (bài hát, danh sách phát, tuyển tập).
 */
@Composable
fun FriendsAndShareScreen(
    library: LibrarySnapshot,
    session: AuthSession?,
    userName: String,
    avatarUrl: String? = null,
    currentTrack: Track? = null,
    initialChatFriend: FriendEntry? = null,
    onConsumeInitialChat: () -> Unit = {},
    onLikeProfile: (String) -> Unit = {},
    onMusicChatSent: () -> Unit = {},
    onPlayTracks: (Track, List<Track>) -> Unit,
    onOpenJam: () -> Unit = {},
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val str = LocalStrings.current
    var search by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var suggestedUsers by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var friends by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var inbox by remember { mutableStateOf<List<SharedMusicItem>>(emptyList()) }
    var profileMap by remember { mutableStateOf<Map<String, PublicProfileShowcase>>(emptyMap()) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var activeChatFriend by remember { mutableStateOf<FriendEntry?>(null) }
    var viewingProfile by remember { mutableStateOf<PublicProfileShowcase?>(null) }
    var loadingProfile by remember { mutableStateOf(false) }
    var viewingLikeCount by remember { mutableIntStateOf(0) }
    var viewingLikedByMe by remember { mutableStateOf(false) }

    LaunchedEffect(initialChatFriend?.userId) {
        if (initialChatFriend != null) {
            activeChatFriend = initialChatFriend
            onConsumeInitialChat()
        }
    }

    fun openPublicProfile(u: FriendEntry) {
        val cached = profileMap[u.userId]
        viewingProfile = cached ?: PublicProfileShowcase(
            userId = u.userId,
            friendCode = u.friendCode,
            displayName = u.displayName,
            avatarUrl = u.avatarUrl,
        )
        viewingLikeCount = 0
        viewingLikedByMe = u.userId in library.profile.economy.likedProfileIds
        loadingProfile = true
        scope.launch {
            viewingProfile = SocialClient.fetchPublicProfile(
                userId = u.userId,
                fallbackName = u.displayName,
                fallbackAvatar = u.avatarUrl,
            )
            val (cnt, liked) = SocialClient.fetchProfileLikes(u.userId, session?.userId)
            viewingLikeCount = cnt
            viewingLikedByMe = liked || (u.userId in library.profile.economy.likedProfileIds)
            loadingProfile = false
        }
    }

    fun reload() {
        val s = session ?: return
        scope.launch {
            SocialClient.syncDirectoryEntry(s, userName, avatarUrl ?: s.avatarUrl)
            friends = SocialClient.fetchFriends(s)
            inbox = SocialClient.fetchSharedInbox(s)
            profileMap = SocialClient.fetchPublicProfileMap(limit = 150)
            val existingIds = friends.mapTo(HashSet()) { it.userId }
            suggestedUsers = SocialClient.fetchSuggestedUsers(s, limit = 15)
                .filterNot { it.userId in existingIds }
        }
    }

    fun runSearch() {
        val s = session ?: return
        val q = SocialClient.normalizeFriendSearchQuery(search)
        if (q.isEmpty()) {
            searchResults = emptyList()
            statusMsg = "Hãy nhập tên hiển thị hoặc mã USR# của bạn bè"
            return
        }
        scope.launch {
            searching = true
            statusMsg = null
            val res = SocialClient.searchDirectory(s, q)
            searching = false
            searchResults = res.users
            statusMsg = when {
                !res.error.isNullOrBlank() -> res.error
                res.users.isNotEmpty() -> null
                res.matchedSelf -> "Đây là mã/tên tài khoản của chính bạn!"
                else -> "Không tìm thấy người dùng \"$q\". Hãy nhắc bạn bè mở app cập nhật bản mới để lên danh bạ nhé!"
            }
        }
    }

    LaunchedEffect(session?.userId) { reload() }

    val acceptedIds = remember(friends) { friends.filter { it.status == "accepted" }.mapTo(HashSet()) { it.userId } }

    viewingProfile?.let { showcase ->
        val isMe = showcase.userId == session?.userId
        val isFriend = showcase.userId in acceptedIds
        PublicProfileDialog(
            showcase = showcase,
            loading = loadingProfile,
            isMe = isMe,
            isFriend = isFriend,
            canSocialAction = session != null,
            likeCount = viewingLikeCount,
            isProfileLiked = viewingLikedByMe,
            onLikeProfile = if (session != null && !isMe && !viewingLikedByMe) {
                {
                    viewingLikedByMe = true
                    viewingLikeCount += 1
                    onLikeProfile(showcase.userId)
                    scope.launch {
                        SocialClient.likeUserProfile(session, showcase.userId, userName)
                    }
                }
            } else null,
            onDismiss = { viewingProfile = null },
            onPlayTrack = { t, list ->
                viewingProfile = null
                onPlayTracks(t, list)
            },
            onAddFriend = if (session != null && !isMe && !isFriend) {
                {
                    scope.launch {
                        val res = SocialClient.sendFriendRequest(session, showcase.userId)
                        statusMsg = res.getOrElse { it.message }
                        reload()
                    }
                }
            } else null,
            onOpenChat = if (session != null && !isMe) {
                {
                    activeChatFriend = FriendEntry(
                        userId = showcase.userId,
                        friendCode = showcase.friendCode,
                        displayName = showcase.displayName,
                        avatarUrl = showcase.avatarUrl,
                        status = if (isFriend) "accepted" else "pending",
                        incoming = false,
                    )
                    viewingProfile = null
                }
            } else null,
        )
    }

    if (activeChatFriend != null && session != null) {
        MusicOnlyChatScreen(
            library = library,
            session = session,
            myName = userName,
            friend = activeChatFriend!!,
            friendShowcase = profileMap[activeChatFriend!!.userId],
            currentTrack = currentTrack,
            onOpenFriendProfile = { openPublicProfile(activeChatFriend!!) },
            onMusicChatSent = onMusicChatSent,
            onPlayTracks = onPlayTracks,
            onBack = { activeChatFriend = null },
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(str.friendsShare, color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Xem hồ sơ · Chat nhạc · Phòng nghe chung Jam", color = OledColors.TextSecondary, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(OledColors.Accent)
                        .clickable(onClick = onOpenJam)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text("Phòng Jam", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(6.dp))
            }

            if (session == null) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Đăng nhập Google để có mã USR#, kết bạn, xem hồ sơ và chat chia sẻ nhạc cùng bạn bè.", color = OledColors.TextSecondary, fontSize = 14.sp)
                }
            } else {
                val myCode = remember(session.userId) { SocialClient.friendCodeOf(session.userId) }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "my_code") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSurface(cornerRadius = 18.dp, elevated = true)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("Mã kết bạn của bạn", color = OledColors.TextSecondary, fontSize = 11.sp)
                                Text(myCode, color = OledColors.Accent, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(myCode))
                                statusMsg = "Đã sao chép mã $myCode"
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sao chép", color = OledColors.Accent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    item(key = "friend_search") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                                placeholder = { Text("Tìm bạn theo tên hoặc mã USR#...", fontSize = 13.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OledColors.Accent,
                                    unfocusedBorderColor = OledColors.Divider,
                                    focusedTextColor = OledColors.TextPrimary,
                                    unfocusedTextColor = OledColors.TextPrimary,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { runSearch() },
                                enabled = !searching,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OledColors.Accent),
                            ) {
                                if (searching) {
                                    CircularProgressIndicator(color = Color.Black, strokeWidth = 2.2.dp, modifier = Modifier.size(20.dp))
                                } else {
                                    Icon(Icons.Rounded.Search, contentDescription = "Tìm", tint = Color.Black)
                                }
                            }
                        }
                    }

                    if (!statusMsg.isNullOrBlank()) {
                        item(key = "friend_msg") {
                            Text(statusMsg!!, color = OledColors.Accent, fontSize = 12.sp)
                        }
                    }

                    if (searchResults.isNotEmpty()) {
                        item(key = "sr_h") { Text("Kết quả tìm kiếm (${searchResults.size})", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                        items(searchResults, key = { "sr:${it.userId}" }) { u ->
                            val existing = friends.firstOrNull { it.userId == u.userId }
                            val sc = profileMap[u.userId]
                            val title = ProfileTitle.byId(sc?.titleId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 14.dp)
                                    .clickable { openPublicProfile(u) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(avatarPath = u.avatarUrl, name = u.displayName, size = 42.dp, frame = sc?.avatarFrame ?: AvatarFrame.NONE)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    StyledProfileName(text = u.displayName, effect = sc?.nameEffect ?: NameEffect.DEFAULT, fontSize = 14.sp, font = sc?.nameFont ?: NameFont.DEFAULT, fontWeight = FontWeight.Bold)
                                    if (title != null) ProfileTitleBadge(title = title, compact = true)
                                    Text(u.friendCode, color = OledColors.TextSecondary, fontSize = 11.sp)
                                }
                                when {
                                    existing?.status == "accepted" -> {
                                        TextButton(onClick = { activeChatFriend = u }) {
                                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Chat nhạc", color = OledColors.Accent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    existing != null && !existing.incoming -> {
                                        Text("Đã gửi", color = OledColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    else -> {
                                        TextButton(onClick = {
                                            scope.launch {
                                                val res = SocialClient.sendFriendRequest(session, u.userId)
                                                statusMsg = res.getOrElse { it.message }
                                                reload()
                                            }
                                        }) {
                                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (existing?.incoming == true) "Chấp nhận" else "Kết bạn", color = OledColors.Accent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (searchResults.isEmpty() && suggestedUsers.isNotEmpty()) {
                        item(key = "sug_h") {
                            Text("Người dùng trên Tecymisut", color = OledColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        items(suggestedUsers.take(8), key = { "sug:${it.userId}" }) { u ->
                            val sc = profileMap[u.userId]
                            val title = ProfileTitle.byId(sc?.titleId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 14.dp)
                                    .clickable { openPublicProfile(u) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(avatarPath = u.avatarUrl, name = u.displayName, size = 40.dp, frame = sc?.avatarFrame ?: AvatarFrame.NONE)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    StyledProfileName(text = u.displayName, effect = sc?.nameEffect ?: NameEffect.DEFAULT, fontSize = 14.sp, font = sc?.nameFont ?: NameFont.DEFAULT, fontWeight = FontWeight.Bold)
                                    if (title != null) ProfileTitleBadge(title = title, compact = true)
                                    Text(u.friendCode, color = OledColors.TextSecondary, fontSize = 11.sp)
                                }
                                TextButton(onClick = {
                                    scope.launch {
                                        val res = SocialClient.sendFriendRequest(session, u.userId)
                                        statusMsg = res.getOrElse { it.message }
                                        reload()
                                    }
                                }) {
                                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kết bạn", color = OledColors.Accent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }

                    item(key = "fr_h") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Danh sách bạn bè (${friends.size})", color = OledColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (friends.isEmpty()) {
                        item(key = "fr_empty") {
                            Text("Chưa có bạn bè nào. Nhập mã USR# ở trên để kết bạn!", color = OledColors.TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        items(friends, key = { "fr:${it.userId}" }) { f ->
                            val sc = profileMap[f.userId]
                            val title = ProfileTitle.byId(sc?.titleId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 14.dp)
                                    .clickable { openPublicProfile(f) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(avatarPath = f.avatarUrl, name = f.displayName, size = 44.dp, frame = sc?.avatarFrame ?: AvatarFrame.NONE)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    StyledProfileName(text = f.displayName, effect = sc?.nameEffect ?: NameEffect.DEFAULT, fontSize = 14.sp, font = sc?.nameFont ?: NameFont.DEFAULT, fontWeight = FontWeight.Bold)
                                    if (title != null) ProfileTitleBadge(title = title, compact = true)
                                    val liveSong = sc?.nowPlaying?.takeIf { it.isLive() }
                                    if (liveSong != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            TecyIcon(TecyGlyph.HEADPHONES, size = 13.dp)
                                            Text(
                                                "${tr("Đang nghe", "Listening")}: ${liveSong.title}",
                                                color = OledColors.Accent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    } else {
                                        Text(
                                            when {
                                                f.status == "accepted" -> "${f.friendCode} · ${tr("Chạm để xem hồ sơ", "Tap to view profile")}"
                                                f.incoming -> "${f.friendCode} · ${tr("Muốn kết bạn với bạn", "Wants to be friends")}"
                                                else -> "${f.friendCode} · ${tr("Đang chờ chấp nhận", "Pending")}"
                                            },
                                            color = if (f.status == "accepted") OledColors.TextSecondary else OledColors.Accent,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (f.status == "pending" && f.incoming) {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                SocialClient.acceptFriend(session, f.userId)
                                                statusMsg = "Đã trở thành bạn bè với ${f.displayName}!"
                                                reload()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    ) {
                                        Text("Chấp nhận", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                } else if (f.status == "accepted") {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(OledColors.Accent.copy(alpha = 0.16f))
                                            .border(1.dp, OledColors.Accent.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                                            .clickable { activeChatFriend = f }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Chat nhạc", tint = OledColors.Accent, modifier = Modifier.size(14.dp))
                                        Text("Chat nhạc", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "inbox_h") {
                        Text("Nhạc & Playlist bạn bè chia sẻ (${inbox.size})", color = OledColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (inbox.isEmpty()) {
                        item(key = "inbox_empty") {
                            Text("Chưa có chia sẻ nào. Dùng Chat nhạc hoặc nút Chia sẻ trong trình phát để gửi nhạc cho bạn bè!", color = OledColors.TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        items(inbox, key = { "sh:${it.id}" }) { sh ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 16.dp)
                                    .clickable { onPlayTracks(sh.tracks.first(), sh.tracks) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CoverArt(url = sh.tracks.firstOrNull()?.highResThumb(160), size = 48.dp, cornerRadius = 10.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sh.title, color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${sh.senderName} gửi ${sh.itemKind} · ${sh.tracks.size} bài", color = OledColors.Accent, fontSize = 11.sp)
                                    if (sh.note.isNotBlank()) {
                                        Text("\"${sh.note}\"", color = OledColors.TextSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát", tint = OledColors.Accent, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Phòng Chat chỉ chia sẻ nhạc trong app (không cho gõ văn bản tự do — chỉ gửi bài hát, danh sách phát, tuyển tập + nhãn tâm trạng có sẵn).
 */
@Composable
private fun MusicOnlyChatScreen(
    library: LibrarySnapshot,
    session: AuthSession,
    myName: String,
    friend: FriendEntry,
    friendShowcase: PublicProfileShowcase?,
    currentTrack: Track?,
    onOpenFriendProfile: () -> Unit,
    onMusicChatSent: () -> Unit = {},
    onPlayTracks: (Track, List<Track>) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var messages by remember { mutableStateOf<List<MusicChatMessage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    fun refreshChat() {
        scope.launch {
            loading = true
            messages = SocialClient.fetchMusicChat(session, friend.userId, limit = 60)
            loading = false
            if (messages.isNotEmpty()) {
                runCatching { listState.scrollToItem(messages.lastIndex) }
            }
        }
    }

    fun sendMusicCard(kind: String, title: String, subtitle: String, tracks: List<Track>, vibe: String) {
        if (tracks.isEmpty() || sending) return
        scope.launch {
            sending = true
            feedback = null
            val res = SocialClient.shareMusicToFriend(
                session = session,
                receiverId = friend.userId,
                senderName = myName,
                itemKind = kind,
                title = title,
                subtitle = subtitle,
                note = vibe,
                tracks = tracks,
            )
            sending = false
            if (res.isSuccess) {
                showPicker = false
                onMusicChatSent()
                refreshChat()
            } else {
                feedback = res.exceptionOrNull()?.message ?: "Không gửi được nhạc"
            }
        }
    }

    LaunchedEffect(friend.userId) { refreshChat() }

    if (showPicker) {
        MusicChatPickerDialog(
            library = library,
            currentTrack = currentTrack,
            sending = sending,
            onDismiss = { showPicker = false },
            onPick = { kind, title, sub, tracks, vibe -> sendMusicCard(kind, title, sub, tracks, vibe) },
        )
    }

    val friendTitle = ProfileTitle.byId(friendShowcase?.titleId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header bạn bè (chạm để mở hồ sơ công khai)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenFriendProfile)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarCircle(
                        avatarPath = friendShowcase?.avatarUrl ?: friend.avatarUrl,
                        name = friend.displayName,
                        size = 40.dp,
                        frame = friendShowcase?.avatarFrame ?: AvatarFrame.NONE,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        StyledProfileName(
                            text = friend.displayName,
                            effect = friendShowcase?.nameEffect ?: NameEffect.DEFAULT,
                            fontSize = 15.5.sp,
                            font = friendShowcase?.nameFont ?: NameFont.DEFAULT,
                        )
                        if (friendTitle != null) {
                            ProfileTitleBadge(title = friendTitle, compact = true)
                        } else {
                            Text("Chạm để xem hồ sơ", color = OledColors.TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
                IconButton(onClick = { refreshChat() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = OledColors.Accent)
                }
            }

            // Banner quy tắc: Chỉ chia sẻ nhạc trong app
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(OledColors.Accent.copy(alpha = 0.10f))
                    .border(1.dp, OledColors.Accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Phòng Chat Nhạc — chỉ chia sẻ bài hát, playlist & tuyển tập trong app",
                    color = OledColors.TextPrimary.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                )
            }

            if (!feedback.isNullOrBlank()) {
                Text(
                    text = feedback!!,
                    color = Color(0xFFFF7A7A),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            // Danh sách thẻ nhạc đã trao đổi
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (loading && messages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                    }
                } else if (messages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(40.dp))
                            Text(
                                text = "Chưa có bài nhạc nào giữa bạn và ${friend.displayName}.\nBấm \"Chọn nhạc để gửi\" ở dưới để bắt đầu!",
                                color = OledColors.TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(messages, key = { "chat:${it.id}" }) { msg ->
                            val isMine = msg.senderId == session.userId
                            val timeStr = remember(msg.createdAtMs) {
                                if (msg.createdAtMs <= 0L) "" else {
                                    val c = Calendar.getInstance().apply { timeInMillis = msg.createdAtMs }
                                    String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.84f)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 18.dp,
                                                topEnd = 18.dp,
                                                bottomStart = if (isMine) 18.dp else 4.dp,
                                                bottomEnd = if (isMine) 4.dp else 18.dp,
                                            )
                                        )
                                        .background(if (isMine) Color(0xFF132D24) else Color(0xFF151923))
                                        .border(
                                            1.dp,
                                            if (isMine) OledColors.Accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.12f),
                                            RoundedCornerShape(
                                                topStart = 18.dp,
                                                topEnd = 18.dp,
                                                bottomStart = if (isMine) 18.dp else 4.dp,
                                                bottomEnd = if (isMine) 4.dp else 18.dp,
                                            ),
                                        )
                                        .clickable { onPlayTracks(msg.tracks.first(), msg.tracks) }
                                        .padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (msg.note.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(OledColors.Accent.copy(alpha = 0.16f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(msg.note, color = OledColors.Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CoverArt(url = msg.tracks.firstOrNull()?.highResThumb(180), size = 48.dp, cornerRadius = 10.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(msg.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${msg.itemKind} · ${msg.tracks.size} bài" + if (msg.subtitle.isNotBlank()) " · ${msg.subtitle}" else "",
                                                color = OledColors.TextSecondary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(OledColors.Accent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Phát", tint = Color.Black, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(if (isMine) "Bạn đã gửi" else msg.senderName, color = Color.White.copy(alpha = 0.52f), fontSize = 10.sp)
                                        if (timeStr.isNotBlank()) {
                                            Text(timeStr, color = Color.White.copy(alpha = 0.52f), fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Thanh gửi nhạc cố định phía dưới (KHÔNG có ô nhập chữ — chỉ gửi nhạc trong app)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E121A))
                    .border(1.dp, Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentTrack != null) {
                    Button(
                        onClick = {
                            sendMusicCard(
                                kind = "bài hát",
                                title = currentTrack.title,
                                subtitle = currentTrack.artist,
                                tracks = listOf(currentTrack),
                                vibe = "Đang nghe bài này",
                            )
                        },
                        enabled = !sending,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Gửi bài đang nghe", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
                Button(
                    onClick = { showPicker = true },
                    enabled = !sending,
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (sending) {
                        CircularProgressIndicator(color = Color.Black, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Chọn nhạc để gửi", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicChatPickerDialog(
    library: LibrarySnapshot,
    currentTrack: Track?,
    sending: Boolean,
    onDismiss: () -> Unit,
    onPick: (kind: String, title: String, subtitle: String, tracks: List<Track>, vibe: String) -> Unit,
) {
    val lang = LocalAppLanguage.current
    val vibes = remember(lang) { musicChatVibes(lang) }
    var tab by remember { mutableIntStateOf(0) } // 0=Gần đây, 1=Yêu thích, 2=Playlist, 3=Tuyển tập
    var selectedVibe by remember(lang) { mutableStateOf(vibes.first()) }
    val tabs = listOf(tr("Gần đây", "Recent"), tr("Yêu thích", "Favorites"), tr("Playlist", "Playlists"), tr("Tuyển tập", "Collections"))

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .heightIn(max = 580.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF10141C))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Chọn nhạc trong app để gửi", "Pick in-app music to share"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Đóng", "Close"), tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }

            // Nhãn cảm xúc có sẵn (không cho gõ văn bản tự do)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                vibes.forEach { vibe ->
                    val sel = selectedVibe == vibe
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                            .clickable { selectedVibe = if (sel) "" else vibe }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(vibe, color = if (sel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            // 4 nguồn nhạc trong app
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tabs.forEachIndexed { idx, label ->
                    val sel = tab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                            .clickable { tab = idx }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, color = if (sel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false).heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (tab) {
                    0 -> {
                        val list = buildList {
                            if (currentTrack != null) add(currentTrack)
                            addAll(library.recent)
                        }.distinctBy { it.id }.take(30)
                        if (list.isEmpty()) {
                            item { Text("Chưa có bài nghe gần đây.", color = OledColors.TextSecondary, fontSize = 12.5.sp) }
                        } else {
                            items(list, key = { "pk_rec:${it.id}" }) { tr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable(enabled = !sending) {
                                            onPick("bài hát", tr.title, tr.artist, listOf(tr), selectedVibe)
                                        }
                                        .padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CoverArt(url = tr.highResThumb(120), size = 40.dp, cornerRadius = 8.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(tr.artist, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.Send, contentDescription = "Gửi", tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    1 -> {
                        val list = library.liked.take(40)
                        if (list.isEmpty()) {
                            item { Text("Chưa có bài yêu thích.", color = OledColors.TextSecondary, fontSize = 12.5.sp) }
                        } else {
                            items(list, key = { "pk_lk:${it.id}" }) { tr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable(enabled = !sending) {
                                            onPick("bài hát", tr.title, tr.artist, listOf(tr), selectedVibe)
                                        }
                                        .padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CoverArt(url = tr.highResThumb(120), size = 40.dp, cornerRadius = 8.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(tr.artist, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.Send, contentDescription = "Gửi", tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    2 -> {
                        val pls = library.playlists.filter { it.tracks.isNotEmpty() }
                        if (pls.isEmpty()) {
                            item { Text("Chưa có danh sách phát nào có bài hát.", color = OledColors.TextSecondary, fontSize = 12.5.sp) }
                        } else {
                            items(pls, key = { "pk_pl:${it.id}" }) { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable(enabled = !sending) {
                                            onPick("danh sách phát", pl.name, "${pl.tracks.size} bài", pl.tracks, selectedVibe)
                                        }
                                        .padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CoverArt(url = pl.tracks.firstOrNull()?.highResThumb(120), size = 40.dp, cornerRadius = 8.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${pl.tracks.size} bài hát", color = OledColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    Icon(Icons.Rounded.Send, contentDescription = "Gửi", tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    else -> {
                        val cols = library.linkedCollections.filter { it.tracks.isNotEmpty() }
                        if (cols.isEmpty()) {
                            item { Text("Chưa có tuyển tập nào.", color = OledColors.TextSecondary, fontSize = 12.5.sp) }
                        } else {
                            items(cols, key = { "pk_col:${it.sourceUrl}" }) { col ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable(enabled = !sending) {
                                            onPick("tuyển tập", col.title, "${col.platform} · ${col.tracks.size} bài", col.tracks, selectedVibe)
                                        }
                                        .padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CoverArt(url = col.tracks.firstOrNull()?.highResThumb(120), size = 40.dp, cornerRadius = 8.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(col.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${col.platform} · ${col.tracks.size} bài", color = OledColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    Icon(Icons.Rounded.Send, contentDescription = "Gửi", tint = OledColors.Accent, modifier = Modifier.size(18.dp))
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
fun ShareToFriendDialog(
    session: AuthSession?,
    userName: String,
    itemKind: String,
    title: String,
    subtitle: String,
    tracks: List<Track>,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var friends by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var note by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(session?.userId) {
        if (session != null) {
            friends = SocialClient.fetchFriends(session).filter { it.status == "accepted" }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OledColors.SurfaceElevated,
        title = { Text("Chia sẻ cho bạn bè", color = OledColors.TextPrimary, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("$title ($subtitle)", color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (session == null) {
                    Text("Hãy đăng nhập Google và kết bạn trước khi chia sẻ.", color = Color(0xFFFFB74D), fontSize = 13.sp)
                } else if (friends.isEmpty()) {
                    Text("Chưa có bạn bè đã kết nối. Vào Hồ sơ → Bạn bè & Chia sẻ để kết bạn nhé!", color = OledColors.TextSecondary, fontSize = 13.sp)
                } else {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        singleLine = true,
                        placeholder = { Text("Lời nhắn ngắn (tuỳ chọn)...") },
                    )
                    friends.forEach { f ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable {
                                    scope.launch {
                                        val res = SocialClient.shareMusicToFriend(
                                            session = session,
                                            receiverId = f.userId,
                                            senderName = userName,
                                            itemKind = itemKind,
                                            title = title,
                                            subtitle = subtitle,
                                            note = note,
                                            tracks = tracks,
                                        )
                                        status = if (res.isSuccess) "Đã gửi tới ${f.displayName}!" else res.exceptionOrNull()?.message
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarCircle(avatarPath = f.avatarUrl, name = f.displayName, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(f.displayName, color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Icon(Icons.Rounded.Send, contentDescription = "Gửi", tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (!status.isNullOrBlank()) {
                    Text(status!!, color = OledColors.Accent, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) }
        },
    )
}

@Composable
fun AddToPlaylistDialog(
    track: Track,
    playlists: List<UserPlaylist>,
    onAdd: (String, Track) -> Unit,
    onCreate: (String, Track) -> Unit,
    onDismiss: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OledColors.SurfaceElevated,
        title = { Text("Thêm vào danh sách phát", color = OledColors.TextPrimary, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(track.title, color = OledColors.Accent, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        placeholder = { Text("Tên danh sách mới...") },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        enabled = newName.isNotBlank(),
                        onClick = {
                            onCreate(newName, track)
                            onDismiss()
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (newName.isNotBlank()) OledColors.Accent else Color.White.copy(alpha = 0.1f)),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Tạo", tint = Color.Black)
                    }
                }
                playlists.forEach { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable {
                                onAdd(pl.id, track)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.name, color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("${pl.tracks.size} bài hát", color = OledColors.TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng", color = OledColors.TextSecondary) }
        },
    )
}

/**
 * Hộp thoại chọn hoặc đặt tên tạo mới Playlist cho chế độ Thêm nhanh 1 chạm.
 */
@Composable
fun QuickPlaylistPickerDialog(
    playlists: List<UserPlaylist>,
    activePlaylistId: String?,
    pendingTrack: Track?,
    onSelect: (UserPlaylist) -> Unit,
    onCreateAndSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    fun submitCreate() {
        val clean = newName.trim()
        if (clean.isNotEmpty()) {
            onCreateAndSelect(clean)
            onDismiss()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OledColors.SurfaceElevated,
        title = { Text("Thêm playlist nhanh", color = OledColors.TextPrimary, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (pendingTrack != null) {
                        "Chọn playlist (hoặc tạo mới) để thêm ngay \"${pendingTrack.title}\" và bật thêm nhanh 1 chạm:"
                    } else {
                        "Chọn playlist muốn thêm trước — sau đó chỉ cần chạm vào bài hát là tự thêm vào luôn!"
                    },
                    color = OledColors.TextSecondary,
                    fontSize = 12.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitCreate() }),
                        placeholder = { Text("Đặt tên playlist mới...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        enabled = newName.isNotBlank(),
                        onClick = { submitCreate() },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (newName.isNotBlank()) OledColors.Accent else Color.White.copy(alpha = 0.1f)),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Tạo & Chọn", tint = Color.Black)
                    }
                }
                if (playlists.isEmpty()) {
                    Text(
                        "Chưa có playlist nào — hãy nhập tên ở ô trên để tạo mới và thêm nhanh luôn!",
                        color = OledColors.Accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        playlists.forEach { pl ->
                            val isActive = pl.id == activePlaylistId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isActive) OledColors.Accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
                                    .border(
                                        1.dp,
                                        if (isActive) OledColors.Accent.copy(alpha = 0.55f) else Color.Transparent,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        onSelect(pl)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.Check else Icons.Rounded.PlaylistAdd,
                                    contentDescription = null,
                                    tint = OledColors.Accent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${pl.tracks.size} bài hát", color = OledColors.TextSecondary, fontSize = 11.sp)
                                }
                                if (isActive) {
                                    Text("Đang chọn", color = OledColors.Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng", color = OledColors.TextSecondary) }
        },
    )
}

/**
 * Màn Bảng xếp hạng thời lượng nghe nhạc (Tháng này · Tất cả · Bạn bè) phong cách Liquid Glass.
 */
@Composable
fun ListeningLeaderboardScreen(
    library: LibrarySnapshot,
    session: AuthSession?,
    cloudSyncedOnce: Boolean = true,
    onOpenFriends: () -> Unit,
    onLikeProfile: (String) -> Unit = {},
    onPlayTracks: (Track, List<Track>) -> Unit = { _, _ -> },
    onOpenChatWith: (FriendEntry) -> Unit = {},
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(LeaderboardTab.MONTH) }
    var loading by remember { mutableStateOf(true) }
    var remoteRows by remember { mutableStateOf<List<LeaderboardEntry>>(emptyList()) }
    var profileMap by remember { mutableStateOf<Map<String, PublicProfileShowcase>>(emptyMap()) }
    var friends by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var actionMsg by remember { mutableStateOf<String?>(null) }
    var viewingProfile by remember { mutableStateOf<PublicProfileShowcase?>(null) }
    var loadingProfile by remember { mutableStateOf(false) }
    var viewingLikeCount by remember { mutableIntStateOf(0) }
    var viewingLikedByMe by remember { mutableStateOf(false) }

    val monthRecap = remember(library.listenEvents) { LibraryStore.buildRecap(library.listenEvents, RecapPeriod.MONTH) }
    val allRecap = remember(library.listenEvents) { LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL) }
    val topArtist = remember(allRecap) { allRecap.topArtists.firstOrNull()?.artist }
    val unlockedTitles = remember(allRecap, library.liked.size, library.playlists.size, library.linkedCollections.size, library.listenEvents.size, library.profile.economy) {
        ProfileCosmetics.unlockedTitlesFor(
            recap = allRecap,
            likedCount = library.liked.size,
            collectionCount = library.playlists.size + library.linkedCollections.size,
            events = library.listenEvents,
            economy = library.profile.economy,
        )
    }
    val myTitleId = remember(library.profile.selectedTitleId, library.profile.economy.claimedTitleIds, unlockedTitles) {
        val chosen = ProfileTitle.byId(library.profile.selectedTitleId)
        val ok = chosen != null && (chosen.id in library.profile.economy.claimedTitleIds || (chosen == ProfileTitle.NEWBIE && chosen in unlockedTitles))
        if (ok) chosen?.id else null
    }

    val selfEntry = remember(session?.userId, library.profile, allRecap, monthRecap, topArtist, myTitleId) {
        val uid = session?.userId ?: "local-guest"
        LeaderboardEntry(
            userId = uid,
            friendCode = if (session != null) SocialClient.friendCodeOf(session.userId) else "LOCAL",
            displayName = library.profile.name.ifBlank { session?.displayName ?: "Bạn" },
            avatarUrl = library.profile.avatarPath?.takeIf { it.startsWith("http", ignoreCase = true) } ?: session?.avatarUrl,
            totalSeconds = allRecap.totalSeconds.toLong(),
            monthSeconds = monthRecap.totalSeconds.toLong(),
            monthKey = SocialClient.currentMonthKey(),
            totalPlays = allRecap.totalPlays,
            monthPlays = monthRecap.totalPlays,
            topArtist = topArtist,
            avatarFrame = library.profile.avatarFrame,
            nameEffect = library.profile.nameEffect,
            nameFont = library.profile.nameFont,
            profileCardEffect = library.profile.profileCardEffect,
            titleId = myTitleId,
            cardColorHex = library.profile.profileCardColorHex,
        )
    }

    val selfShowcase = remember(
        selfEntry,
        allRecap,
        library.listenSecondsByTrack,
        library.profile.profileBanner,
        library.profile.profileUpdatedAtMs,
        library.profile.economy,
    ) {
        PublicProfileShowcase(
            userId = selfEntry.userId,
            friendCode = selfEntry.friendCode,
            displayName = selfEntry.displayName,
            avatarUrl = selfEntry.avatarUrl,
            cardColorHex = selfEntry.cardColorHex,
            avatarFrame = selfEntry.avatarFrame,
            nameEffect = selfEntry.nameEffect,
            nameFont = selfEntry.nameFont,
            profileCardEffect = selfEntry.profileCardEffect,
            profileBanner = library.profile.profileBanner,
            titleId = selfEntry.titleId,
            totalSeconds = selfEntry.totalSeconds,
            monthSeconds = selfEntry.monthSeconds,
            totalPlays = selfEntry.totalPlays,
            monthPlays = selfEntry.monthPlays,
            monthKey = selfEntry.monthKey,
            topTracks = allRecap.topTracks.take(3),
            rankedTracks = LibraryStore.buildRankedTrackStats(library),
            topArtists = allRecap.topArtists.take(3),
            profileUpdatedAtMs = library.profile.profileUpdatedAtMs,
            nameUpdatedAtMs = library.profile.nameUpdatedAtMs,
            economy = library.profile.economy,
        )
    }

    fun openEntryProfile(entry: LeaderboardEntry) {
        viewingLikeCount = 0
        viewingLikedByMe = entry.userId in library.profile.economy.likedProfileIds
        if (entry.userId == selfEntry.userId) {
            viewingProfile = selfShowcase
            loadingProfile = false
            scope.launch {
                val (cnt, _) = SocialClient.fetchProfileLikes(entry.userId, session?.userId)
                viewingLikeCount = cnt
            }
            return
        }
        val cached = profileMap[entry.userId]
        viewingProfile = cached?.copy(
            totalSeconds = maxOf(cached.totalSeconds, entry.totalSeconds),
            monthSeconds = maxOf(cached.monthSeconds, entry.monthSeconds),
            totalPlays = maxOf(cached.totalPlays, entry.totalPlays),
        ) ?: PublicProfileShowcase(
            userId = entry.userId,
            friendCode = entry.friendCode,
            displayName = entry.displayName,
            avatarUrl = entry.avatarUrl,
            cardColorHex = entry.cardColorHex,
            avatarFrame = entry.avatarFrame,
            nameEffect = entry.nameEffect,
            nameFont = entry.nameFont,
            titleId = entry.titleId,
            totalSeconds = entry.totalSeconds,
            monthSeconds = entry.monthSeconds,
            totalPlays = entry.totalPlays,
            nowPlaying = entry.nowPlaying,
        )
        loadingProfile = true
        scope.launch {
            viewingProfile = SocialClient.fetchPublicProfile(userId = entry.userId, fallback = entry)
            val (cnt, liked) = SocialClient.fetchProfileLikes(entry.userId, session?.userId)
            viewingLikeCount = cnt
            viewingLikedByMe = liked || (entry.userId in library.profile.economy.likedProfileIds)
            loadingProfile = false
        }
    }

    fun reload(tab: LeaderboardTab = activeTab) {
        scope.launch {
            loading = true
            if (session != null) {
                if (cloudSyncedOnce) {
                    SocialClient.syncDirectoryEntry(session, selfEntry.displayName, selfEntry.avatarUrl)
                    SocialClient.syncListeningStats(
                        session = session,
                        displayName = selfEntry.displayName,
                        avatarUrl = selfEntry.avatarUrl,
                        totalSeconds = selfEntry.totalSeconds,
                        monthSeconds = selfEntry.monthSeconds,
                        totalPlays = selfEntry.totalPlays,
                        topArtist = selfEntry.topArtist,
                    )
                    SocialClient.syncPublicProfileShowcase(session, selfShowcase)
                }
                friends = SocialClient.fetchFriends(session)
            }
            remoteRows = SocialClient.fetchListeningLeaderboard(tab, limit = 50)
            profileMap = SocialClient.fetchPublicProfileMap(limit = 150)
            loading = false
        }
    }

    LaunchedEffect(activeTab, session?.userId) { reload(activeTab) }

    val acceptedFriendIds = remember(friends) {
        friends.filter { it.status == "accepted" }.mapTo(HashSet()) { it.userId }
    }
    val enrichedRemote = remember(remoteRows, profileMap) {
        val curMonth = SocialClient.currentMonthKey()
        remoteRows.map { row ->
            val sc = profileMap[row.userId] ?: return@map row
            val scMonthPlays = if (sc.monthKey == curMonth && row.monthKey == curMonth && row.monthSeconds > 0L) sc.monthPlays else 0
            row.copy(
                monthPlays = maxOf(row.monthPlays, scMonthPlays),
                avatarFrame = sc.avatarFrame,
                nameEffect = sc.nameEffect,
                nameFont = sc.nameFont,
                profileCardEffect = sc.profileCardEffect,
                titleId = sc.titleId,
                cardColorHex = sc.cardColorHex,
                nowPlaying = sc.nowPlaying,
            )
        }
    }
    val ranked = remember(enrichedRemote, selfEntry, activeTab, acceptedFriendIds) {
        SocialClient.mergeAndRankLeaderboard(
            remote = enrichedRemote,
            selfEntry = selfEntry,
            tab = activeTab,
            acceptedFriendIds = acceptedFriendIds,
        )
    }
    val myRankIdx = remember(ranked, selfEntry.userId) {
        ranked.indexOfFirst { it.userId == selfEntry.userId }
    }

    fun metricSeconds(entry: LeaderboardEntry): Long =
        if (activeTab == LeaderboardTab.MONTH) entry.monthSeconds else entry.totalSeconds

    fun metricPlays(entry: LeaderboardEntry): Int =
        if (activeTab == LeaderboardTab.MONTH) entry.monthPlays else entry.totalPlays

    viewingProfile?.let { sc ->
        val isMe = sc.userId == selfEntry.userId
        val isFriend = sc.userId in acceptedFriendIds
        PublicProfileDialog(
            showcase = sc,
            loading = loadingProfile,
            isMe = isMe,
            isFriend = isFriend,
            canSocialAction = session != null,
            likeCount = viewingLikeCount,
            isProfileLiked = viewingLikedByMe,
            onLikeProfile = if (session != null && !isMe && !viewingLikedByMe) {
                {
                    viewingLikedByMe = true
                    viewingLikeCount += 1
                    onLikeProfile(sc.userId)
                    scope.launch {
                        SocialClient.likeUserProfile(session, sc.userId, selfEntry.displayName)
                    }
                }
            } else null,
            onDismiss = { viewingProfile = null },
            onPlayTrack = { t, list ->
                viewingProfile = null
                onPlayTracks(t, list)
            },
            onAddFriend = if (session != null && !isMe && !isFriend) {
                {
                    scope.launch {
                        val res = SocialClient.sendFriendRequest(session, sc.userId)
                        actionMsg = res.getOrElse { it.message }
                        friends = SocialClient.fetchFriends(session)
                    }
                }
            } else null,
            onOpenChat = if (session != null && !isMe) {
                {
                    viewingProfile = null
                    onOpenChatWith(
                        FriendEntry(
                            userId = sc.userId,
                            friendCode = sc.friendCode,
                            displayName = sc.displayName,
                            avatarUrl = sc.avatarUrl,
                            status = if (isFriend) "accepted" else "pending",
                            incoming = false,
                        )
                    )
                }
            } else null,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                }
                val lang = LocalAppLanguage.current
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("Bảng xếp hạng nghe nhạc", "Listening Leaderboard"), color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(tr("Chạm vào bất kỳ thành viên nào để xem hồ sơ & Top 3 nhạc", "Tap any member to inspect their profile card & Top 3 music"), color = OledColors.TextSecondary, fontSize = 11.sp)
                }
                IconButton(onClick = { reload(activeTab) }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = tr("Làm mới", "Refresh"), tint = OledColors.Accent)
                }
            }

            // 3 tab: Tháng này · Tất cả · Bạn bè
            val lbLang = LocalAppLanguage.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LeaderboardTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label(lbLang),
                            color = if (selected) Color.Black else OledColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Thẻ thứ hạng cá nhân nổi bật
                item(key = "my_rank_card") {
                    val mySec = metricSeconds(selfEntry)
                    val rankLabel = if (myRankIdx >= 0) "#${myRankIdx + 1}" else "—"
                    val myTitle = ProfileTitle.byId(selfEntry.titleId)
                    val chaseText = if (myRankIdx > 0) {
                        val aboveSec = metricSeconds(ranked[myRankIdx - 1])
                        val diffSec = (aboveSec - mySec).coerceAtLeast(60L)
                        tr("Còn ${formatListenTotal(diffSec.toInt(), lbLang)} nữa để vượt hạng #$myRankIdx", "${formatListenTotal(diffSec.toInt(), lbLang)} more to pass #$myRankIdx")
                    } else if (myRankIdx == 0 && ranked.size > 1) {
                        tr("Bạn đang dẫn đầu bảng xếp hạng!", "You are #1 on the leaderboard!")
                    } else if (session == null) {
                        tr("Đăng nhập Google để ghi danh lên BXH cộng đồng", "Sign in with Google to join the community leaderboard")
                    } else {
                        tr("Tiếp tục nghe nhạc để nâng cao thứ hạng của bạn", "Keep listening to climb higher!")
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(selfEntry.cardColorHex), Color(0xFF101722))
                                )
                            )
                            .border(1.dp, OledColors.Accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .clickable { openEntryProfile(selfEntry) },
                    ) {
                        ProfileCardEffectOverlay(effect = selfEntry.profileCardEffect, modifier = Modifier.matchParentSize())
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OledColors.Accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(rankLabel, color = OledColors.Accent, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                StyledProfileName(
                                    text = "${selfEntry.displayName} (${tr("Bạn", "You")})",
                                    effect = selfEntry.nameEffect,
                                    fontSize = 15.sp,
                                    font = selfEntry.nameFont,
                                )
                                if (myTitle != null) {
                                    ProfileTitleBadge(title = myTitle, compact = true)
                                }
                                Text(chaseText, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatListenTotal(mySec.toInt(), lbLang), color = OledColors.Accent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${metricPlays(selfEntry)} ${tr("lượt", "plays")}", color = OledColors.TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }

                if (!actionMsg.isNullOrBlank()) {
                    item(key = "lb_msg") {
                        Text(actionMsg!!, color = OledColors.Accent, fontSize = 12.sp)
                    }
                }

                if (loading) {
                    item(key = "lb_loading") {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.5.dp)
                        }
                    }
                } else {
                    // Bục vinh danh Top 3 (Huy chương Vàng · Bạc · Đồng + Khung AVT + Hiệu ứng tên + Danh hiệu)
                    if (ranked.isNotEmpty()) {
                        item(key = "lb_podium") {
                            val first = ranked.getOrNull(0)
                            val second = ranked.getOrNull(1)
                            val third = ranked.getOrNull(2)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 22.dp, elevated = true)
                                    .padding(horizontal = 10.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                LeaderboardPodiumSlot(
                                    entry = second,
                                    rank = 2,
                                    medalColor = Color(0xFFD0D7E2),
                                    seconds = second?.let { metricSeconds(it) } ?: 0L,
                                    elevated = false,
                                    onClick = { second?.let { openEntryProfile(it) } },
                                    modifier = Modifier.weight(1f),
                                )
                                LeaderboardPodiumSlot(
                                    entry = first,
                                    rank = 1,
                                    medalColor = Color(0xFFFFD54F),
                                    seconds = first?.let { metricSeconds(it) } ?: 0L,
                                    elevated = true,
                                    onClick = { first?.let { openEntryProfile(it) } },
                                    modifier = Modifier.weight(1.15f),
                                )
                                LeaderboardPodiumSlot(
                                    entry = third,
                                    rank = 3,
                                    medalColor = Color(0xFFE09F67),
                                    seconds = third?.let { metricSeconds(it) } ?: 0L,
                                    elevated = false,
                                    onClick = { third?.let { openEntryProfile(it) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    if (activeTab == LeaderboardTab.FRIENDS && ranked.size <= 1) {
                        item(key = "lb_fr_hint") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 16.dp)
                                    .clickable(onClick = onOpenFriends)
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Kết bạn thêm để đua thời lượng nghe nhạc cùng bạn bè →",
                                    color = OledColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    // Danh sách xếp hạng đầy đủ (hiển thị Khung AVT + Hiệu ứng tên + Danh hiệu, chạm để xem hồ sơ)
                    itemsIndexed(ranked, key = { _, e -> "lb:${activeTab.name}:${e.userId}" }) { idx, entry ->
                        val isMe = entry.userId == selfEntry.userId
                        val isFriend = entry.userId in acceptedFriendIds
                        val entryTitle = ProfileTitle.byId(entry.titleId)
                        val medalTint = when (idx) {
                            0 -> Color(0xFFFFD54F)
                            1 -> Color(0xFFD0D7E2)
                            2 -> Color(0xFFE09F67)
                            else -> OledColors.TextSecondary
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSurface(cornerRadius = 16.dp, elevated = isMe)
                                .then(
                                    if (isMe) Modifier.border(1.dp, OledColors.Accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                    else Modifier
                                )
                                .clickable { openEntryProfile(entry) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                color = medalTint,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.width(34.dp),
                            )
                            AvatarCircle(
                                avatarPath = entry.avatarUrl,
                                name = entry.displayName,
                                size = 44.dp,
                                frame = entry.avatarFrame,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                StyledProfileName(
                                    text = if (isMe) "${entry.displayName} (${tr("Bạn", "You")})" else entry.displayName,
                                    effect = entry.nameEffect,
                                    fontSize = 14.sp,
                                    font = entry.nameFont,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (entryTitle != null) {
                                    ProfileTitleBadge(title = entryTitle, compact = true)
                                }
                                val liveNow = entry.nowPlaying?.takeIf { it.isLive() }
                                if (liveNow != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TecyIcon(TecyGlyph.HEADPHONES, size = 13.dp)
                                        Text(
                                            text = "${tr("Đang nghe", "Listening")}: ${liveNow.title}",
                                            color = OledColors.Accent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    val rowSec = metricSeconds(entry)
                                    val rowPlays = metricPlays(entry)
                                    val sub = if (entry.totalSeconds == 0L && entry.totalPlays == 0) {
                                        tr("Chưa đồng bộ thời lượng", "Not synced yet")
                                    } else {
                                        buildString {
                                            append("$rowPlays ${tr("lượt", "plays")}")
                                            if (rowSec > 0L && !entry.topArtist.isNullOrBlank()) append(" · ${entry.topArtist}")
                                        }
                                    }
                                    Text(sub, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val sec = metricSeconds(entry)
                                Text(
                                    text = if (sec == 0L && metricPlays(entry) == 0 && entry.totalPlays == 0) "—" else formatListenTotal(sec.toInt(), lbLang),
                                    color = if (idx < 3 || isMe) OledColors.Accent else OledColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (session != null && !isMe && !isFriend) {
                                    Text(
                                        text = tr("+ Kết bạn", "+ Add"),
                                        color = OledColors.Accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                scope.launch {
                                                    val res = SocialClient.sendFriendRequest(session, entry.userId)
                                                    actionMsg = res.getOrElse { it.message }
                                                    friends = SocialClient.fetchFriends(session)
                                                }
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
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

@Composable
private fun LeaderboardPodiumSlot(
    entry: LeaderboardEntry?,
    rank: Int,
    medalColor: Color,
    seconds: Long,
    elevated: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = ProfileTitle.byId(entry?.titleId)
    val pedestalHeight = when (rank) {
        1 -> 54.dp
        2 -> 38.dp
        else -> 28.dp
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = entry != null, onClick = onClick)
            .padding(top = if (elevated) 0.dp else 14.dp, start = 2.dp, end = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (elevated) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = medalColor, modifier = Modifier.size(22.dp))
        }
        val podiumHasFrame = entry?.avatarFrame != null && entry.avatarFrame != AvatarFrame.NONE
        Box(
            modifier = Modifier
                .let { m ->
                    if (!podiumHasFrame) {
                        m.clip(CircleShape)
                            .background(
                                if (elevated) Brush.radialGradient(listOf(medalColor.copy(alpha = 0.25f), Color.Transparent))
                                else Brush.radialGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .border(2.dp, medalColor.copy(alpha = if (entry != null) 0.85f else 0.2f), CircleShape)
                            .padding(2.dp)
                    } else {
                        m
                    }
                },
        ) {
            AvatarCircle(
                avatarPath = entry?.avatarUrl,
                name = entry?.displayName ?: "?",
                size = if (elevated) 68.dp else 54.dp,
                frame = entry?.avatarFrame ?: AvatarFrame.NONE,
            )
        }
        if (entry != null) {
            StyledProfileName(
                text = entry.displayName,
                effect = entry.nameEffect,
                fontSize = if (elevated) 13.sp else 12.sp,
                font = entry.nameFont,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                text = tr("Trống", "Empty"),
                color = OledColors.TextSecondary,
                fontSize = if (elevated) 13.sp else 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
        if (title != null) {
            ProfileTitleBadge(title = title, compact = true)
        }
        // Bục kính 3D bậc thang theo hạng 1 / 2 / 3
        val podLang = LocalAppLanguage.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(Brush.verticalGradient(listOf(medalColor.copy(alpha = 0.28f), medalColor.copy(alpha = 0.06f))))
                .border(1.dp, medalColor.copy(alpha = 0.45f), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 8.dp, bottomEnd = 8.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("#$rank", color = medalColor, fontSize = if (elevated) 15.sp else 12.5.sp, fontWeight = FontWeight.Black)
            Text(
                text = if (entry != null) formatListenTotal(seconds.toInt(), podLang) else "—",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Hộp thoại chọn luồng phát âm thanh chất lượng cao & đo ping CDN thực tế (ms).
 * Tự đo ping khi mở, xếp luồng xịn ping thấp nhất lên đầu và hỗ trợ đổi nóng không reset bài.
 */
@Composable
fun StreamSelectorDialog(
    currentMode: StreamSourceMode,
    probes: List<StreamRouteProbe>,
    isProbing: Boolean,
    onSelectMode: (StreamSourceMode) -> Unit,
    onRunProbe: (autoApplyFastest: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    LaunchedEffect(Unit) {
        if (probes.isEmpty() && !isProbing) onRunProbe(false)
    }
    val probeByMode = remember(probes) { probes.associateBy { it.mode } }
    val fastestMode = remember(probes) {
        probes.firstOrNull { it.reachable && it.pingMs != null }?.mode
    }
    val orderedConcrete = remember(probes) {
        val base = listOf(
            StreamSourceMode.OPUS_HQ,
            StreamSourceMode.AAC_STUDIO,
            StreamSourceMode.ANDROID_DIRECT,
            StreamSourceMode.HLS_ADAPTIVE,
        )
        if (probes.isEmpty()) base
        else base.sortedBy { m ->
            val p = probeByMode[m]
            if (p == null || !p.reachable || p.pingMs == null) Int.MAX_VALUE
            else (p.pingMs - (p.bitrateKbps.coerceIn(0, 256) * 0.28)).toInt()
        }
    }
    val displayList = listOf(StreamSourceMode.AUTO_FASTEST) + orderedConcrete

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF101014))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TecyIcon(TecyGlyph.SIGNAL, size = 18.dp)
                    Column {
                        Text(
                            tr("Chọn luồng nghe", "Audio Stream"),
                            color = OledColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            tr("Đo ping thực tế tới CDN & ưu tiên luồng xịn", "Live CDN ping & quality selector"),
                            color = OledColors.TextSecondary,
                            fontSize = 11.5.sp,
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Đóng", "Close"), tint = OledColors.TextSecondary, modifier = Modifier.size(18.dp))
                }
            }

            // Thanh hành động nhanh: Đo ping lại + Chọn nhanh luồng xịn ping thấp nhất
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(enabled = !isProbing) { onRunProbe(false) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isProbing) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CircularProgressIndicator(color = OledColors.TextPrimary, strokeWidth = 1.8.dp, modifier = Modifier.size(13.dp))
                            Text(tr("Đang đo ping...", "Pinging..."), color = OledColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Text(tr("Đo ping lại", "Re-test Ping"), color = OledColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OledColors.TextPrimary)
                        .clickable(enabled = !isProbing) { onRunProbe(true) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        tr("Chọn ping thấp nhất", "Pick Lowest Ping"),
                        color = Color(0xFF0A0A0C),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                displayList.forEach { mode ->
                    val selected = mode == currentMode
                    val probe = if (mode == StreamSourceMode.AUTO_FASTEST) {
                        fastestMode?.let { probeByMode[it] }
                    } else {
                        probeByMode[mode]
                    }
                    val isFastest = mode != StreamSourceMode.AUTO_FASTEST && mode == fastestMode
                    val pingMs = probe?.pingMs
                    val pingText = when {
                        isProbing && probe == null -> "..."
                        probe == null -> "—"
                        !probe.reachable || pingMs == null -> tr("Chặn", "N/A")
                        else -> "${pingMs} ms"
                    }
                    val pingColor = when {
                        pingMs == null -> OledColors.TextSecondary
                        pingMs <= 80 -> Color(0xFF4ADE80)
                        pingMs <= 180 -> Color(0xFFFBBF24)
                        else -> Color(0xFFF87171)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Color.White.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.04f))
                            .border(
                                width = 1.dp,
                                color = if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable {
                                onSelectMode(mode)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = mode.label(lang),
                                    color = OledColors.TextPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isFastest) {
                                    Text(
                                        text = tr("Nhanh nhất", "Fastest"),
                                        color = Color(0xFF0A0A0C),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(OledColors.TextPrimary)
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (probe != null && probe.reachable && probe.bitrateKbps > 0) {
                                    "${probe.codec} ${probe.bitrateKbps}kbps · ${mode.desc(lang)}"
                                } else {
                                    mode.desc(lang)
                                },
                                color = OledColors.TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = pingText,
                                color = pingColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.TextPrimary, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
