package com.tecymisut.player.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecymisut.player.data.JamRole
import com.tecymisut.player.data.JamSessionManager
import com.tecymisut.player.data.JamUiState

/** Thanh trạng thái nổi gọn gàng phía trên MiniPlayer khi đang ở trong Phòng nghe chung (Jam). */
@Composable
fun JamActiveBanner(
    jam: JamUiState,
    onOpenDialog: () -> Unit,
    onLeave: () -> Unit,
) {
    if (jam.role == JamRole.NONE) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xE6141A24))
            .border(1.dp, OledColors.Accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenDialog)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Groups, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (jam.role == JamRole.HOST) {
                    "Phòng Jam · Mã ${jam.roomCode}"
                } else {
                    "Đang nghe cùng ${jam.hostName} (${jam.roomCode})"
                },
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            jam.currentTrackTitle?.takeIf { it.isNotBlank() }?.let { title ->
                Text(
                    text = title,
                    color = OledColors.TextSecondary,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onLeave, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Rời phòng Jam", tint = Color(0xFFFF8A80), modifier = Modifier.size(16.dp))
        }
    }
}

/** Hộp thoại tạo hoặc tham gia Phòng nghe chung (Jam / Listen Together) đồng bộ Android ↔ Windows ↔ Web. */
@Composable
fun JamSessionDialog(
    jam: JamUiState,
    onHost: () -> Unit,
    onJoin: (String) -> Unit,
    onLeave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var codeInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OledColors.SurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = OledColors.Accent, modifier = Modifier.size(22.dp))
                Text("Phòng nghe chung (Jam)", color = OledColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (jam.role) {
                    JamRole.NONE -> {
                        Text(
                            "Đồng bộ cùng bài hát và đúng từng giây phát giữa điện thoại Android, máy tính Windows và Web.",
                            color = OledColors.TextSecondary,
                            fontSize = 12.5.sp,
                        )
                        Button(
                            onClick = onHost,
                            colors = ButtonDefaults.buttonColors(containerColor = OledColors.Accent, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Tạo phòng mới (Làm chủ phòng)", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text("Hoặc nhập mã 6 ký tự của bạn bè:", color = OledColors.TextSecondary, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = JamSessionManager.normalizeRoomCode(it) },
                                singleLine = true,
                                placeholder = { Text("VD: K7M2P9") },
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                enabled = codeInput.length >= 4,
                                onClick = { onJoin(codeInput) },
                                colors = ButtonDefaults.buttonColors(containerColor = OledColors.TextPrimary, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Vào", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    JamRole.HOST -> {
                        Text("Chia sẻ mã dưới đây để bạn bè vào nghe đồng bộ cùng bạn:", color = OledColors.TextSecondary, fontSize = 12.5.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable {
                                    clipboard.setText(AnnotatedString(jam.roomCode))
                                    Toast.makeText(ctx, "Đã sao chép mã phòng ${jam.roomCode}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = jam.roomCode,
                                color = OledColors.Accent,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 4.sp,
                            )
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Sao chép", tint = OledColors.TextPrimary, modifier = Modifier.size(20.dp))
                        }
                        jam.statusMessage?.let { Text(it, color = OledColors.TextSecondary, fontSize = 12.sp) }
                        Button(
                            onClick = onLeave,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FF6B6B), contentColor = Color(0xFFFF8A80)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Kết thúc phòng", fontWeight = FontWeight.Bold)
                        }
                    }
                    JamRole.LISTENER -> {
                        Text("Mã phòng: ${jam.roomCode}", color = OledColors.Accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(jam.statusMessage ?: "Đang đồng bộ...", color = OledColors.TextPrimary, fontSize = 13.sp)
                        jam.currentTrackTitle?.let {
                            Text("Đang phát: $it", color = OledColors.TextSecondary, fontSize = 12.sp)
                        }
                        Button(
                            onClick = onLeave,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FF6B6B), contentColor = Color(0xFFFF8A80)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Rời phòng nghe chung", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                jam.error?.let { err ->
                    Text(err, color = Color(0xFFFF8A80), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng", color = OledColors.TextSecondary) }
        },
    )
}
