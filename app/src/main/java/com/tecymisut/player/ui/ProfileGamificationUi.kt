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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.model.AppChangelog
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.PROFILE_CARD_PALETTE
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.QuestEngine
import com.tecymisut.player.model.QuestPeriod
import com.tecymisut.player.model.QuestStatus
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.TitleCategory
import com.tecymisut.player.model.formatListenTotal

/**
 * Màn Tùy chỉnh giao diện hợp nhất 1 nơi:
 * Live preview thẻ VIP ở trên + 5 tab: Khung AVT · Hiệu ứng tên · Danh hiệu · Màu thẻ · Hồ sơ (Ảnh & Tên).
 */
@Composable
fun ProfileCustomizeScreen(
    library: LibrarySnapshot,
    initialTab: Int = 0,
    onPickAvatar: () -> Unit,
    onRename: (String) -> Unit,
    onChangeCardColor: (Long) -> Unit,
    onChangeFrame: (AvatarFrame) -> Unit,
    onChangeNameEffect: (NameEffect) -> Unit,
    onChangeTitle: (String?) -> Unit,
    onClaimTitle: (ProfileTitle) -> Boolean,
    onOpenStore: () -> Unit,
    onOpenQuests: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val profile = library.profile
    val eco = profile.economy
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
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
                    Text("Tùy chỉnh giao diện", color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Gộp toàn bộ Khung AVT · Tên · Danh hiệu · Màu thẻ · Hồ sơ", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

            // Live Preview thẻ thành viên ngay phía trên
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
                    )
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCircle(
                        avatarPath = profile.avatarPath,
                        name = profile.name,
                        size = 78.dp,
                        onClick = onPickAvatar,
                        showCameraBadge = activeTab == 4,
                        frame = profile.avatarFrame,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("XEM TRƯỚC THẺ CỦA BẠN", color = Color.White.copy(alpha = 0.6f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        StyledProfileName(text = profile.name, effect = profile.nameEffect, fontSize = 21.sp)
                        if (activeTitle != null) {
                            ProfileTitleBadge(title = activeTitle)
                        } else {
                            Text("Chưa đeo danh hiệu", color = Color.White.copy(alpha = 0.48f), fontSize = 11.sp)
                        }
                    }
                }
            }

            // 5 tab gộp gọn
            val tabs = listOf(
                "Khung AVT",
                "Hiệu ứng tên",
                if (unclaimedTitles.isNotEmpty()) "Danh hiệu (+${unclaimedTitles.size})" else "Danh hiệu",
                "Màu thẻ",
                "Ảnh & Tên",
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
                    val highlight = idx == 2 && unclaimedTitles.isNotEmpty() && !sel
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
                                    Text("Cửa hàng Khung AVT động cao cấp", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Làm nhiệm vụ kiếm Gem để sở hữu 6 khung cực chất →", color = Color(0xFF7DD3FC), fontSize = 11.sp)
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
                                                activeTab = 2
                                                Toast.makeText(ctx, frame.unlockHint, Toast.LENGTH_SHORT).show()
                                            }
                                            else -> Toast.makeText(ctx, "Mở khoá khi: ${frame.unlockHint}", Toast.LENGTH_SHORT).show()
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
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(frame.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(rarityCol.copy(alpha = 0.18f))
                                                .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                        ) {
                                            Text(frame.rarity.label, color = rarityCol, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    if (frame.desc.isNotBlank()) {
                                        Text(frame.desc, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = if (unlocked) (if (selected) "Đang sử dụng" else "Đã mở khoá · Chạm để đeo") else frame.unlockHint,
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

                    1 -> {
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
                                    Text("Mở thêm 6 hiệu ứng tên phát sáng ở Cửa hàng", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Hỏa Tím · Ánh Trăng Bạc · Thủy Mặc · Thần Quang Đa Sắc →", color = Color(0xFFD8B4FE), fontSize = 11.sp)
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
                                            else -> Toast.makeText(ctx, "Mở khoá khi: ${eff.unlockHint}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    StyledProfileName(text = "${profile.name} · ${eff.label}", effect = eff, fontSize = 15.5.sp)
                                    Text(
                                        text = if (unlocked) (if (selected) "Đang sử dụng" else "Đã mở khoá · Chạm để áp dụng") else eff.unlockHint,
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

                    2 -> {
                        // Danh hiệu (26 danh hiệu: Siêu Danh Hiệu · Thành Tích · Thể Loại) + nút Nhận +Gem & Khung
                        item(key = "title_filter_row") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "Đã nhận ${eco.claimedTitleIds.size}/${ProfileTitle.entries.size} danh hiệu",
                                        color = OledColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (profile.selectedTitleId != null) {
                                        Text(
                                            text = "Ẩn danh hiệu",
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
                                        null to "Tất cả (${ProfileTitle.entries.size})",
                                        TitleCategory.MYTHIC to "🔥 Siêu Danh Hiệu (3)",
                                        TitleCategory.GENERAL to "🏆 Thành Tích",
                                        TitleCategory.GENRE to "🎵 Thể Loại (10)",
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
                                    t in eligibleTitles && t.id !in eco.claimedTitleIds -> 3 // Đạt điều kiện chưa nhận lên đầu!
                                    t.id in eco.claimedTitleIds -> 2
                                    t.category == TitleCategory.MYTHIC -> 1
                                    else -> 0
                                }
                            }

                        items(visibleTitles, key = { "tl:${it.id}" }) { title ->
                            val eligible = title in eligibleTitles
                            val claimed = title.id in eco.claimedTitleIds
                            val equipped = profile.selectedTitleId == title.id && claimed
                            val tint = Color(title.colorHex)
                            val isMythic = title.category == TitleCategory.MYTHIC
                            val extraProgress = when (title) {
                                ProfileTitle.MUSIC_IS_LIFE -> "${totalListenSec / 3600}/1.000 giờ"
                                ProfileTitle.MUSIC_WIZARD -> "${eco.communityUploadCount}/100 bài đăng"
                                ProfileTitle.TIME_CONTROLLER -> if (eligible) "Đã hoàn thành 7 ngày liên tiếp" else "Nghe ≥90% vào 1 khung giờ suốt 7 ngày liền"
                                else -> if (title.category == TitleCategory.GENRE) "${genreCounts[title] ?: 0}/20 lượt" else null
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
                                                val frameBonus = title.rewardFrame?.let { " + Khung ${it.label}" }.orEmpty()
                                                Toast.makeText(ctx, "Đã nhận ${title.badge} (+${title.gemReward} 💎$frameBonus)!", Toast.LENGTH_LONG).show()
                                            }
                                        } else {
                                            Toast.makeText(ctx, title.requirement, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProfileTitleBadge(title = title)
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
                                Text(title.requirement, color = OledColors.TextSecondary, fontSize = 11.5.sp)
                                if (title.rewardFrame != null) {
                                    Text(
                                        text = "🎁 Tặng kèm khung độc quyền: ${title.rewardFrame.label}",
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
                                        text = extraProgress ?: (if (claimed) "Đã sở hữu" else if (eligible) "Đạt điều kiện!" else "Chưa đạt"),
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
                                                Text("Nhận +${title.gemReward} 💎", color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                            }
                                        }
                                        equipped -> {
                                            Text("✓ Đang đeo", color = tint, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        claimed -> {
                                            Text("Chạm để đeo", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                        else -> {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item(key = "card_colors") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 18.dp)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("Màu nền thẻ thành viên", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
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
                                        Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        if (selected) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item(key = "identity_edit") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(cornerRadius = 18.dp)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Text("Ảnh đại diện & Tên hiển thị", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Button(
                                    onClick = onPickAvatar,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Chọn ảnh đại diện mới từ máy", fontWeight = FontWeight.Bold)
                                }
                                OutlinedTextField(
                                    value = draftName,
                                    onValueChange = { draftName = it },
                                    singleLine = true,
                                    label = { Text("Tên hiển thị") },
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
                                        Toast.makeText(ctx, "Đã lưu tên hiển thị mới!", Toast.LENGTH_SHORT).show()
                                    },
                                    enabled = draftName.trim().isNotEmpty() && draftName.trim() != profile.name,
                                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Lưu tên hiển thị", fontWeight = FontWeight.ExtraBold)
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
                                    Text("Mở bảng Nhiệm vụ để kiếm thêm Gem mua khung & hiệu ứng →", color = OledColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
    val eco = library.profile.economy
    var activeTab by remember { mutableStateOf(QuestPeriod.DAILY) }
    val todayMin = remember(library.listenEvents) { QuestEngine.todayListenMinutesCapped(library.listenEvents) }
    val dailyQuests = remember(library.listenEvents, eco) { QuestEngine.evaluateDailyQuests(library.listenEvents, eco) }
    val weeklyQuests = remember(library.listenEvents, eco) { QuestEngine.evaluateWeeklyQuests(library.listenEvents, eco) }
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
                    Text("Nhiệm vụ kiếm Gem", color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Hoàn thành nhiệm vụ ngày & tuần để mua khung & hiệu ứng tên", color = OledColors.TextSecondary, fontSize = 11.sp)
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
                            text = if (pending > 0) "${period.label} (+$pending)" else period.label,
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
                                Text("🎧 Mốc nghe nhạc hôm nay", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text("$todayMin / 60 phút", color = OledColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            }
                            LinearProgressIndicator(
                                progress = { (todayMin / 60f).coerceIn(0f, 1f) },
                                color = OledColors.Accent,
                                trackColor = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(99.dp)),
                            )
                            Text(
                                "Cứ mỗi 10 phút nghe nhạc nhận +30 Gem (tối đa 60 phút = 180 Gem/ngày)",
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
                                Toast.makeText(ctx, "Nhận thành công +${q.gemReward} 💎!", Toast.LENGTH_SHORT).show()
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
                    Text("✓ Đã nhận", color = OledColors.Accent.copy(alpha = 0.7f), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                quest.canClaim -> {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(OledColors.Accent)
                            .clickable(onClick = onClaim)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("Nhận +${quest.gemReward} 💎", color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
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
 * Cửa hàng Gem: mua 6 Khung AVT động cao cấp & 6 Hiệu ứng tên phát sáng + Xem trước trực tiếp trên chính hồ sơ của mình!
 */
@Composable
fun StoreScreen(
    library: LibrarySnapshot,
    onBuyFrame: (AvatarFrame) -> Result<Unit>,
    onBuyNameEffect: (NameEffect) -> Result<Unit>,
    onEquipFrame: (AvatarFrame) -> Unit,
    onEquipNameEffect: (NameEffect) -> Unit,
    onOpenQuests: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val profile = library.profile
    val eco = profile.economy
    var storeTab by remember { mutableIntStateOf(0) } // 0=Khung AVT, 1=Hiệu ứng tên, 2=Khung Siêu Danh Hiệu
    var previewFrame by remember(profile.avatarFrame) { mutableStateOf(profile.avatarFrame) }
    var previewEffect by remember(profile.nameEffect) { mutableStateOf(profile.nameEffect) }

    val storeFrames = remember { AvatarFrame.entries.filter { it.isStoreItem } }
    val mythicFrames = remember { AvatarFrame.entries.filter { it.isTitleReward } }
    val storeEffects = remember { NameEffect.entries.filter { it.isStoreItem } }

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
                    Text("Cửa hàng Gem", color = OledColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Chạm vật phẩm để thử ngay lên ảnh đại diện & tên của bạn", color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

            // Khu xem thử trực tiếp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.radialGradient(listOf(Color(previewFrame.colors.first()).copy(alpha = 0.25f), Color(0xFF0E121B)), radius = 480f))
                    .border(1.dp, Color(previewFrame.colors.first()).copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCircle(
                        avatarPath = profile.avatarPath,
                        name = profile.name,
                        size = 82.dp,
                        frame = previewFrame,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("PHÒNG THỬ ĐỒ TRỰC TIẾP", color = Color.White.copy(alpha = 0.6f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        StyledProfileName(text = profile.name, effect = previewEffect, fontSize = 21.sp)
                        Text(
                            "Khung: ${previewFrame.label} · Tên: ${previewEffect.label}",
                            color = OledColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // 3 tab Cửa hàng
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Khung AVT (${storeFrames.size})", "Hiệu ứng tên (${storeEffects.size})", "Độc quyền (3)").forEachIndexed { idx, lbl ->
                    val sel = storeTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) OledColors.Accent else Color.White.copy(alpha = 0.08f))
                            .clickable { storeTab = idx }
                            .padding(vertical = 8.dp),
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
                    0 -> {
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
                                        Text(frame.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(rarityCol.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 1.5.dp),
                                        ) {
                                            Text(frame.rarity.label, color = rarityCol, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    Text(frame.desc, color = OledColors.TextSecondary, fontSize = 11.sp, maxLines = 2)
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    equipped -> {
                                        Text("Đang đeo", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                    }
                                    owned -> {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(OledColors.Accent.copy(alpha = 0.2f))
                                                .clickable { onEquipFrame(frame) }
                                                .padding(horizontal = 11.dp, vertical = 6.dp),
                                        ) {
                                            Text("Đeo", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(if (canAfford) OledColors.Accent else Color.White.copy(alpha = 0.12f))
                                                .clickable {
                                                    previewFrame = frame
                                                    val res = onBuyFrame(frame)
                                                    if (res.isSuccess) {
                                                        Toast.makeText(ctx, "Đã mua & trang bị khung ${frame.label}!", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        Toast.makeText(ctx, res.exceptionOrNull()?.message ?: "Không đủ Gem", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Text(
                                                "${frame.gemPrice} 💎",
                                                color = if (canAfford) Color.Black else Color.White.copy(alpha = 0.65f),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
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
                                    StyledProfileName(text = "${profile.name} · ${eff.label}", effect = eff, fontSize = 15.5.sp)
                                    Text(eff.rarity.label + " · Phát sáng & chuyển động mượt", color = rarityCol, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    equipped -> Text("Đang dùng", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                    owned -> Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(OledColors.Accent.copy(alpha = 0.2f))
                                            .clickable { onEquipNameEffect(eff) }
                                            .padding(horizontal = 11.dp, vertical = 6.dp),
                                    ) {
                                        Text("Dùng", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                                    }
                                    else -> Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (canAfford) OledColors.Accent else Color.White.copy(alpha = 0.12f))
                                            .clickable {
                                                previewEffect = eff
                                                val res = onBuyNameEffect(eff)
                                                if (res.isSuccess) {
                                                    Toast.makeText(ctx, "Đã mua & áp dụng ${eff.label}!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(ctx, res.exceptionOrNull()?.message ?: "Không đủ Gem", Toast.LENGTH_SHORT).show()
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

                    else -> {
                        item(key = "mythic_intro") {
                            Text(
                                "3 Khung Thần Thoại không bán bằng Gem — chỉ tặng miễn phí khi chinh phục 3 Siêu Danh Hiệu cực khó!",
                                color = Color(0xFFFFD54F),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        items(mythicFrames, key = { "st_my:${it.name}" }) { frame ->
                            val owned = frame.name in eco.ownedFrames
                            val title = ProfileTitle.byId(frame.rewardTitleId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF281736), Color(0xFF101522))))
                                    .border(1.3.dp, Color(0xFFFF4D6D).copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                    .clickable { previewFrame = frame }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(avatarPath = profile.avatarPath, name = profile.name, size = 62.dp, frame = frame)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(frame.label, color = Color(0xFFFFF8E1), fontSize = 14.5.sp, fontWeight = FontWeight.Black)
                                    if (title != null) {
                                        ProfileTitleBadge(title = title, compact = true)
                                        Text(title.requirement, color = OledColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    Text(
                                        if (owned) "✓ Đã sở hữu — chạm Đeo trong Tùy chỉnh" else "Chạm để xem thử trên ảnh của bạn",
                                        color = if (owned) OledColors.Accent else Color(0xFFFF8FA3),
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
                    Text("✨ CÓ GÌ MỚI Ở BẢN v$versionName", color = OledColors.Accent, fontSize = 11.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("Bản cập nhật lớn cho Hồ sơ & Gem!", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }

            AppChangelog.LATEST_HIGHLIGHTS.forEach { item ->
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
                    Text("Để sau", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = onExploreNow,
                    colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Khám phá ngay", fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}
