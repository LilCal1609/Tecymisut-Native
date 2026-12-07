package com.tecymisut.player.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.tecymisut.player.MainActivity
import com.tecymisut.player.R

/**
 * Nhận thông báo đẩy từ Firebase Cloud Messaging (FCM) ngay cả khi ứng dụng đã đóng.
 */
class TecymisutMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Token FCM mới sẽ tự dùng khi thiết bị nhận thông báo qua topic tecymisut_updates
    }

    @SuppressLint("MissingPermission")
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "Tecymisut"
        val body = message.notification?.body ?: message.data["body"] ?: return

        ensureChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(this).notify((System.currentTimeMillis() % 100_000L).toInt(), notif)
        }
    }

    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Thông báo Tecymisut",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Thông báo cập nhật và tin nhắn từ Tecymisut"
            }
        )
    }

    companion object {
        private const val CHANNEL_ID = "tecymisut_push"
        private const val TITLE_CHANNEL_ID = "tecymisut_titles"

        /** Gửi thông báo hệ thống khi người dùng vừa đạt điều kiện mở danh hiệu mới (nhắc vào mục Danh hiệu để nhận). */
        @SuppressLint("MissingPermission")
        fun notifyNewTitles(
            context: android.content.Context,
            titles: List<com.tecymisut.player.model.ProfileTitle>,
            lang: com.tecymisut.player.model.AppLanguage = com.tecymisut.player.model.AppLanguage.VI,
        ) {
            if (titles.isEmpty()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val en = lang == com.tecymisut.player.model.AppLanguage.EN
            val nm = context.getSystemService(NotificationManager::class.java)
            if (nm != null && nm.getNotificationChannel(TITLE_CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        TITLE_CHANNEL_ID,
                        if (en) "Titles & Achievements" else "Danh hiệu & Thành tích",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        description = if (en) "Alerts when you unlock a new Tecymisut title" else "Thông báo khi đạt danh hiệu mới trên Tecymisut"
                    }
                )
            }
            val first = titles.first()
            val totalGems = titles.sumOf { it.gemReward }
            val heading = if (titles.size == 1) {
                if (en) "🏆 Title Unlocked: ${first.icon} ${first.badge(lang)}"
                else "🏆 Mở khoá danh hiệu: ${first.icon} ${first.badge(lang)}"
            } else {
                if (en) "🏆 ${titles.size} New Titles Unlocked (+$totalGems Gems)!"
                else "🏆 Đạt ${titles.size} danh hiệu mới (+$totalGems Gem)!"
            }
            val body = if (titles.size == 1) {
                val frameNote = first.rewardFrame?.let {
                    if (en) " + ${it.label(lang)} Frame" else " + khung ${it.label(lang)}"
                }.orEmpty()
                if (en) "Open Profile → Customize → Titles to claim (+${first.gemReward} Gems$frameNote)!"
                else "Vào Hồ sơ → Tùy chỉnh → Danh hiệu để nhận (+${first.gemReward} Gem$frameNote)!"
            } else {
                if (en) "Includes ${first.badge(lang)} and ${titles.size - 1} more. Open Titles to claim now!"
                else "Bao gồm ${first.badge(lang)} và ${titles.size - 1} danh hiệu khác. Vào mục Danh hiệu để nhận ngay!"
            }
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                4042,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notif = NotificationCompat.Builder(context, TITLE_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(heading)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            runCatching {
                NotificationManagerCompat.from(context).notify(4042, notif)
            }
        }
    }
}
