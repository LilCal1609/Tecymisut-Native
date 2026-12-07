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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
 * Màn Tùy chỉnh giao diện hợp nhất 1 nơi:
 * Live preview thẻ VIP (có Hiệu ứng Thẻ Discord VFX) + 6 tab:
 * 0=Khung AVT · 1=Hiệu ứng thẻ · 2=Hiệu ứng tên · 3=Danh hiệu · 4=Màu thẻ · 5=Ảnh & Tên.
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
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 5)) }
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Bg)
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
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = OledColors.TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("Tùy chỉnh giao diện", "Customize Profile"), color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        tr("Khung AVT · Hiệu ứng thẻ · Tên VFX · Danh hiệu · Hồ sơ", "Frames · Card Effects · Name VFX · Titles · Profile"),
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
                    Text("💎", fontSize = 12.sp)
                    Text("${eco.gems}", color = Color(0xFF7DD3FC), fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
            }

            // Live Preview thẻ thành viên ngay phía trên (có Hiệu ứng Thẻ Discord VFX!)
            val cardTint = Color(profile.profileCardColorHex)
            val frameAccent = Color(profile.avatarFrame.colors.first())
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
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
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarCircle(
                        avatarPath = profile.avatarPath,
                        name = profile.name,
                        size = 78.dp,
                        onClick = onPickAvatar,
                        showCameraBadge = activeTab == 5,
                        frame = profile.avatarFrame,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("XEM TRƯỚC THẺ CỦA BẠN", "YOUR PROFILE CARD PREVIEW"), color = Color.White.copy(alpha = 0.65f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        StyledProfileName(text = profile.name, effect = profile.nameEffect, fontSize = 21.sp)
                        if (activeTitle != null) {
                            ProfileTitleBadge(title = activeTitle)
                        } else {
                            Text(tr("Chưa đeo danh hiệu", "No title equipped"), color = Color.White.copy(alpha = 0.48f), fontSize = 11.sp)
                        }
                    }
                }
            }

            // 6 tab gộp gọn
            val tabs = listOf(
                tr("Khung AVT", "Avatar Frames"),
                tr("Hiệu ứng thẻ", "Card Effects"),
                tr("Hiệu ứng tên", "Name VFX"),
                if (unclaimedTitles.isNotEmpty()) tr("Danh hiệu (+${unclaimedTitles.size})", "Titles (+${unclaimedTitles.size})") else tr("Danh hiệu", "Titles"),
                tr("Màu thẻ", "Card Color"),
                tr("Ảnh & Tên", "Photo & Name"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                tabs.forEachIndexed { idx, label ->
                    val sel = activeTab == idx
                    val highlight = idx == 3 && unclaimedTitles.isNotEmpty() && !sel
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                when {
                                    sel -> OledColors.Accent
                                    highlight -> Color(0xFFFFD54F).copy(alpha = 0.22f)
                                    else -> Color.White.copy(alpha = 0.08f)
                                }
                            )
                            .border(
                                1.dp,
                                if (highlight) Color(0xFFFFD54F) else Color.Transparent,
                                RoundedCornerShape(99.dp),
                            )
                            .clickable { activeTab = idx }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = label,
                            color = when {
                                sel -> Color.Black
                                highlight -> Color(0xFFFFD54F)
                                else -> Color.White
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            // Nội dung từng tab
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (activeTab) {
                    // Tab 0: Khung AVT
                    0 -> {
                        item(key = "fr_store_banner") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF19243B), Color(0xFF101521))))
                                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenStore)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("🛍️", fontSize = 22.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Cửa hàng Khung AVT & Bộ Combo", "Avatar Frames & Bundles Store"), color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(tr("Săn Gem mở khoá 9 khung Cửa hàng & 3 bộ Combo trọn gói →", "Earn Gems to unlock 9 Store frames & 3 matching Bundles →"), color = Color(0xFF7DD3FC), fontSize = 11.sp)
                                }
                            }
                        }
                        items(AvatarFrame.entries, key = { "cf:${it.name}" }) { frame ->
                            val unlocked = frame.isUnlocked(totalListenSec, eco.ownedFrames)
                            val selected = profile.avatarFrame == frame
                            val rarityCol = Color(frame.rarity.colorHex)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) OledColors.Accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) OledColors.Accent else rarityCol.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .clickable {
                                        when {
                                            unlocked -> onChangeFrame(frame)
                                            frame.isStoreItem -> onOpenStore()
                                            frame.isTitleReward -> {
                                                activeTab = 3
                                                Toast.makeText(ctx, frame.unlockHint(lang), Toast.LENGTH_SHORT).show()
                                            }
                                            else -> Toast.makeText(ctx, trLang(lang, "Mở khoá khi: ${frame.unlockHint(lang)}", "Unlock via: ${frame.unlockHint(lang)}"), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(
                                    avatarPath = profile.avatarPath,
                                    name = profile.name,
                                    size = 56.dp,
                                    frame = frame,
                                    secretLocked = frame.isSecret && !unlocked,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(frame.displayLabel(lang, unlocked), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(rarityCol.copy(alpha = 0.18f))
                                                .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                        ) {
                                            Text(frame.rarity.label(lang), color = rarityCol, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    val descText = frame.displayDesc(lang, unlocked)
                                    if (descText.isNotBlank()) {
                                        Text(descText, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = if (unlocked) (if (selected) tr("Đang sử dụng", "Equipped") else tr("Đã mở khoá · Chạm để đeo", "Unlocked · Tap to equip")) else frame.unlockHint(lang),
                                        color = if (unlocked) OledColors.Accent else rarityCol,
                                        fontSize = 10.5.sp,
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

                    // Tab 1: Hiệu ứng Thẻ Hồ Sơ kiểu Discord (Profile Card Effects)
                    1 -> {
                        item(key = "ce_store_banner") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF28173A), Color(0xFF101521))))
                                    .border(1.dp, Color(0xFFFF85B3).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenStore)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("🎇", fontSize = 22.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Hiệu ứng Thẻ kiểu Discord (60fps VFX)", "Discord-Style Card Effects (60fps VFX)"), color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(tr("Mua lẻ hoặc tiết kiệm hơn với 3 Bộ Combo trong Cửa hàng →", "Buy individually or save with 3 Theme Bundles in Store →"), color = Color(0xFFF9A8D4), fontSize = 11.sp)
                                }
                            }
                        }
                        items(ProfileCardEffect.entries, key = { "ce:${it.name}" }) { ce ->
                            val unlocked = ce.isUnlocked(eco.ownedCardEffects)
                            val selected = profile.profileCardEffect == ce
                            val rarityCol = Color(ce.rarity.colorHex)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) OledColors.Accent.copy(alpha = 0.14f) else Color(0xFF101522))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) OledColors.Accent else rarityCol.copy(alpha = 0.32f),
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .clickable {
                                        if (unlocked) onChangeCardEffect(ce) else onOpenStore()
                                    },
                            ) {
                                ProfileCardEffectOverlay(effect = ce, modifier = Modifier.matchParentSize())
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(ce.label(lang), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(rarityCol.copy(alpha = 0.22f))
                                                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                            ) {
                                                Text(ce.rarity.label(lang), color = rarityCol, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                            }
                                        }
                                        Text(ce.desc(lang), color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 2)
                                        Text(
                                            text = if (unlocked) (if (selected) tr("Đang sử dụng", "Equipped") else tr("Đã mở khoá · Chạm để áp dụng", "Unlocked · Tap to equip")) else ce.unlockHint(lang),
                                            color = if (unlocked) OledColors.Accent else rarityCol,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(20.dp))
                                    } else if (!unlocked) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Hiệu ứng Tên VFX
                    2 -> {
                        item(key = "ne_store_banner") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF241838), Color(0xFF101521))))
                                    .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenStore)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("✨", fontSize = 22.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Hiệu ứng tên có hạt VFX động trong Cửa hàng", "Animated Name Effects with Live VFX"), color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(tr("Anh Đào · Lôi Điện · Lửa Rồng · Thần Quang Đa Sắc →", "Sakura Petals · Storm Voltage · Dragonfire · Prismatic →"), color = Color(0xFFD8B4FE), fontSize = 11.sp)
                                }
                            }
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
                                    StyledProfileName(text = "${profile.name} · ${eff.label(lang)}", effect = eff, fontSize = 15.5.sp)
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

                    // Tab 3: Danh hiệu (36 danh hiệu: 3 Siêu Danh Hiệu + 23 Thành Tích + 10 Thể Loại)
                    3 -> {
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
                                    val filterItems = listOf<Pair<TitleCategory?, String>>(
                                        null to tr("Tất cả (${ProfileTitle.entries.size})", "All (${ProfileTitle.entries.size})"),
                                        TitleCategory.MYTHIC to "🔥 ${TitleCategory.MYTHIC.label(lang)} (4)",
                                        TitleCategory.GENERAL to "🏆 ${TitleCategory.GENERAL.label(lang)} (23)",
                                        TitleCategory.GENRE to "🎵 ${TitleCategory.GENRE.label(lang)} (10)",
                                    )
                                    filterItems.forEach { (cat, lbl) ->
                                        val sel = titleCategoryFilter == cat
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                                                .clickable { titleCategoryFilter = cat }
                                                .padding(horizontal = 11.dp, vertical = 5.dp),
                                        ) {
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
                                                Toast.makeText(ctx, trLang(lang, "Đã nhận ${title.badge(lang)} (+${title.gemReward} 💎$frameBonus)!", "Claimed ${title.badge(lang)} (+${title.gemReward} 💎$frameBonus)!"), Toast.LENGTH_LONG).show()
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
                                    Text(
                                        text = "+${title.gemReward} 💎",
                                        color = Color(0xFF7DD3FC),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Text(title.displayRequirement(lang, revealed), color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                if (title.rewardFrame != null) {
                                    Text(
                                        text = tr(
                                            "🎁 Tặng kèm khung độc quyền: ${title.rewardFrame.displayLabel(lang, revealed)}",
                                            "🎁 Exclusive Frame Reward: ${title.rewardFrame.displayLabel(lang, revealed)}",
                                        ),
                                        color = Color(0xFFFFD54F),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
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
                                                Text(tr("Nhận +${title.gemReward} 💎", "Claim +${title.gemReward} 💎"), color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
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

                    // Tab 4: Màu nền thẻ
                    4 -> {
                        item(key = "card_colors") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 18.dp)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(tr("Màu nền thẻ thành viên", "Profile Card Theme Color"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                PROFILE_CARD_PALETTE.forEach { (name, hex) ->
                                    val selected = profile.profileCardColorHex == hex
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.linearGradient(listOf(Color(hex), Color(0xFF0E121B))))
                                            .border(
                                                width = if (selected) 1.8.dp else 1.dp,
                                                color = if (selected) OledColors.Accent else Color.White.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable { onChangeCardColor(hex) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(Color(hex))
                                                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(cardPaletteLabel(name, lang), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        if (selected) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 5: Ảnh đại diện & Tên hiển thị
                    else -> {
                        item(key = "identity_edit") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 18.dp)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Text(tr("Ảnh đại diện & Tên hiển thị", "Avatar & Display Name"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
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
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        onRename(draftName)
                                        Toast.makeText(ctx, trLang(lang, "Đã lưu tên hiển thị mới!", "Saved new display name!"), Toast.LENGTH_SHORT).show()
                                    },
                                    enabled = draftName.trim().isNotEmpty() && draftName.trim() != profile.name,
                                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(tr("Lưu tên hiển thị", "Save display name"), fontWeight = FontWeight.ExtraBold)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(OledColors.Accent.copy(alpha = 0.10f))
                                        .clickable(onClick = onOpenQuests)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("🎯", fontSize = 18.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(tr("Mở bảng Nhiệm vụ để kiếm thêm Gem mua khung & hiệu ứng →", "Open Quests to earn Gems for frames & effects →"), color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    Text("💎", fontSize = 12.sp)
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
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(tr("🎧 Mốc nghe nhạc hôm nay", "🎧 Today's Listening Milestones"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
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
                                Toast.makeText(ctx, trLang(lang, "Nhận thành công +${q.gemReward} 💎!", "Claimed +${q.gemReward} 💎!"), Toast.LENGTH_SHORT).show()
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
            Text(quest.icon, fontSize = 20.sp)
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
                        Text(tr("Nhận +${quest.gemReward} 💎", "Claim +${quest.gemReward} 💎"), color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                    }
                }
                else -> {
                    Text("+${quest.gemReward} 💎", color = Color(0xFF7DD3FC), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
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

/**
 * Cửa hàng Gem: 5 tab — 🎁 Combo (3) · Khung AVT · Hiệu ứng thẻ · Hiệu ứng tên · Độc quyền (10 khung Danh hiệu)
 * kèm Phòng Thử Đồ Trực Tiếp hiển thị đầy đủ Khung + Hiệu ứng Thẻ Discord + Hiệu ứng Tên VFX!
 */
@Composable
fun StoreScreen(
    library: LibrarySnapshot,
    onBuyCombo: (CosmeticCombo) -> Result<Unit>,
    onEquipCombo: (CosmeticCombo) -> Unit,
    onBuyFrame: (AvatarFrame) -> Result<Unit>,
    onBuyCardEffect: (ProfileCardEffect) -> Result<Unit>,
    onBuyNameEffect: (NameEffect) -> Result<Unit>,
    onEquipFrame: (AvatarFrame) -> Unit,
    onEquipCardEffect: (ProfileCardEffect) -> Unit,
    onEquipNameEffect: (NameEffect) -> Unit,
    onOpenQuests: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val lang = LocalAppLanguage.current
    val profile = library.profile
    val eco = profile.economy
    var storeTab by remember { mutableIntStateOf(0) } // 0=Combo, 1=Khung, 2=Thẻ VFX, 3=Tên VFX, 4=Độc quyền
    var previewFrame by remember(profile.avatarFrame) { mutableStateOf(profile.avatarFrame) }
    var previewCardEffect by remember(profile.profileCardEffect) { mutableStateOf(profile.profileCardEffect) }
    var previewEffect by remember(profile.nameEffect) { mutableStateOf(profile.nameEffect) }

    val storeFrames = remember { AvatarFrame.entries.filter { it.isStoreItem } }
    val storeCardEffects = remember { ProfileCardEffect.entries.filter { it.isStoreItem } }
    val storeEffects = remember { NameEffect.entries.filter { it.isStoreItem } }
    val titleRewardFrames = remember { AvatarFrame.entries.filter { it.isTitleReward } }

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
                    Text(tr("Cửa hàng Gem", "Gem Store"), color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(tr("Chạm vật phẩm hoặc Combo để thử trực tiếp lên thẻ của bạn", "Tap any item or Bundle to live-preview on your card"), color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1A2234))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenQuests)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("💎", fontSize = 12.5.sp)
                    Text("${eco.gems}", color = Color(0xFF7DD3FC), fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                }
            }

            // Khu xem thử trực tiếp (gồm cả Khung AVT + Hiệu ứng Thẻ Discord + Hiệu ứng Tên VFX!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.radialGradient(listOf(Color(previewFrame.colors.first()).copy(alpha = 0.28f), Color(0xFF0E121B)), radius = 480f))
                    .border(1.1.dp, Color(previewFrame.colors.first()).copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
            ) {
                ProfileCardEffectOverlay(
                    effect = previewCardEffect,
                    modifier = Modifier.matchParentSize(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarCircle(
                        avatarPath = profile.avatarPath,
                        name = profile.name,
                        size = 82.dp,
                        frame = previewFrame,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(tr("PHÒNG THỬ ĐỒ TRỰC TIẾP", "LIVE FITTING ROOM"), color = Color.White.copy(alpha = 0.65f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        StyledProfileName(text = profile.name, effect = previewEffect, fontSize = 21.sp)
                        Text(
                            "${tr("Khung", "Frame")}: ${previewFrame.label(lang)}",
                            color = OledColors.TextSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "${tr("Thẻ", "Card")}: ${previewCardEffect.label(lang)} · ${tr("Tên", "Name")}: ${previewEffect.label(lang)}",
                            color = OledColors.TextSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // 5 tab Cửa hàng cuộn ngang gọn gàng
            val storeTabs = listOf(
                tr("🎁 Combo (${CosmeticCombo.entries.size})", "🎁 Bundles (${CosmeticCombo.entries.size})"),
                tr("Khung (${storeFrames.size})", "Frames (${storeFrames.size})"),
                tr("Thẻ VFX (${storeCardEffects.size})", "Card VFX (${storeCardEffects.size})"),
                tr("Tên VFX (${storeEffects.size})", "Name VFX (${storeEffects.size})"),
                tr("Độc quyền (${titleRewardFrames.size})", "Title Rewards (${titleRewardFrames.size})"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                storeTabs.forEachIndexed { idx, lbl ->
                    val sel = storeTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                            .clickable { storeTab = idx }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(lbl, color = if (sel) Color.Black else Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (storeTab) {
                    // Tab 0: 3 Bộ Combo trọn gói (Khung AVT + Hiệu ứng Thẻ Discord + Hiệu ứng Tên VFX)
                    0 -> {
                        item(key = "combo_intro") {
                            Text(
                                tr(
                                    "Mỗi Combo gồm trọn bộ 3 món đồng điệu: Khung AVT + Hiệu ứng Thẻ kiểu Discord + Hiệu ứng Tên có hạt VFX (giảm ~22%, tự trừ giá món đã có!).",
                                    "Each Bundle includes 3 matching items: AAA Avatar Frame + Discord-Style Card VFX + Animated Name VFX (~22% off, auto-deducts owned items!).",
                                ),
                                color = Color(0xFFFFD54F),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        items(CosmeticCombo.entries, key = { "st_cb:${it.id}" }) { combo ->
                            val ownedAll = combo.isFullyOwned(eco)
                            val equippedAll = profile.avatarFrame == combo.frame &&
                                profile.profileCardEffect == combo.cardEffect &&
                                profile.nameEffect == combo.nameEffect
                            val cost = combo.effectivePrice(eco)
                            val canAfford = eco.gems >= cost
                            val accent = Color(combo.accentHex)
                            val selectedPreview = previewFrame == combo.frame && previewCardEffect == combo.cardEffect && previewEffect == combo.nameEffect
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.22f), Color(0xFF0E131E))))
                                    .border(
                                        width = if (selectedPreview) 1.6.dp else 1.2.dp,
                                        color = if (selectedPreview) accent else accent.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(20.dp),
                                    )
                                    .clickable {
                                        previewFrame = combo.frame
                                        previewCardEffect = combo.cardEffect
                                        previewEffect = combo.nameEffect
                                    },
                            ) {
                                ProfileCardEffectOverlay(effect = combo.cardEffect, modifier = Modifier.matchParentSize())
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AvatarCircle(avatarPath = profile.avatarPath, name = profile.name, size = 68.dp, frame = combo.frame)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(combo.label(lang), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(99.dp))
                                                        .background(accent.copy(alpha = 0.25f))
                                                        .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                                ) {
                                                    Text("COMBO 3IN1", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                                }
                                            }
                                            StyledProfileName(text = "${profile.name} · ${combo.nameEffect.label(lang)}", effect = combo.nameEffect, fontSize = 13.5.sp)
                                            Text(combo.desc(lang), color = Color.White.copy(alpha = 0.80f), fontSize = 11.sp, maxLines = 2)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column {
                                            Text(
                                                "🖼 ${combo.frame.label(lang)} · 🎇 ${combo.cardEffect.label(lang)}",
                                                color = Color.White.copy(alpha = 0.82f),
                                                fontSize = 10.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (!ownedAll) {
                                                Text(
                                                    text = "${combo.originalTotalPrice} 💎",
                                                    color = Color.White.copy(alpha = 0.48f),
                                                    fontSize = 10.5.sp,
                                                    textDecoration = TextDecoration.LineThrough,
                                                )
                                            }
                                        }
                                        when {
                                            equippedAll -> Text(tr("✓ Đang đeo cả bộ", "✓ Set Equipped"), color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                            ownedAll -> Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(OledColors.Accent.copy(alpha = 0.22f))
                                                    .clickable { onEquipCombo(combo) }
                                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                                            ) {
                                                Text(tr("Đeo cả bộ", "Equip Set"), color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                            }
                                            else -> Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(if (canAfford) OledColors.Accent else Color.White.copy(alpha = 0.14f))
                                                    .clickable {
                                                        previewFrame = combo.frame
                                                        previewCardEffect = combo.cardEffect
                                                        previewEffect = combo.nameEffect
                                                        val res = onBuyCombo(combo)
                                                        if (res.isSuccess) {
                                                            Toast.makeText(ctx, trLang(lang, "Đã sở hữu & trang bị trọn ${combo.label(lang)}!", "Unlocked & equipped ${combo.label(lang)}!"), Toast.LENGTH_LONG).show()
                                                        } else {
                                                            Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                                            ) {
                                                Text("$cost 💎", color = if (canAfford) Color.Black else Color.White.copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: Khung AVT Cửa hàng
                    1 -> {
                        items(storeFrames, key = { "st_f:${it.name}" }) { frame ->
                            val owned = frame.name in eco.ownedFrames
                            val equipped = profile.avatarFrame == frame
                            val rarityCol = Color(frame.rarity.colorHex)
                            val canAfford = eco.gems >= frame.gemPrice
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (previewFrame == frame) rarityCol.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.2.dp, if (previewFrame == frame) rarityCol else rarityCol.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                                    .clickable { previewFrame = frame }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(avatarPath = profile.avatarPath, name = profile.name, size = 60.dp, frame = frame)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(frame.label(lang), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(rarityCol.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                        ) {
                                            Text(frame.rarity.label(lang), color = rarityCol, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    Text(frame.desc(lang), color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 2)
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    equipped -> Text(tr("Đang đeo", "Equipped"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                    owned -> Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(OledColors.Accent.copy(alpha = 0.2f))
                                            .clickable { onEquipFrame(frame) }
                                            .padding(horizontal = 11.dp, vertical = 6.dp),
                                    ) {
                                        Text(tr("Đeo", "Equip"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                    }
                                    else -> Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (canAfford) OledColors.Accent else Color.White.copy(alpha = 0.12f))
                                            .clickable {
                                                previewFrame = frame
                                                val res = onBuyFrame(frame)
                                                if (res.isSuccess) {
                                                    Toast.makeText(ctx, trLang(lang, "Đã mua & trang bị khung ${frame.label(lang)}!", "Bought & equipped ${frame.label(lang)}!"), Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text("${frame.gemPrice} 💎", color = if (canAfford) Color.Black else Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Hiệu ứng Thẻ Hồ Sơ kiểu Discord
                    2 -> {
                        items(storeCardEffects, key = { "st_ce:${it.name}" }) { ce ->
                            val owned = ce.name in eco.ownedCardEffects
                            val equipped = profile.profileCardEffect == ce
                            val rarityCol = Color(ce.rarity.colorHex)
                            val canAfford = eco.gems >= ce.gemPrice
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (previewCardEffect == ce) rarityCol.copy(alpha = 0.16f) else Color(0xFF101522))
                                    .border(1.2.dp, if (previewCardEffect == ce) rarityCol else rarityCol.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                                    .clickable { previewCardEffect = ce },
                            ) {
                                ProfileCardEffectOverlay(effect = ce, modifier = Modifier.matchParentSize())
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(ce.label(lang), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(rarityCol.copy(alpha = 0.22f))
                                                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                            ) {
                                                Text(ce.rarity.label(lang), color = rarityCol, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                            }
                                        }
                                        Text(ce.desc(lang), color = Color.White.copy(alpha = 0.80f), fontSize = 11.sp, maxLines = 2)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    when {
                                        equipped -> Text(tr("Đang dùng", "Equipped"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                        owned -> Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(OledColors.Accent.copy(alpha = 0.22f))
                                                .clickable { onEquipCardEffect(ce) }
                                                .padding(horizontal = 11.dp, vertical = 6.dp),
                                        ) {
                                            Text(tr("Dùng", "Equip"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                        else -> Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(if (canAfford) OledColors.Accent else Color.White.copy(alpha = 0.14f))
                                                .clickable {
                                                    previewCardEffect = ce
                                                    val res = onBuyCardEffect(ce)
                                                    if (res.isSuccess) {
                                                        Toast.makeText(ctx, trLang(lang, "Đã mua & bật ${ce.label(lang)}!", "Bought & applied ${ce.label(lang)}!"), Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Text("${ce.gemPrice} 💎", color = if (canAfford) Color.Black else Color.White.copy(alpha = 0.7f), fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 3: Hiệu ứng tên có VFX
                    3 -> {
                        items(storeEffects, key = { "st_ne:${it.name}" }) { eff ->
                            val owned = eff.name in eco.ownedNameEffects
                            val equipped = profile.nameEffect == eff
                            val rarityCol = Color(eff.rarity.colorHex)
                            val canAfford = eco.gems >= eff.gemPrice
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (previewEffect == eff) rarityCol.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.2.dp, if (previewEffect == eff) rarityCol else rarityCol.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                                    .clickable { previewEffect = eff }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    StyledProfileName(text = "${profile.name} · ${eff.label(lang)}", effect = eff, fontSize = 15.5.sp)
                                    Text("${eff.rarity.label(lang)} · ${tr("Phát sáng & hạt VFX động", "Glowing & live particle VFX")}", color = rarityCol, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    equipped -> Text(tr("Đang dùng", "Equipped"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                    owned -> Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(OledColors.Accent.copy(alpha = 0.2f))
                                            .clickable { onEquipNameEffect(eff) }
                                            .padding(horizontal = 11.dp, vertical = 6.dp),
                                    ) {
                                        Text(tr("Dùng", "Equip"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                    }
                                    else -> Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (canAfford) OledColors.Accent else Color.White.copy(alpha = 0.12f))
                                            .clickable {
                                                previewEffect = eff
                                                val res = onBuyNameEffect(eff)
                                                if (res.isSuccess) {
                                                    Toast.makeText(ctx, trLang(lang, "Đã mua & áp dụng ${eff.label(lang)}!", "Bought & applied ${eff.label(lang)}!"), Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: trLang(lang, "Không đủ Gem", "Not enough Gems"), Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text("${eff.gemPrice} 💎", color = if (canAfford) Color.Black else Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }

                    // Tab 4: 11 Khung Độc Quyền tặng từ Danh hiệu (1 Tối Thượng bí ẩn 10.000g + 3 Siêu Danh Hiệu + 7 Danh Hiệu Mới)
                    else -> {
                        item(key = "mythic_intro") {
                            Text(
                                tr(
                                    "11 Khung Độc Quyền không bán bằng Gem — bao gồm 1 Khung Tối Thượng Bí Ẩn (10.000 giờ), 3 Siêu Danh Hiệu & 7 Danh Hiệu Thành Tích mới!",
                                    "11 Exclusive Frames cannot be bought with Gems — including 1 Secret Supreme Frame (10,000h), 3 Mythic & 7 Achievement Titles!",
                                ),
                                color = Color(0xFFFFD54F),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        items(titleRewardFrames, key = { "st_my:${it.name}" }) { frame ->
                            val owned = frame.name in eco.ownedFrames
                            val hiddenMystery = frame.isSecret && !owned
                            val title = ProfileTitle.byId(frame.rewardTitleId)
                            val accent = if (hiddenMystery) Color(0xFFC084FC) else Color(frame.rarity.colorHex)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.18f), Color(0xFF101522))))
                                    .border(1.2.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                    .clickable {
                                        if (hiddenMystery) {
                                            Toast.makeText(
                                                ctx,
                                                trLang(lang, "🔒 Thánh tích Tối Thượng bị phong ấn — đạt 10.000 giờ nghe nhạc để giải ấn!", "🔒 Sealed Supreme Relic — reach 10,000 listening hours to unveil!"),
                                                Toast.LENGTH_LONG,
                                            ).show()
                                        } else {
                                            previewFrame = frame
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(
                                    avatarPath = profile.avatarPath,
                                    name = profile.name,
                                    size = 62.dp,
                                    frame = frame,
                                    secretLocked = hiddenMystery,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(frame.displayLabel(lang, owned), color = Color(0xFFFFF8E1), fontSize = 14.5.sp, fontWeight = FontWeight.Black)
                                    if (title != null) {
                                        ProfileTitleBadge(title = title, compact = true, revealed = !hiddenMystery)
                                        Text(title.displayRequirement(lang, !hiddenMystery), color = OledColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    Text(
                                        when {
                                            owned -> tr("✓ Đã sở hữu — chạm Đeo trong Tùy chỉnh", "✓ Owned — equip in Customize")
                                            hiddenMystery -> tr("🔒 Đang bị phong ấn — không thể xem trước", "🔒 Sealed mystery — preview locked")
                                            else -> tr("Chạm để xem thử trên ảnh của bạn", "Tap to preview on your avatar")
                                        },
                                        color = if (owned) OledColors.Accent else accent,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("✨ CÓ GÌ MỚI Ở BẢN v$versionName", "✨ WHAT'S NEW IN v$versionName"), color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(tr("Hiệu ứng Thẻ, Combo & Tiếng Anh!", "Card Effects, Bundles & Full English!"), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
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
                    Text(item.icon, fontSize = 20.sp)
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
