package com.tecymisut.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.ProfileTitle
import java.security.MessageDigest

/**
 * Cổng xác thực Admin theo mã băm SHA-256 có salt của email Google chủ sở hữu.
 * Không lưu email gốc dạng chữ thường trong mã nguồn công khai.
 */
object AdminAccess {
    private const val SALT = "tecy-admin-v1:"
    private const val OWNER_EMAIL_HASH = "54a02f0135d0a69af9865e77c3c9eac2949e5da0973e90d43b5cf62b19236f49"

    fun hashEmail(email: String): String {
        val norm = SALT + email.trim().lowercase()
        val digest = MessageDigest.getInstance("SHA-256").digest(norm.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun isAdminEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        val actual = hashEmail(email)
        return MessageDigest.isEqual(actual.toByteArray(Charsets.UTF_8), OWNER_EMAIL_HASH.toByteArray(Charsets.UTF_8))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelDialog(
    library: LibrarySnapshot,
    onUnlockAll: () -> Unit,
    onUnlockCategory: (String) -> Unit,
    onAddGems: (Int) -> Unit,
    onQuickEquip: (AvatarFrame, ProfileCardEffect, NameEffect, String?) -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val eco = library.profile.economy
    val frameCount = eco.ownedFrames.size
    val cardCount = eco.ownedCardEffects.size
    val nameCount = eco.ownedNameEffects.size
    val fontCount = eco.ownedNameFonts.size
    val titleCount = eco.claimedTitleIds.size

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 640.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0E111B))
                .border(
                    1.4.dp,
                    Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFF38BDF8), Color(0xFFC084FC))),
                    RoundedCornerShape(24.dp),
                )
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = OledColors.TextPrimary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("TECYMISUT ADMIN PANEL", color = Color(0xFFFFE57F), fontSize = 15.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                    Text("Quyền Chủ Sở Hữu · Đồng bộ Cloud Android & PC", color = OledColors.TextSecondary, fontSize = 11.sp)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.75f))
                }
            }

            // Tóm tắt tài sản hiện có
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Khung: $frameCount/${AvatarFrame.publicEntries.size - 1} · Thẻ: $cardCount/${ProfileCardEffect.entries.size - 1} · Tên: $nameCount/${NameEffect.entries.size} · Phông: $fontCount/${NameFont.entries.size} · Danh hiệu: $titleCount/${ProfileTitle.entries.size} · Gem: ${eco.gems}",
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Nút 1 chạm mở khóa TẤT CẢ
            Button(
                onClick = onUnlockAll,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F), contentColor = Color(0xFF1A1000)),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("MỞ KHÓA TẤT CẢ (52 Khung · 32 Thẻ · 87 DH + 999K Gem)", fontWeight = FontWeight.Black, fontSize = 12.5.sp)
            }

            // Mở khóa lẻ theo nhóm + nạp Gem
            Text("Mở nhanh từng mục & Nạp Gem", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "52 Khung AVT" to { onUnlockCategory("frames") },
                    "32 Thẻ VFX" to { onUnlockCategory("cards") },
                    "15 Tên VFX" to { onUnlockCategory("names") },
                    "8 Phông chữ" to { onUnlockCategory("fonts") },
                    "87 Danh hiệu" to { onUnlockCategory("titles") },
                    "+100.000 Gem" to { onAddGems(100_000) },
                    "+999.999 Gem" to { onAddGems(999_999) },
                ).forEach { (label, action) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xFF1A2234))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.42f), RoundedCornerShape(11.dp))
                            .clickable(onClick = action)
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                    ) {
                        Text(label, color = Color(0xFFBAE6FD), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Đeo nhanh các bộ VIP để test ngay
            Text("Đeo nhanh Bộ VIP Test Ngay", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "10.000h Tối Thượng" to { onQuickEquip(AvatarFrame.ETERNAL_SOVEREIGN, ProfileCardEffect.CARD_ECLIPSE_CORONA, NameEffect.PRISMATIC_GOD_NAME, ProfileTitle.ETERNAL_SOVEREIGN.id) },
                    "Combo Hắc Long" to { onQuickEquip(AvatarFrame.ABYSSAL_DEMON, ProfileCardEffect.CARD_INFERNO_EMBERS, NameEffect.INFERNO_FLAME_NAME, ProfileTitle.IMMORTAL.id) },
                    "Combo Anh Đào" to { onQuickEquip(AvatarFrame.SAKURA_SHRINE, ProfileCardEffect.CARD_SAKURA_STORM, NameEffect.SAKURA_BLOOM_NAME, ProfileTitle.LEGEND.id) },
                    "Combo Lôi Thần" to { onQuickEquip(AvatarFrame.THUNDER_GOD, ProfileCardEffect.CARD_THUNDER_STORM, NameEffect.THUNDER_SPARK_NAME, ProfileTitle.NIGHT_OWL.id) },
                ).forEach { (label, action) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xFF1D1829))
                            .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.45f), RoundedCornerShape(11.dp))
                            .clickable(onClick = action)
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                    ) {
                        Text(label, color = Color(0xFFFFF59D), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Button(
                onClick = onSyncNow,
                colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth().height(44.dp),
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Đồng bộ lên Cloud (PC nhận ngay)", fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}
