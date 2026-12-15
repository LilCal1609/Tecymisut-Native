package com.tecymisut.player.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecymisut.player.data.GachaEngine
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticRarity
import kotlinx.coroutines.delay

private const val SANDBOX_PREFS = "tecytest_sandbox_v1"
private const val SANDBOX_STATE_KEY = "gacha_state_json"

/**
 * TecyTest Sandbox Độc Lập — KHÔNG đăng nhập, KHÔNG Supabase, KHÔNG liên kết dữ liệu Tecymisut.
 * Gồm 2 tab gọn: [Gacha ✦] (tách riêng hoàn toàn khỏi Cửa hàng) và [Kho 50 Khung].
 */
@Composable
fun TecyTestSandboxApp(
    avatarFilePath: String?,
    onPickLocalAvatar: () -> Unit,
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences(SANDBOX_PREFS, Context.MODE_PRIVATE) }
    var state by remember { mutableStateOf(GachaEngine.decodeState(prefs.getString(SANDBOX_STATE_KEY, null))) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Gacha, 1 = Kho Khung
    var lowSpec by remember { mutableStateOf(false) }
    var revealResults by remember { mutableStateOf<List<GachaEngine.PullResult>?>(null) }
    var revealRefund by remember { mutableIntStateOf(0) }
    var showRatesModal by remember { mutableStateOf(false) }
    var showHistoryModal by remember { mutableStateOf(false) }
    var bannerIdx by remember { mutableIntStateOf(0) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    fun updateState(next: GachaEngine.State) {
        state = next
        prefs.edit().putString(SANDBOX_STATE_KEY, GachaEngine.encodeState(next)).apply()
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3600)
            bannerIdx = (bannerIdx + 1) % GachaEngine.mythicPool.size
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2200)
            toastMsg = null
        }
    }

    CompositionLocalProvider(LocalLowSpecMode provides lowSpec) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06070B))
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header độc lập + Thanh công cụ test nhanh
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D0F16))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "TecyTest Sandbox",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Chế độ test offline · Không đăng nhập · Độc lập",
                                color = Color(0xFF8E8E93),
                                fontSize = 11.sp,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF1A1F2E))
                                .border(1.dp, Color(0x552EE6A6), RoundedCornerShape(99.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "◆ ${state.gems} Gem",
                                color = Color(0xFF2EE6A6),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    // Nút tiện ích test nhanh (bơm Gem / mở hết 50 khung / Low-Spec / Reset)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SandboxChip("+10.000 Gem", Color(0xFF2EE6A6)) {
                            updateState(state.copy(gems = state.gems + 10_000))
                            toastMsg = "+10.000 Gem test"
                        }
                        SandboxChip("Mở hết 50 khung", Color(0xFFFACC15)) {
                            updateState(state.copy(ownedFrames = GachaEngine.pool.map { it.name }.toSet()))
                            toastMsg = "Đã mở đủ 50/50 khung để soi!"
                        }
                        SandboxChip(if (lowSpec) "Máy yếu: BẬT" else "Máy yếu: TẮT", Color(0xFF94A3B8)) {
                            lowSpec = !lowSpec
                        }
                        SandboxChip("Reset test", Color(0xFFF87171)) {
                            updateState(GachaEngine.State())
                            toastMsg = "Đã reset Gem & Kho Gacha"
                        }
                    }
                }

                // Nội dung chính theo Tab (0 = Gacha riêng biệt, 1 = Kho 50 khung)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (activeTab == 0) {
                        GachaBannerView(
                            state = state,
                            featuredFrame = GachaEngine.mythicPool[bannerIdx],
                            avatarFilePath = avatarFilePath,
                            onPull = { cnt ->
                                val out = GachaEngine.pull(state, cnt)
                                if (out.success) {
                                    updateState(out.state)
                                    revealResults = out.results
                                    revealRefund = out.totalRefund
                                } else {
                                    toastMsg = out.error
                                }
                            },
                            onOpenRates = { showRatesModal = true },
                            onOpenHistory = { showHistoryModal = true },
                        )
                    } else {
                        SandboxInventoryView(
                            state = state,
                            avatarFilePath = avatarFilePath,
                            onPickLocalAvatar = onPickLocalAvatar,
                            onEquip = { frame ->
                                updateState(state.copy(equippedFrame = frame))
                                toastMsg = "Đang đeo: ${frame.label}"
                            },
                        )
                    }
                }

                // 2 Tab dưới cùng gọn gàng: Gacha ✦ (tách riêng) & Kho Khung
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D0F16))
                        .border(0.5.dp, Color(0x1FFFFFFF))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SandboxTabButton(
                        title = "Gacha ✦",
                        subtitle = "Quay 50 khung",
                        selected = activeTab == 0,
                        accent = Color(0xFFFF4D6D),
                        modifier = Modifier.weight(1f),
                        onClick = { activeTab = 0 },
                    )
                    SandboxTabButton(
                        title = "Kho Khung",
                        subtitle = "${state.ownedFrames.size}/50 đã mở",
                        selected = activeTab == 1,
                        accent = Color(0xFF2EE6A6),
                        modifier = Modifier.weight(1f),
                        onClick = { activeTab = 1 },
                    )
                }
            }

            // Overlay kết quả Gacha có flash độ hiếm + xem khung chạy 60fps thật!
            AnimatedVisibility(
                visible = revealResults != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180)),
            ) {
                revealResults?.let { list ->
                    GachaRevealOverlay(
                        results = list,
                        totalRefund = revealRefund,
                        avatarFilePath = avatarFilePath,
                        onEquip = { frame ->
                            updateState(state.copy(equippedFrame = frame))
                            toastMsg = "Đã đeo: ${frame.label}"
                        },
                        onClose = { revealResults = null },
                    )
                }
            }

            // Modal Tỉ lệ rơi (Drop Rates)
            if (showRatesModal) {
                GachaInfoModal(title = "Tỉ lệ rơi & Bảo hiểm Pity", onDismiss = { showRatesModal = false }) {
                    RateRow("Mythical (5 khung cực Peak)", "1.5% · Bảo hiểm 60 lượt", Color(0xFFFF4D6D), "+400 Gem khi trùng")
                    RateRow("Legendary (10 khung siêu VIP)", "6.5% · Bảo hiểm 15 lượt", Color(0xFFFFB300), "+180 Gem khi trùng")
                    RateRow("Epic (20 khung điêu khắc)", "27.0% · Quay ×10 chắc chắn có", Color(0xFFC084FC), "+60 Gem khi trùng")
                    RateRow("Uncommon (15 khung tinh gọn)", "65.0%", Color(0xFF22C55E), "+25 Gem khi trùng")
                }
            }

            // Modal Lịch sử quay
            if (showHistoryModal) {
                GachaInfoModal(title = "Lịch sử quay (${state.totalPulls} lượt)", onDismiss = { showHistoryModal = false }) {
                    if (state.history.isEmpty()) {
                        Text("Chưa có lượt quay nào.", color = Color(0xFF8E8E93), fontSize = 13.sp)
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(320.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(state.history) { item ->
                                val f = AvatarFrame.entries.firstOrNull { it.name == item.frameId }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF161923))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(f?.label ?: item.frameId, color = Color(item.rarity.colorHex), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        Text(item.rarity.label, color = Color(0xFF94A3B8), fontSize = 10.5.sp)
                                    }
                                    Text(
                                        text = if (item.isNew) "MỚI!" else "+${item.refundGems} Gem",
                                        color = if (item.isNew) Color(0xFF2EE6A6) else Color(0xFFFACC15),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Toast thông báo nhỏ trên cùng
            toastMsg?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xE611141E))
                        .border(1.dp, Color(0x662EE6A6), RoundedCornerShape(99.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                ) {
                    Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun GachaBannerView(
    state: GachaEngine.State,
    featuredFrame: AvatarFrame,
    avatarFilePath: String?,
    onPull: (Int) -> Unit,
    onOpenRates: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            // Thẻ Banner Gacha chính
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1D102A), Color(0xFF0E111A), Color(0xFF090B11))
                        )
                    )
                    .border(1.dp, Color(0x55FF4D6D), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "VÒNG QUAY KHUNG 3D · 50 MẪU",
                        color = Color(0xFFFF8FAB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tỉ lệ",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF181C29))
                                .clickable(onClick = onOpenRates)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                        Text(
                            text = "Lịch sử",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF181C29))
                                .clickable(onClick = onOpenHistory)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                AvatarCircle(
                    avatarPath = avatarFilePath,
                    name = "T",
                    size = 128.dp,
                    frame = featuredFrame,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "MYTHICAL TIÊU ĐIỂM · ${featuredFrame.label}",
                    color = Color(0xFFFEF08A),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = featuredFrame.desc,
                    color = Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                // 2 Thanh Pity rõ ràng
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF121520))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PityBar("Bảo hiểm Mythical", state.pityMythic, GachaEngine.PITY_MYTHIC_MAX, Color(0xFFFF4D6D))
                    PityBar("Bảo hiểm Legendary+", state.pityLegendary, GachaEngine.PITY_LEGENDARY_MAX, Color(0xFFFFB300))
                }

                // 2 Nút quay x1 & x10
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E2436))
                            .border(1.dp, Color(0x5538BDF8), RoundedCornerShape(14.dp))
                            .clickable { onPull(1) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Quay ×1", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Text("◆ ${GachaEngine.SINGLE_COST} Gem", color = Color(0xFF7DD3FC), fontSize = 11.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.25f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFE11D48), Color(0xFFF59E0B))))
                            .clickable { onPull(10) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Quay ×10 ✦", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Black)
                            Text("◆ ${GachaEngine.TEN_COST} Gem · Chắc chắn Epic+", color = Color(0xFFFFFBEB), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Hàng 5 khung Mythical trong banner
        item {
            Text("5 Khung Mythical cực Peak trong bể quay", color = Color(0xFFFF8FAB), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GachaEngine.mythicPool.forEach { f ->
                    val owned = f.name in state.ownedFrames
                    Column(
                        modifier = Modifier
                            .width(106.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF11141E))
                            .border(1.dp, if (owned) Color(0x992EE6A6) else Color(0x44FF4D6D), RoundedCornerShape(14.dp))
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AvatarCircle(avatarPath = avatarFilePath, name = "M", size = 64.dp, frame = f)
                        Text(f.label, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (owned) "Đã sở hữu" else "1.5%",
                            color = if (owned) Color(0xFF2EE6A6) else Color(0xFFFF4D6D),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SandboxInventoryView(
    state: GachaEngine.State,
    avatarFilePath: String?,
    onPickLocalAvatar: () -> Unit,
    onEquip: (AvatarFrame) -> Unit,
) {
    var filter by remember { mutableStateOf("ALL") }
    val allList = remember {
        GachaEngine.pool + AvatarFrame.entries.filter { it.lottieAsset != null }
    }
    val filtered = remember(filter) {
        when (filter) {
            "MYTHIC" -> GachaEngine.mythicPool
            "LEGENDARY" -> GachaEngine.legendaryPool
            "EPIC" -> GachaEngine.epicPool
            "UNCOMMON" -> GachaEngine.uncommonPool
            "LOTTIE" -> AvatarFrame.entries.filter { it.lottieAsset != null }
            else -> allList
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Thẻ đeo thử trực tiếp + chọn ảnh thật từ máy
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF11141E))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AvatarCircle(
                avatarPath = avatarFilePath,
                name = "T",
                size = 86.dp,
                frame = state.equippedFrame,
                onClick = onPickLocalAvatar,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (state.equippedFrame == AvatarFrame.NONE) "Chưa đeo khung" else state.equippedFrame.label,
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "${state.equippedFrame.rarity.label} · Sở hữu ${state.ownedFrames.size}/50 khung 3D",
                    color = Color(state.equippedFrame.rarity.colorHex),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Chạm ảnh đại diện để chọn ảnh thật từ máy",
                    color = Color(0xFF8E8E93),
                    fontSize = 11.sp,
                )
            }
        }

        // Lọc theo độ hiếm
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "ALL" to "Tất cả (54)",
                "MYTHIC" to "Mythical (5)",
                "LEGENDARY" to "Legendary (10)",
                "EPIC" to "Epic (20)",
                "UNCOMMON" to "Uncommon (15)",
                "LOTTIE" to "Lottie (4)",
            ).forEach { (k, lbl) ->
                val sel = filter == k
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (sel) Color(0xFF2EE6A6) else Color(0xFF151925))
                        .clickable { filter = k }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(lbl, color = if (sel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Lưới khung 2 cột
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filtered, key = { it.name }) { frame ->
                val owned = frame.lottieAsset != null || (frame.name in state.ownedFrames)
                val equipped = state.equippedFrame == frame
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (equipped) Color(0xFF152328) else Color(0xFF10131C))
                        .border(
                            width = if (equipped) 1.6.dp else 1.dp,
                            color = if (equipped) Color(0xFF2EE6A6) else Color(frame.rarity.colorHex).copy(alpha = if (owned) 0.45f else 0.16f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { if (owned) onEquip(frame) }
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                        .alpha(if (owned) 1f else 0.48f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AvatarCircle(avatarPath = avatarFilePath, name = "T", size = 76.dp, frame = frame)
                    Text(frame.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = when {
                            equipped -> "✓ Đang đeo"
                            owned -> frame.rarity.label
                            else -> "Khóa · Quay Gacha"
                        },
                        color = if (equipped) Color(0xFF2EE6A6) else Color(frame.rarity.colorHex),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun GachaRevealOverlay(
    results: List<GachaEngine.PullResult>,
    totalRefund: Int,
    avatarFilePath: String?,
    onEquip: (AvatarFrame) -> Unit,
    onClose: () -> Unit,
) {
    val bestRarity = remember(results) {
        results.maxByOrNull {
            when (it.frame.rarity) {
                CosmeticRarity.MYTHIC -> 4
                CosmeticRarity.LEGENDARY -> 3
                CosmeticRarity.EPIC -> 2
                else -> 1
            }
        }?.frame?.rarity ?: CosmeticRarity.UNCOMMON
    }
    val flash = remember { Animatable(1f) }
    LaunchedEffect(results) {
        flash.snapTo(1f)
        flash.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF206070D)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = when (bestRarity) {
                    CosmeticRarity.MYTHIC -> "🔥 TRÚNG MYTHICAL CỰC PEAK! 🔥"
                    CosmeticRarity.LEGENDARY -> "👑 TRÚNG LEGENDARY SIÊU VIP!"
                    CosmeticRarity.EPIC -> "💎 TRÚNG EPIC SỬ THI!"
                    else -> "✨ KẾT QUẢ QUAY GACHA"
                },
                color = Color(bestRarity.colorHex),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
            )
            if (totalRefund > 0) {
                Text("Hoàn lại +$totalRefund Gem từ khung trùng", color = Color(0xFFFACC15), fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))

            if (results.size == 1) {
                val r = results.first()
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF121521))
                            .border(1.8.dp, Color(r.frame.rarity.colorHex), RoundedCornerShape(22.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AvatarCircle(avatarPath = avatarFilePath, name = "T", size = 136.dp, frame = r.frame)
                        Text(r.frame.rarity.label.uppercase(), color = Color(r.frame.rarity.colorHex), fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                        Text(r.frame.label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Text(r.frame.desc, color = Color(0xFF94A3B8), fontSize = 12.sp, textAlign = TextAlign.Center)
                        Text(
                            text = if (r.isNew) "✦ MỚI MỞ KHÓA" else "Trùng · Hoàn +${r.refundGems} Gem",
                            color = if (r.isNew) Color(0xFF2EE6A6) else Color(0xFFFACC15),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF2EE6A6))
                                .clickable { onEquip(r.frame); onClose() }
                                .padding(horizontal = 22.dp, vertical = 9.dp),
                        ) {
                            Text("Trang bị ngay", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(results) { r ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF121521))
                                .border(1.2.dp, Color(r.frame.rarity.colorHex), RoundedCornerShape(14.dp))
                                .clickable { onEquip(r.frame) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AvatarCircle(avatarPath = avatarFilePath, name = "T", size = 66.dp, frame = r.frame)
                            Text(r.frame.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${r.frame.rarity.label} · ${if (r.isNew) "MỚI!" else "+${r.refundGems}◆"}",
                                color = Color(r.frame.rarity.colorHex),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1E2333))
                    .clickable(onClick = onClose)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Đóng & Quay tiếp", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Tia chớp màu độ hiếm khi mở rương
        if (flash.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(bestRarity.colorHex).copy(alpha = flash.value * 0.78f)),
            )
        }
    }
}

@Composable
private fun PityBar(label: String, cur: Int, max: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("$cur / $max", color = color, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
        LinearProgressIndicator(
            progress = { (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = color,
            trackColor = Color(0xFF222638),
        )
    }
}

@Composable
private fun SandboxChip(text: String, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(Color(0xFF161A26))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(text, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SandboxTabButton(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Color(0xFF141824))
            .border(1.dp, if (selected) accent else Color(0x18FFFFFF), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, color = if (selected) accent else Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Color(0xFF94A3B8), fontSize = 10.sp)
    }
}

@Composable
private fun GachaInfoModal(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF10131D))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("Đóng", color = Color(0xFF2EE6A6), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onDismiss))
            }
            content()
        }
    }
}

@Composable
private fun RateRow(tier: String, rate: String, col: Color, dup: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF171B29))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(tier, color = col, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            Text(dup, color = Color(0xFF94A3B8), fontSize = 10.5.sp)
        }
        Text(rate, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}
