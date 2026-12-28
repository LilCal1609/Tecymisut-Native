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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.requiredSize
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
import androidx.compose.material.icons.rounded.AccountCircle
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
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate as drawRotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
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
import com.tecymisut.player.R
import com.tecymisut.player.data.CloudUiState
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.PinVerifyResult
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SyncStatus
import com.tecymisut.player.data.UpdateUiState
import com.tecymisut.player.data.YouTubeSyncState
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticRarity
import com.tecymisut.player.model.GENRE_LIST
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.NameVfxStyle
import com.tecymisut.player.model.NowPlayingStatus
import com.tecymisut.player.model.PROFILE_CARD_PALETTE
import com.tecymisut.player.model.ProfileBanner
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.QuestEngine
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.RecapSummary
import com.tecymisut.player.model.TitleCategory
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackMasteryTier
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.XmasEventEngine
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

/** Vẽ 1 lưỡi lửa/khói năng lượng thuôn nhọn bốc lên mượt (chỉ phần lửa động, giữ khung cố định). */
private fun DrawScope.drawFlameWisp(cx: Float, cy: Float, width: Float, height: Float, outerColor: Color, coreColor: Color) {
    val outer = Path().apply {
        moveTo(cx, cy - height)
        cubicTo(cx + width * 0.85f, cy - height * 0.35f, cx + width * 0.75f, cy + height * 0.35f, cx, cy + height * 0.55f)
        cubicTo(cx - width * 0.75f, cy + height * 0.35f, cx - width * 0.85f, cy - height * 0.35f, cx, cy - height)
        close()
    }
    drawPath(outer, color = outerColor)
    val inner = Path().apply {
        moveTo(cx, cy - height * 0.58f)
        cubicTo(cx + width * 0.42f, cy - height * 0.12f, cx + width * 0.36f, cy + height * 0.25f, cx, cy + height * 0.36f)
        cubicTo(cx - width * 0.36f, cy + height * 0.25f, cx - width * 0.42f, cy - height * 0.12f, cx, cy - height * 0.58f)
        close()
    }
    drawPath(inner, color = coreColor)
}

private fun AvatarFrame.artworkResId(): Int? = when (this) {
    AvatarFrame.HADES_FLAME -> R.drawable.frame_hades_flame
    AvatarFrame.HELLFIRE_VORTEX -> R.drawable.frame_hellfire_vortex
    AvatarFrame.MOONLIGHT_CLOUD -> R.drawable.frame_moonlight_cloud
    AvatarFrame.SHARK_FANG -> R.drawable.frame_shark_fang
    AvatarFrame.FROST_KITSUNE -> R.drawable.frame_frost_kitsune
    AvatarFrame.INK_ECLIPSE -> R.drawable.frame_ink_eclipse
    AvatarFrame.CHRONO_MASTER -> R.drawable.frame_chrono_master
    AvatarFrame.SOUL_SYMPHONY -> R.drawable.frame_soul_symphony
    AvatarFrame.ARCANE_MAESTRO -> R.drawable.frame_arcane_maestro
    // 3 Combo frames + 7 Title-exclusive frames
    AvatarFrame.SAKURA_SHRINE -> R.drawable.frame_sakura_shrine
    AvatarFrame.THUNDER_GOD -> R.drawable.frame_thunder_god
    AvatarFrame.ABYSSAL_DEMON -> R.drawable.frame_abyssal_demon
    AvatarFrame.PHANTOM_REAPER -> R.drawable.frame_phantom_reaper
    AvatarFrame.SOLAR_PHOENIX -> R.drawable.frame_solar_phoenix
    AvatarFrame.CRYSTAL_PRISM -> R.drawable.frame_crystal_prism
    AvatarFrame.COSMIC_NEBULA -> R.drawable.frame_cosmic_nebula
    AvatarFrame.ROYAL_DRAGON -> R.drawable.frame_royal_dragon
    AvatarFrame.BLOOD_MOON -> R.drawable.frame_blood_moon
    AvatarFrame.CYBER_MECHA -> R.drawable.frame_cyber_mecha
    AvatarFrame.ETERNAL_SOVEREIGN -> R.drawable.frame_supreme_core
    // 25 Khung AVT AAA VFX mới
    AvatarFrame.FROST_WYRM -> R.drawable.frame_v2_01_frost_wyrm
    AvatarFrame.NEON_NEKO -> R.drawable.frame_v2_02_neon_neko
    AvatarFrame.RONIN_BLADE -> R.drawable.frame_v2_03_ronin_blade
    AvatarFrame.LOTUS_LANTERN -> R.drawable.frame_v2_04_lotus_lantern
    AvatarFrame.BUTTERFLY_FAIRY -> R.drawable.frame_v2_05_butterfly_fairy
    AvatarFrame.VINYL_DJ -> R.drawable.frame_v2_06_vinyl_dj
    AvatarFrame.VAMPIRE_ROSE -> R.drawable.frame_v2_07_vampire_rose
    AvatarFrame.STEAMPUNK_GEAR -> R.drawable.frame_v2_08_steampunk_gear
    AvatarFrame.OCEAN_KOI -> R.drawable.frame_v2_09_ocean_koi
    AvatarFrame.GALAXY_ASTRO -> R.drawable.frame_v2_10_galaxy_astro
    AvatarFrame.EMERALD_ELF -> R.drawable.frame_v2_11_emerald_elf
    AvatarFrame.VALKYRIE_WING -> R.drawable.frame_v2_12_valkyrie_wing
    AvatarFrame.SYNTHWAVE_80S -> R.drawable.frame_v2_13_synthwave_80s
    AvatarFrame.PHARAOH_SUN -> R.drawable.frame_v2_14_pharaoh_sun
    AvatarFrame.PIXEL_ARCADE -> R.drawable.frame_v2_15_pixel_arcade
    AvatarFrame.ANGEL_SERAPH -> R.drawable.frame_v2_16_angel_seraph
    AvatarFrame.TOXIC_BIO -> R.drawable.frame_v2_17_toxic_bio
    AvatarFrame.TAROT_MYSTIC -> R.drawable.frame_v2_18_tarot_mystic
    AvatarFrame.CORAL_MERMAID -> R.drawable.frame_v2_19_coral_mermaid
    AvatarFrame.MAGMA_TITAN -> R.drawable.frame_v2_20_magma_titan
    AvatarFrame.CHERRY_SODA -> R.drawable.frame_v2_21_cherry_soda
    AvatarFrame.SHADOW_NINJA -> R.drawable.frame_v2_22_shadow_ninja
    AvatarFrame.AMETHYST_GEODE -> R.drawable.frame_v2_23_amethyst_geode
    AvatarFrame.MECHA_WING_ZERO -> R.drawable.frame_v2_24_mecha_wing_zero
    AvatarFrame.CELESTIAL_ECLIPSE -> R.drawable.frame_v2_25_celestial_eclipse
    else -> null
}

private fun AvatarFrame.innerAvatarScale(): Float = when (this) {
    AvatarFrame.SHARK_FANG -> 0.62f
    AvatarFrame.INK_ECLIPSE, AvatarFrame.CHRONO_MASTER -> 0.58f
    AvatarFrame.ARCANE_MAESTRO -> 0.54f
    AvatarFrame.THUNDER_GOD, AvatarFrame.ROYAL_DRAGON -> 0.58f
    AvatarFrame.ETERNAL_SOVEREIGN -> 0.66f
    AvatarFrame.HADES_FLAME, AvatarFrame.HELLFIRE_VORTEX, AvatarFrame.MOONLIGHT_CLOUD,
    AvatarFrame.FROST_KITSUNE, AvatarFrame.SOUL_SYMPHONY,
    AvatarFrame.SAKURA_SHRINE, AvatarFrame.ABYSSAL_DEMON, AvatarFrame.PHANTOM_REAPER,
    AvatarFrame.SOLAR_PHOENIX, AvatarFrame.CRYSTAL_PRISM, AvatarFrame.COSMIC_NEBULA,
    AvatarFrame.BLOOD_MOON, AvatarFrame.CYBER_MECHA -> 0.64f
    AvatarFrame.FROST_WYRM, AvatarFrame.NEON_NEKO, AvatarFrame.RONIN_BLADE,
    AvatarFrame.LOTUS_LANTERN, AvatarFrame.BUTTERFLY_FAIRY, AvatarFrame.VINYL_DJ,
    AvatarFrame.VAMPIRE_ROSE, AvatarFrame.STEAMPUNK_GEAR, AvatarFrame.OCEAN_KOI,
    AvatarFrame.GALAXY_ASTRO, AvatarFrame.EMERALD_ELF, AvatarFrame.VALKYRIE_WING,
    AvatarFrame.SYNTHWAVE_80S, AvatarFrame.PHARAOH_SUN, AvatarFrame.PIXEL_ARCADE,
    AvatarFrame.ANGEL_SERAPH, AvatarFrame.TOXIC_BIO, AvatarFrame.TAROT_MYSTIC,
    AvatarFrame.CORAL_MERMAID, AvatarFrame.MAGMA_TITAN, AvatarFrame.CHERRY_SODA,
    AvatarFrame.SHADOW_NINJA, AvatarFrame.AMETHYST_GEODE, AvatarFrame.MECHA_WING_ZERO,
    AvatarFrame.CELESTIAL_ECLIPSE -> 0.65f
    else -> when {
        isPeak -> 0.629f
        lottieAsset != null -> 0.66f
        else -> 0.80f
    }
}

@Composable
fun AvatarCircle(
    avatarPath: String?,
    name: String,
    size: Dp,
    onClick: (() -> Unit)? = null,
    showCameraBadge: Boolean = false,
    frame: AvatarFrame = AvatarFrame.NONE,
    secretLocked: Boolean = false,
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
    val artRes = remember(frame) { frame.artworkResId() }
    val ringPad = when {
        !hasFrame -> 0.dp
        artRes != null || frame.lottieAsset != null || frame.isPeak -> size * ((1f - frame.innerAvatarScale()) / 2f)
        else -> (size * 0.115f).coerceIn(4.dp, 10.dp)
    }

    // Chu kỳ phase [0..1) tuyến tính — MỌI góc quay dùng bội SỐ NGUYÊN của 360° & MỌI hạt dùng sin(t*PI) nên lặp 100% liền mạch không bao giờ giật reset!
    val phase = if (hasFrame && frame.animated && !lowSpec) {
        val inf = rememberInfiniteTransition(label = "avatarFrameAnim")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (frame) {
                        AvatarFrame.HELLFIRE_VORTEX -> 5200
                        AvatarFrame.HADES_FLAME, AvatarFrame.ABYSSAL_DEMON, AvatarFrame.PHANTOM_REAPER -> 3400
                        AvatarFrame.INK_ECLIPSE -> 6400
                        AvatarFrame.SOUL_SYMPHONY -> 7600
                        AvatarFrame.SHARK_FANG -> 2600
                        AvatarFrame.ARCANE_MAESTRO -> 12000
                        AvatarFrame.CHRONO_MASTER -> 8400
                        AvatarFrame.THUNDER_GOD, AvatarFrame.CYBER_MECHA, AvatarFrame.PEAK_ABYSSAL_VOLT -> 4200
                        AvatarFrame.COSMIC_NEBULA -> 9000
                        else -> if (frame.isPeak) 5200 else 5400
                    },
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "avatarFramePhase",
        ).value
    } else 0f

    val angle = phase * 360f
    val twoPi = 2f * PI.toFloat()
    val wave = sin(phase * twoPi)
    val pulse = 0.5f + 0.5f * wave
    val fastPulse = 0.5f + 0.5f * sin(phase * 4f * PI.toFloat())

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
                val isAaaAura = frame.hasAaaBadge()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            baseColors.first().copy(alpha = (if (isAaaAura) 0.44f else 0.30f) + (if (isAaaAura) 0.22f else 0.16f) * pulse),
                            baseColors.getOrElse(1) { baseColors.first() }.copy(alpha = if (isAaaAura) 0.18f else 0.0f),
                            Color.Transparent,
                        ),
                        center = c,
                        radius = dim * (if (isAaaAura) 0.66f else 0.56f),
                    ),
                    radius = dim * (if (isAaaAura) 0.66f else 0.56f),
                    center = c,
                )
                if (artRes == null && frame.lottieAsset == null && !frame.isPeak) {
                    val sw = (dim * 0.068f).coerceIn(3.5f, 10f)
                    val r = (dim - sw * 1.4f) / 2f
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
        }

        // Lớp sau 3D Z-Depth cho 10 khung PEAK (cánh/sừng/trăng/bánh răng nằm SAU ảnh đại diện)
        if (frame.isPeak) {
            PeakFrameBackLayer(
                frame = frame,
                phase = phase,
                lowSpec = lowSpec,
                modifier = Modifier.requiredSize(size * 1.48f),
            )
        }

        // Ảnh đại diện tròn ở giữa (căn khít đúng lỗ tròn của từng khung)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ringPad)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1B3A30), Color(0xFF141824)))
                )
                .border(
                    width = if (hasFrame) 1.dp else 1.5.dp,
                    color = if (hasFrame) Color.Black.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (frame == AvatarFrame.ETERNAL_SOVEREIGN && secretLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B0816)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "???",
                        color = Color(0xFFD8B4FE),
                        fontSize = (size.value * 0.25f).sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            } else if (avatarData != null) {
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
                    fontSize = (size.value * (if (artRes != null) 0.28f else 0.36f)).sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        // Khung Tối Thượng 10.000 giờ: lồi tự do ngoài vòng tròn + 2 cánh vỗ 3D 60fps + vòng thiên thần xoay trên vương miện + sấm sét!
        if (frame == AvatarFrame.ETERNAL_SOVEREIGN) {
            val supremeSize = size * 1.48f
            if (secretLocked) {
                Image(
                    painter = painterResource(id = R.drawable.frame_supreme_locked),
                    contentDescription = "???",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.requiredSize(size * 1.18f),
                )
            } else {
                val flapWave = if (!lowSpec) wave else 0f
                val flapPulse = if (!lowSpec) pulse else 0f
                // Cánh trái vỗ nhịp 3D từ khớp vai
                Image(
                    painter = painterResource(id = R.drawable.frame_supreme_wing_left),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .requiredSize(supremeSize)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.38f, 0.50f)
                            rotationZ = -7.5f * flapWave
                            scaleX = 1f - 0.10f * flapPulse
                        },
                )
                // Cánh phải vỗ nhịp 3D đối xứng từ khớp vai
                Image(
                    painter = painterResource(id = R.drawable.frame_supreme_wing_right),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .requiredSize(supremeSize)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.62f, 0.50f)
                            rotationZ = 7.5f * flapWave
                            scaleX = 1f - 0.10f * flapPulse
                        },
                )
                // Lõi giáp vương miện & ấn Vô Cực đứng yên sắc nét quanh avatar
                Image(
                    painter = painterResource(id = R.drawable.frame_supreme_core),
                    contentDescription = frame.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.requiredSize(supremeSize),
                )
                // Lớp VFX lồi ra ngoài: Vòng tròn thiên thần xoay 3D trên vương miện + Sấm sét chuyển động + Ánh kim cương & Vô Cực
                ComposeCanvas(modifier = Modifier.requiredSize(supremeSize)) {
                    val dim = this.size.minDimension
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val ringR = dim * 0.305f
                    val sw = (dim * 0.036f).coerceIn(2.4f, 6.5f)

                    // 1) Vòng tròn thiên thần (Angel Halo) xoay 3D ngay phía trên vương miện!
                    val haloY = cy - dim * 0.348f
                    val haloRx = dim * 0.185f
                    val haloRy = dim * 0.044f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.28f + 0.18f * pulse), Color.Transparent),
                            center = Offset(cx, haloY),
                            radius = haloRx * 1.4f,
                        ),
                        topLeft = Offset(cx - haloRx * 1.4f, haloY - haloRy * 3.0f),
                        size = Size(haloRx * 2.8f, haloRy * 6.0f),
                    )
                    drawOval(
                        color = Color(0xFFFFD54F).copy(alpha = 0.90f),
                        topLeft = Offset(cx - haloRx, haloY - haloRy),
                        size = Size(haloRx * 2f, haloRy * 2f),
                        style = Stroke(width = sw * 0.65f),
                    )
                    drawOval(
                        color = Color(0xFFFFFFF0).copy(alpha = 0.95f),
                        topLeft = Offset(cx - haloRx, haloY - haloRy),
                        size = Size(haloRx * 2f, haloRy * 2f),
                        style = Stroke(width = sw * 0.24f),
                    )
                    // Các hạt ngọc & tia sao xoay 360° quanh quỹ đạo elip 3D của vòng thiên thần (liền mạch tuyệt đối!)
                    for (i in 0 until 6) {
                        val deg = angle + i * 60f
                        val rad = deg * PI / 180.0
                        val hx = cx + (haloRx * cos(rad)).toFloat()
                        val hy = haloY + (haloRy * sin(rad)).toFloat()
                        val depth = 0.65f + 0.35f * sin(rad).toFloat() // To sáng khi qua mặt trước, nhỏ dịu khi ra mặt sau
                        if (i % 2 == 0) {
                            drawFourPointStar(hx, hy, sw * 1.15f * depth, Color(0xFFFFF8DC).copy(alpha = depth))
                        } else {
                            drawCircle(color = Color(0xFF67E8F9).copy(alpha = depth), radius = sw * 0.34f * depth, center = Offset(hx, hy))
                        }
                    }

                    // 2) Tia sấm sét gãy khúc chuyển động quanh viền giáp & hai bên cánh thiên thần
                    for (i in 0 until 6) {
                        val t = ((phase + i / 6f) % 1f)
                        val flash = (sin(t * PI.toFloat()) * sin(t * PI.toFloat())).coerceIn(0f, 1f)
                        val baseDeg = angle + i * 60f
                        val r0 = baseDeg * PI / 180.0
                        val r1 = (baseDeg + 12.0) * PI / 180.0
                        val r2 = (baseDeg + 24.0) * PI / 180.0
                        val r3 = (baseDeg + 35.0) * PI / 180.0
                        val p0 = Offset(cx + (ringR * 0.95f * cos(r0)).toFloat(), cy + (ringR * 0.95f * sin(r0)).toFloat())
                        val p1 = Offset(cx + (ringR * 1.24f * cos(r1)).toFloat(), cy + (ringR * 1.24f * sin(r1)).toFloat())
                        val p2 = Offset(cx + (ringR * 1.04f * cos(r2)).toFloat(), cy + (ringR * 1.04f * sin(r2)).toFloat())
                        val p3 = Offset(cx + (ringR * 1.28f * cos(r3)).toFloat(), cy + (ringR * 1.28f * sin(r3)).toFloat())
                        val col = when (i % 3) {
                            0 -> Color(0xFFFFE082)
                            1 -> Color(0xFF67E8F9)
                            else -> Color(0xFFD8B4FE)
                        }
                        drawLine(col.copy(alpha = flash * 0.92f), p0, p1, strokeWidth = sw * 0.44f, cap = StrokeCap.Round)
                        drawLine(col.copy(alpha = flash * 0.92f), p1, p2, strokeWidth = sw * 0.38f, cap = StrokeCap.Round)
                        drawLine(col.copy(alpha = flash * 0.85f), p2, p3, strokeWidth = sw * 0.32f, cap = StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = flash), p0, p1, strokeWidth = sw * 0.16f, cap = StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = flash), p1, p2, strokeWidth = sw * 0.16f, cap = StrokeCap.Round)
                    }

                    // 3) Kim cương đỉnh vương miện & ấn Vô Cực đáy phát xung đa sắc
                    val crownGem = Offset(cx, cy - dim * 0.278f)
                    drawFourPointStar(crownGem.x, crownGem.y, sw * (1.2f + 0.7f * fastPulse), Color(0xFFFFFFFF))
                    val infGem = Offset(cx, cy + dim * 0.285f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.35f + 0.50f * fastPulse), Color(0xFFFF6B9D).copy(alpha = 0.30f * pulse), Color.Transparent),
                            center = infGem,
                            radius = sw * 2.1f,
                        ),
                        radius = sw * 2.1f,
                        center = infGem,
                    )
                }
            }
        } else if (frame.isPeak) {
            PeakFrameFrontLayer(
                frame = frame,
                phase = phase,
                lowSpec = lowSpec,
                modifier = Modifier.requiredSize(size * 1.48f),
            )
        } else if (frame.lottieAsset != null) {
            LottieAvatarFrameOverlay(
                assetName = frame.lottieAsset,
                animate = !lowSpec,
                modifier = Modifier.requiredSize(size * 1.28f),
            )
        } else if (artRes != null && !lowSpec && frame.hasAaaRig()) {
            // 9 khung AVT chủ lực AAA: chuyển động bộ phận thật bằng native drawBitmapMesh (requiredSize 1.22x để lửa/cánh/hàm há bung tự do không cắt cạnh!)
            AaaRiggedFrameLayer(
                frame = frame,
                artRes = artRes,
                phase = phase,
                modifier = Modifier.requiredSize(size * 1.22f),
            )
        } else if (artRes != null) {
            // Khung nghệ thuật WebP tiêu chuẩn / máy cấu hình thấp
            Image(
                painter = painterResource(id = artRes),
                contentDescription = frame.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Lớp VFX hạt động 60fps liền mạch tuyệt đối (mọi hạt fade-in/out bằng sin(t*PI))
        if (hasFrame && !frame.isPeak && frame.lottieAsset == null && !(artRes != null && !lowSpec && frame.hasAaaRig())) {
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val dim = this.size.minDimension
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val r = dim * 0.44f
                val sw = (dim * 0.055f).coerceIn(2.6f, 7.5f)

                when (frame) {
                    // --- 6 KHUNG CŨ (GIỮ NGUYÊN HOẠ TIẾT, ĐÃ SỬA LIỀN MẠCH) ---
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
                        drawRotate(degrees = -angle) {
                            for (i in 0 until 4) {
                                val rad = (i * 90.0) * PI / 180.0
                                val px = cx + (r * 1.02f * cos(rad)).toFloat()
                                val py = cy + (r * 1.02f * sin(rad)).toFloat()
                                drawFourPointStar(px, py, sw * (0.85f + 0.35f * pulse), Color.White)
                            }
                        }
                    }

                    // --- CHỈ PHẦN NỔI BẬT CHUYỂN ĐỘNG 60FPS LIỀN MẠCH (KHUNG NỀN ĐỨNG YÊN VỮNG CHẮC NHƯ DISCORD NITRO) ---
                    AvatarFrame.HADES_FLAME -> {
                        // Chỉ mắt 3 đầu lâu nhấp nháy xanh u lam + lưỡi lửa & tàn lửa bốc lên dọc hai bên!
                        val glowAlpha = 0.35f + 0.60f * fastPulse
                        listOf(
                            Offset(cx, cy + r * 0.84f) to (sw * 1.75f),
                            Offset(cx - r * 0.52f, cy + r * 0.66f) to (sw * 1.2f),
                            Offset(cx + r * 0.52f, cy + r * 0.66f) to (sw * 1.2f),
                        ).forEach { (pt, rad) ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFE0F2FE).copy(alpha = glowAlpha), Color(0xFF22D3EE).copy(alpha = glowAlpha * 0.55f), Color.Transparent),
                                    center = pt,
                                    radius = rad,
                                ),
                                radius = rad,
                                center = pt,
                            )
                        }
                        for (i in 0 until 10) {
                            val side = if (i % 2 == 0) -1f else 1f
                            val lift = ((phase + i * 0.10f) % 1f)
                            val a = sin(lift * PI.toFloat()).coerceIn(0f, 1f)
                            val wobble = sin(lift * twoPi + i) * dim * 0.032f
                            val px = cx + side * r * (0.85f + 0.08f * sin(lift * PI.toFloat())) + wobble
                            val py = cy + r * 0.52f - lift * r * 1.48f
                            if (i % 2 == 0) {
                                drawFlameWisp(
                                    cx = px, cy = py,
                                    width = sw * (0.52f + 0.35f * a),
                                    height = sw * (1.25f + 0.75f * a),
                                    outerColor = Color(0xFF0EA5E9).copy(alpha = a * 0.82f),
                                    coreColor = Color(0xFFE0F2FE).copy(alpha = a * 0.95f),
                                )
                            } else {
                                drawCircle(
                                    color = Color(0xFF67E8F9).copy(alpha = a),
                                    radius = sw * (0.24f + 0.28f * a),
                                    center = Offset(px, py),
                                )
                            }
                        }
                    }

                    AvatarFrame.HELLFIRE_VORTEX -> {
                        // Khung đứng yên — chỉ dải plasma tím-hồng xoáy mượt quanh viền + tia lửa bay!
                        drawRotate(degrees = angle) {
                            for (i in 0 until 3) {
                                drawArc(
                                    color = if (i % 2 == 0) Color(0xFFFF2E93).copy(alpha = 0.78f) else Color(0xFFC084FC).copy(alpha = 0.75f),
                                    startAngle = i * 120f,
                                    sweepAngle = 56f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r * 0.96f, cy - r * 0.96f),
                                    size = Size(r * 1.92f, r * 1.92f),
                                    style = Stroke(width = sw * 0.52f, cap = StrokeCap.Round),
                                )
                            }
                        }
                        drawRotate(degrees = -angle) {
                            drawArc(
                                color = Color(0xFFFFD1E8).copy(alpha = 0.72f),
                                startAngle = 20f,
                                sweepAngle = 44f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.02f, cy - r * 1.02f),
                                size = Size(r * 2.04f, r * 2.04f),
                                style = Stroke(width = sw * 0.28f, cap = StrokeCap.Round),
                            )
                        }
                        for (i in 0 until 8) {
                            val t = ((phase + i * 0.125f) % 1f)
                            val deg = angle + i * 45f
                            val rad = deg * PI / 180.0
                            val spread = r * (0.90f + 0.20f * t)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            drawCircle(
                                color = (if (i % 2 == 0) Color(0xFFFFD1E8) else Color(0xFFFF2E93)).copy(alpha = a),
                                radius = sw * (0.26f + 0.28f * a),
                                center = Offset(cx + (spread * cos(rad)).toFloat(), cy + (spread * sin(rad)).toFloat()),
                            )
                        }
                    }

                    AvatarFrame.MOONLIGHT_CLOUD -> {
                        // Trăng & mây đứng yên — chỉ sao 4 cánh lấp lánh, hào quang trăng nhấp nháy & bụi sao trôi nhẹ
                        val moonPt = Offset(cx, cy - r * 0.88f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFF8FAFC).copy(alpha = 0.24f + 0.36f * pulse), Color.Transparent),
                                center = moonPt,
                                radius = sw * 2.2f,
                            ),
                            radius = sw * 2.2f,
                            center = moonPt,
                        )
                        val s1 = sw * (0.55f + 0.60f * pulse)
                        val s2 = sw * (0.55f + 0.60f * (1f - pulse))
                        drawFourPointStar(cx - r * 0.78f, cy - r * 0.62f, s1, Color.White)
                        drawFourPointStar(cx + r * 0.78f, cy - r * 0.56f, s2, Color(0xFFE0E7FF))
                        drawFourPointStar(cx, cy - r * 0.96f, s1 * 0.9f, Color(0xFFF8FAFC))
                        drawFourPointStar(cx - r * 0.82f, cy + r * 0.42f, s2 * 0.8f, Color(0xFFC4B5FD))
                        drawFourPointStar(cx + r * 0.82f, cy + r * 0.42f, s1 * 0.8f, Color.White)
                        for (i in 0 until 5) {
                            val t = ((phase + i * 0.2f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val px = cx - r * 0.85f + t * r * 1.7f
                            val py = cy + r * (0.35f + 0.45f * sin(i * 1.5f + t * twoPi))
                            drawCircle(color = Color(0xFFE0E7FF).copy(alpha = a * 0.85f), radius = sw * 0.22f, center = Offset(px, py))
                        }
                    }

                    AvatarFrame.SHARK_FANG -> {
                        // Hàm thép đứng yên — chỉ mắt đỏ ruby hai bên khớp hàm nháy mạnh & ánh thép lướt qua răng nanh!
                        val redAlpha = 0.35f + 0.65f * fastPulse
                        listOf(Offset(cx - r * 0.90f, cy), Offset(cx + r * 0.90f, cy)).forEach { pt ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFF3B5C).copy(alpha = redAlpha), Color(0xFFFF1744).copy(alpha = redAlpha * 0.45f), Color.Transparent),
                                    center = pt,
                                    radius = sw * 1.7f,
                                ),
                                radius = sw * 1.7f,
                                center = pt,
                            )
                        }
                        val glintT = (phase * 2f) % 1f
                        val glintA = sin(glintT * PI.toFloat()).coerceIn(0f, 1f)
                        val gx = cx - r * 0.68f + glintT * r * 1.36f
                        drawFourPointStar(gx, cy - r * 0.72f, sw * (0.75f * glintA), Color.White.copy(alpha = glintA))
                        drawFourPointStar(cx + r * 0.68f - glintT * r * 1.36f, cy + r * 0.72f, sw * (0.70f * glintA), Color(0xFFFF8A80).copy(alpha = glintA))
                    }

                    AvatarFrame.FROST_KITSUNE -> {
                        // Mặt nạ hồ ly & khung đứng yên — chỉ mắt linh hồ phát sáng lam + tinh thể băng rơi & vệt hàn khí!
                        val foxPt = Offset(cx + r * 0.66f, cy - r * 0.58f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF99F6E4).copy(alpha = 0.35f + 0.55f * fastPulse), Color(0xFF38F9FF).copy(alpha = 0.35f * pulse), Color.Transparent),
                                center = foxPt,
                                radius = sw * 2.2f,
                            ),
                            radius = sw * 2.2f,
                            center = foxPt,
                        )
                        drawFourPointStar(cx, cy + r * 0.90f, sw * (0.65f + 0.48f * fastPulse), Color(0xFFE0F2FE))
                        for (i in 0 until 7) {
                            val drift = ((phase + i / 7f) % 1f)
                            val a = sin(drift * PI.toFloat()).coerceIn(0f, 1f)
                            val px = cx + r * (-0.75f + (i / 6f) * 1.50f) + sin(drift * twoPi + i) * sw * 0.9f
                            val py = cy - r * 0.92f + drift * r * 1.84f
                            if (i % 2 == 0) {
                                drawFourPointStar(px, py, sw * (0.45f * a), Color(0xFFE0F2FE).copy(alpha = a))
                            } else {
                                drawCircle(color = Color(0xFF38F9FF).copy(alpha = a), radius = sw * (0.24f + 0.18f * a), center = Offset(px, py))
                            }
                        }
                    }

                    AvatarFrame.INK_ECLIPSE -> {
                        // Vòng mực đứng yên — chỉ vệt nhật thực lam-trắng quét quanh viền & sao xoay ngược chiều!
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFF67E8F9).copy(alpha = 0.85f),
                                startAngle = 0f,
                                sweepAngle = 64f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.96f, cy - r * 0.96f),
                                size = Size(r * 1.92f, r * 1.92f),
                                style = Stroke(width = sw * 0.36f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color.White.copy(alpha = 0.85f),
                                startAngle = 180f,
                                sweepAngle = 52f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.96f, cy - r * 0.96f),
                                size = Size(r * 1.92f, r * 1.92f),
                                style = Stroke(width = sw * 0.30f, cap = StrokeCap.Round),
                            )
                        }
                        drawRotate(degrees = -angle) {
                            drawFourPointStar(cx - r * 0.94f, cy - r * 0.15f, sw * (0.60f + 0.42f * pulse), Color.White)
                            drawFourPointStar(cx + r * 0.94f, cy + r * 0.15f, sw * (0.60f + 0.42f * (1f - pulse)), Color(0xFF67E8F9))
                        }
                    }

                    AvatarFrame.CHRONO_MASTER -> {
                        // Đồng hồ thiên văn đứng yên — chỉ vệt kim thời gian quét + đồng hồ cát sáng + sao quỹ đạo xoay!
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFFFFD54F).copy(alpha = 0.80f),
                                startAngle = -90f,
                                sweepAngle = 48f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.95f, cy - r * 0.95f),
                                size = Size(r * 1.90f, r * 1.90f),
                                style = Stroke(width = sw * 0.32f, cap = StrokeCap.Round),
                            )
                            drawFourPointStar(cx + r * 0.96f, cy, sw * 0.88f, Color(0xFFFFD54F))
                            drawFourPointStar(cx - r * 0.96f, cy, sw * 0.74f, Color(0xFF38BDF8))
                        }
                        val topPt = Offset(cx, cy - r * 0.88f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.32f + 0.52f * fastPulse), Color.Transparent),
                                center = topPt,
                                radius = sw * 1.75f,
                            ),
                            radius = sw * 1.75f,
                            center = topPt,
                        )
                    }

                    AvatarFrame.SOUL_SYMPHONY -> {
                        // Tinh vân đứng yên — chỉ 16 tia sóng nhạc equalizer nhảy theo nhịp & dải ánh sáng đa sắc xoay!
                        val bars = 16
                        for (i in 0 until bars) {
                            val rad = (i * (360.0 / bars) - angle) * PI / 180.0
                            val hWave = 0.42f + 0.58f * sin(phase * 4f * PI.toFloat() + i * (twoPi / 4f))
                            val inner = r * 0.91f
                            val outer = r * (0.99f + 0.13f * hWave)
                            val col = when (i % 4) {
                                0 -> Color(0xFF1ED760)
                                1 -> Color(0xFFFFD54F)
                                2 -> Color(0xFFFF4D6D)
                                else -> Color(0xFF38BDF8)
                            }
                            drawLine(
                                color = col.copy(alpha = 0.92f),
                                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                strokeWidth = sw * 0.40f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    AvatarFrame.ARCANE_MAESTRO -> {
                        // Ấn cổ ngữ đứng yên — chỉ vòng phép thuật phát sáng & 4 tia sao pha lê xoay mượt quanh viền!
                        drawRotate(degrees = angle) {
                            drawCircle(
                                color = Color(0xFFC084FC).copy(alpha = 0.52f + 0.25f * pulse),
                                radius = r * 0.98f,
                                style = Stroke(
                                    width = sw * 0.26f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dim * 0.08f, dim * 0.05f)),
                                ),
                            )
                        }
                        drawRotate(degrees = -angle) {
                            for (i in 0 until 4) {
                                val rad = (i * 90.0) * PI / 180.0
                                drawFourPointStar(
                                    cx + (r * 0.98f * cos(rad)).toFloat(),
                                    cy + (r * 0.98f * sin(rad)).toFloat(),
                                    sw * (0.72f + 0.42f * pulse),
                                    if (i % 2 == 0) Color(0xFFFFD54F) else Color(0xFF38F9FF),
                                )
                            }
                        }
                    }

                    // --- 10 KHUNG MỚI: KHUNG CỐ ĐỊNH, CHỈ CHI TIẾT NỔI BẬT CHUYỂN ĐỘNG ---
                    AvatarFrame.SAKURA_SHRINE -> {
                        // Cổng đền Torii & cành hoa đứng yên — chỉ cánh hoa anh đào rơi xoay chéo & đá cổng đền lóe sáng!
                        for (i in 0 until 8) {
                            val t = ((phase + i / 8f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val startX = cx + r * (-0.75f + (i / 7f) * 1.50f)
                            val px = startX - t * r * 0.35f + sin(t * twoPi + i) * sw * 1.1f
                            val py = cy - r * 0.98f + t * r * 1.96f
                            drawRotate(degrees = i * 45f + t * 360f, pivot = Offset(px, py)) {
                                drawOval(
                                    color = (if (i % 2 == 0) Color(0xFFFFB6D9) else Color(0xFFFF6B9D)).copy(alpha = a * 0.95f),
                                    topLeft = Offset(px - sw * 0.52f, py - sw * 0.30f),
                                    size = Size(sw * 1.04f, sw * 0.60f),
                                )
                            }
                        }
                        drawFourPointStar(cx, cy - r * 0.94f, sw * (0.65f + 0.45f * fastPulse), Color(0xFFFFE082))
                    }

                    AvatarFrame.THUNDER_GOD -> {
                        // Cánh chiến thần đứng yên — chỉ 2 viên đá sấm phát xung + tia sét gãy khúc lam-vàng nổ lách tách quanh cánh!
                        val zapAlpha = 0.38f + 0.60f * fastPulse
                        listOf(Offset(cx, cy - r * 0.92f), Offset(cx, cy + r * 0.92f)).forEach { pt ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFE0F2FE).copy(alpha = zapAlpha), Color(0xFF38F9FF).copy(alpha = zapAlpha * 0.5f), Color.Transparent),
                                    center = pt,
                                    radius = sw * 1.8f,
                                ),
                                radius = sw * 1.8f,
                                center = pt,
                            )
                        }
                        for (i in 0 until 6) {
                            val t = ((phase + i / 6f) % 1f)
                            val a = (sin(t * PI.toFloat()) * sin(t * PI.toFloat())).coerceIn(0f, 1f)
                            val deg = angle + i * 60f
                            val rad = deg * PI / 180.0
                            val p1 = Offset(cx + (r * 0.86f * cos(rad)).toFloat(), cy + (r * 0.86f * sin(rad)).toFloat())
                            val p2 = Offset(cx + (r * 1.08f * cos(rad + 0.14)).toFloat(), cy + (r * 1.08f * sin(rad + 0.14)).toFloat())
                            val p3 = Offset(cx + (r * 0.94f * cos(rad + 0.28)).toFloat(), cy + (r * 0.94f * sin(rad + 0.28)).toFloat())
                            val p4 = Offset(cx + (r * 1.05f * cos(rad + 0.40)).toFloat(), cy + (r * 1.05f * sin(rad + 0.40)).toFloat())
                            val col = if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFFD54F)
                            drawLine(col.copy(alpha = a), p1, p2, strokeWidth = sw * 0.42f, cap = StrokeCap.Round)
                            drawLine(col.copy(alpha = a), p2, p3, strokeWidth = sw * 0.38f, cap = StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = a * 0.95f), p2, p4, strokeWidth = sw * 0.22f, cap = StrokeCap.Round)
                        }
                    }

                    AvatarFrame.ABYSSAL_DEMON -> {
                        // Sừng hắc long & 3 đầu lâu đứng yên — chỉ mắt đỏ-vàng phát sáng + lưỡi lửa dung nham bốc lên dọc 2 sừng!
                        val eyeAlpha = 0.36f + 0.62f * fastPulse
                        listOf(
                            Offset(cx, cy + r * 0.82f) to (sw * 1.75f),
                            Offset(cx - r * 0.50f, cy + r * 0.64f) to (sw * 1.15f),
                            Offset(cx + r * 0.50f, cy + r * 0.64f) to (sw * 1.15f),
                        ).forEach { (pt, rad) ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFF59D).copy(alpha = eyeAlpha), Color(0xFFFF3D00).copy(alpha = eyeAlpha * 0.6f), Color.Transparent),
                                    center = pt,
                                    radius = rad,
                                ),
                                radius = rad,
                                center = pt,
                            )
                        }
                        for (i in 0 until 10) {
                            val side = if (i % 2 == 0) -1f else 1f
                            val lift = ((phase + i * 0.10f) % 1f)
                            val a = sin(lift * PI.toFloat()).coerceIn(0f, 1f)
                            val px = cx + side * r * (0.85f + 0.08f * sin(lift * PI.toFloat())) + sin(lift * twoPi + i) * dim * 0.028f
                            val py = cy + r * 0.54f - lift * r * 1.50f
                            if (i % 2 == 0) {
                                drawFlameWisp(
                                    cx = px, cy = py,
                                    width = sw * (0.52f + 0.34f * a),
                                    height = sw * (1.28f + 0.72f * a),
                                    outerColor = Color(0xFFFF3D00).copy(alpha = a * 0.86f),
                                    coreColor = Color(0xFFFFE082).copy(alpha = a * 0.95f),
                                )
                            } else {
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = a),
                                    radius = sw * (0.24f + 0.28f * a),
                                    center = Offset(px, py),
                                )
                            }
                        }
                    }

                    AvatarFrame.PHANTOM_REAPER -> {
                        // Song lưỡi hái & đầu lâu đứng yên — chỉ mắt u hồn tím-lam phát sáng + linh hỏa bay lên & ánh lưỡi hái quét!
                        val ghostAlpha = 0.34f + 0.58f * fastPulse
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFE9D5FF).copy(alpha = ghostAlpha), Color(0xFFA855F7).copy(alpha = ghostAlpha * 0.5f), Color.Transparent),
                                center = Offset(cx, cy + r * 0.82f),
                                radius = sw * 1.75f,
                            ),
                            radius = sw * 1.75f,
                            center = Offset(cx, cy + r * 0.82f),
                        )
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFF67E8F9).copy(alpha = 0.75f),
                                startAngle = 15f,
                                sweepAngle = 46f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.98f, cy - r * 0.98f),
                                size = Size(r * 1.96f, r * 1.96f),
                                style = Stroke(width = sw * 0.28f, cap = StrokeCap.Round),
                            )
                        }
                        for (i in 0 until 8) {
                            val lift = ((phase + i * 0.125f) % 1f)
                            val a = sin(lift * PI.toFloat()).coerceIn(0f, 1f)
                            val side = if (i % 2 == 0) -1f else 1f
                            val px = cx + side * r * 0.88f + sin(lift * twoPi + i) * sw
                            val py = cy + r * 0.55f - lift * r * 1.44f
                            drawFlameWisp(
                                cx = px, cy = py,
                                width = sw * (0.42f + 0.26f * a),
                                height = sw * (1.05f + 0.55f * a),
                                outerColor = Color(0xFFA855F7).copy(alpha = a * 0.78f),
                                coreColor = Color(0xFFE0F2FE).copy(alpha = a * 0.92f),
                            )
                        }
                    }

                    AvatarFrame.SOLAR_PHOENIX -> {
                        // Cánh phượng hoàng đứng yên — chỉ viên ngọc mặt trời trên đỉnh lóe sáng + tia lửa vàng tỏa ra từ đầu cánh!
                        drawFourPointStar(cx, cy - r * 0.95f, sw * (0.85f + 0.55f * fastPulse), Color(0xFFFFF59D))
                        for (i in 0 until 8) {
                            val t = ((phase + i * 0.125f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val side = if (i % 2 == 0) -1f else 1f
                            val px = cx + side * r * (0.88f + 0.16f * t)
                            val py = cy + r * (0.45f - (i / 2) * 0.34f) - t * r * 0.36f
                            drawFlameWisp(
                                cx = px, cy = py,
                                width = sw * (0.44f + 0.25f * a),
                                height = sw * (1.0f + 0.55f * a),
                                outerColor = Color(0xFFFF6D00).copy(alpha = a * 0.82f),
                                coreColor = Color(0xFFFFF59D).copy(alpha = a * 0.95f),
                            )
                        }
                    }

                    AvatarFrame.CRYSTAL_PRISM -> {
                        // Các mảnh kim cương đứng yên — chỉ ánh tán sắc & 4 tia sao pha lê lướt mượt quanh viền!
                        drawRotate(degrees = angle) {
                            for (i in 0 until 4) {
                                val rad = (i * 90.0) * PI / 180.0
                                drawFourPointStar(
                                    cx + (r * 0.98f * cos(rad)).toFloat(),
                                    cy + (r * 0.98f * sin(rad)).toFloat(),
                                    sw * (0.78f + 0.48f * pulse),
                                    if (i % 2 == 0) Color(0xFFE0F2FE) else Color(0xFFF5D0FE),
                                )
                            }
                        }
                    }

                    AvatarFrame.COSMIC_NEBULA -> {
                        // Tinh vân & hành tinh đứng yên — chỉ sao chổi nhỏ & chòm sao xoay quanh vành quỹ đạo!
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFFFFE082).copy(alpha = 0.72f),
                                startAngle = 30f,
                                sweepAngle = 38f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.98f, cy - r * 0.98f),
                                size = Size(r * 1.96f, r * 1.96f),
                                style = Stroke(width = sw * 0.24f, cap = StrokeCap.Round),
                            )
                            drawFourPointStar(cx + r * 0.95f, cy - r * 0.26f, sw * (0.76f + 0.38f * pulse), Color(0xFFFFE082))
                            drawFourPointStar(cx - r * 0.95f, cy + r * 0.26f, sw * (0.68f + 0.38f * (1f - pulse)), Color(0xFF38F9FF))
                            drawCircle(color = Color(0xFFE879F9).copy(alpha = 0.92f), radius = sw * 0.36f, center = Offset(cx, cy - r * 0.96f))
                        }
                    }

                    AvatarFrame.ROYAL_DRAGON -> {
                        // Giáp cánh long vương đứng yên — chỉ 2 viên ngọc lục bảo trên/dưới phát xung + vệt long khí xanh-vàng lướt qua cánh!
                        val jadeAlpha = 0.36f + 0.56f * fastPulse
                        listOf(Offset(cx, cy - r * 0.92f), Offset(cx, cy + r * 0.92f)).forEach { pt ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFB9F6CA).copy(alpha = jadeAlpha), Color(0xFF1ED760).copy(alpha = jadeAlpha * 0.5f), Color.Transparent),
                                    center = pt,
                                    radius = sw * 1.75f,
                                ),
                                radius = sw * 1.75f,
                                center = pt,
                            )
                        }
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFF1ED760).copy(alpha = 0.78f),
                                startAngle = -20f,
                                sweepAngle = 45f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.96f, cy - r * 0.96f),
                                size = Size(r * 1.92f, r * 1.92f),
                                style = Stroke(width = sw * 0.30f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color(0xFFFFD54F).copy(alpha = 0.78f),
                                startAngle = 160f,
                                sweepAngle = 45f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.96f, cy - r * 0.96f),
                                size = Size(r * 1.92f, r * 1.92f),
                                style = Stroke(width = sw * 0.30f, cap = StrokeCap.Round),
                            )
                        }
                        drawFourPointStar(cx - r * 0.92f, cy - r * 0.12f, sw * (0.65f + 0.42f * pulse), Color(0xFFFFD54F))
                        drawFourPointStar(cx + r * 0.92f, cy + r * 0.12f, sw * (0.65f + 0.42f * (1f - pulse)), Color(0xFF69F0AE))
                    }

                    AvatarFrame.BLOOD_MOON -> {
                        // Trăng máu & dây gai thép đứng yên — chỉ quầng trăng máu trên đỉnh nhấp nháy & tàn lửa đỏ trôi nhẹ quanh gai!
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF5252).copy(alpha = 0.38f + 0.54f * fastPulse), Color(0xFFFF1744).copy(alpha = 0.35f * pulse), Color.Transparent),
                                center = Offset(cx, cy - r * 0.92f),
                                radius = sw * 2.0f,
                            ),
                            radius = sw * 2.0f,
                            center = Offset(cx, cy - r * 0.92f),
                        )
                        for (i in 0 until 8) {
                            val t = ((phase + i * 0.125f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val deg = i * 45f + t * 36f
                            val rad = deg * PI / 180.0
                            val px = cx + (r * 0.94f * cos(rad)).toFloat()
                            val py = cy + (r * 0.94f * sin(rad)).toFloat() - t * sw * 1.4f
                            drawCircle(color = Color(0xFFFF5252).copy(alpha = a), radius = sw * (0.24f + 0.28f * a), center = Offset(px, py))
                        }
                    }

                    AvatarFrame.CYBER_MECHA -> {
                        // Giáp titan đứng yên — chỉ tia quét HUD cyan/magenta xoay quanh viền & đèn LED cánh chớp nhịp!
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = Color(0xFF00F5D4).copy(alpha = 0.92f),
                                startAngle = 0f,
                                sweepAngle = 48f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.00f, cy - r * 1.00f),
                                size = Size(r * 2.00f, r * 2.00f),
                                style = Stroke(width = sw * 0.40f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color(0xFFFF30A8).copy(alpha = 0.92f),
                                startAngle = 180f,
                                sweepAngle = 48f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.00f, cy - r * 1.00f),
                                size = Size(r * 2.00f, r * 2.00f),
                                style = Stroke(width = sw * 0.40f, cap = StrokeCap.Round),
                            )
                        }
                        val ledA = 0.35f + 0.65f * fastPulse
                        drawCircle(color = Color(0xFF00F5D4).copy(alpha = ledA), radius = sw * 0.55f, center = Offset(cx - r * 0.96f, cy))
                        drawCircle(color = Color(0xFFFF30A8).copy(alpha = 1f - ledA * 0.6f), radius = sw * 0.55f, center = Offset(cx + r * 0.96f, cy))
                    }

                    AvatarFrame.ETERNAL_SOVEREIGN -> {
                        // Khi bị khóa bí ẩn -> quầng tím hắc ám huyền bí nhấp nháy quanh bóng mờ ???
                        if (secretLocked) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFA855F7).copy(alpha = 0.22f + 0.20f * pulse), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = r * 1.18f,
                                ),
                                radius = r * 1.18f,
                                center = Offset(cx, cy),
                            )
                        }
                    }

                    // --- 25 KHUNG AAA VFX MỚI: NỀN WEBP ĐỨNG VỮNG, CHỈ PHẦN NỔI BẬT CHUYỂN ĐỘNG 60FPS LIỀN MẠCH ---
                    AvatarFrame.FROST_WYRM, AvatarFrame.VALKYRIE_WING, AvatarFrame.TOXIC_BIO,
                    AvatarFrame.MAGMA_TITAN, AvatarFrame.SHADOW_NINJA, AvatarFrame.MECHA_WING_ZERO -> {
                        val c0 = Color(frame.colors.first())
                        val c1 = Color(frame.colors.getOrElse(1) { frame.colors.first() })
                        val topPt = Offset(cx, cy - r * 0.90f)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(c0.copy(alpha = 0.35f + 0.50f * fastPulse), Color.Transparent), center = topPt, radius = sw * 1.9f),
                            radius = sw * 1.9f,
                            center = topPt,
                        )
                        for (i in 0 until 5) {
                            val t = ((phase + i / 5f) % 1f)
                            val flash = (sin(t * PI.toFloat()) * sin(t * PI.toFloat())).coerceIn(0f, 1f)
                            val deg = angle + i * 72f
                            val r0 = deg * PI / 180.0
                            val r1 = (deg + 14.0) * PI / 180.0
                            val r2 = (deg + 28.0) * PI / 180.0
                            val p0 = Offset(cx + (r * 0.88f * cos(r0)).toFloat(), cy + (r * 0.88f * sin(r0)).toFloat())
                            val p1 = Offset(cx + (r * 1.10f * cos(r1)).toFloat(), cy + (r * 1.10f * sin(r1)).toFloat())
                            val p2 = Offset(cx + (r * 0.96f * cos(r2)).toFloat(), cy + (r * 0.96f * sin(r2)).toFloat())
                            val col = if (i % 2 == 0) c0 else c1
                            drawLine(col.copy(alpha = flash * 0.92f), p0, p1, strokeWidth = sw * 0.38f, cap = StrokeCap.Round)
                            drawLine(col.copy(alpha = flash * 0.88f), p1, p2, strokeWidth = sw * 0.32f, cap = StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = flash), p0, p1, strokeWidth = sw * 0.14f, cap = StrokeCap.Round)
                        }
                    }

                    AvatarFrame.RONIN_BLADE, AvatarFrame.VAMPIRE_ROSE, AvatarFrame.SYNTHWAVE_80S,
                    AvatarFrame.NEON_NEKO, AvatarFrame.VINYL_DJ, AvatarFrame.PIXEL_ARCADE -> {
                        val c0 = Color(frame.colors.first())
                        val c1 = Color(frame.colors.getOrElse(1) { frame.colors.first() })
                        drawRotate(degrees = angle) {
                            drawArc(
                                color = c0.copy(alpha = 0.85f),
                                startAngle = 0f,
                                sweepAngle = 56f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.98f, cy - r * 0.98f),
                                size = Size(r * 1.96f, r * 1.96f),
                                style = Stroke(width = sw * 0.36f, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = c1.copy(alpha = 0.82f),
                                startAngle = 180f,
                                sweepAngle = 56f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 0.98f, cy - r * 0.98f),
                                size = Size(r * 1.96f, r * 1.96f),
                                style = Stroke(width = sw * 0.34f, cap = StrokeCap.Round),
                            )
                        }
                        for (i in 0 until 6) {
                            val t = ((phase + i / 6f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val rad = (i * 60f - angle) * PI / 180.0
                            val px = cx + (r * (0.94f + 0.12f * t) * cos(rad)).toFloat()
                            val py = cy + (r * (0.94f + 0.12f * t) * sin(rad)).toFloat()
                            drawFourPointStar(px, py, sw * (0.58f + 0.42f * a), (if (i % 2 == 0) c0 else Color.White).copy(alpha = a))
                        }
                    }

                    AvatarFrame.LOTUS_LANTERN, AvatarFrame.BUTTERFLY_FAIRY, AvatarFrame.STEAMPUNK_GEAR,
                    AvatarFrame.OCEAN_KOI, AvatarFrame.GALAXY_ASTRO, AvatarFrame.EMERALD_ELF,
                    AvatarFrame.PHARAOH_SUN, AvatarFrame.ANGEL_SERAPH, AvatarFrame.TAROT_MYSTIC,
                    AvatarFrame.CORAL_MERMAID, AvatarFrame.CHERRY_SODA, AvatarFrame.AMETHYST_GEODE,
                    AvatarFrame.CELESTIAL_ECLIPSE -> {
                        val c0 = Color(frame.colors.first())
                        val c1 = Color(frame.colors.getOrElse(1) { frame.colors.first() })
                        val topPt = Offset(cx, cy - r * 0.92f)
                        drawFourPointStar(topPt.x, topPt.y, sw * (0.95f + 0.55f * fastPulse), Color.White)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(c0.copy(alpha = 0.30f + 0.42f * pulse), Color.Transparent), center = topPt, radius = sw * 2.1f),
                            radius = sw * 2.1f,
                            center = topPt,
                        )
                        for (i in 0 until 8) {
                            val t = ((phase + i * 0.125f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val rad = (angle + i * 45f) * PI / 180.0
                            val spread = r * (0.92f + 0.16f * t)
                            val px = cx + (spread * cos(rad)).toFloat()
                            val py = cy + (spread * sin(rad)).toFloat()
                            if (i % 2 == 0) {
                                drawFourPointStar(px, py, sw * (0.50f + 0.44f * a), c0.copy(alpha = a))
                            } else {
                                drawCircle(color = c1.copy(alpha = a * 0.90f), radius = sw * (0.24f + 0.20f * a), center = Offset(px, py))
                            }
                        }
                    }

                    AvatarFrame.NONE -> Unit
                    else -> Unit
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
                    contentDescription = "Change avatar",
                    tint = Color.Black,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

private val baseNameFontFamilies: Map<String, FontFamily> by lazy {
    mapOf(
        "default" to FontFamily.Default,
        "royal" to FontFamily(Font(R.font.font_royal_serif)),
        "cyber" to FontFamily(Font(R.font.font_cyber_tech)),
        "calli" to FontFamily(Font(R.font.font_calligraphy)),
        "pixel" to FontFamily(Font(R.font.font_pixel_retro)),
        "street" to FontFamily(Font(R.font.font_street_bold)),
        "stencil" to FontFamily(Font(R.font.font_stencil_tactical)),
        "script" to FontFamily(Font(R.font.font_retro_script)),
        "serif" to FontFamily.Serif,
        "mono" to FontFamily.Monospace,
        "sans" to FontFamily.SansSerif,
    )
}

fun NameFont.toFontFamily(): FontFamily = baseNameFontFamilies[baseFamilyKey] ?: FontFamily.Default

@Composable
fun StyledProfileName(
    text: String,
    effect: NameEffect,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    font: NameFont = NameFont.DEFAULT,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    maxLines: Int = 1,
    textAlign: TextAlign? = null,
    defaultColor: Color = Color.White,
) {
    val lowSpec = LocalLowSpecMode.current
    val resolvedFamily = remember(font) { font.toFontFamily() }
    val resolvedSize = remember(fontSize, font) { (fontSize.value * font.scaleFactor).sp }
    val resolvedWeight = if (font == NameFont.DEFAULT || font.baseFamilyKey in setOf("sans", "serif", "mono")) fontWeight else FontWeight.Normal
    val resolvedStyle = if (font.italic) FontStyle.Italic else FontStyle.Normal
    val resolvedSpacing = if (font.letterSpacingSp > 0f) font.letterSpacingSp.sp else TextUnit.Unspecified
    val displayText = if (font.allCaps) text.uppercase() else text
    if (effect == NameEffect.DEFAULT || effect.colors.size <= 1) {
        Text(
            text = displayText,
            color = if (effect == NameEffect.DEFAULT) defaultColor else Color(effect.colors.first()),
            fontSize = resolvedSize,
            fontFamily = resolvedFamily,
            fontStyle = resolvedStyle,
            fontWeight = resolvedWeight,
            letterSpacing = resolvedSpacing,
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
        else Shadow(color = Color(effect.glowColorHex), offset = Offset(0f, 0f), blurRadius = 16f)
    }
    val shift = if (effect.animated && !lowSpec) {
        val inf = rememberInfiniteTransition(label = "nameEffectShift")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 460f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (effect == NameEffect.PRISMATIC_GOD_NAME) 2400 else 3400,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "nameShiftPx",
        ).value
    } else 0f

    val hasVfx = effect.vfxStyle != NameVfxStyle.NONE && !lowSpec
    val vfxPhase = if (hasVfx) {
        val infVfx = rememberInfiniteTransition(label = "nameVfxAnim")
        infVfx.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "nameVfxPhase",
        ).value
    } else 0f

    val brush = Brush.linearGradient(
        colors = colors,
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 52f),
        tileMode = TileMode.Mirror,
    )
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        Text(
            text = displayText,
            style = TextStyle(
                brush = brush,
                fontSize = resolvedSize,
                fontFamily = resolvedFamily,
                fontStyle = resolvedStyle,
                fontWeight = resolvedWeight,
                letterSpacing = resolvedSpacing,
                textAlign = textAlign ?: TextAlign.Start,
                shadow = glowShadow,
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (hasVfx) {
            ComposeCanvas(modifier = Modifier.matchParentSize()) {
                val w = this.size.width
                val h = this.size.height
                if (w <= 4f || h <= 4f) return@ComposeCanvas
                val twoPi = 2f * PI.toFloat()
                when (effect.vfxStyle) {
                    NameVfxStyle.SPARKLE -> {
                        for (i in 0 until 5) {
                            val t = ((vfxPhase + i * 0.2f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val sx = w * (0.08f + ((i * 0.21f) % 0.86f))
                            val sy = h * (if (i % 2 == 0) 0.16f else 0.80f) - t * h * 0.18f
                            drawFourPointStar(sx, sy, (h * 0.16f) * (0.5f + 0.6f * a), colors[i % colors.size].copy(alpha = a))
                        }
                    }
                    NameVfxStyle.FLAME -> {
                        for (i in 0 until 7) {
                            val t = ((vfxPhase + i / 7f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val sx = w * (0.06f + (i / 6.5f) * 0.88f) + sin(t * twoPi + i) * 4f
                            val sy = h * 0.88f - t * h * 1.15f
                            val col = if (i % 2 == 0) colors.first() else colors.last()
                            drawCircle(color = col.copy(alpha = a * 0.92f), radius = (h * 0.10f) * (0.5f + 0.6f * a), center = Offset(sx, sy))
                        }
                    }
                    NameVfxStyle.THUNDER -> {
                        for (i in 0 until 4) {
                            val t = ((vfxPhase + i * 0.25f) % 1f)
                            val a = (sin(t * PI.toFloat()) * sin(t * PI.toFloat())).coerceIn(0f, 1f)
                            val bx = w * (0.12f + i * 0.24f)
                            val by = h * (if (i % 2 == 0) 0.18f else 0.78f)
                            val p0 = Offset(bx - 7f, by - 4f)
                            val p1 = Offset(bx + 1f, by + 3f)
                            val p2 = Offset(bx + 8f, by - 3f)
                            val c = if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFFD54F)
                            drawLine(c.copy(alpha = a), p0, p1, strokeWidth = 2.4f, cap = StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = a), p1, p2, strokeWidth = 1.8f, cap = StrokeCap.Round)
                        }
                    }
                    NameVfxStyle.PETALS -> {
                        for (i in 0 until 6) {
                            val t = ((vfxPhase + i / 6f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val px = w * (0.05f + ((i * 0.19f + t * 0.22f) % 0.92f))
                            val py = h * 0.05f + t * h * 0.95f
                            drawOval(
                                color = (if (i % 2 == 0) Color(0xFFFFB6D9) else Color(0xFFFFE082)).copy(alpha = a * 0.9f),
                                topLeft = Offset(px - 3.5f, py - 2f),
                                size = Size(7f, 4f),
                            )
                        }
                    }
                    NameVfxStyle.FROST -> {
                        for (i in 0 until 6) {
                            val t = ((vfxPhase + i / 6f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val px = w * (0.08f + i * 0.16f) + sin(t * twoPi + i) * 3f
                            val py = h * 0.08f + t * h * 0.88f
                            drawFourPointStar(px, py, h * 0.13f * a, Color(0xFFE0F2FE).copy(alpha = a))
                        }
                    }
                    NameVfxStyle.PRISM -> {
                        for (i in 0 until 6) {
                            val t = ((vfxPhase + i / 6f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val sx = w * (0.06f + ((i * 0.17f + t * 0.15f) % 0.90f))
                            val sy = h * (0.20f + 0.60f * (0.5f + 0.5f * sin(t * twoPi + i)))
                            drawFourPointStar(sx, sy, h * 0.16f * (0.4f + 0.6f * a), colors[i % colors.size].copy(alpha = a))
                        }
                    }
                    NameVfxStyle.SNOWFALL -> {
                        for (i in 0 until 9) {
                            val t = ((vfxPhase * (0.85f + (i % 3) * 0.22f) + i / 9f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val sx = w * (0.04f + ((i * 0.115f) % 0.92f)) + sin(t * twoPi + i * 1.4f) * 5.5f
                            val sy = -h * 0.10f + t * h * 1.25f
                            val rad = (h * (0.055f + (i % 3) * 0.025f))
                            if (i % 3 == 0) {
                                drawFourPointStar(sx, sy, rad * 1.9f, Color(0xFFE0F2FE).copy(alpha = a * 0.95f))
                            } else {
                                drawCircle(color = Color.White.copy(alpha = a * 0.90f), radius = rad, center = Offset(sx, sy))
                            }
                        }
                    }
                    NameVfxStyle.AURORA -> {
                        val ribbonY = h * (0.46f + 0.16f * sin(vfxPhase * twoPi))
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    colors.first().copy(alpha = 0.42f),
                                    colors[colors.size / 2].copy(alpha = 0.48f),
                                    colors.last().copy(alpha = 0.36f),
                                    Color.Transparent,
                                )
                            ),
                            start = Offset(0f, ribbonY),
                            end = Offset(w, h - ribbonY),
                            strokeWidth = h * 0.34f,
                            cap = StrokeCap.Round,
                        )
                        for (i in 0 until 4) {
                            val t = ((vfxPhase + i * 0.25f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val sx = w * (0.10f + i * 0.26f)
                            val sy = h * (0.25f + 0.50f * (0.5f + 0.5f * sin(t * twoPi + i)))
                            drawFourPointStar(sx, sy, h * 0.12f * a, Color(0xFFE0F2FE).copy(alpha = a * 0.85f))
                        }
                    }
                    NameVfxStyle.EMBER -> {
                        for (i in 0 until 8) {
                            val t = ((vfxPhase * (0.9f + (i % 3) * 0.2f) + i / 8f) % 1f)
                            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                            val sx = w * (0.06f + ((i * 0.125f) % 0.88f)) + sin(t * twoPi * 1.5f + i) * 5f
                            val sy = h * 1.05f - t * h * 1.25f
                            val col = if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFF97316)
                            drawCircle(color = col.copy(alpha = a * 0.92f), radius = h * (0.06f + (i % 2) * 0.03f) * a, center = Offset(sx, sy))
                        }
                    }
                    NameVfxStyle.NONE -> Unit
                }
            }
        }
    }
}

/**
 * Hiệu ứng Thẻ Hồ Sơ kiểu Discord (Profile Card Effect VFX) chạy 60fps liền mạch trên toàn bộ thẻ hồ sơ.
 */
@Composable
fun ProfileCardEffectOverlay(
    effect: ProfileCardEffect,
    modifier: Modifier = Modifier,
) {
    if (effect == ProfileCardEffect.NONE) return
    if (effect.hasAaaCardVfx()) {
        AaaCardVfxOverlay(effect = effect, modifier = modifier)
        return
    }
    val lowSpec = LocalLowSpecMode.current
    val phase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "profileCardEffectAnim")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (effect) {
                        ProfileCardEffect.CARD_THUNDER_STORM -> 3600
                        ProfileCardEffect.CARD_INFERNO_EMBERS -> 4400
                        ProfileCardEffect.CARD_CYBER_MATRIX -> 4000
                        else -> 6000
                    },
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "cardEffectPhase",
        ).value
    } else 0f

    val twoPi = 2f * PI.toFloat()
    val pulse = 0.5f + 0.5f * sin(phase * twoPi)
    val fastPulse = 0.5f + 0.5f * sin(phase * 4f * PI.toFloat())

    ComposeCanvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 4f || h <= 4f) return@ComposeCanvas

        when (effect) {
            ProfileCardEffect.CARD_SAKURA_STORM -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF85B3).copy(alpha = 0.22f + 0.08f * pulse), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.15f),
                        radius = w * 0.68f,
                    )
                )
                val count = if (lowSpec) 6 else 18
                for (i in 0 until count) {
                    val t = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val startX = ((i * 97) % 100) / 100f * w * 1.15f
                    val px = startX - t * w * 0.42f + sin(t * twoPi + i) * 14f
                    val py = -10f + t * (h + 24f)
                    val pw = 9f + (i % 4) * 2.5f
                    val ph = pw * 0.58f
                    drawRotate(degrees = (i * 37f) + t * 360f, pivot = Offset(px, py)) {
                        drawOval(
                            color = (if (i % 3 == 0) Color(0xFFFFD1E8) else Color(0xFFFF85B3)).copy(alpha = a * 0.78f),
                            topLeft = Offset(px - pw / 2f, py - ph / 2f),
                            size = Size(pw, ph),
                        )
                    }
                }
                if (!lowSpec) {
                    drawFourPointStar(w * 0.86f, h * 0.22f, 7f + 4f * pulse, Color(0xFFFFF0F6).copy(alpha = 0.8f))
                    drawFourPointStar(w * 0.74f, h * 0.78f, 6f + 4f * (1f - pulse), Color(0xFFFFE082).copy(alpha = 0.75f))
                }
            }

            ProfileCardEffect.CARD_THUNDER_STORM -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38F9FF).copy(alpha = 0.16f + 0.14f * fastPulse), Color.Transparent),
                        center = Offset(w * 0.82f, h * 0.25f),
                        radius = w * 0.65f,
                    )
                )
                val boltCount = if (lowSpec) 2 else 5
                for (i in 0 until boltCount) {
                    val t = ((phase + i.toFloat() / boltCount) % 1f)
                    val flash = (sin(t * PI.toFloat()) * sin(t * PI.toFloat())).coerceIn(0f, 1f)
                    val bx = w * (0.14f + (i * 0.21f) % 0.78f)
                    val path = Path().apply {
                        moveTo(bx, 0f)
                        lineTo(bx + (if (i % 2 == 0) 18f else -16f), h * 0.28f)
                        lineTo(bx + (if (i % 2 == 0) -10f else 12f), h * 0.56f)
                        lineTo(bx + (if (i % 2 == 0) 20f else -18f), h * 0.88f)
                    }
                    val col = if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFFD54F)
                    drawPath(path, color = col.copy(alpha = flash * 0.55f), style = Stroke(width = 5.5f, cap = StrokeCap.Round))
                    drawPath(path, color = Color.White.copy(alpha = flash * 0.88f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
                }
                if (!lowSpec) {
                    for (i in 0 until 10) {
                        val t = ((phase + i * 0.1f) % 1f)
                        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                        val sx = ((i * 73) % 100) / 100f * w
                        val sy = ((i * 41) % 100) / 100f * h
                        drawCircle(
                            color = (if (i % 2 == 0) Color(0xFF38F9FF) else Color(0xFFFFD54F)).copy(alpha = a * 0.85f),
                            radius = 2.5f + 2.2f * a,
                            center = Offset(sx, sy),
                        )
                    }
                }
            }

            ProfileCardEffect.CARD_INFERNO_EMBERS -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFFFF3D00).copy(alpha = 0.26f + 0.12f * pulse)),
                        startY = h * 0.35f,
                        endY = h,
                    )
                )
                val count = if (lowSpec) 8 else 22
                for (i in 0 until count) {
                    val t = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val baseX = ((i * 61 + 17) % 100) / 100f * w
                    val px = baseX + sin(t * twoPi + i) * 14f
                    val py = h + 6f - t * (h + 18f)
                    val col = when (i % 3) {
                        0 -> Color(0xFFFFE082)
                        1 -> Color(0xFFFF6D00)
                        else -> Color(0xFFFF1744)
                    }
                    drawCircle(
                        color = col.copy(alpha = a * 0.90f),
                        radius = (2.4f + (i % 3) * 1.6f) * (0.5f + 0.5f * a),
                        center = Offset(px, py),
                    )
                }
            }

            ProfileCardEffect.CARD_CYBER_MATRIX -> {
                val cols = if (lowSpec) 6 else 14
                for (i in 0 until cols) {
                    val t = ((phase + (i * 0.17f) % 1f) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val x = w * (0.05f + i * (0.90f / cols))
                    val len = h * (0.22f + (i % 3) * 0.12f)
                    val yHead = -len + t * (h + len * 1.4f)
                    val c = if (i % 2 == 0) Color(0xFF00F5D4) else Color(0xFF1ED760)
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, c.copy(alpha = a * 0.65f), Color.White.copy(alpha = a * 0.85f)),
                            startY = yHead - len,
                            endY = yHead,
                        ),
                        start = Offset(x, yHead - len),
                        end = Offset(x, yHead),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            ProfileCardEffect.CARD_FROST_BLIZZARD -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.22f + 0.08f * pulse), Color.Transparent),
                        center = Offset(w * 0.15f, h * 0.15f),
                        radius = w * 0.72f,
                    )
                )
                val count = if (lowSpec) 7 else 20
                for (i in 0 until count) {
                    val t = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val sx = ((i * 83) % 100) / 100f * w
                    val px = (sx + t * w * 0.28f + sin(t * twoPi + i) * 8f) % (w + 16f) - 8f
                    val py = -8f + t * (h + 16f)
                    val sz = 3f + (i % 4) * 1.8f
                    if (i % 3 == 0) {
                        drawFourPointStar(px, py, sz * 1.4f, Color(0xFFE0F2FE).copy(alpha = a * 0.85f))
                    } else {
                        drawCircle(color = Color(0xFFBAE6FD).copy(alpha = a * 0.78f), radius = sz * 0.65f, center = Offset(px, py))
                    }
                }
            }

            ProfileCardEffect.CARD_STARFALL_AURORA -> {
                val auroraPath = Path().apply {
                    moveTo(0f, h * 0.24f)
                    cubicTo(
                        w * 0.30f, h * (0.06f + 0.14f * pulse),
                        w * 0.68f, h * (0.42f - 0.14f * pulse),
                        w, h * 0.18f,
                    )
                }
                drawPath(
                    path = auroraPath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFF1ED760).copy(alpha = 0.26f),
                            Color(0xFF38F9FF).copy(alpha = 0.34f),
                            Color(0xFFC084FC).copy(alpha = 0.28f),
                        )
                    ),
                    style = Stroke(width = h * 0.24f, cap = StrokeCap.Round),
                )
                val meteors = if (lowSpec) 2 else 5
                for (i in 0 until meteors) {
                    val t = ((phase + i.toFloat() / meteors) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val mx = w * (0.25f + (i * 0.23f) % 0.75f) - t * w * 0.55f
                    val my = h * (0.04f + (i * 0.17f) % 0.45f) + t * h * 0.65f
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = a * 0.92f)),
                            start = Offset(mx + 34f, my - 24f),
                            end = Offset(mx, my),
                        ),
                        start = Offset(mx + 34f, my - 24f),
                        end = Offset(mx, my),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round,
                    )
                    drawFourPointStar(mx, my, 4.5f * a, Color.White.copy(alpha = a))
                }
            }

            // --- 25 HIỆU ỨNG THẺ DISCORD MỚI (60FPS LIỀN MẠCH KHÔNG GIẬT RESET) ---
            ProfileCardEffect.CARD_SOUND_WAVES -> {
                val bars = if (lowSpec) 10 else 20
                val bw = w / bars
                for (i in 0 until bars) {
                    val bh = h * (0.14f + 0.34f * (0.5f + 0.5f * sin(phase * twoPi * 2f + i * 0.55f)))
                    val col = when (i % 3) {
                        0 -> Color(0xFF1ED760)
                        1 -> Color(0xFFFFD54F)
                        else -> Color(0xFF38BDF8)
                    }
                    drawRoundRect(
                        color = col.copy(alpha = 0.52f),
                        topLeft = Offset(i * bw + 3f, h - bh),
                        size = Size((bw - 6f).coerceAtLeast(3f), bh),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                    )
                }
            }

            ProfileCardEffect.CARD_WATER_RIPPLES -> {
                val count = if (lowSpec) 2 else 4
                for (i in 0 until count) {
                    val t = ((phase + i.toFloat() / count) % 1f)
                    val a = (1f - t).coerceIn(0f, 1f)
                    val rx = w * (0.08f + 0.42f * t)
                    val ry = h * (0.06f + 0.34f * t)
                    val cxR = w * (0.26f + (i % 2) * 0.48f)
                    val cyR = h * (0.32f + (i / 2) * 0.36f)
                    drawOval(
                        color = (if (i % 2 == 0) Color(0xFF22D3EE) else Color(0xFF67E8F9)).copy(alpha = a * 0.58f),
                        topLeft = Offset(cxR - rx, cyR - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 2.2f),
                    )
                }
            }

            ProfileCardEffect.CARD_WARP_STARS -> {
                val count = if (lowSpec) 10 else 24
                for (i in 0 until count) {
                    val t = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val ang = i * (twoPi / count)
                    val r0 = (w.coerceAtLeast(h) * 0.08f) + t * w * 0.55f
                    val r1 = r0 + 14f + t * 24f
                    val col = if (i % 3 == 0) Color.White else if (i % 3 == 1) Color(0xFF60A5FA) else Color(0xFFC084FC)
                    drawLine(
                        color = col.copy(alpha = a * 0.85f),
                        start = Offset(w * 0.5f + (r0 * cos(ang.toDouble())).toFloat(), h * 0.5f + (r0 * sin(ang.toDouble())).toFloat()),
                        end = Offset(w * 0.5f + (r1 * cos(ang.toDouble())).toFloat(), h * 0.5f + (r1 * sin(ang.toDouble())).toFloat()),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            ProfileCardEffect.CARD_HUD_RADAR -> {
                val cxR = w * 0.78f
                val cyR = h * 0.50f
                val maxR = h * 0.44f
                listOf(0.38f, 0.68f, 1f).forEach { f ->
                    drawCircle(color = Color(0xFF38F9FF).copy(alpha = 0.28f), radius = maxR * f, center = Offset(cxR, cyR), style = Stroke(1.5f))
                }
                val rad = phase * twoPi
                drawLine(
                    color = Color(0xFF38F9FF).copy(alpha = 0.88f),
                    start = Offset(cxR, cyR),
                    end = Offset(cxR + (maxR * cos(rad.toDouble())).toFloat(), cyR + (maxR * sin(rad.toDouble())).toFloat()),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }

            ProfileCardEffect.CARD_RETRO_GRID -> {
                val hy = h * 0.52f
                drawCircle(
                    color = Color(0xFFFF2E93).copy(alpha = 0.22f + 0.10f * pulse),
                    radius = h * 0.28f,
                    center = Offset(w * 0.5f, hy),
                )
                for (k in 1..6) {
                    val t = ((k / 6f + phase) % 1f)
                    val yk = hy + (t * t) * (h - hy)
                    drawLine(color = Color(0xFF00F5D4).copy(alpha = 0.48f * t), start = Offset(0f, yk), end = Offset(w, yk), strokeWidth = 1.6f)
                }
                for (v in -4..4) {
                    drawLine(color = Color(0xFFFF2E93).copy(alpha = 0.38f), start = Offset(w * 0.5f + v * w * 0.06f, hy), end = Offset(w * 0.5f + v * w * 0.24f, h), strokeWidth = 1.5f)
                }
            }

            ProfileCardEffect.CARD_KATANA_SLASH -> {
                val slashes = if (lowSpec) 2 else 4
                for (i in 0 until slashes) {
                    val t = ((phase + i.toFloat() / slashes) % 1f)
                    val a = (sin(t * PI.toFloat()) * sin(t * PI.toFloat())).coerceIn(0f, 1f)
                    val y0 = h * (0.18f + i * 0.20f)
                    drawLine(Color(0xFFFF2E4C).copy(alpha = a * 0.82f), Offset(w * 0.04f, y0 + 28f), Offset(w * 0.96f, y0 - 24f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = a * 0.95f), Offset(w * 0.08f, y0 + 25f), Offset(w * 0.92f, y0 - 21f), strokeWidth = 2f, cap = StrokeCap.Round)
                }
            }

            ProfileCardEffect.CARD_HEAVEN_RAYS -> {
                for (i in 0 until 5) {
                    val x0 = -w * 0.05f + i * w * 0.22f + sin(phase * twoPi + i) * 10f
                    val rayPath = Path().apply {
                        moveTo(x0, 0f)
                        lineTo(x0 + w * 0.11f, 0f)
                        lineTo(x0 + w * 0.28f, h)
                        lineTo(x0 + w * 0.14f, h)
                        close()
                    }
                    drawPath(rayPath, color = (if (i % 2 == 0) Color(0xFFFFF59D) else Color(0xFFBAE6FD)).copy(alpha = 0.12f + 0.06f * pulse))
                }
                val stars = if (lowSpec) 5 else 12
                for (i in 0 until stars) {
                    val t = ((phase + i.toFloat() / stars) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    drawFourPointStar(((i * 67) % 100) / 100f * w, h - t * h, 5.5f * a, Color.White.copy(alpha = a * 0.9f))
                }
            }

            ProfileCardEffect.CARD_ECLIPSE_CORONA -> {
                val cxE = w * 0.82f
                val cyE = h * 0.42f
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFD54F).copy(alpha = 0.34f + 0.14f * pulse), Color(0xFFFF6D00).copy(alpha = 0.16f), Color.Transparent), center = Offset(cxE, cyE), radius = h * 0.56f),
                    radius = h * 0.56f,
                    center = Offset(cxE, cyE),
                )
                for (ray in 0 until 12) {
                    val rad = (ray * 30.0 + phase * 360.0) * PI / 180.0
                    drawLine(
                        color = (if (ray % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFF6D00)).copy(alpha = 0.65f),
                        start = Offset(cxE + (h * 0.16f * cos(rad)).toFloat(), cyE + (h * 0.16f * sin(rad)).toFloat()),
                        end = Offset(cxE + (h * 0.36f * cos(rad)).toFloat(), cyE + (h * 0.36f * sin(rad)).toFloat()),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round,
                    )
                }
                drawCircle(color = Color(0xFF09090B), radius = h * 0.15f, center = Offset(cxE, cyE))
                drawCircle(color = Color(0xFFFFD54F).copy(alpha = 0.92f), radius = h * 0.155f, center = Offset(cxE, cyE), style = Stroke(2.4f))
            }

            ProfileCardEffect.CARD_ICE_SHARDS, ProfileCardEffect.CARD_NEON_PAWS,
            ProfileCardEffect.CARD_FLOATING_LANTERNS, ProfileCardEffect.CARD_FAIRY_POLLEN,
            ProfileCardEffect.CARD_ROSE_PETALS, ProfileCardEffect.CARD_STEAM_SPARKS,
            ProfileCardEffect.CARD_FIREFLY_GLADE, ProfileCardEffect.CARD_GOLDEN_FEATHERS,
            ProfileCardEffect.CARD_DESERT_GOLD, ProfileCardEffect.CARD_PIXEL_RAIN,
            ProfileCardEffect.CARD_ACID_BUBBLES, ProfileCardEffect.CARD_TAROT_RUNES,
            ProfileCardEffect.CARD_OCEAN_BUBBLES, ProfileCardEffect.CARD_LAVA_FLOW,
            ProfileCardEffect.CARD_FIZZY_SPARKLE, ProfileCardEffect.CARD_SHADOW_SMOKE,
            ProfileCardEffect.CARD_CRYSTAL_SHIMMER -> {
                val c0 = Color(effect.colors.first())
                val c1 = Color(effect.colors.getOrElse(1) { effect.colors.first() })
                val c2 = Color(effect.colors.getOrElse(2) { effect.colors.first() })
                val falling = effect in setOf(
                    ProfileCardEffect.CARD_ICE_SHARDS, ProfileCardEffect.CARD_ROSE_PETALS,
                    ProfileCardEffect.CARD_GOLDEN_FEATHERS, ProfileCardEffect.CARD_PIXEL_RAIN,
                )
                val horizontal = effect == ProfileCardEffect.CARD_DESERT_GOLD
                val bubbles = effect in setOf(
                    ProfileCardEffect.CARD_ACID_BUBBLES, ProfileCardEffect.CARD_OCEAN_BUBBLES, ProfileCardEffect.CARD_FIZZY_SPARKLE,
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(c0.copy(alpha = 0.16f + 0.08f * pulse), Color.Transparent),
                        center = Offset(w * 0.80f, if (falling) h * 0.22f else h * 0.78f),
                        radius = w * 0.72f,
                    )
                )
                val count = if (lowSpec) 8 else 18
                for (i in 0 until count) {
                    val t = ((phase + i.toFloat() / count) % 1f)
                    val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                    val col = when (i % 3) { 0 -> c0; 1 -> c1; else -> c2 }
                    val px = when {
                        horizontal -> -12f + t * (w + 24f)
                        else -> ((i * 61 + 17) % 100) / 100f * w + sin(t * twoPi + i) * 14f
                    }
                    val py = when {
                        horizontal -> ((i * 43 + 11) % 100) / 100f * h + sin(t * twoPi + i) * 10f
                        falling -> -12f + t * (h + 24f)
                        else -> h + 12f - t * (h + 24f)
                    }
                    when {
                        effect == ProfileCardEffect.CARD_PIXEL_RAIN -> drawRect(color = col.copy(alpha = a * 0.88f), topLeft = Offset(px, py), size = Size(7f, 7f))
                        bubbles -> drawCircle(color = col.copy(alpha = a * 0.78f), radius = 3.5f + (i % 4) * 2.2f, center = Offset(px, py), style = Stroke(1.8f))
                        i % 3 == 0 -> drawFourPointStar(px, py, (4.8f + (i % 3) * 2.2f) * a, col.copy(alpha = a * 0.92f))
                        else -> drawCircle(color = col.copy(alpha = a * 0.76f), radius = 3.2f + (i % 4) * 1.4f, center = Offset(px, py))
                    }
                }
            }

            ProfileCardEffect.NONE -> Unit
        }
    }
}

/**
 * Hiệu ứng FLEX TỐI THƯỢNG (10.000 giờ) tự kích hoạt khi mở hồ sơ của người sở hữu Khung Vĩnh Hằng Thanh Âm:
 * - Pha mở màn 1.8 giây: sóng xung kích vàng-đa sắc bung toàn thẻ + cột ánh sáng thiên đường quét chéo + 2 tia sét rìa thẻ!
 * - Nền duy trì 60fps liền mạch: lông vũ ánh sáng bay lên, bụi sao vàng-tím & hào quang đế vương.
 */
@Composable
fun SupremeProfileFlexOverlay(
    active: Boolean,
    modifier: Modifier = Modifier,
    replayNonce: Int = 0,
) {
    if (!active) return
    val lowSpec = LocalLowSpecMode.current
    val burst = remember { Animatable(0f) }
    LaunchedEffect(active, replayNonce) {
        if (!lowSpec) {
            burst.snapTo(0f)
            burst.animateTo(1f, animationSpec = tween(durationMillis = 1800, easing = FastOutSlowInEasing))
        } else {
            burst.snapTo(1f)
        }
    }
    val phase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "supremeFlexAmbient")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "supremeFlexPhase",
        ).value
    } else 0f

    val twoPi = 2f * PI.toFloat()
    val pulse = 0.5f + 0.5f * sin(phase * twoPi)
    val b = burst.value

    ComposeCanvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 4f || h <= 4f) return@ComposeCanvas

        // Nền hào quang vàng kim – tím thiên hà sang trọng
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE57F).copy(alpha = 0.16f + 0.08f * pulse),
                    Color(0xFFC084FC).copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.5f, h * 0.35f),
                radius = w * 0.85f,
            )
        )

        // Pha mở màn FLEX 1.8s: Sóng xung kích bung rộng + Quét tia sáng chéo + Sét rìa 2 bên!
        if (!lowSpec && b < 0.99f) {
            val fade = (1f - b).coerceIn(0f, 1f)
            val shockR = (w.coerceAtLeast(h)) * (0.12f + 1.10f * b)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFFFFE57F).copy(alpha = fade * 0.62f), Color(0xFF67E8F9).copy(alpha = fade * 0.45f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = shockR,
                ),
                radius = shockR,
                center = Offset(w * 0.5f, h * 0.45f),
            )
            // Dải ánh sáng thiên đường quét chéo toàn thẻ
            val sweepX = -w * 0.35f + b * w * 1.75f
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0xFFFFF8DC).copy(alpha = fade * 0.55f), Color.Transparent),
                    startX = sweepX - w * 0.22f,
                    endX = sweepX + w * 0.22f,
                ),
                start = Offset(sweepX - 40f, 0f),
                end = Offset(sweepX + 40f, h),
                strokeWidth = w * 0.26f,
            )
            // Tia sét mở màn 2 cạnh thẻ
            val boltA = sin(b * PI.toFloat()).coerceIn(0f, 1f)
            listOf(w * 0.08f, w * 0.92f).forEachIndexed { idx, bx ->
                val sign = if (idx == 0) 1f else -1f
                val bolt = Path().apply {
                    moveTo(bx, 0f)
                    lineTo(bx + sign * 16f, h * 0.30f)
                    lineTo(bx - sign * 8f, h * 0.58f)
                    lineTo(bx + sign * 14f, h)
                }
                drawPath(bolt, color = Color(0xFFFFE082).copy(alpha = boltA * 0.85f), style = Stroke(width = 5f, cap = StrokeCap.Round))
                drawPath(bolt, color = Color.White.copy(alpha = boltA), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
            }
        }

        // Hiệu ứng nền duy trì 60fps: lông vũ ánh sáng & bụi sao vàng-tím-lam bay lên liền mạch
        val count = if (lowSpec) 6 else 18
        for (i in 0 until count) {
            val t = ((phase + i.toFloat() / count) % 1f)
            val a = sin(t * PI.toFloat()).coerceIn(0f, 1f)
            val px = ((i * 71 + 19) % 100) / 100f * w + sin(t * twoPi + i) * 12f
            val py = h + 10f - t * (h + 24f)
            if (i % 3 == 0) {
                drawFourPointStar(px, py, (4.5f + (i % 3) * 2.2f) * a, Color(0xFFFFF59D).copy(alpha = a * 0.92f))
            } else {
                val col = if (i % 2 == 0) Color(0xFFFFE082) else Color(0xFFD8B4FE)
                drawRotate(degrees = -25f + sin(t * twoPi + i) * 18f, pivot = Offset(px, py)) {
                    drawOval(
                        color = col.copy(alpha = a * 0.72f),
                        topLeft = Offset(px - 7f, py - 2.4f),
                        size = Size(14f, 4.8f),
                    )
                }
            }
        }
    }
}

enum class ProfileFlexTheme {
    NONE,
    SUPREME,
    BLADE_SLASH,
    THUNDER_STRIKE,
    INFERNO_BURST,
    COSMIC_WARP,
    CELESTIAL_BLOOM,
}

fun resolveProfileFlexTheme(frame: AvatarFrame, cardEffect: ProfileCardEffect): ProfileFlexTheme {
    if (frame == AvatarFrame.ETERNAL_SOVEREIGN) return ProfileFlexTheme.SUPREME
    if (frame in setOf(
            AvatarFrame.RONIN_BLADE, AvatarFrame.VAMPIRE_ROSE, AvatarFrame.SHARK_FANG,
            AvatarFrame.SHADOW_NINJA, AvatarFrame.PHANTOM_REAPER, AvatarFrame.BLOOD_MOON,
        ) || cardEffect in setOf(
            ProfileCardEffect.CARD_KATANA_SLASH, ProfileCardEffect.CARD_ROSE_PETALS, ProfileCardEffect.CARD_SHADOW_SMOKE,
        )
    ) return ProfileFlexTheme.BLADE_SLASH
    if (frame in setOf(
            AvatarFrame.THUNDER_GOD, AvatarFrame.FROST_WYRM, AvatarFrame.MECHA_WING_ZERO,
            AvatarFrame.TOXIC_BIO, AvatarFrame.CYBER_MECHA,
        ) || cardEffect in setOf(
            ProfileCardEffect.CARD_THUNDER_STORM, ProfileCardEffect.CARD_HUD_RADAR,
            ProfileCardEffect.CARD_ACID_BUBBLES, ProfileCardEffect.CARD_ICE_SHARDS,
        )
    ) return ProfileFlexTheme.THUNDER_STRIKE
    if (frame in setOf(
            AvatarFrame.MAGMA_TITAN, AvatarFrame.HADES_FLAME, AvatarFrame.ABYSSAL_DEMON,
            AvatarFrame.HELLFIRE_VORTEX, AvatarFrame.SOLAR_PHOENIX, AvatarFrame.CELESTIAL_ECLIPSE,
            AvatarFrame.ETERNAL_FLAME,
        ) || cardEffect in setOf(
            ProfileCardEffect.CARD_INFERNO_EMBERS, ProfileCardEffect.CARD_LAVA_FLOW,
            ProfileCardEffect.CARD_ECLIPSE_CORONA, ProfileCardEffect.CARD_STEAM_SPARKS,
        )
    ) return ProfileFlexTheme.INFERNO_BURST
    if (frame in setOf(
            AvatarFrame.GALAXY_ASTRO, AvatarFrame.PHARAOH_SUN, AvatarFrame.TAROT_MYSTIC,
            AvatarFrame.SYNTHWAVE_80S, AvatarFrame.ARCANE_MAESTRO, AvatarFrame.CHRONO_MASTER,
            AvatarFrame.COSMIC_NEBULA,
        ) || cardEffect in setOf(
            ProfileCardEffect.CARD_WARP_STARS, ProfileCardEffect.CARD_RETRO_GRID,
            ProfileCardEffect.CARD_TAROT_RUNES, ProfileCardEffect.CARD_DESERT_GOLD, ProfileCardEffect.CARD_STARFALL_AURORA,
        )
    ) return ProfileFlexTheme.COSMIC_WARP
    if (frame.rarity != CosmeticRarity.BASIC || cardEffect != ProfileCardEffect.NONE) {
        return ProfileFlexTheme.CELESTIAL_BLOOM
    }
    return ProfileFlexTheme.NONE
}

/**
 * Hệ thống Animation FLEX mở màn 6 phong cách (1.6s) tự kích hoạt khi mở Hồ sơ, Hồ sơ công khai hoặc Phòng Thử Đồ:
 * SUPREME (10.000h) · BLADE_SLASH (Kiếm khí chém chéo) · THUNDER_STRIKE (Sét giáng 3 tia) ·
 * INFERNO_BURST (Sóng dung nham bùng nổ) · COSMIC_WARP (Cổng sao đa sắc) · CELESTIAL_BLOOM (Quét sáng & sao hoa).
 */
@Composable
fun ProfileFlexOverlay(
    frame: AvatarFrame,
    cardEffect: ProfileCardEffect,
    modifier: Modifier = Modifier,
    replayNonce: Int = 0,
) {
    val theme = remember(frame, cardEffect) { resolveProfileFlexTheme(frame, cardEffect) }
    if (theme == ProfileFlexTheme.NONE) return
    if (theme == ProfileFlexTheme.SUPREME) {
        SupremeProfileFlexOverlay(active = true, modifier = modifier, replayNonce = replayNonce)
        return
    }
    val lowSpec = LocalLowSpecMode.current
    if (lowSpec) return

    val accent = remember(frame, cardEffect) {
        val hex = if (frame != AvatarFrame.NONE) frame.colors.first() else cardEffect.colors.first()
        Color(hex)
    }
    val accent2 = remember(frame, cardEffect) {
        val list = if (frame != AvatarFrame.NONE) frame.colors else cardEffect.colors
        Color(list.getOrElse(1) { list.first() })
    }
    val burst = remember { Animatable(0f) }
    LaunchedEffect(frame, cardEffect, theme, replayNonce) {
        burst.snapTo(0f)
        burst.animateTo(1f, animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing))
    }
    val b = burst.value
    if (b >= 0.995f) return

    ComposeCanvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 4f || h <= 4f) return@ComposeCanvas
        val s = AaaVfxMath.vfxScale(h, this.density)
        val fade = (1f - b).coerceIn(0f, 1f)
        val bell = sin(b * PI.toFloat()).coerceIn(0f, 1f)

        // Chớp va chạm mở màn 0.22 đầu (Impact Flash)
        if (b < 0.22f) {
            val fl = 1f - b / 0.22f
            drawRect(color = Color.White.copy(alpha = fl * 0.42f), blendMode = BlendMode.Plus)
        }

        // Sóng xung kích mở màn chung theo màu chủ đạo
        val shockR = maxOf(w, h) * (0.08f + 1.12f * b)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, accent.copy(alpha = fade * 0.56f), accent2.copy(alpha = fade * 0.36f), Color.Transparent),
                center = Offset(w * 0.26f, h * 0.45f),
                radius = shockR,
            ),
            radius = shockR,
            center = Offset(w * 0.26f, h * 0.45f),
            blendMode = BlendMode.Plus,
        )
        drawCircle(
            color = accent.copy(alpha = fade * 0.90f),
            radius = shockR * 0.92f,
            center = Offset(w * 0.26f, h * 0.45f),
            style = Stroke(width = (5.5f * s * fade).coerceAtLeast(1.2f)),
            blendMode = BlendMode.Plus,
        )

        when (theme) {
            ProfileFlexTheme.BLADE_SLASH -> {
                // Song kiếm chém chữ X sắc lẹm quét chéo toàn thẻ!
                val p = (b * 1.65f).coerceIn(0f, 1f)
                val sA = sin(p * PI.toFloat()).coerceIn(0f, 1f)
                val x1 = w * p
                drawLine(accent.copy(alpha = sA * 0.96f), Offset(0f, h * 0.88f), Offset(x1, h * (0.88f - 0.78f * p)), strokeWidth = 12f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                drawLine(Color.White.copy(alpha = sA), Offset(0f, h * 0.88f), Offset(x1, h * (0.88f - 0.78f * p)), strokeWidth = 4.0f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                val p2 = ((b - 0.14f) * 1.65f).coerceIn(0f, 1f)
                val sA2 = sin(p2 * PI.toFloat()).coerceIn(0f, 1f)
                if (p2 > 0f) {
                    drawLine(accent2.copy(alpha = sA2 * 0.94f), Offset(w, h * 0.86f), Offset(w * (1f - p2), h * (0.86f - 0.74f * p2)), strokeWidth = 11f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                    drawLine(Color.White.copy(alpha = sA2), Offset(w, h * 0.86f), Offset(w * (1f - p2), h * (0.86f - 0.74f * p2)), strokeWidth = 3.6f * s, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                }
            }

            ProfileFlexTheme.THUNDER_STRIKE -> {
                // 3 tia sét rẽ nhánh chuẩn Preview đánh mạnh xuống thẻ kèm chớp điện!
                val tick = (b * 24f).toInt()
                listOf(w * 0.16f, w * 0.38f, w * 0.74f).forEachIndexed { idx, bx ->
                    val col = (if (idx == 1) accent else accent2).copy(alpha = bell * 0.95f)
                    drawBranchingLightning(bx, 0f, bx + 20f * s, h, 46f * s, 4, tick * 7 + idx * 13, col, 4.8f * s)
                    drawBranchingLightning(bx, 0f, bx + 20f * s, h, 28f * s, 3, tick * 7 + idx * 13, Color.White.copy(alpha = bell), 2.2f * s)
                }
            }

            ProfileFlexTheme.INFERNO_BURST -> {
                // Sóng lửa dung nham bùng lên từ đáy thẻ + 36 tàn lửa nổ tung!
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, accent.copy(alpha = fade * 0.75f), accent2.copy(alpha = fade * 0.88f)),
                        startY = h * (1f - b * 1.35f).coerceIn(0f, 1f),
                        endY = h,
                    ),
                    blendMode = BlendMode.Plus,
                )
                for (i in 0 until 36) {
                    val ang = (-165.0 + i * (150.0 / 35.0)) * PI / 180.0
                    val dist = maxOf(w, h) * (0.08f + 0.92f * b) * (0.65f + (i % 3) * 0.2f)
                    val px = w * 0.32f + (dist * cos(ang)).toFloat()
                    val py = h * 0.92f + (dist * sin(ang)).toFloat()
                    drawCircle(color = (if (i % 2 == 0) Color(0xFFFFF3B0) else accent).copy(alpha = fade), radius = (4.5f + (i % 3) * 2.2f) * s * fade, center = Offset(px, py), blendMode = BlendMode.Plus)
                }
            }

            ProfileFlexTheme.COSMIC_WARP -> {
                // Vòng cổng không gian mở rộng + 18 ngôi sao xoáy linh hồn!
                drawCircle(color = accent.copy(alpha = fade * 0.85f), radius = shockR * 0.72f, center = Offset(w * 0.26f, h * 0.48f), style = Stroke(width = 4.0f * s), blendMode = BlendMode.Plus)
                for (i in 0 until 18) {
                    val rad = (i * 20.0 + b * 165.0) * PI / 180.0
                    val r0 = maxOf(w, h) * (0.06f + 0.22f * b)
                    val r1 = maxOf(w, h) * (0.24f + 0.65f * b)
                    val ex = w * 0.26f + (r1 * cos(rad)).toFloat()
                    val ey = h * 0.48f + (r1 * sin(rad)).toFloat()
                    drawLine(
                        color = (if (i % 2 == 0) accent else accent2).copy(alpha = bell * 0.88f),
                        start = Offset(w * 0.26f + (r0 * cos(rad)).toFloat(), h * 0.48f + (r0 * sin(rad)).toFloat()),
                        end = Offset(ex, ey),
                        strokeWidth = 3.0f * s,
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus,
                    )
                    drawAaaStar(ex, ey, 9.5f * s * fade, Color(0xFFE9D5FF).copy(alpha = fade))
                }
            }

            ProfileFlexTheme.CELESTIAL_BLOOM -> {
                // Cột ánh sáng thiên giới + lụa sáng quét chéo + 18 ngôi sao bung nở!
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, accent.copy(alpha = bell * 0.62f), Color.Transparent),
                        startX = w * 0.08f,
                        endX = w * 0.46f,
                    ),
                    blendMode = BlendMode.Plus,
                )
                val sweepX = -w * 0.25f + b * w * 1.55f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = fade * 0.72f), accent.copy(alpha = fade * 0.52f), Color.Transparent),
                        startX = sweepX - w * 0.18f,
                        endX = sweepX + w * 0.18f,
                    ),
                    start = Offset(sweepX - 38f * s, 0f),
                    end = Offset(sweepX + 38f * s, h),
                    strokeWidth = w * 0.22f,
                    blendMode = BlendMode.Plus,
                )
                for (i in 0 until 18) {
                    val rad = (i * 20.0) * PI / 180.0
                    val dist = maxOf(w, h) * (0.10f + 0.62f * b) * (0.75f + (i % 3) * 0.14f)
                    val sx = w * 0.26f + (dist * cos(rad)).toFloat()
                    val sy = h * 0.48f + (dist * sin(rad)).toFloat()
                    drawAaaStar(sx, sy, (9.0f + (i % 3) * 2.5f) * s * bell, (if (i % 2 == 0) accent else Color.White).copy(alpha = bell))
                }
            }

            else -> Unit
        }
    }
}

@Composable
fun ProfileTitleBadge(
    title: ProfileTitle,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    revealed: Boolean = true,
) {
    val lang = LocalAppLanguage.current
    val isSecretLocked = title.isSecret && !revealed
    val isSupreme = title == ProfileTitle.ETERNAL_SOVEREIGN && !isSecretLocked
    val tint = if (isSecretLocked) Color(0xFFC084FC) else Color(title.colorHex)
    val isMythic = title.category == TitleCategory.MYTHIC
    val bgBrush = when {
        isSecretLocked -> Brush.linearGradient(listOf(Color(0xFF1F1432), Color(0xFF100C1A)))
        isSupreme -> Brush.linearGradient(listOf(Color(0x55FFE57F), Color(0x44C084FC), Color(0x4467E8F9)))
        isMythic -> Brush.linearGradient(listOf(tint.copy(alpha = 0.28f), Color(0xFFFFD54F).copy(alpha = 0.18f), tint.copy(alpha = 0.24f)))
        else -> Brush.linearGradient(listOf(tint.copy(alpha = 0.22f), tint.copy(alpha = 0.09f)))
    }
    val borderBrush = when {
        isSecretLocked -> Brush.linearGradient(listOf(Color(0xFFC084FC).copy(alpha = 0.7f), Color(0xFF6B21A8)))
        isSupreme -> Brush.linearGradient(listOf(Color(0xFFFFE57F), Color.White, Color(0xFF67E8F9), Color(0xFFC084FC)))
        isMythic -> Brush.linearGradient(listOf(Color(0xFFFFD54F), tint, Color.White.copy(alpha = 0.85f)))
        else -> Brush.linearGradient(listOf(tint.copy(alpha = 0.65f), tint.copy(alpha = 0.25f)))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bgBrush)
            .border(if (isSupreme || isMythic) 1.3.dp else 1.dp, borderBrush, RoundedCornerShape(99.dp))
            .padding(
                horizontal = if (compact) 7.dp else 10.dp,
                vertical = if (compact) 2.dp else 3.5.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TecyIcon(
            glyph = if (isSecretLocked) TecyGlyph.MYSTERY else TecyGlyph.fromKey(title.icon),
            size = if (compact) 12.dp else 14.dp,
        )
        Text(
            text = title.displayBadge(lang, revealed = !isSecretLocked),
            color = if (isSecretLocked) Color(0xFFE9D5FF) else if (isMythic) Color(0xFFFFF8E1) else tint,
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
    val lang = LocalAppLanguage.current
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
            // Hồ sơ công khai đầy đủ y hệt Hồ sơ chính: Banner động + Hiệu ứng Thẻ mờ giữa + Đã đạt được (Khung · Danh hiệu · Rank)
            val pubFlexTheme = remember(showcase.avatarFrame, showcase.profileCardEffect) {
                resolveProfileFlexTheme(showcase.avatarFrame, showcase.profileCardEffect)
            }
            val pubBanner = remember(showcase.profileBanner) { ProfileBanner.byId(showcase.profileBanner) }
            val pubTotalFrames = AvatarFrame.publicEntries.size - 1
            val pubUnlockedFrames = remember(showcase.totalSeconds, showcase.economy) {
                val owned = showcase.economy?.ownedFrames ?: emptySet()
                val secInt = showcase.totalSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                AvatarFrame.publicEntries.filter { it != AvatarFrame.NONE && it.isUnlocked(secInt, owned) }
            }
            val pubUnlockedTitles = remember(showcase.economy, showcase.titleId) {
                val ids = (showcase.economy?.claimedTitleIds ?: emptySet()) + setOfNotNull(showcase.titleId)
                ProfileTitle.entries.filter { it.id in ids }
            }
            val pubRankedList = remember(showcase.rankedTracks, showcase.topTracks) {
                val src = LibraryStore.mergeRankedTrackStats(showcase.rankedTracks, showcase.topTracks)
                src.mapNotNull { st ->
                    val tier = TrackMasteryTier.fromListenSeconds(st.totalSec) ?: return@mapNotNull null
                    TrackShowcaseEntry(
                        track = Track(id = st.trackId, title = st.title, artist = st.artist, thumbUrl = st.thumbUrl, source = TrackSource.YOUTUBE),
                        listenSec = st.totalSec,
                        tier = tier,
                    )
                }.sortedByDescending { it.listenSec }
            }
            var pubAchTab by remember(showcase.userId) { mutableIntStateOf(0) }
            val liveNow = showcase.nowPlaying?.takeIf { it.isLive() }
            val pubCardSurface = Color(0xFF111214)
            val pubBannerH = 132.dp
            val pubAvatarSize = 80.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .flexImpactShake(if (pubFlexTheme != ProfileFlexTheme.NONE) "${showcase.userId}:${showcase.avatarFrame}:${showcase.profileCardEffect}" else null)
                    .clip(RoundedCornerShape(18.dp))
                    .background(pubCardSurface)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(pubBannerH),
                        ) {
                            AnimatedProfileBannerCanvas(banner = pubBanner, cardTint = cardTint, modifier = Modifier.fillMaxSize())
                            ProfileCardEffectOverlay(effect = showcase.profileCardEffect, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.32f to pubCardSurface.copy(alpha = 0.24f),
                                            0.64f to pubCardSurface.copy(alpha = 0.68f),
                                            0.88f to pubCardSurface.copy(alpha = 0.94f),
                                            1.0f to pubCardSurface,
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (pubBanner.isLimit) LimitPillBadge(pubBanner.seasonTag ?: "LIMIT", compact = true)
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = tr("Đóng", "Close"), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = pubBannerH - pubAvatarSize * 0.46f, start = 14.dp, end = 14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(pubCardSurface)
                                    .padding(3.dp),
                            ) {
                                AvatarCircle(
                                    avatarPath = showcase.avatarUrl,
                                    name = showcase.displayName,
                                    size = pubAvatarSize,
                                    frame = showcase.avatarFrame,
                                )
                                if (liveNow != null) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF23A55A))
                                            .border(2.5.dp, pubCardSurface, CircleShape),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.clickable { pubAchTab = 0 }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${pubUnlockedFrames.size}/$pubTotalFrames", color = Color(0xFFF4F4F5), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(tr("Khung", "Frames"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Column(modifier = Modifier.clickable { pubAchTab = 1 }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${pubUnlockedTitles.size}/${ProfileTitle.entries.size}", color = Color(0xFFF4F4F5), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(tr("Danh hiệu", "Titles"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Column(modifier = Modifier.clickable { pubAchTab = 2 }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${pubRankedList.size}", color = Color(0xFFF4F4F5), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Rank", color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(start = 15.dp, end = 15.dp, top = 8.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (showcase.avatarFrame == AvatarFrame.ETERNAL_SOVEREIGN) {
                                Text("10.000H SUPREME", color = OledColors.TextSecondary, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                            }
                            StyledProfileName(
                                text = if (isMe) "${showcase.displayName} (${tr("Bạn", "You")})" else showcase.displayName,
                                effect = showcase.nameEffect,
                                fontSize = 20.sp,
                                font = showcase.nameFont,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                if (activeTitle != null) ProfileTitleBadge(title = activeTitle, compact = true)
                                if (showcase.avatarFrame.isLimit) LimitPillBadge("LIMIT", compact = true)
                                Text(showcase.friendCode, color = OledColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                if (likeCount > 0 || !isMe) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (isProfileLiked) Color(0xFFFF4D6D).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f))
                                            .border(
                                                1.dp,
                                                if (isProfileLiked) Color(0xFFFF4D6D).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(99.dp),
                                            )
                                            .clickable(enabled = !isMe && canSocialAction && onLikeProfile != null) { onLikeProfile?.invoke() }
                                            .padding(horizontal = 9.dp, vertical = 3.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isProfileLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = tr("Thích hồ sơ", "Like profile"),
                                            tint = if (isProfileLiked) Color(0xFFFF4D6D) else Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = if (isProfileLiked) tr("Đã thích ($likeCount)", "Liked ($likeCount)")
                                            else if (likeCount > 0) tr("Thích ($likeCount)", "Like ($likeCount)")
                                            else tr("Thích", "Like"),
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

                        // Trạng thái Đang nghe nhạc trực tiếp
                        if (liveNow != null) {
                            ProfileNowPlayingCard(
                                title = liveNow.title,
                                artist = liveNow.artist,
                                thumbUrl = liveNow.thumbUrl,
                                actionLabel = tr("Nghe cùng", "Listen"),
                                onClick = if (liveNow.trackId.isNotBlank() && !liveNow.trackId.startsWith("local:")) {
                                    {
                                        val t = Track(
                                            id = liveNow.trackId,
                                            title = liveNow.title,
                                            artist = liveNow.artist,
                                            thumbUrl = liveNow.thumbUrl,
                                            source = TrackSource.YOUTUBE,
                                        )
                                        onPlayTrack(t, listOf(t))
                                    }
                                } else null,
                            )
                        } else if (!loading) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.28f)))
                                Text(tr("Hiện không phát nhạc", "Not listening right now"), color = OledColors.TextSecondary, fontSize = 11.sp)
                            }
                        }

                        // Thanh 3 chỉ số tối giản
                        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color.White.copy(alpha = 0.07f)))
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(formatListenTotal(showcase.totalSeconds.toInt(), lang), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(tr("Tổng nghe", "Total"), color = OledColors.TextSecondary, fontSize = 10.sp)
                            }
                            Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.07f)))
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(formatListenTotal(showcase.monthSeconds.toInt(), lang), color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(tr("Tháng này", "Month"), color = OledColors.TextSecondary, fontSize = 10.sp)
                            }
                            Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.07f)))
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${showcase.totalPlays}", color = OledColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(tr("Lượt nghe", "Plays"), color = OledColors.TextSecondary, fontSize = 10.sp)
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color.White.copy(alpha = 0.07f)))

                        // Mục "Đã đạt được" ĐẦY ĐỦ & KHÔNG VIỀN của người được xem (Khung AVT · Danh hiệu · Rank đĩa)
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("Đã đạt được", "Collection"), color = Color(0xFFF4F4F5), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    listOf(
                                        0 to "Khung (${pubUnlockedFrames.size})",
                                        1 to "DH (${pubUnlockedTitles.size})",
                                        2 to "Rank (${pubRankedList.size})",
                                    ).forEach { (idx, lb) ->
                                        val sel = pubAchTab == idx
                                        Column(modifier = Modifier.clickable { pubAchTab = idx }, horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(lb, color = if (sel) Color(0xFFF4F4F5) else OledColors.TextSecondary, fontSize = 11.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium)
                                            Spacer(Modifier.height(3.dp))
                                            Box(modifier = Modifier.width(28.dp).height(2.dp).background(if (sel) Color(0xFFF4F4F5) else Color.Transparent, RoundedCornerShape(99.dp)))
                                        }
                                    }
                                }
                            }
                            when (pubAchTab) {
                                0 -> {
                                    if (pubUnlockedFrames.isEmpty()) {
                                        Text(tr("Chưa mở khóa khung nào.", "No frames unlocked yet."), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            pubUnlockedFrames.take(18).forEach { f ->
                                                val equipped = showcase.avatarFrame == f
                                                Column(
                                                    modifier = Modifier.width(68.dp).padding(vertical = 3.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Box(contentAlignment = Alignment.TopEnd) {
                                                        AvatarCircle(showcase.avatarUrl, showcase.displayName, 50.dp, frame = f)
                                                        if (f.isLimit) LimitPillBadge("LIMIT", compact = true)
                                                    }
                                                    Text(
                                                        text = (if (equipped) "● " else "") + f.label(lang),
                                                        color = if (equipped) Color.White else OledColors.TextSecondary,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = if (equipped) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    if (pubUnlockedTitles.isEmpty()) {
                                        Text(tr("Chưa có danh hiệu nào.", "No titles yet."), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        ) {
                                            pubUnlockedTitles.take(20).forEach { tl ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    ProfileTitleBadge(title = tl, compact = true)
                                                    if (tl.isLimit) LimitPillBadge("LIMIT", compact = true)
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TrackMasteryTier.entries.reversed().chunked(3).forEach { rowTiers ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                rowTiers.forEach { tier ->
                                                    val cnt = pubRankedList.count { it.tier == tier }
                                                    Row(
                                                        modifier = Modifier.weight(1f),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        ValorantRankEmblem(tier = tier, size = 16.dp)
                                                        Text(
                                                            "${tier.label(lang)} $cnt",
                                                            color = if (cnt > 0) Color(tier.colorHex) else OledColors.TextSecondary,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = if (cnt > 0) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (pubRankedList.isNotEmpty()) {
                                        val rankedPlayList = pubRankedList.map { it.track }
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            pubRankedList.forEach { entry ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { onPlayTrack(entry.track, rankedPlayList) }
                                                        .padding(vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    ValorantRankEmblem(tier = entry.tier, size = 20.dp)
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(entry.track.title, color = Color(0xFFF4F4F5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(entry.track.artist, color = OledColors.TextSecondary, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                    Text(
                                                        "${entry.tier?.label(lang).orEmpty()} · ${TrackMasteryTier.formatListenShort(entry.listenSec, lang)}",
                                                        color = Color(entry.tier?.colorHex ?: 0xFFE4E4E7L),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(tr("Chưa có đĩa nào lên hạng.", "No ranked discs yet."), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                ProfileFlexOverlay(
                    frame = showcase.avatarFrame,
                    cardEffect = showcase.profileCardEffect,
                    modifier = Modifier.matchParentSize(),
                )
            }

            if (loading) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OledColors.Accent, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                }
            }

            // Top 3 bài hát nghe nhiều nhất
            Text(tr("Top 3 bài hát nghe nhiều nhất", "Top 3 Most Played Songs"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            if (showcase.topTracks.isEmpty()) {
                Text(tr("Người dùng chưa đồng bộ Top bài hát.", "User hasn't synced Top songs yet."), color = OledColors.TextSecondary, fontSize = 12.sp)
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
                                    "${stat.artist} · ${formatListenTotal(stat.totalSec, lang)} · ${stat.playCount} ${tr("lượt", "plays")}",
                                    color = OledColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = tr("Phát", "Play"), tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Top 3 nghệ sĩ dạng 3 cột nổi bật
            Text(tr("Top 3 nghệ sĩ yêu thích", "Top 3 Favorite Artists"), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            if (showcase.topArtists.isEmpty()) {
                Text(tr("Người dùng chưa đồng bộ Top nghệ sĩ.", "User hasn't synced Top artists yet."), color = OledColors.TextSecondary, fontSize = 12.sp)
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
                            Text(formatListenTotal(a.totalSec, lang), color = OledColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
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
                            Text(tr("Chat nhạc", "Music Chat"), fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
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
                            Text(tr("Kết bạn", "Add Friend"), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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

@Composable
fun ProfileNowPlayingCard(
    title: String,
    artist: String,
    thumbUrl: String?,
    actionLabel: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val lowSpec = LocalLowSpecMode.current
    val eqPhase = if (!lowSpec) {
        val inf = rememberInfiniteTransition(label = "npEqAnim")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "npEqPhase",
        ).value
    } else 0.5f

    val isCompact = LocalCompactPhone.current
    val isClassic = LocalUiStyle.current == UiStyle.CLASSIC
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF10241B), Color(0xFF121621))))
            .border(1.dp, OledColors.Accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = if (isCompact) 7.dp else 8.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverArt(url = thumbUrl, size = if (isCompact) 38.dp else 42.dp, cornerRadius = 9.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(OledColors.Accent))
                Text(
                    text = tr("ĐANG NGHE NHẠC", "LISTENING NOW"),
                    color = OledColors.Accent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                )
                // Mini 3-bar animated live equalizer
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(10.dp),
                ) {
                    listOf(0f, 0.33f, 0.66f).forEach { off ->
                        val hFrac = 0.35f + 0.65f * (0.5f + 0.5f * sin((eqPhase + off) * 2f * PI.toFloat()))
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height((10f * hFrac).dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(OledColors.Accent),
                        )
                    }
                }
            }
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (artist.isNotBlank()) {
                Text(
                    text = artist,
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onClick != null && !actionLabel.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(OledColors.Accent)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                Text(actionLabel, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    library: LibrarySnapshot,
    cloud: CloudUiState,
    ytSyncState: YouTubeSyncState = YouTubeSyncState(),
    currentTrack: Track? = null,
    isPlaying: Boolean = false,
    onOpenNowPlaying: () -> Unit = {},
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
    onOpenShowcase: () -> Unit = {},
    onOpenXmasEvent: () -> Unit = {},
    onOpenNameGacha: () -> Unit = {},
    onOpenBannerPicker: () -> Unit = {},
    onEquipFrame: (AvatarFrame) -> Unit = {},
    onEquipTitle: (String) -> Unit = {},
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onOpenAdmin: () -> Unit = {},
    bottomInset: Dp = 16.dp,
) {
    val profile = library.profile
    val str = LocalStrings.current
    val profLang = LocalAppLanguage.current
    val isCompact = LocalCompactPhone.current
    val isClassic = LocalUiStyle.current == UiStyle.CLASSIC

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
    val xmasClaimableCount = remember(library.listenEvents.size, profile.economy) {
        XmasEventEngine.evaluateQuests(library.listenEvents, profile.economy, profLang).count { it.canClaim }
    }
    val unlockedTitlesList = remember(profile.economy.claimedTitleIds, eligibleTitles) {
        ProfileTitle.entries.filter { it.id in profile.economy.claimedTitleIds || (it == ProfileTitle.NEWBIE && it in eligibleTitles) }
    }
    val unlockedFramesList = remember(library.totalListenSec, profile.economy.ownedFrames) {
        AvatarFrame.publicEntries.filter { it != AvatarFrame.NONE && it.isUnlocked(library.totalListenSec, profile.economy.ownedFrames) }
    }
    val rankedTracksList = remember(library.listenSecondsByTrack, library.recent, library.liked, library.playlists, library.linkedCollections) {
        val known = (library.liked + library.recent + library.playlists.flatMap { it.tracks } + library.linkedCollections.flatMap { it.tracks }).associateBy { it.id }
        LibraryStore.buildRankedTrackStats(library, limit = Int.MAX_VALUE).mapNotNull { st ->
            val tier = TrackMasteryTier.fromListenSeconds(st.totalSec) ?: return@mapNotNull null
            val tk = known[st.trackId] ?: Track(id = st.trackId, title = st.title, artist = st.artist, thumbUrl = st.thumbUrl, source = TrackSource.YOUTUBE)
            TrackShowcaseEntry(tk, st.totalSec, tier)
        }
    }
    val totalUnlockableFrames = AvatarFrame.publicEntries.size - 1
    var achTab by rememberSaveable { mutableIntStateOf(0) } // 0: Khung AVT, 1: Danh hiệu, 2: Rank đĩa
    var showSignOutConfirm by remember { mutableStateOf(false) }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = OledColors.SurfaceElevated,
            title = { Text(tr("Đăng xuất tài khoản?", "Sign out?"), color = OledColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    tr("Bạn có thể đăng nhập lại bằng Google bất cứ lúc nào để khôi phục toàn bộ thư viện & lịch sử.", "You can sign back in with Google anytime to restore your library and history."),
                    color = OledColors.TextSecondary,
                    fontSize = 13.5.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = { showSignOutConfirm = false; onSignOut() }) {
                    Text(tr("Đăng xuất", "Sign Out"), color = Color(0xFFFF7A7A), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text(tr("Hủy", "Cancel"), color = OledColors.TextSecondary)
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = if (isCompact) 14.dp else 16.dp,
            end = if (isCompact) 14.dp else 16.dp,
            top = 12.dp,
            bottom = bottomInset,
        ),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 9.dp else 11.dp),
    ) {
        // 1. Thanh đầu trang tối giản: Hồ sơ · Viên Gem · Cài đặt
        item(key = "profile_top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr("Hồ sơ", "Profile"),
                    color = OledColors.TextPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (AdminAccess.isAdminEmail(cloud.session?.email)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(OledColors.Surface)
                            .border(1.dp, OledColors.Divider, RoundedCornerShape(99.dp))
                            .clickable(onClick = onOpenAdmin)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("ADMIN", color = OledColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, maxLines = 1, softWrap = false)
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(OledColors.Surface)
                        .border(1.dp, OledColors.Divider, RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenStore)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TecyIcon(TecyGlyph.GEM, size = 14.dp)
                    Text("${profile.economy.gems}", color = OledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.width(6.dp))
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.Settings, contentDescription = str.settings, tint = OledColors.TextPrimary)
                }
            }
        }

        // 2. Thẻ Hồ Sơ Discord tối giản đơn sắc (Hiệu ứng Thẻ gộp vào Banner + Mờ chuyển mịn ở giữa để thân dưới dễ nhìn)
        item(key = "card_profile_hero") {
            val cardTint = Color(profile.profileCardColorHex)
            val banner = remember(profile.profileBanner) { ProfileBanner.byId(profile.profileBanner) }
            val isSupremeEquipped = profile.avatarFrame == AvatarFrame.ETERNAL_SOVEREIGN
            val session = cloud.session
            val bannerH = if (isCompact) 136.dp else 152.dp
            val avatarSize = if (isCompact) 74.dp else 82.dp
            val cardSurface = Color(0xFF111214)

            val heroFlexTheme = remember(profile.avatarFrame, profile.profileCardEffect) {
                resolveProfileFlexTheme(profile.avatarFrame, profile.profileCardEffect)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .flexImpactShake(if (heroFlexTheme != ProfileFlexTheme.NONE) "${profile.avatarFrame}:${profile.profileCardEffect}" else null)
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardSurface)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Banner đỉnh + Hiệu ứng Thẻ gộp thẳng vào Banner + Lớp mờ chuyển mịn 5 bậc ở giữa
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(bannerH),
                        ) {
                            AnimatedProfileBannerCanvas(banner = banner, cardTint = cardTint, modifier = Modifier.fillMaxSize())
                            ProfileCardEffectOverlay(effect = profile.profileCardEffect, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.30f to cardSurface.copy(alpha = 0.22f),
                                            0.62f to cardSurface.copy(alpha = 0.66f),
                                            0.86f to cardSurface.copy(alpha = 0.93f),
                                            1.0f to cardSurface,
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (banner.isLimit) LimitPillBadge(banner.seasonTag ?: "LIMIT", compact = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xB3111214))
                                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
                                        .clickable(onClick = onOpenBannerPicker)
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Text(tr("Đổi nền", "Banner"), color = Color(0xFFE4E4E7), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        // Hàng Avatar nổi trên mép banner + Bộ đếm số Khung / Danh hiệu / Rank rõ ràng
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = bannerH - avatarSize * 0.46f, start = 14.dp, end = 14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(cardSurface)
                                    .padding(3.dp),
                            ) {
                                AvatarCircle(
                                    avatarPath = profile.avatarPath,
                                    name = profile.name,
                                    size = avatarSize,
                                    onClick = { onOpenCustomize(5) },
                                    frame = profile.avatarFrame,
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF23A55A))
                                        .border(2.5.dp, cardSurface, CircleShape),
                                )
                            }
                            Row(
                                modifier = Modifier.padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.clickable { achTab = 0 },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("${unlockedFramesList.size}/$totalUnlockableFrames", color = Color(0xFFF4F4F5), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text(tr("Khung", "Frames"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Column(
                                    modifier = Modifier.clickable { achTab = 1 },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("${unlockedTitlesList.size}/${ProfileTitle.entries.size}", color = Color(0xFFF4F4F5), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text(tr("Danh hiệu", "Titles"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Column(
                                    modifier = Modifier.clickable { achTab = 2 },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("${rankedTracksList.size}", color = Color(0xFFF4F4F5), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text("Rank", color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    // Phần thân bên dưới sạch VFX để chữ & mục Đã đạt được cực kỳ dễ nhìn
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 15.dp, end = 15.dp, top = 8.dp, bottom = 15.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp),
                    ) {
                            // Tên, danh hiệu & trạng thái đồng bộ
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (isSupremeEquipped) {
                                    Text(
                                        text = "10.000H SUPREME",
                                        color = OledColors.TextSecondary, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
                                    )
                                }
                                StyledProfileName(
                                    text = profile.name,
                                    effect = profile.nameEffect,
                                    fontSize = if (isCompact) 19.sp else 21.sp,
                                    font = profile.nameFont,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (activeTitle != null) ProfileTitleBadge(title = activeTitle, compact = true)
                                    if (activeTitle?.isLimit == true || profile.avatarFrame.isLimit) LimitPillBadge("LIMIT", compact = true)
                                }
                                if (session != null) {
                                    val (dotCol, syncTxt) = when (cloud.syncStatus) {
                                        SyncStatus.SYNCING -> OledColors.TextSecondary to tr("Đang đồng bộ...", "Syncing...")
                                        SyncStatus.ERROR -> Color(0xFFE5A93C) to tr("Lỗi đồng bộ · Thử lại", "Sync error · Retry")
                                        else -> Color(0xFF23A55A) to tr("Trực tuyến · ${session.email.substringBefore('@')}", "Online · ${session.email.substringBefore('@')}")
                                    }
                                    Row(
                                        modifier = Modifier.clickable(onClick = onSyncNow),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotCol))
                                        Text(syncTxt, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(0xFFF4F4F5))
                                            .clickable(onClick = onSignInGoogle)
                                            .padding(horizontal = 11.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                        Text(tr("Đăng nhập Google", "Sign in with Google"), color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Live Now Playing
                            if (currentTrack != null && isPlaying) {
                                ProfileNowPlayingCard(
                                    title = currentTrack.title,
                                    artist = currentTrack.artist,
                                    thumbUrl = currentTrack.thumbUrl,
                                    actionLabel = tr("Mở", "Open"),
                                    onClick = onOpenNowPlaying,
                                )
                            }

                            // Đúng 2 nút gọn đơn sắc như Discord thật (Tùy chỉnh hồ sơ · Cửa hàng)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF202127))
                                        .clickable { onOpenCustomize(0) }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(tr("Tùy chỉnh hồ sơ", "Edit Profile"), color = Color(0xFFF4F4F5), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF4F4F5))
                                        .clickable(onClick = onOpenStore)
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(tr("Cửa hàng", "Shop"), color = Color(0xFF09090B), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Thanh 3 chỉ số Recap tối giản
                            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color.White.copy(alpha = 0.07f)))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenRecap)
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(formatListenTotal(library.totalListenSec, profLang), color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tr("Tổng nghe", "Total"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.07f)))
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${library.totalCompletedPlays}", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(tr("Lượt nghe", "Plays"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.07f)))
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${library.liked.size}", color = OledColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(tr("Yêu thích", "Likes"), color = OledColors.TextSecondary, fontSize = 10.sp)
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = OledColors.TextSecondary, modifier = Modifier.size(16.dp))
                            }
                            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(Color.White.copy(alpha = 0.07f)))

                            // Mục "Đã đạt được" KHÔNG VIỀN
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(9.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(tr("Đã đạt được", "Collection"), color = Color(0xFFF4F4F5), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${unlockedFramesList.size}/$totalUnlockableFrames Khung · ${unlockedTitlesList.size}/${ProfileTitle.entries.size} DH",
                                        color = OledColors.TextSecondary, fontSize = 11.sp,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    listOf(
                                        0 to "Khung (${unlockedFramesList.size})",
                                        1 to "Danh hiệu (${unlockedTitlesList.size})",
                                        2 to "Rank (${rankedTracksList.size})",
                                    ).forEach { (idx, lb) ->
                                        val sel = achTab == idx
                                        Column(
                                            modifier = Modifier.clickable { achTab = idx },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(lb, color = if (sel) Color(0xFFF4F4F5) else OledColors.TextSecondary, fontSize = 11.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium)
                                            Spacer(Modifier.height(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .width(32.dp)
                                                    .height(2.dp)
                                                    .background(if (sel) Color(0xFFF4F4F5) else Color.Transparent, RoundedCornerShape(99.dp)),
                                            )
                                        }
                                    }
                                }
                                when (achTab) {
                                    0 -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            unlockedFramesList.take(18).forEach { f ->
                                                val equipped = profile.avatarFrame == f
                                                Column(
                                                    modifier = Modifier
                                                        .width(74.dp)
                                                        .clickable { onEquipFrame(f) }
                                                        .padding(vertical = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                                ) {
                                                    Box(contentAlignment = Alignment.TopEnd) {
                                                        AvatarCircle(profile.avatarPath, profile.name, 54.dp, frame = f)
                                                        if (f.isLimit) LimitPillBadge("LIMIT", compact = true)
                                                    }
                                                    Text(
                                                        text = (if (equipped) "● " else "") + f.label(profLang),
                                                        color = if (equipped) Color.White else OledColors.TextSecondary,
                                                        fontSize = 10.sp,
                                                        fontWeight = if (equipped) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    1 -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            unlockedTitlesList.take(20).forEach { tl ->
                                                Row(
                                                    modifier = Modifier
                                                        .clickable { onEquipTitle(tl.id) }
                                                        .padding(vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    ProfileTitleBadge(title = tl, compact = true)
                                                    if (tl.isLimit) LimitPillBadge("LIMIT", compact = true)
                                                }
                                            }
                                        }
                                    }
                                    else -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TrackMasteryTier.entries.reversed().chunked(3).forEach { rowTiers ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    rowTiers.forEach { tier ->
                                                        val cnt = rankedTracksList.count { it.tier == tier }
                                                        Row(
                                                            modifier = Modifier.weight(1f).padding(vertical = 2.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                        ) {
                                                            ValorantRankEmblem(tier = tier, size = 18.dp)
                                                            Text(
                                                                "${tier.label(profLang)} $cnt",
                                                                color = if (cnt > 0) Color(tier.colorHex) else OledColors.TextSecondary,
                                                                fontSize = 11.sp,
                                                                fontWeight = if (cnt > 0) FontWeight.Bold else FontWeight.Medium,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (rankedTracksList.isNotEmpty()) {
                                            val rankedPlayList = remember(rankedTracksList) { rankedTracksList.map { it.track } }
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                rankedTracksList.forEach { entry ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable { onPlayTrack(entry.track, rankedPlayList) }
                                                            .padding(vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        ValorantRankEmblem(tier = entry.tier, size = 20.dp)
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(entry.track.title, color = Color(0xFFF4F4F5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Text(entry.track.artist, color = OledColors.TextSecondary, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        }
                                                        Text(
                                                            "${entry.tier?.label(profLang).orEmpty()} · ${TrackMasteryTier.formatListenShort(entry.listenSec)}",
                                                            color = Color(entry.tier?.colorHex ?: 0xFFE4E4E7L),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Text(tr("Nghe một bài đủ 10 phút để lên hạng Sắt và hiện tại đây.", "Listen 10m to a song to unlock Iron rank."), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF202127))
                                                .clickable(onClick = onOpenShowcase)
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(tr("Mở tab Rank đĩa nhạc →", "Open Rank Tab →"), color = Color(0xFFF4F4F5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                ProfileFlexOverlay(frame = profile.avatarFrame, cardEffect = profile.profileCardEffect, modifier = Modifier.matchParentSize())
            }
        }

        // 3. Một khối menu đơn sắc gọn duy nhất bên dưới (gồm Sự kiện Noel & Gacha Tên không màu mè)
        item(key = "card_clean_menu") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF111214))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
            ) {
                ProfileCompactRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = tr("Sự kiện Giáng Sinh 2026 & Máy Gacha · LIMIT", "Christmas 2026 Event & Gumball · LIMIT"),
                    trailing = if (xmasClaimableCount > 0) "+$xmasClaimableCount vé" else "${profile.economy.snowballs} ❄",
                    trailingAccent = false,
                    onClick = onOpenXmasEvent,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.AutoGraph,
                    title = tr("Nhiệm vụ Gem hàng ngày", "Daily Gem Quests"),
                    trailing = if (claimableQuestsCount > 0) "+$claimableQuestsCount" else tr("Kiếm Gem", "Earn"),
                    trailingAccent = false,
                    onClick = onOpenQuests,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.EmojiEvents,
                    title = tr("Bộ sưu tập Danh hiệu", "Title Collection"),
                    trailing = if (unclaimedTitlesCount > 0) "+$unclaimedTitlesCount" else "${profile.economy.claimedTitleIds.size}/${ProfileTitle.entries.size}",
                    trailingAccent = unclaimedTitlesCount > 0,
                    onClick = { onOpenCustomize(3) },
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.Group,
                    title = tr("Bạn bè & Chat nhạc", "Friends & Music Chat"),
                    trailing = null,
                    onClick = onOpenFriends,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.LocalFireDepartment,
                    title = tr("Bảng xếp hạng nghe nhạc", "Listening Leaderboard"),
                    trailing = null,
                    onClick = onOpenLeaderboard,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.CloudUpload,
                    title = "${str.communityMusic} & ${str.beatStore}",
                    trailing = null,
                    onClick = onOpenCommunity,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.Equalizer,
                    title = "Audio Lab · EQ & Bass",
                    trailing = if (profile.audioLab.enabled) profile.audioLab.preset else tr("Tắt", "Off"),
                    trailingAccent = profile.audioLab.enabled,
                    onClick = onOpenAudioLab,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                ProfileCompactRow(
                    icon = Icons.Rounded.MusicNote,
                    title = tr("Gu thể loại yêu thích", "Favorite Genres"),
                    trailing = if (profile.selectedGenres.isEmpty()) tr("Chưa chọn", "None") else "${profile.selectedGenres.size}",
                    onClick = onEditGenres,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(OledColors.Divider))
                if (cloud.session != null) {
                    ProfileCompactRow(
                        icon = Icons.Rounded.Logout,
                        title = tr("Đăng xuất tài khoản", "Sign Out"),
                        trailing = null,
                        tint = Color(0xFFFF7A7A),
                        onClick = { showSignOutConfirm = true },
                    )
                } else {
                    ProfileCompactRow(
                        icon = Icons.Rounded.AccountCircle,
                        title = tr("Đăng nhập bằng Google", "Sign in with Google"),
                        trailing = tr("Khôi phục dữ liệu", "Restore data"),
                        trailingAccent = true,
                        onClick = onSignInGoogle,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileQuickTile(
    glyph: TecyGlyph,
    title: String,
    sub: String,
    accent: Color,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompact = LocalCompactPhone.current
    val isClassic = LocalUiStyle.current == UiStyle.CLASSIC
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isClassic) Color(0xFF141722) else OledColors.Surface)
            .border(1.dp, if (isClassic && badgeCount > 0) accent.copy(alpha = 0.55f) else OledColors.Divider, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = if (isCompact) 10.dp else 12.dp, vertical = if (isCompact) 10.dp else 11.dp),
    ) {
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFFFF3B5C))
                    .padding(horizontal = 5.5.dp, vertical = 1.dp),
            ) {
                Text("+$badgeCount", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(if (isCompact) 32.dp else 36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isClassic) accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center,
            ) {
                TecyIcon(glyph = glyph, size = if (isCompact) 17.dp else 19.dp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, color = OledColors.TextPrimary, fontSize = if (isCompact) 12.5.sp else 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(sub, color = if (badgeCount > 0) accent else OledColors.TextSecondary, fontSize = if (isCompact) 10.sp else 10.5.sp, fontWeight = FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ProfileCompactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    trailing: String?,
    trailingAccent: Boolean = false,
    tint: Color = OledColors.TextSecondary,
    onClick: () -> Unit,
) {
    val isCompact = LocalCompactPhone.current
    val isClassic = LocalUiStyle.current == UiStyle.CLASSIC
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = if (isCompact) 10.dp else 11.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(if (isCompact) 18.dp else 20.dp))
        Spacer(Modifier.width(11.dp))
        Text(title, color = if (tint == Color(0xFFFF7A7A)) tint else Color.White, fontSize = if (isCompact) 13.sp else 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                color = if (trailingAccent) OledColors.Accent else OledColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = OledColors.TextSecondary, modifier = Modifier.size(18.dp))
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
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = OledColors.TextPrimary, modifier = Modifier.size(22.dp))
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
                            val maxTrackSec = data.topTracks.first().totalSec.coerceAtLeast(1)
                            itemsIndexed(data.topTracks, key = { _, s -> "rt:${s.trackId}" }) { idx, stat ->
                                val ratio = (stat.totalSec.toFloat() / maxTrackSec.toFloat()).coerceIn(0.12f, 1f)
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
                                                Text(formatListenTotal(stat.totalSec), color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("${stat.playCount} lượt", color = OledColors.TextSecondary, fontSize = 11.sp)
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
                                            Text("${formatListenTotal(art.totalSec)} · ${art.playCount} lượt", color = OledColors.TextSecondary, fontSize = 11.5.sp)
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
                                        text = "${formatListenTotal(topArt.totalSec)} · ${topArt.playCount} lượt · chiếm ${summary.topArtistSharePct}% tổng thời gian",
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
                                        text = "${formatListenTotal(topSong.totalSec)} · ${topSong.playCount} lượt trọn bài",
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
