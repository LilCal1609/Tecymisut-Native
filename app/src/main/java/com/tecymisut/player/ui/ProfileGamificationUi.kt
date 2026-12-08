package com.tecymisut.player.ui

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.model.AppChangelog
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticCombo
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.PROFILE_CARD_PALETTE
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.QuestEngine
import com.tecymisut.player.model.QuestPeriod
import com.tecymisut.player.model.QuestStatus
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.TitleCategory
import com.tecymisut.player.model.cardPaletteLabel

/**
 * Màn Tùy chỉnh giao diện AAA (v1.2.34 — Gọn 3 tab chính + Lưới 2 cột + Live Preview có nút Thử Flex):
 * 0 = Khung & Thẻ (sub: Khung AVT · Hiệu ứng thẻ)
 * 1 = Tên & Danh hiệu (sub: Tên & Phông · Danh hiệu)
 * 2 = Hồ sơ & Màu (Ảnh đại diện · Tên hiển thị · Lưới 33 Màu thẻ OLED)
 * Giữ tương thích ngược initialTab cũ: 0,1 -> tab 0; 2,3 -> tab 1; 4,5 -> tab 2.
 */
@Composable
fun ProfileCustomizeScreen(
    library: LibrarySnapshot,
    initialTab: Int = 0,
    onPickAvatar: () -> Unit,
    onRename: (String) -> Unit,
    onChangeCardColor: (Long) -> Unit,
    onChangeFrame: (AvatarFrame) -> Unit,
    onChangeCardEffect: (ProfileCardEffect) -> Unit,
    onChangeNameEffect: (NameEffect) -> Unit,
    onChangeNameFont: (NameFont) -> Unit,
    onChangeTitle: (String?) -> Unit,
    onClaimTitle: (ProfileTitle) -> Boolean,
    onOpenStore: () -> Unit,
    onOpenQuests: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val en = lang == AppLanguage.EN
    val profile = library.profile
    val eco = profile.economy

    var activeTab by remember(initialTab) {
        mutableIntStateOf(
            when (initialTab) {
                0, 1 -> 0
                2, 3 -> 1
                else -> 2
            }
        )
    }
    var visualSub by remember(initialTab) { mutableIntStateOf(if (initialTab == 1) 1 else 0) }
    var identitySub by remember(initialTab) { mutableIntStateOf(if (initialTab == 3) 1 else 0) }
    var flexReplayNonce by remember { mutableIntStateOf(0) }
    var draftName by remember(profile.name) { mutableStateOf(profile.name) }
    var titleCategoryFilter by remember { mutableStateOf<TitleCategory?>(null) }

    val allRecap = remember(library.listenEvents) { LibraryStore.buildRecap(library.listenEvents, RecapPeriod.ALL) }
    val totalListenSec = maxOf(library.totalListenSec, allRecap.totalSeconds)
    val eligibleTitles = remember(allRecap, library.liked.size, library.playlists.size, library.linkedCollections.size, library.listenEvents.size, eco) {
        ProfileCosmetics.unlockedTitlesFor(
            recap = allRecap,
            likedCount = library.liked.size,
            collectionCount = library.playlists.size + library.linkedCollections.size,
            events = library.listenEvents,
            economy = eco,
        )
    }
    val unclaimedTitles = remember(eligibleTitles, eco.claimedTitleIds) {
        eligibleTitles.filter { it.id !in eco.claimedTitleIds }
    }
    val activeTitle = remember(profile.selectedTitleId, eco.claimedTitleIds, eligibleTitles) {
        val chosen = ProfileTitle.byId(profile.selectedTitleId)
        val ok = chosen != null && (chosen.id in eco.claimedTitleIds || (chosen == ProfileTitle.NEWBIE && chosen in eligibleTitles))
        if (ok) chosen else null
    }
    val genreCounts = remember(library.listenEvents) { ProfileCosmetics.genrePlayCounts(library.listenEvents) }
    val frameRows = remember { AvatarFrame.entries.chunked(2) }
    val cardEffectRows = remember { ProfileCardEffect.entries.chunked(2) }
    val colorRows = remember { PROFILE_CARD_PALETTE.chunked(6) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header gọn
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("Tùy chỉnh Hồ sơ", "Customize Studio"), color = OledColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    Text(
                        tr("Gọn 3 tab · Lưới 2 cột · Thử Flex trực tiếp", "Clean 3 tabs · 2-col grid · Instant Flex preview"),
                        color = OledColors.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
                    TecyIcon(TecyGlyph.GEM, size = 14.dp)
                    Text("${eco.gems}", color = Color(0xFF7DD3FC), fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
            }

            // Pinned Live Preview thẻ VIP (có AAA Card VFX + Impact Shake + nút ▶ Thử Flex)
            val cardTint = Color(profile.profileCardColorHex)
            val frameAccent = Color(profile.avatarFrame.colors.first())
            val pvFlexTheme = remember(profile.avatarFrame, profile.profileCardEffect) {
                resolveProfileFlexTheme(profile.avatarFrame, profile.profileCardEffect)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .flexImpactShake(
                        if (pvFlexTheme != ProfileFlexTheme.NONE) "${profile.avatarFrame}:${profile.profileCardEffect}:$flexReplayNonce" else null
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.radialGradient(colors = listOf(cardTint, Color(0xFF0A0D14)), radius = 620f))
                    .border(
                        1.2.dp,
                        Brush.linearGradient(listOf(frameAccent.copy(alpha = 0.55f), Color.White.copy(alpha = 0.18f))),
                        RoundedCornerShape(22.dp),
                    ),
            ) {
                ProfileCardEffectOverlay(
                    effect = profile.profileCardEffect,
                    modifier = Modifier.matchParentSize(),
                )
                ProfileFlexOverlay(
                    frame = profile.avatarFrame,
                    cardEffect = profile.profileCardEffect,
                    modifier = Modifier.matchParentSize(),
                    replayNonce = flexReplayNonce,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarCircle(
                        avatarPath = profile.avatarPath,
                        name = profile.name,
                        size = 80.dp,
                        onClick = onPickAvatar,
                        showCameraBadge = activeTab == 2,
                        frame = profile.avatarFrame,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("XEM TRƯỚC TRỰC TIẾP", "LIVE PREVIEW"), color = Color.White.copy(alpha = 0.65f), fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                        StyledProfileName(text = profile.name, effect = profile.nameEffect, fontSize = 20.sp, font = profile.nameFont)
                        if (activeTitle != null) {
                            ProfileTitleBadge(title = activeTitle)
                        } else {
                            Text(
                                text = "${profile.avatarFrame.displayLabel(lang, true)} · ${profile.profileCardEffect.label(lang)}",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                // Nút thử lại Flex ngay góc phải trên thẻ preview
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xB8070A12))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                        .clickable { flexReplayNonce += 1 }
                        .padding(horizontal = 10.dp, vertical = 4.5.dp),
                ) {
                    Text(
                        text = tr("▶ Thử Flex", "▶ Test Flex"),
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            // 3 Tab phân đoạn gọn (Segmented Bar) thay thế 6 tab cuộn ngang dài
            val mainTabs = listOf(
                tr("Khung & Thẻ", "Frames & VFX"),
                if (unclaimedTitles.isNotEmpty()) tr("Tên & DH (+${unclaimedTitles.size})", "Identity (+${unclaimedTitles.size})") else tr("Tên & Danh hiệu", "Name & Titles"),
                tr("Hồ sơ & Màu", "Profile & Color"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                mainTabs.forEachIndexed { idx, label ->
                    val sel = activeTab == idx
                    val highlight = idx == 1 && unclaimedTitles.isNotEmpty() && !sel
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    sel -> OledColors.Accent
                                    highlight -> Color(0xFFFFD54F).copy(alpha = 0.18f)
                                    else -> Color.Transparent
                                }
                            )
                            .clickable { activeTab = idx }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = when {
                                sel -> Color.Black
                                highlight -> Color(0xFFFFD54F)
                                else -> Color(0xFFCBD5E1)
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false,
                        )
                    }
                }
            }

            // Sub-pills gọn theo từng nhóm tab
            if (activeTab == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(
                        0 to tr("Khung AVT (${AvatarFrame.entries.size})", "Frames (${AvatarFrame.entries.size})"),
                        1 to tr("Hiệu ứng Thẻ (${ProfileCardEffect.entries.size})", "Card VFX (${ProfileCardEffect.entries.size})"),
                    ).forEach { (subIdx, lbl) ->
                        val sel = visualSub == subIdx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) Color(0xFF38BDF8).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                .border(1.dp, if (sel) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.10f), RoundedCornerShape(99.dp))
                                .clickable { visualSub = subIdx }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(lbl, color = if (sel) Color.White else Color(0xFFCBD5E1), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = tr("Cửa hàng →", "Store →"),
                        color = Color(0xFF7DD3FC),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.clickable(onClick = onOpenStore),
                    )
                }
                Spacer(Modifier.height(4.dp))
            } else if (activeTab == 1) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        0 to tr("Tên & Phông chữ", "Name VFX & Fonts"),
                        1 to if (unclaimedTitles.isNotEmpty()) tr("Danh hiệu (+${unclaimedTitles.size})", "Titles (+${unclaimedTitles.size})") else tr("Danh hiệu (${ProfileTitle.entries.size})", "Titles (${ProfileTitle.entries.size})"),
                    ).forEach { (subIdx, lbl) ->
                        val sel = identitySub == subIdx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) Color(0xFF38BDF8).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                .border(1.dp, if (sel) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.10f), RoundedCornerShape(99.dp))
                                .clickable { identitySub = subIdx }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(lbl, color = if (sel) Color.White else Color(0xFFCBD5E1), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            // Nội dung từng tab
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when {
                    // Tab 0 · Sub 0: Lưới 2 cột Khung AVT
                    activeTab == 0 && visualSub == 0 -> {
                        items(frameRows, key = { row -> "frow:${row.first().name}" }) { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                row.forEach { frame ->
                                    val unlocked = frame.isUnlocked(totalListenSec, eco.ownedFrames)
                                    val selected = profile.avatarFrame == frame
                                    val rarityCol = Color(frame.rarity.colorHex)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(if (selected) OledColors.Accent.copy(alpha = 0.13f) else Color(0xFF141825))
                                            .border(
                                                width = if (selected) 1.6.dp else 1.dp,
                                                color = if (selected) OledColors.Accent else rarityCol.copy(alpha = 0.26f),
                                                shape = RoundedCornerShape(18.dp),
                                            )
                                            .clickable {
                                                when {
                                                    unlocked -> {
                                                        onChangeFrame(frame)
                                                        flexReplayNonce += 1
                                                    }
                                                    frame.isStoreItem -> onOpenStore()
                                                    frame.isTitleReward -> {
                                                        activeTab = 1
                                                        identitySub = 1
                                                        Toast.makeText(ctx, frame.unlockHint(lang), Toast.LENGTH_SHORT).show()
                                                    }
                                                    else -> Toast.makeText(ctx, trLang(lang, "Mở khoá khi: ${frame.unlockHint(lang)}", "Unlock via: ${frame.unlockHint(lang)}"), Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(10.dp),
                                    ) {
                                        if (frame.hasAaaBadge()) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(Color(0x33FFD54F))
                                                    .border(0.8.dp, Color(0x88FFD54F), RoundedCornerShape(99.dp))
                                                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                            ) {
                                                Text("AAA", color = Color(0xFFFFD54F), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Spacer(Modifier.height(2.dp))
                                            AvatarCircle(
                                                avatarPath = profile.avatarPath,
                                                name = profile.name,
                                                size = 64.dp,
                                                frame = frame,
                                                secretLocked = frame.isSecret && !unlocked,
                                            )
                                            Text(
                                                text = frame.displayLabel(lang, unlocked),
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                if (selected) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(13.dp))
                                                } else if (!unlocked) {
                                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = rarityCol, modifier = Modifier.size(12.dp))
                                                }
                                                Text(
                                                    text = if (selected) tr("Đang đeo", "Equipped") else if (unlocked) tr("Đã mở · Đeo", "Equip") else frame.unlockHint(lang),
                                                    color = if (unlocked) OledColors.Accent else rarityCol,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Tab 0 · Sub 1: Lưới 2 cột Hiệu ứng Thẻ Profile VFX
                    activeTab == 0 && visualSub == 1 -> {
                        items(cardEffectRows, key = { row -> "cerow:${row.first().name}" }) { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                row.forEach { ce ->
                                    val unlocked = ce.isUnlocked(eco.ownedCardEffects)
                                    val selected = profile.profileCardEffect == ce
                                    val rarityCol = Color(ce.rarity.colorHex)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(112.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(if (selected) OledColors.Accent.copy(alpha = 0.14f) else Color(0xFF101522))
                                            .border(
                                                width = if (selected) 1.6.dp else 1.dp,
                                                color = if (selected) OledColors.Accent else rarityCol.copy(alpha = 0.30f),
                                                shape = RoundedCornerShape(18.dp),
                                            )
                                            .clickable {
                                                if (unlocked) {
                                                    onChangeCardEffect(ce)
                                                    flexReplayNonce += 1
                                                } else onOpenStore()
                                            },
                                    ) {
                                        ProfileCardEffectOverlay(effect = ce, modifier = Modifier.matchParentSize())
                                        if (ce.hasAaaCardVfx()) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(7.dp)
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(Color(0x44FFD54F))
                                                    .border(0.8.dp, Color(0x99FFD54F), RoundedCornerShape(99.dp))
                                                    .padding(horizontal = 5.5.dp, vertical = 1.dp),
                                            ) {
                                                Text("AAA", color = Color(0xFFFFD54F), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .fillMaxWidth()
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC090C14))))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(ce.label(lang), color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(12.dp))
                                                else if (!unlocked) Icon(Icons.Rounded.Lock, contentDescription = null, tint = rarityCol, modifier = Modifier.size(11.dp))
                                                Text(
                                                    text = if (selected) tr("Đang dùng", "Active") else if (unlocked) tr("Áp dụng", "Apply") else ce.unlockHint(lang),
                                                    color = if (unlocked) OledColors.Accent else rarityCol,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Tab 1 · Sub 0: Tên VFX & Phông chữ
                    activeTab == 1 && identitySub == 0 -> {
                        item(key = "name_font_picker") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(tr("Phông chữ Tên", "Display Name Font"), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = tr("Mở Cửa hàng →", "Open Store →"),
                                        color = OledColors.Accent,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable(onClick = onOpenStore),
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    items(NameFont.entries, key = { "nf:${it.name}" }) { nf ->
                                        val unlocked = nf.isUnlocked(eco.ownedNameFonts)
                                        val selected = profile.nameFont == nf
                                        val accent = Color(nf.accentHex)
                                        Column(
                                            modifier = Modifier
                                                .width(138.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (selected) accent.copy(alpha = 0.16f) else Color(0xFF151823))
                                                .border(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) accent else Color.White.copy(alpha = 0.10f),
                                                    shape = RoundedCornerShape(16.dp),
                                                )
                                                .clickable {
                                                    if (unlocked) onChangeNameFont(nf) else onOpenStore()
                                                }
                                                .padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(36.dp),
                                                contentAlignment = Alignment.CenterStart,
                                            ) {
                                                StyledProfileName(
                                                    text = profile.name.ifBlank { "Tecymisut" },
                                                    effect = profile.nameEffect,
                                                    fontSize = 18.sp,
                                                    font = nf,
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    nf.label(lang),
                                                    color = Color.White.copy(alpha = 0.88f),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                when {
                                                    selected -> Icon(Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                                                    unlocked -> Text(tr("Có", "Free"), color = OledColors.Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    else -> GemAmountLabel("${nf.gemPrice}", color = Color(0xFF7DD3FC), fontSize = 10.sp, fontWeight = FontWeight.Bold, iconSize = 11.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "ne_section_header") {
                            Text(
                                tr("Màu & Hiệu ứng Hạt Tên", "Name Color & Particle VFX"),
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(NameEffect.entries, key = { "ne:${it.name}" }) { eff ->
                            val unlocked = eff.isUnlocked(totalListenSec, eco.ownedNameEffects)
                            val selected = profile.nameEffect == eff
                            val rarityCol = Color(eff.rarity.colorHex)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) OledColors.Accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) OledColors.Accent else rarityCol.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable {
                                        when {
                                            unlocked -> onChangeNameEffect(eff)
                                            eff.isStoreItem -> onOpenStore()
                                            else -> Toast.makeText(ctx, trLang(lang, "Mở khoá khi: ${eff.unlockHint(lang)}", "Unlock via: ${eff.unlockHint(lang)}"), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    StyledProfileName(text = "${profile.name} · ${eff.label(lang)}", effect = eff, fontSize = 15.5.sp, font = profile.nameFont)
                                    Text(
                                        text = if (unlocked) (if (selected) tr("Đang sử dụng", "Equipped") else tr("Đã mở khoá · Chạm để áp dụng", "Unlocked · Tap to equip")) else eff.unlockHint(lang),
                                        color = if (unlocked) OledColors.Accent else rarityCol,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                                } else if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Tab 1 · Sub 1: Danh hiệu
                    activeTab == 1 && identitySub == 1 -> {
                        item(key = "title_filter_row") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        tr("Đã nhận ${eco.claimedTitleIds.size}/${ProfileTitle.entries.size} danh hiệu", "Claimed ${eco.claimedTitleIds.size}/${ProfileTitle.entries.size} titles"),
                                        color = OledColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (profile.selectedTitleId != null) {
                                        Text(
                                            text = tr("Ẩn danh hiệu", "Hide title"),
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.White.copy(alpha = 0.08f))
                                                .clickable { onChangeTitle(null) }
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    val filterItems = listOf<Triple<TitleCategory?, TecyGlyph?, String>>(
                                        Triple(null, null, tr("Tất cả (${ProfileTitle.entries.size})", "All (${ProfileTitle.entries.size})")),
                                        Triple(TitleCategory.MYTHIC, TecyGlyph.FLAME, "${TitleCategory.MYTHIC.label(lang)} (${ProfileTitle.entries.count { it.category == TitleCategory.MYTHIC }})"),
                                        Triple(TitleCategory.GENERAL, TecyGlyph.TROPHY, "${TitleCategory.GENERAL.label(lang)} (${ProfileTitle.entries.count { it.category == TitleCategory.GENERAL }})"),
                                        Triple(TitleCategory.GENRE, TecyGlyph.MUSIC_NOTE, "${TitleCategory.GENRE.label(lang)} (${ProfileTitle.entries.count { it.category == TitleCategory.GENRE }})"),
                                    )
                                    filterItems.forEach { (cat, glyph, lbl) ->
                                        val sel = titleCategoryFilter == cat
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                                                .clickable { titleCategoryFilter = cat }
                                                .padding(horizontal = 11.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            if (glyph != null) {
                                                TecyIcon(glyph, size = 12.dp, tint = if (sel) Color.Black else null)
                                            }
                                            Text(lbl, color = if (sel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        val visibleTitles = ProfileTitle.entries
                            .filter { titleCategoryFilter == null || it.category == titleCategoryFilter }
                            .sortedByDescending { t ->
                                when {
                                    t in eligibleTitles && t.id !in eco.claimedTitleIds -> 4
                                    t.id in eco.claimedTitleIds -> 3
                                    t.category == TitleCategory.MYTHIC -> 2
                                    t.rewardFrame != null -> 1
                                    else -> 0
                                }
                            }

                        items(visibleTitles, key = { "tl:${it.id}" }) { title ->
                            val eligible = title in eligibleTitles
                            val claimed = title.id in eco.claimedTitleIds
                            val revealed = !title.isSecret || claimed || eligible
                            val equipped = profile.selectedTitleId == title.id && claimed
                            val tint = Color(title.colorHex)
                            val isMythic = title.category == TitleCategory.MYTHIC
                            val extraProgress = when (title) {
                                ProfileTitle.ETERNAL_SOVEREIGN -> if (en) "${totalListenSec / 3600}/10,000 hrs" else "${totalListenSec / 3600}/10.000 giờ"
                                ProfileTitle.MUSIC_IS_LIFE -> if (en) "${totalListenSec / 3600}/1,000 hrs" else "${totalListenSec / 3600}/1.000 giờ"
                                ProfileTitle.MUSIC_WIZARD -> if (en) "${eco.communityUploadCount}/100 uploads" else "${eco.communityUploadCount}/100 bài đăng"
                                ProfileTitle.TIME_CONTROLLER -> if (eligible) tr("Đã hoàn thành 7 ngày liên tiếp", "7-day streak achieved") else tr("Nghe ≥90% vào 1 khung giờ suốt 7 ngày liền", "Listen ≥90% in 1 time slot for 7 days")
                                ProfileTitle.MIDNIGHT_PHANTOM -> "${allRecap.timeOfDaySeconds.getOrElse(3) { 0 } / 3600}/20 ${tr("giờ đêm", "night hrs")}"
                                ProfileTitle.SOLAR_EMPEROR -> "${(allRecap.timeOfDaySeconds.getOrElse(0) { 0 } + allRecap.timeOfDaySeconds.getOrElse(1) { 0 }) / 3600}/20 ${tr("giờ ngày", "day hrs")}"
                                ProfileTitle.INFINITE_LOOP -> "${allRecap.topTracks.maxOfOrNull { it.playCount } ?: 0}/100 ${tr("lượt", "plays")}"
                                ProfileTitle.GRAND_EXPLORER -> "${allRecap.uniqueTracks}/300 ${tr("bài", "tracks")}"
                                ProfileTitle.DEVOTED_STAN -> "${allRecap.topArtists.maxOfOrNull { it.playCount } ?: 0}/150 ${tr("lượt", "plays")}"
                                ProfileTitle.IRON_STREAK -> "${allRecap.longestStreakDays}/30 ${tr("ngày", "days")}"
                                ProfileTitle.MUSIC_AMBASSADOR -> "${eco.totalMusicChatsSent}/50 ${tr("bài chia sẻ", "shares")}"
                                ProfileTitle.HEART_CURATOR -> "${library.liked.size}/150 ${tr("yêu thích", "favorites")}"
                                else -> if (title.category == TitleCategory.GENRE) "${genreCounts[title] ?: 0}/20 ${tr("lượt", "plays")}" else null
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        when {
                                            eligible && !claimed -> Brush.linearGradient(listOf(Color(0xFF2D250F), Color(0xFF141824)))
                                            isMythic -> Brush.linearGradient(listOf(tint.copy(alpha = 0.16f), Color(0xFF121521)))
                                            equipped -> Brush.linearGradient(listOf(tint.copy(alpha = 0.18f), Color(0xFF111620)))
                                            else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.03f)))
                                        }
                                    )
                                    .border(
                                        width = if ((eligible && !claimed) || equipped || isMythic) 1.3.dp else 1.dp,
                                        color = when {
                                            eligible && !claimed -> Color(0xFFFFD54F)
                                            equipped -> tint
                                            isMythic -> tint.copy(alpha = 0.55f)
                                            else -> Color.White.copy(alpha = 0.10f)
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .clickable {
                                        if (claimed) {
                                            onChangeTitle(if (equipped) null else title.id)
                                        } else if (eligible) {
                                            val ok = onClaimTitle(title)
                                            if (ok) {
                                                onChangeTitle(title.id)
                                                val frameBonus = title.rewardFrame?.let { trLang(lang, " + Khung ${it.label(lang)}", " + ${it.label(lang)} Frame") }.orEmpty()
                                                Toast.makeText(ctx, trLang(lang, "Đã nhận ${title.badge(lang)} (+${title.gemReward} Gem$frameBonus)!", "Claimed ${title.badge(lang)} (+${title.gemReward} Gems$frameBonus)!"), Toast.LENGTH_LONG).show()
                                            }
                                        } else {
                                            Toast.makeText(ctx, title.displayRequirement(lang, revealed), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProfileTitleBadge(title = title, revealed = revealed)
                                    Spacer(Modifier.weight(1f))
                                    GemAmountLabel(
                                        text = "+${title.gemReward}",
                                        color = Color(0xFF7DD3FC),
                                        fontSize = 11.5.sp,
                                        iconSize = 13.dp,
                                    )
                                }
                                Text(title.displayRequirement(lang, revealed), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                if (title.rewardFrame != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        TecyIcon(TecyGlyph.GIFT, size = 14.dp)
                                        Text(
                                            text = tr(
                                                "Tặng kèm khung độc quyền: ${title.rewardFrame.displayLabel(lang, revealed)}",
                                                "Exclusive Frame Reward: ${title.rewardFrame.displayLabel(lang, revealed)}",
                                            ),
                                            color = Color(0xFFFFD54F),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = extraProgress ?: (if (claimed) tr("Đã sở hữu", "Owned") else if (eligible) tr("Đạt điều kiện!", "Eligible!") else tr("Chưa đạt", "Locked")),
                                        color = if (eligible) OledColors.Accent else Color.White.copy(alpha = 0.55f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    when {
                                        eligible && !claimed -> {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(Color(0xFFFFD54F))
                                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                            ) {
                                                GemAmountLabel(
                                                    text = tr("Nhận +${title.gemReward}", "Claim +${title.gemReward}"),
                                                    color = Color.Black,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    iconSize = 13.dp,
                                                )
                                            }
                                        }
                                        equipped -> {
                                            Text(tr("✓ Đang đeo", "✓ Equipped"), color = tint, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        claimed -> {
                                            Text(tr("Chạm để đeo", "Tap to equip"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                        else -> {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Hồ sơ & Màu thẻ OLED (gộp Ảnh đại diện, Tên hiển thị & Lưới màu gọn)
                    else -> {
                        item(key = "identity_edit") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 18.dp)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(tr("Ảnh đại diện & Tên hiển thị", "Avatar & Display Name"), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
                                Button(
                                    onClick = onPickAvatar,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(tr("Chọn ảnh đại diện mới từ máy", "Choose new avatar from device"), fontWeight = FontWeight.Bold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = draftName,
                                        onValueChange = { draftName = it },
                                        singleLine = true,
                                        label = { Text(tr("Tên hiển thị", "Display name")) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = OledColors.Accent,
                                            unfocusedBorderColor = OledColors.Divider,
                                            focusedTextColor = OledColors.TextPrimary,
                                            unfocusedTextColor = OledColors.TextPrimary,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = {
                                            onRename(draftName)
                                            Toast.makeText(ctx, trLang(lang, "Đã lưu tên hiển thị mới!", "Saved new display name!"), Toast.LENGTH_SHORT).show()
                                        },
                                        enabled = draftName.trim().isNotEmpty() && draftName.trim() != profile.name,
                                        colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Text(tr("Lưu", "Save"), fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }

                        item(key = "card_colors_grid") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 18.dp)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(tr("Màu nền thẻ OLED (${PROFILE_CARD_PALETTE.size})", "OLED Card Colors (${PROFILE_CARD_PALETTE.size})"), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
                                    val curName = PROFILE_CARD_PALETTE.firstOrNull { it.second == profile.profileCardColorHex }?.first
                                    if (curName != null) {
                                        Text(cardPaletteLabel(curName, lang), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                colorRows.forEach { row ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        row.forEach { (_, hex) ->
                                            val selected = profile.profileCardColorHex == hex
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(Color(hex))
                                                    .border(
                                                        width = if (selected) 2.2.dp else 1.dp,
                                                        color = if (selected) OledColors.Accent else Color.White.copy(alpha = 0.22f),
                                                        shape = RoundedCornerShape(11.dp),
                                                    )
                                                    .clickable { onChangeCardColor(hex) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (selected) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(OledColors.Accent.copy(alpha = 0.10f))
                                        .clickable(onClick = onOpenQuests)
                                        .padding(11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TecyIcon(TecyGlyph.TARGET, size = 18.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(tr("Mở Nhiệm vụ kiếm thêm Gem mua khung & hiệu ứng →", "Open Quests to earn Gems for frames & VFX →"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Màn Nhiệm vụ Ngày & Tuần kiếm Gem (30–200 Gem/nhiệm vụ, mốc nghe 10p→60p mỗi ngày).
 */
@Composable
fun QuestsScreen(
    library: LibrarySnapshot,
    onClaimQuest: (claimKey: String, gemReward: Int) -> Boolean,
    onOpenStore: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val eco = library.profile.economy
    var activeTab by remember { mutableStateOf(QuestPeriod.DAILY) }
    val todayMin = remember(library.listenEvents) { QuestEngine.todayListenMinutesCapped(library.listenEvents) }
    val dailyQuests = remember(library.listenEvents, eco, lang) { QuestEngine.evaluateDailyQuests(library.listenEvents, eco, lang = lang) }
    val weeklyQuests = remember(library.listenEvents, eco, lang) { QuestEngine.evaluateWeeklyQuests(library.listenEvents, eco, lang = lang) }
    val activeList = if (activeTab == QuestPeriod.DAILY) dailyQuests else weeklyQuests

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
                    Text(tr("Nhiệm vụ kiếm Gem", "Gem Quests"), color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(tr("Hoàn thành nhiệm vụ ngày & tuần để mua khung, thẻ & tên VFX", "Complete daily & weekly quests to buy frames, card & name VFX"), color = OledColors.TextSecondary, fontSize = 11.sp)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1A2234))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f), RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenStore)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TecyIcon(TecyGlyph.GEM, size = 14.dp)
                    Text("${eco.gems}", color = Color(0xFF7DD3FC), fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
            }

            // Tab Ngày / Tuần
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuestPeriod.entries.forEach { period ->
                    val sel = activeTab == period
                    val pending = (if (period == QuestPeriod.DAILY) dailyQuests else weeklyQuests).count { it.canClaim }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                            .clickable { activeTab = period }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (pending > 0) "${period.label(lang)} (+$pending)" else period.label(lang),
                            color = if (sel) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (activeTab == QuestPeriod.DAILY) {
                    item(key = "daily_meter") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF132D24), Color(0xFF101722))))
                                .border(1.dp, OledColors.Accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TecyIcon(TecyGlyph.HEADPHONES, size = 16.dp)
                                    Text(tr("Mốc nghe nhạc hôm nay", "Today's Listening Milestones"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text("$todayMin / 60 ${tr("phút", "min")}", color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            }
                            LinearProgressIndicator(
                                progress = { (todayMin / 60f).coerceIn(0f, 1f) },
                                color = OledColors.Accent,
                                trackColor = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(99.dp)),
                            )
                            Text(
                                tr("Cứ mỗi 10 phút nghe nhạc nhận +30 Gem (tối đa 60 phút = 180 Gem/ngày)", "Earn +30 Gems every 10 mins of listening (up to 60 mins = 180 Gems/day)"),
                                color = OledColors.TextSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                items(activeList, key = { it.claimKey }) { q ->
                    QuestRowCard(
                        quest = q,
                        onClaim = {
                            if (onClaimQuest(q.claimKey, q.gemReward)) {
                                Toast.makeText(ctx, trLang(lang, "Nhận thành công +${q.gemReward} Gem!", "Claimed +${q.gemReward} Gems!"), Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestRowCard(
    quest: QuestStatus,
    onClaim: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                when {
                    quest.canClaim -> Brush.linearGradient(listOf(Color(0xFF173328), Color(0xFF111824)))
                    quest.claimed -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.03f), Color.White.copy(alpha = 0.02f)))
                    else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.04f)))
                }
            )
            .border(
                1.dp,
                when {
                    quest.canClaim -> OledColors.Accent
                    quest.claimed -> Color.White.copy(alpha = 0.08f)
                    else -> Color.White.copy(alpha = 0.12f)
                },
                RoundedCornerShape(18.dp),
            )
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TecyIcon(quest.icon, size = 22.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    quest.title,
                    color = if (quest.claimed) OledColors.TextSecondary else Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(quest.subtitle, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 2)
            }
            Spacer(Modifier.width(8.dp))
            when {
                quest.claimed -> {
                    Text(tr("✓ Đã nhận", "✓ Claimed"), color = OledColors.Accent.copy(alpha = 0.7f), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                quest.canClaim -> {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(OledColors.Accent)
                            .clickable(onClick = onClaim)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        GemAmountLabel(
                            text = tr("Nhận +${quest.gemReward}", "Claim +${quest.gemReward}"),
                            color = Color.Black,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            iconSize = 13.dp,
                        )
                    }
                }
                else -> {
                    GemAmountLabel(
                        text = "+${quest.gemReward}",
                        color = Color(0xFF7DD3FC),
                        fontSize = 12.sp,
                        iconSize = 13.dp,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(
                progress = { quest.progress },
                color = if (quest.completed) OledColors.Accent else Color(0xFF38BDF8),
                trackColor = Color.White.copy(alpha = 0.10f),
                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(99.dp)),
            )
            Text("${quest.current}/${quest.target}", color = OledColors.TextSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private sealed interface StoreInspectItem {
    data class Combo(val combo: CosmeticCombo) : StoreInspectItem
    data class Frame(val frame: AvatarFrame) : StoreInspectItem
    data class CardVfx(val effect: ProfileCardEffect) : StoreInspectItem
    data class NameVfx(val effect: NameEffect) : StoreInspectItem
    data class Font(val font: NameFont) : StoreInspectItem
    data class TitleReward(val frame: AvatarFrame) : StoreInspectItem
}

/**
 * Cửa hàng Gem thiết kế theo phong cách Discord Shop hiện đại:
 * Banner Hero nổi bật · Hàng thẻ xem trước trực tiếp · Hàng Phông chữ Tên · Banner Bộ Sưu Tập Combo toàn khung · Lưới 2 cột trực quan.
 */
@Composable
fun StoreScreen(
    library: LibrarySnapshot,
    onBuyCombo: (CosmeticCombo) -> Result<Unit>,
    onEquipCombo: (CosmeticCombo) -> Unit,
    onBuyFrame: (AvatarFrame) -> Result<Unit>,
    onBuyCardEffect: (ProfileCardEffect) -> Result<Unit>,
    onBuyNameEffect: (NameEffect) -> Result<Unit>,
    onBuyNameFont: (NameFont) -> Result<Unit>,
    onEquipFrame: (AvatarFrame) -> Unit,
    onEquipCardEffect: (ProfileCardEffect) -> Unit,
    onEquipNameEffect: (NameEffect) -> Unit,
    onEquipNameFont: (NameFont) -> Unit,
    onOpenQuests: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val profile = library.profile
    val eco = profile.economy
    var storeTab by remember { mutableIntStateOf(0) } // 0=Khám phá, 1=Khung, 2=Phông chữ, 3=Thẻ VFX, 4=Tên VFX, 5=Độc quyền
    var inspectItem by remember { mutableStateOf<StoreInspectItem?>(null) }

    val storeFrames = remember { AvatarFrame.entries.filter { it.isStoreItem } }
    val storeCardEffects = remember { ProfileCardEffect.entries.filter { it.isStoreItem } }
    val storeEffects = remember { NameEffect.entries.filter { it.isStoreItem } }
    val allFonts = remember { NameFont.entries }
    val titleRewardFrames = remember { AvatarFrame.entries.filter { it.isTitleReward } }

    // Danh sách nổi bật ưu tiên loạt Khung AAA & Hiệu ứng Thẻ mới nhất xen kẽ kiểu Discord Shop
    val featuredShelf = remember(storeFrames, storeCardEffects) {
        val newestFrames = storeFrames.reversed()
        val newestCards = storeCardEffects.reversed()
        buildList<StoreInspectItem> {
            val maxN = maxOf(newestFrames.size, newestCards.size)
            for (i in 0 until maxN) {
                if (i < newestFrames.size) add(StoreInspectItem.Frame(newestFrames[i]))
                if (i < newestCards.size) add(StoreInspectItem.CardVfx(newestCards[i]))
            }
        }.take(16)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0D12))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar kiểu Discord Shop: Quay lại · Avatar nhỏ · Icon + Cửa hàng · Viên Gem
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(Modifier.width(2.dp))
                AvatarCircle(
                    avatarPath = profile.avatarPath,
                    name = profile.name,
                    size = 32.dp,
                    frame = profile.avatarFrame,
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = tr("Cửa hàng", "Shop"),
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1A1D27))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenQuests)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    TecyIcon(TecyGlyph.GEM, size = 15.dp)
                    Text("${eco.gems}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.width(6.dp))
            }

            // Hàng lọc danh mục gọn gàng
            val storeTabs = listOf(
                tr("Khám phá", "Featured"),
                tr("Khung AVT", "Frames"),
                tr("Phông chữ", "Fonts"),
                tr("Thẻ VFX", "Card VFX"),
                tr("Tên VFX", "Name VFX"),
                tr("Độc quyền", "Exclusive"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                storeTabs.forEachIndexed { idx, lbl ->
                    val sel = storeTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (sel) Color.White else Color(0xFF191C26))
                            .border(1.dp, if (sel) Color.White else Color.White.copy(alpha = 0.08f), RoundedCornerShape(99.dp))
                            .clickable { storeTab = idx }
                            .padding(horizontal = 13.dp, vertical = 6.5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(lbl, color = if (sel) Color.Black else Color.White.copy(alpha = 0.86f), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (storeTab) {
                    // Tab 0: Khám phá kiểu Discord Shop (Hero Banner · Hàng thẻ ngang · Phông chữ Tên · Banner Bộ Sưu Tập Combo · Độc quyền)
                    0 -> {
                        // 1. Hero Collection Banner (kiểu 12 Days of Discord)
                        item(key = "hero_banner") {
                            val heroCombo = CosmeticCombo.THUNDER_OVERLORD
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .height(168.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF0A1B33), Color(0xFF142E54), Color(0xFF1C163B))
                                        )
                                    )
                                    .border(1.dp, Color(0xFF38F9FF).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                    .clickable { inspectItem = StoreInspectItem.Combo(heroCombo) },
                            ) {
                                ProfileCardEffectOverlay(
                                    effect = ProfileCardEffect.CARD_STARFALL_AURORA,
                                    modifier = Modifier.matchParentSize(),
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = tr("TECYMISUT\nCOLLECTION", "TECYMISUT\nCOLLECTION"),
                                            color = Color.White,
                                            fontFamily = NameFont.ROYAL_SERIF.toFontFamily(),
                                            fontSize = 23.sp,
                                            lineHeight = 25.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                        Text(
                                            text = heroCombo.label(lang),
                                            color = Color(0xFF7DD3FC),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Box(contentAlignment = Alignment.CenterEnd) {
                                        AvatarCircle(
                                            avatarPath = profile.avatarPath,
                                            name = profile.name,
                                            size = 96.dp,
                                            frame = heroCombo.frame,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.58f))
                                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Hàng thẻ ngang nổi bật (Khung AVT & Hiệu ứng Thẻ giống Snow Flurries / Yule Cat)
                        item(key = "featured_shelf") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(featuredShelf, key = { item ->
                                    when (item) {
                                        is StoreInspectItem.Frame -> "fs_f:${item.frame.name}"
                                        is StoreInspectItem.CardVfx -> "fs_c:${item.effect.name}"
                                        else -> item.hashCode().toString()
                                    }
                                }) { item ->
                                    when (item) {
                                        is StoreInspectItem.Frame -> DiscordFrameShopCard(
                                            frame = item.frame,
                                            avatarPath = profile.avatarPath,
                                            userName = profile.name,
                                            owned = item.frame.name in eco.ownedFrames,
                                            equipped = profile.avatarFrame == item.frame,
                                            lang = lang,
                                            onClick = { inspectItem = item },
                                            modifier = Modifier.width(152.dp),
                                        )
                                        is StoreInspectItem.CardVfx -> DiscordCardVfxShopCard(
                                            effect = item.effect,
                                            userName = profile.name,
                                            owned = item.effect.name in eco.ownedCardEffects,
                                            equipped = profile.profileCardEffect == item.effect,
                                            lang = lang,
                                            onClick = { inspectItem = item },
                                            modifier = Modifier.width(152.dp),
                                        )
                                        else -> Unit
                                    }
                                }
                            }
                        }

                        // 3. Hàng Phông chữ Tên (mới!)
                        item(key = "fonts_shelf_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        tr("Phông chữ Tên", "Display Name Fonts"),
                                        color = Color.White,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF1D202C))
                                            .clickable { storeTab = 2 }
                                            .padding(horizontal = 11.dp, vertical = 5.dp),
                                    ) {
                                        Text(tr("Xem tất cả", "See all"), color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(allFonts, key = { "sh_nf:${it.name}" }) { nf ->
                                        DiscordFontShopCard(
                                            font = nf,
                                            userName = profile.name,
                                            activeNameEffect = profile.nameEffect,
                                            owned = nf.isUnlocked(eco.ownedNameFonts),
                                            equipped = profile.nameFont == nf,
                                            lang = lang,
                                            onClick = { inspectItem = StoreInspectItem.Font(nf) },
                                            modifier = Modifier.width(156.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Các Banner Bộ Sưu Tập Combo toàn khung (kiểu Dark Mode Friday / Zenless Zone Zero — KHÔNG còn dòng chữ giải thích dài dòng!)
                        items(CosmeticCombo.entries, key = { "cb_ban:${it.id}" }) { combo ->
                            DiscordCollectionBanner(
                                combo = combo,
                                avatarPath = profile.avatarPath,
                                userName = profile.name,
                                userFont = profile.nameFont,
                                eco = eco,
                                equippedAll = profile.avatarFrame == combo.frame &&
                                    profile.profileCardEffect == combo.cardEffect &&
                                    profile.nameEffect == combo.nameEffect,
                                lang = lang,
                                onClick = { inspectItem = StoreInspectItem.Combo(combo) },
                                modifier = Modifier.padding(horizontal = 14.dp),
                            )
                        }

                        // 5. Chân trang Khung Độc Quyền (kiểu Tiệc Đồ Ngủ + Xem tất cả ở cuối Discord Shop)
                        item(key = "exclusive_footer_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        tr("Khung Độc Quyền", "Exclusive Rewards"),
                                        color = Color.White,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF1D202C))
                                            .clickable { storeTab = 5 }
                                            .padding(horizontal = 11.dp, vertical = 5.dp),
                                    ) {
                                        Text(tr("Xem tất cả", "View all"), color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(titleRewardFrames, key = { "ex_row:${it.name}" }) { frame ->
                                        val owned = frame.name in eco.ownedFrames
                                        val hidden = frame.isSecret && !owned
                                        DiscordExclusiveShopCard(
                                            frame = frame,
                                            avatarPath = profile.avatarPath,
                                            userName = profile.name,
                                            owned = owned,
                                            hiddenMystery = hidden,
                                            lang = lang,
                                            onClick = {
                                                if (hidden) {
                                                    Toast.makeText(
                                                        ctx,
                                                        trLang(lang, "Thánh tích Tối Thượng bị phong ấn — đạt 10.000 giờ nghe nhạc để giải ấn!", "Sealed Supreme Relic — reach 10,000 listening hours to unveil!"),
                                                        Toast.LENGTH_LONG,
                                                    ).show()
                                                } else {
                                                    inspectItem = StoreInspectItem.TitleReward(frame)
                                                }
                                            },
                                            modifier = Modifier.width(152.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: Lưới 2 cột Khung AVT
                    1 -> {
                        val rows = storeFrames.chunked(2)
                        items(rows.size, key = { "grid_f:$it" }) { idx ->
                            val pair = rows[idx]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { frame ->
                                    DiscordFrameShopCard(
                                        frame = frame,
                                        avatarPath = profile.avatarPath,
                                        userName = profile.name,
                                        owned = frame.name in eco.ownedFrames,
                                        equipped = profile.avatarFrame == frame,
                                        lang = lang,
                                        onClick = { inspectItem = StoreInspectItem.Frame(frame) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Tab 2: Lưới 2 cột Phông chữ Tên
                    2 -> {
                        val rows = allFonts.chunked(2)
                        items(rows.size, key = { "grid_nf:$it" }) { idx ->
                            val pair = rows[idx]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { nf ->
                                    DiscordFontShopCard(
                                        font = nf,
                                        userName = profile.name,
                                        activeNameEffect = profile.nameEffect,
                                        owned = nf.isUnlocked(eco.ownedNameFonts),
                                        equipped = profile.nameFont == nf,
                                        lang = lang,
                                        onClick = { inspectItem = StoreInspectItem.Font(nf) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Tab 3: Lưới 2 cột Hiệu ứng Thẻ Discord
                    3 -> {
                        val rows = storeCardEffects.chunked(2)
                        items(rows.size, key = { "grid_ce:$it" }) { idx ->
                            val pair = rows[idx]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { ce ->
                                    DiscordCardVfxShopCard(
                                        effect = ce,
                                        userName = profile.name,
                                        owned = ce.name in eco.ownedCardEffects,
                                        equipped = profile.profileCardEffect == ce,
                                        lang = lang,
                                        onClick = { inspectItem = StoreInspectItem.CardVfx(ce) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Tab 4: Lưới 2 cột Hiệu ứng Tên VFX
                    4 -> {
                        val rows = storeEffects.chunked(2)
                        items(rows.size, key = { "grid_ne:$it" }) { idx ->
                            val pair = rows[idx]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { eff ->
                                    DiscordNameVfxShopCard(
                                        effect = eff,
                                        userName = profile.name,
                                        userFont = profile.nameFont,
                                        owned = eff.name in eco.ownedNameEffects,
                                        equipped = profile.nameEffect == eff,
                                        lang = lang,
                                        onClick = { inspectItem = StoreInspectItem.NameVfx(eff) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Tab 5: Lưới 2 cột Khung Độc Quyền Danh Hiệu (giữ phong ấn ??? cho Khung 10.000 giờ)
                    else -> {
                        val rows = titleRewardFrames.chunked(2)
                        items(rows.size, key = { "grid_ex:$it" }) { idx ->
                            val pair = rows[idx]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { frame ->
                                    val owned = frame.name in eco.ownedFrames
                                    val hidden = frame.isSecret && !owned
                                    DiscordExclusiveShopCard(
                                        frame = frame,
                                        avatarPath = profile.avatarPath,
                                        userName = profile.name,
                                        owned = owned,
                                        hiddenMystery = hidden,
                                        lang = lang,
                                        onClick = {
                                            if (hidden) {
                                                Toast.makeText(
                                                    ctx,
                                                    trLang(lang, "Thánh tích Tối Thượng bị phong ấn — đạt 10.000 giờ nghe nhạc để giải ấn!", "Sealed Supreme Relic — reach 10,000 listening hours to unveil!"),
                                                    Toast.LENGTH_LONG,
                                                ).show()
                                            } else {
                                                inspectItem = StoreInspectItem.TitleReward(frame)
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Hộp thoại Xem Thử Trực Tiếp & Mua / Trang bị 1 chạm (Live Fitting Room Modal)
    inspectItem?.let { target ->
        StoreInspectDialog(
            item = target,
            profile = profile,
            lang = lang,
            onDismiss = { inspectItem = null },
            onBuyCombo = { cb ->
                val res = onBuyCombo(cb)
                if (res.isSuccess) {
                    Toast.makeText(ctx, trLang(lang, "Đã sở hữu & trang bị trọn ${cb.label(lang)}!", "Unlocked & equipped ${cb.label(lang)}!"), Toast.LENGTH_LONG).show()
                    inspectItem = null
                } else {
                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                }
            },
            onEquipCombo = { cb ->
                onEquipCombo(cb)
                Toast.makeText(ctx, trLang(lang, "Đã trang bị trọn ${cb.label(lang)}!", "Equipped ${cb.label(lang)}!"), Toast.LENGTH_SHORT).show()
                inspectItem = null
            },
            onBuyFrame = { f ->
                val res = onBuyFrame(f)
                if (res.isSuccess) {
                    Toast.makeText(ctx, trLang(lang, "Đã mua & trang bị ${f.label(lang)}!", "Bought & equipped ${f.label(lang)}!"), Toast.LENGTH_SHORT).show()
                    inspectItem = null
                } else {
                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                }
            },
            onEquipFrame = { f ->
                onEquipFrame(f)
                inspectItem = null
            },
            onBuyCardEffect = { ce ->
                val res = onBuyCardEffect(ce)
                if (res.isSuccess) {
                    Toast.makeText(ctx, trLang(lang, "Đã mua & bật ${ce.label(lang)}!", "Bought & applied ${ce.label(lang)}!"), Toast.LENGTH_SHORT).show()
                    inspectItem = null
                } else {
                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                }
            },
            onEquipCardEffect = { ce ->
                onEquipCardEffect(ce)
                inspectItem = null
            },
            onBuyNameEffect = { ne ->
                val res = onBuyNameEffect(ne)
                if (res.isSuccess) {
                    Toast.makeText(ctx, trLang(lang, "Đã mua & áp dụng ${ne.label(lang)}!", "Bought & applied ${ne.label(lang)}!"), Toast.LENGTH_SHORT).show()
                    inspectItem = null
                } else {
                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                }
            },
            onEquipNameEffect = { ne ->
                onEquipNameEffect(ne)
                inspectItem = null
            },
            onBuyNameFont = { nf ->
                val res = onBuyNameFont(nf)
                if (res.isSuccess) {
                    Toast.makeText(ctx, trLang(lang, "Đã mua & đổi sang phông ${nf.label(lang)}!", "Unlocked & applied ${nf.label(lang)} font!"), Toast.LENGTH_SHORT).show()
                    inspectItem = null
                } else {
                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                }
            },
            onEquipNameFont = { nf ->
                onEquipNameFont(nf)
                inspectItem = null
            },
            onOpenQuests = {
                inspectItem = null
                onOpenQuests()
            },
        )
    }
}

@Composable
private fun DiscordFrameShopCard(
    frame: AvatarFrame,
    avatarPath: String?,
    userName: String,
    owned: Boolean,
    equipped: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(frame.colors.first())
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF171923))
            .border(1.dp, if (equipped) OledColors.Accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), Color(0xFF171923)), radius = 220f)),
            contentAlignment = Alignment.Center,
        ) {
            AvatarCircle(avatarPath = avatarPath, name = userName, size = 82.dp, frame = frame)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, if (owned) OledColors.Accent.copy(alpha = 0.7f) else Color(frame.rarity.colorHex).copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (owned) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(frame.rarity.colorHex)))
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(frame.label(lang), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (equipped || owned) {
                Text(
                    text = if (equipped) tr("✓ Đang đeo", "✓ Equipped") else tr("Đã sở hữu", "Owned"),
                    color = OledColors.Accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            } else {
                GemAmountLabel(
                    text = "${frame.gemPrice}",
                    color = Color(0xFFB5BAC1),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    iconSize = 13.dp,
                )
            }
        }
    }
}

@Composable
private fun DiscordCardVfxShopCard(
    effect: ProfileCardEffect,
    userName: String,
    owned: Boolean,
    equipped: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(effect.colors.first())
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF171923))
            .border(1.dp, if (equipped) OledColors.Accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.24f), Color(0xFF10131C)))),
            contentAlignment = Alignment.Center,
        ) {
            ProfileCardEffectOverlay(effect = effect, modifier = Modifier.matchParentSize())
            // Thanh mô phỏng thẻ thành viên kiểu Discord Nameplate
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E1118).copy(alpha = 0.72f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.30f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(userName.trim().take(1).uppercase().ifEmpty { "T" }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = 0.65f)))
                    Box(modifier = Modifier.fillMaxWidth(0.48f).height(4.dp).clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = 0.28f)))
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, if (owned) OledColors.Accent.copy(alpha = 0.7f) else Color(effect.rarity.colorHex).copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (owned) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(effect.rarity.colorHex)))
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(effect.label(lang), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (equipped || owned) {
                Text(
                    text = if (equipped) tr("✓ Đang dùng", "✓ Equipped") else tr("Đã sở hữu", "Owned"),
                    color = OledColors.Accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            } else {
                GemAmountLabel(
                    text = "${effect.gemPrice}",
                    color = Color(0xFFB5BAC1),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    iconSize = 13.dp,
                )
            }
        }
    }
}

@Composable
private fun DiscordFontShopCard(
    font: NameFont,
    userName: String,
    activeNameEffect: NameEffect,
    owned: Boolean,
    equipped: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(font.accentHex)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF171923))
            .border(1.dp, if (equipped) accent else Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), Color(0xFF13151F)), radius = 200f))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            StyledProfileName(
                text = userName.ifBlank { "Tecymisut" },
                effect = activeNameEffect,
                fontSize = 22.sp,
                font = font,
                textAlign = TextAlign.Center,
            )
            if (equipped || owned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.50f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = if (equipped) accent else OledColors.Accent, modifier = Modifier.size(12.dp))
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(font.label(lang), color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (equipped || font.gemPrice <= 0 || owned) {
                Text(
                    text = when {
                        equipped -> tr("✓ Đang dùng", "✓ Equipped")
                        font.gemPrice <= 0 -> tr("Miễn phí", "Free")
                        else -> tr("Đã sở hữu", "Owned")
                    },
                    color = if (equipped || owned) OledColors.Accent else Color(0xFFB5BAC1),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            } else {
                GemAmountLabel(
                    text = "${font.gemPrice}",
                    color = Color(0xFFB5BAC1),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    iconSize = 12.dp,
                )
            }
        }
    }
}

@Composable
private fun DiscordNameVfxShopCard(
    effect: NameEffect,
    userName: String,
    userFont: NameFont,
    owned: Boolean,
    equipped: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(effect.colors.first())
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF171923))
            .border(1.dp, if (equipped) OledColors.Accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.24f), Color(0xFF13151F)), radius = 210f))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            StyledProfileName(
                text = userName.ifBlank { "Tecymisut" },
                effect = effect,
                fontSize = 20.sp,
                font = userFont,
                textAlign = TextAlign.Center,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                if (owned) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(13.dp))
                } else {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(effect.rarity.colorHex)))
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(effect.label(lang), color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (equipped || owned) {
                Text(
                    text = if (equipped) tr("✓ Đang dùng", "✓ Equipped") else tr("Đã sở hữu", "Owned"),
                    color = OledColors.Accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            } else {
                GemAmountLabel(
                    text = "${effect.gemPrice}",
                    color = Color(0xFFB5BAC1),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    iconSize = 12.dp,
                )
            }
        }
    }
}

@Composable
private fun DiscordExclusiveShopCard(
    frame: AvatarFrame,
    avatarPath: String?,
    userName: String,
    owned: Boolean,
    hiddenMystery: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (hiddenMystery) Color(0xFFC084FC) else Color(frame.rarity.colorHex)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF171923))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.24f), Color(0xFF12141E)), radius = 220f)),
            contentAlignment = Alignment.Center,
        ) {
            AvatarCircle(
                avatarPath = avatarPath,
                name = userName,
                size = 78.dp,
                frame = frame,
                secretLocked = hiddenMystery,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (owned) Icons.Rounded.Check else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (owned) OledColors.Accent else accent,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(frame.displayLabel(lang, owned), color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = when {
                    owned -> tr("✓ Đã sở hữu", "✓ Owned")
                    hiddenMystery -> tr("10.000 giờ · Bí ẩn", "10,000h · Secret")
                    else -> tr("Quà Danh hiệu", "Title Reward")
                },
                color = if (owned) OledColors.Accent else accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Banner Bộ Sưu Tập Combo toàn khung kiểu Dark Mode Friday / Zenless Zone Zero trong Discord Shop.
 */
@Composable
private fun DiscordCollectionBanner(
    combo: CosmeticCombo,
    avatarPath: String?,
    userName: String,
    userFont: NameFont,
    eco: com.tecymisut.player.model.ProfileEconomy,
    equippedAll: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ownedAll = combo.isFullyOwned(eco)
    val cost = combo.effectivePrice(eco)
    val accent = Color(combo.accentHex)
    val bannerFont = when (combo) {
        CosmeticCombo.SAKURA_EMPRESS -> NameFont.CALLIGRAPHY
        CosmeticCombo.THUNDER_OVERLORD -> NameFont.CYBER_TECH
        CosmeticCombo.ABYSSAL_INFERNO -> NameFont.STREET_BOLD
    }
    val bgColors = when (combo) {
        CosmeticCombo.SAKURA_EMPRESS -> listOf(Color(0xFF281022), Color(0xFF15121F), Color(0xFF33142C))
        CosmeticCombo.THUNDER_OVERLORD -> listOf(Color(0xFF0C1C33), Color(0xFF121728), Color(0xFF142D45))
        CosmeticCombo.ABYSSAL_INFERNO -> listOf(Color(0xFF2E1010), Color(0xFF161016), Color(0xFF38160C))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(bgColors))
            .border(1.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        ProfileCardEffectOverlay(effect = combo.cardEffect, modifier = Modifier.matchParentSize())

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = combo.label(lang).uppercase(),
                    color = Color.White,
                    fontFamily = bannerFont.toFontFamily(),
                    fontSize = if (bannerFont == NameFont.STREET_BOLD) 16.5.sp else 19.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (equippedAll || ownedAll) OledColors.Accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, if (equippedAll || ownedAll) OledColors.Accent else accent.copy(alpha = 0.7f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        if (equippedAll || ownedAll) {
                            Text(
                                text = if (equippedAll) tr("✓ Đang đeo", "✓ Equipped") else tr("Đã sở hữu", "Owned"),
                                color = OledColors.Accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        } else {
                            GemAmountLabel(
                                text = "$cost",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                iconSize = 13.dp,
                            )
                        }
                    }
                    if (!ownedAll) {
                        GemAmountLabel(
                            text = "${combo.originalTotalPrice}",
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            iconSize = 11.dp,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                }
            }

            // Bên phải kiểu Discord: Khung AVT nổi + Thẻ tên nghiêng nghệ thuật
            Box(
                modifier = Modifier.width(126.dp).height(114.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(96.dp)
                        .height(104.dp)
                        .graphicsLayer { rotationZ = 7f }
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E1019).copy(alpha = 0.90f))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    StyledProfileName(
                        text = userName.ifBlank { "Cal" },
                        effect = combo.nameEffect,
                        fontSize = 12.sp,
                        font = userFont,
                    )
                }
                Box(modifier = Modifier.align(Alignment.CenterStart)) {
                    AvatarCircle(
                        avatarPath = avatarPath,
                        name = userName,
                        size = 78.dp,
                        frame = combo.frame,
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreInspectDialog(
    item: StoreInspectItem,
    profile: com.tecymisut.player.model.UserProfile,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onBuyCombo: (CosmeticCombo) -> Unit,
    onEquipCombo: (CosmeticCombo) -> Unit,
    onBuyFrame: (AvatarFrame) -> Unit,
    onEquipFrame: (AvatarFrame) -> Unit,
    onBuyCardEffect: (ProfileCardEffect) -> Unit,
    onEquipCardEffect: (ProfileCardEffect) -> Unit,
    onBuyNameEffect: (NameEffect) -> Unit,
    onEquipNameEffect: (NameEffect) -> Unit,
    onBuyNameFont: (NameFont) -> Unit,
    onEquipNameFont: (NameFont) -> Unit,
    onOpenQuests: () -> Unit,
) {
    val eco = profile.economy
    val previewFrame = when (item) {
        is StoreInspectItem.Combo -> item.combo.frame
        is StoreInspectItem.Frame -> item.frame
        is StoreInspectItem.TitleReward -> item.frame
        else -> profile.avatarFrame
    }
    val previewCard = when (item) {
        is StoreInspectItem.Combo -> item.combo.cardEffect
        is StoreInspectItem.CardVfx -> item.effect
        else -> profile.profileCardEffect
    }
    val previewNameEffect = when (item) {
        is StoreInspectItem.Combo -> item.combo.nameEffect
        is StoreInspectItem.NameVfx -> item.effect
        else -> profile.nameEffect
    }
    val previewFont = when (item) {
        is StoreInspectItem.Font -> item.font
        else -> profile.nameFont
    }
    val titleText = when (item) {
        is StoreInspectItem.Combo -> item.combo.label(lang)
        is StoreInspectItem.Frame -> item.frame.label(lang)
        is StoreInspectItem.CardVfx -> item.effect.label(lang)
        is StoreInspectItem.NameVfx -> item.effect.label(lang)
        is StoreInspectItem.Font -> item.font.label(lang)
        is StoreInspectItem.TitleReward -> item.frame.label(lang)
    }
    val accentHex = when (item) {
        is StoreInspectItem.Combo -> item.combo.accentHex
        is StoreInspectItem.Frame -> item.frame.rarity.colorHex
        is StoreInspectItem.CardVfx -> item.effect.rarity.colorHex
        is StoreInspectItem.NameVfx -> item.effect.rarity.colorHex
        is StoreInspectItem.Font -> item.font.accentHex
        is StoreInspectItem.TitleReward -> item.frame.rarity.colorHex
    }
    val accent = Color(accentHex)
    val subtitleText = when (item) {
        is StoreInspectItem.Combo -> "${item.combo.frame.label(lang)} · ${item.combo.cardEffect.label(lang)} · ${item.combo.nameEffect.label(lang)}"
        is StoreInspectItem.Frame -> item.frame.desc(lang)
        is StoreInspectItem.CardVfx -> item.effect.desc(lang)
        is StoreInspectItem.NameVfx -> tr("Màu chuyển động & hạt VFX quanh tên hiển thị", "Animated gradient & live particles around your name")
        is StoreInspectItem.Font -> tr("Phông chữ hỗ trợ đầy đủ dấu Tiếng Việt trên mọi màn hình", "Full Vietnamese & Latin font style across Profile, Chat & Leaderboard")
        is StoreInspectItem.TitleReward -> ProfileTitle.byId(item.frame.rewardTitleId)?.requirement(lang) ?: item.frame.desc(lang)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF12141E))
                .border(1.2.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(titleText, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.72f))
                }
            }

            // Thẻ xem thử trực tiếp full VFX
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), Color(0xFF0A0C14)), radius = 480f))
                    .border(1.1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
            ) {
                ProfileCardEffectOverlay(effect = previewCard, modifier = Modifier.matchParentSize())
                ProfileFlexOverlay(frame = previewFrame, cardEffect = previewCard, modifier = Modifier.matchParentSize())
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarCircle(
                        avatarPath = profile.avatarPath,
                        name = profile.name,
                        size = 82.dp,
                        frame = previewFrame,
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("XEM TRƯỚC TRỰC TIẾP", "LIVE PREVIEW"), color = Color.White.copy(alpha = 0.6f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        StyledProfileName(
                            text = profile.name,
                            effect = previewNameEffect,
                            fontSize = 23.sp,
                            font = previewFont,
                        )
                        Text(
                            subtitleText,
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Nút Mua / Trang bị 1 chạm
            val actionSpec = when (item) {
                is StoreInspectItem.Combo -> {
                    val ownedAll = item.combo.isFullyOwned(eco)
                    val equippedAll = profile.avatarFrame == item.combo.frame &&
                        profile.profileCardEffect == item.combo.cardEffect &&
                        profile.nameEffect == item.combo.nameEffect
                    val cost = item.combo.effectivePrice(eco)
                    when {
                        equippedAll -> StoreActionSpec(tr("✓ Đang đeo trọn bộ", "✓ Full Set Equipped"), null, false, true, {})
                        ownedAll -> StoreActionSpec(tr("Trang bị trọn bộ", "Equip Full Set"), null, true, true, { onEquipCombo(item.combo) })
                        else -> StoreActionSpec(tr("Mua trọn bộ", "Buy Bundle"), cost, true, eco.gems >= cost, { onBuyCombo(item.combo) })
                    }
                }
                is StoreInspectItem.Frame -> {
                    val owned = item.frame.name in eco.ownedFrames
                    val equipped = profile.avatarFrame == item.frame
                    when {
                        equipped -> StoreActionSpec(tr("✓ Đang đeo khung này", "✓ Equipped"), null, false, true, {})
                        owned -> StoreActionSpec(tr("Trang bị ngay", "Equip Now"), null, true, true, { onEquipFrame(item.frame) })
                        else -> StoreActionSpec(tr("Mua ngay", "Buy Now"), item.frame.gemPrice, true, eco.gems >= item.frame.gemPrice, { onBuyFrame(item.frame) })
                    }
                }
                is StoreInspectItem.CardVfx -> {
                    val owned = item.effect.name in eco.ownedCardEffects
                    val equipped = profile.profileCardEffect == item.effect
                    when {
                        equipped -> StoreActionSpec(tr("✓ Đang bật hiệu ứng thẻ", "✓ Equipped"), null, false, true, {})
                        owned -> StoreActionSpec(tr("Bật ngay", "Equip Now"), null, true, true, { onEquipCardEffect(item.effect) })
                        else -> StoreActionSpec(tr("Mua ngay", "Buy Now"), item.effect.gemPrice, true, eco.gems >= item.effect.gemPrice, { onBuyCardEffect(item.effect) })
                    }
                }
                is StoreInspectItem.NameVfx -> {
                    val owned = item.effect.name in eco.ownedNameEffects
                    val equipped = profile.nameEffect == item.effect
                    when {
                        equipped -> StoreActionSpec(tr("✓ Đang dùng hiệu ứng tên", "✓ Equipped"), null, false, true, {})
                        owned -> StoreActionSpec(tr("Áp dụng ngay", "Equip Now"), null, true, true, { onEquipNameEffect(item.effect) })
                        else -> StoreActionSpec(tr("Mua ngay", "Buy Now"), item.effect.gemPrice, true, eco.gems >= item.effect.gemPrice, { onBuyNameEffect(item.effect) })
                    }
                }
                is StoreInspectItem.Font -> {
                    val owned = item.font.isUnlocked(eco.ownedNameFonts)
                    val equipped = profile.nameFont == item.font
                    when {
                        equipped -> StoreActionSpec(tr("✓ Đang dùng phông chữ này", "✓ Active Font"), null, false, true, {})
                        owned -> StoreActionSpec(tr("Dùng phông chữ này", "Use This Font"), null, true, true, { onEquipNameFont(item.font) })
                        else -> StoreActionSpec(tr("Mở khóa phông", "Unlock Font"), item.font.gemPrice, true, eco.gems >= item.font.gemPrice, { onBuyNameFont(item.font) })
                    }
                }
                is StoreInspectItem.TitleReward -> {
                    val owned = item.frame.name in eco.ownedFrames
                    val equipped = profile.avatarFrame == item.frame
                    when {
                        equipped -> StoreActionSpec(tr("✓ Đang đeo khung độc quyền", "✓ Equipped"), null, false, true, {})
                        owned -> StoreActionSpec(tr("Trang bị ngay", "Equip Now"), null, true, true, { onEquipFrame(item.frame) })
                        else -> StoreActionSpec(tr("Nhận miễn phí qua Danh hiệu", "Unlock via Title Milestone"), null, false, true, {})
                    }
                }
            }

            Button(
                onClick = actionSpec.onClick,
                enabled = actionSpec.enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (actionSpec.affordable) OledColors.Accent else Color(0xFF2B2F3D),
                    contentColor = if (actionSpec.affordable) Color.Black else Color.White,
                    disabledContainerColor = Color(0xFF1F2330),
                    disabledContentColor = Color.White.copy(alpha = 0.7f),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
                val cost = actionSpec.gemCost
                if (cost != null) {
                    GemAmountLabel(
                        text = "${actionSpec.label} · $cost",
                        color = if (actionSpec.affordable) Color.Black else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        iconSize = 15.dp,
                    )
                } else {
                    Text(actionSpec.label, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }

            if (!actionSpec.affordable) {
                Text(
                    text = tr("Chưa đủ Gem? Làm Nhiệm vụ nhận Gem miễn phí →", "Need more Gems? Complete Quests for free Gems →"),
                    color = Color(0xFF7DD3FC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenQuests),
                )
            }
        }
    }
}

private data class StoreActionSpec(
    val label: String,
    val gemCost: Int?,
    val enabled: Boolean,
    val affordable: Boolean,
    val onClick: () -> Unit,
)

/**
 * Hộp thoại "Có gì mới" hiện tự động 1 lần ngay sau khi người dùng cập nhật lên phiên bản mới.
 */
@Composable
fun WhatsNewDialog(
    versionName: String,
    onDismiss: () -> Unit,
    onExploreNow: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF0E131D))
                .border(
                    1.2.dp,
                    Brush.linearGradient(listOf(OledColors.Accent.copy(alpha = 0.6f), Color(0xFF38BDF8).copy(alpha = 0.35f))),
                    RoundedCornerShape(26.dp),
                )
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        TecyIcon(TecyGlyph.SPARKLES, size = 14.dp)
                        Text(tr("CÓ GÌ MỚI Ở BẢN v$versionName", "WHAT'S NEW IN v$versionName"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                    Text(tr("Bộ Icon Tự Vẽ & Lyrics Chuẩn Nhịp!", "Custom Vector Icons & Synced Lyrics!"), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Đóng", "Close"), tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }

            AppChangelog.highlights(lang).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    TecyIcon(item.icon, size = 22.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                        Text(item.desc, color = OledColors.TextSecondary, fontSize = 11.5.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(tr("Để sau", "Later"), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = onExploreNow,
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Khám phá ngay", "Explore now"), fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}
