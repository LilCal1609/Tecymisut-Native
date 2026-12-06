package com.tecymisut.player.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tecymisut.player.data.YouTubeWatchSync

/**
 * Icon thương hiệu YouTube Music vẽ vector sắc nét (vòng tròn đỏ + viền trắng mảnh + nút Play giữa).
 */
@Composable
fun YouTubeMusicBrandIcon(size: Dp = 32.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        drawCircle(color = Color(0xFFFF0033), radius = r, center = Offset(cx, cy))
        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = r * 0.64f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.11f),
        )
        val tri = Path().apply {
            moveTo(cx - r * 0.20f, cy - r * 0.30f)
            lineTo(cx + r * 0.34f, cy)
            lineTo(cx - r * 0.20f, cy + r * 0.30f)
            close()
        }
        drawPath(tri, color = Color.White)
    }
}

/**
 * Icon thương hiệu Spotify vẽ vector sắc nét (vòng tròn xanh lá #1DB954 + 3 dải sóng âm cong đặc trưng).
 */
@Composable
fun SpotifyBrandIcon(size: Dp = 32.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        drawCircle(color = Color(0xFF1DB954), radius = r, center = Offset(cx, cy))

        fun drawWave(yOffset: Float, halfW: Float, arch: Float, strokeW: Float) {
            val p = Path().apply {
                moveTo(cx - halfW, cy + yOffset)
                quadraticTo(cx, cy + yOffset - arch, cx + halfW, cy + yOffset + r * 0.05f)
            }
            drawPath(
                path = p,
                color = Color(0xFF0A140D),
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
        }
        drawWave(yOffset = -r * 0.24f, halfW = r * 0.50f, arch = r * 0.17f, strokeW = r * 0.14f)
        drawWave(yOffset = r * 0.04f, halfW = r * 0.42f, arch = r * 0.14f, strokeW = r * 0.12f)
        drawWave(yOffset = r * 0.30f, halfW = r * 0.34f, arch = r * 0.11f, strokeW = r * 0.105f)
    }
}

/**
 * Hộp thoại đăng nhập tài khoản YouTube Music trực tiếp qua WebView:
 * - Chỉ bắt phiên khi đã thực sự vào music.youtube.com với LOGGED_IN = true (không bắt nhầm lúc redirect).
 * - Trích đầy đủ Cookie (cả music & www), VISITOR_DATA, DATASYNC_ID, INNERTUBE_CLIENT_VERSION, SESSION_INDEX
 *   để YouTube ghi nhận chuẩn xác từng bài vào Lịch sử xem & Thời gian nghe.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeLoginDialog(
    onDismiss: () -> Unit,
    onSessionCaptured: (YouTubeWatchSync.YouTubeAuthCapture) -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var captured by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun finishCapture(
        visitorData: String? = null,
        dataSyncId: String? = null,
        clientVersion: String? = null,
        authUser: String = "0",
        requireLoggedInFlag: Boolean = false,
        loggedInFlag: Boolean = true,
    ): Boolean {
        if (captured) return true
        if (requireLoggedInFlag && !loggedInFlag) return false
        val cm = CookieManager.getInstance()
        cm.flush()
        val merged = YouTubeWatchSync.mergeCookies(
            cm.getCookie("https://youtube.com").orEmpty(),
            cm.getCookie("https://m.youtube.com").orEmpty(),
            cm.getCookie("https://music.youtube.com").orEmpty(),
            cm.getCookie("https://www.youtube.com").orEmpty(),
        )
        if (YouTubeWatchSync.extractSapisid(merged) != null) {
            captured = true
            onSessionCaptured(
                YouTubeWatchSync.YouTubeAuthCapture(
                    cookie = merged,
                    visitorData = visitorData?.takeIf { it.isNotBlank() },
                    dataSyncId = dataSyncId?.takeIf { it.isNotBlank() },
                    clientVersion = clientVersion?.takeIf { it.isNotBlank() },
                    authUser = authUser.ifBlank { "0" },
                )
            )
            return true
        }
        return false
    }

    fun inspectWebViewAndCapture(view: WebView?, requireLoggedIn: Boolean) {
        if (captured) return
        if (view == null) {
            if (!requireLoggedIn) finishCapture()
            return
        }
        val js = """
            (function(){
              try {
                var c = window.ytcfg;
                if (!c || typeof c.get !== 'function') return JSON.stringify({ok:false});
                return JSON.stringify({
                  ok: true,
                  loggedIn: !!c.get('LOGGED_IN'),
                  visitorData: c.get('VISITOR_DATA') || '',
                  dataSyncId: c.get('DATASYNC_ID') || '',
                  clientVersion: c.get('INNERTUBE_CLIENT_VERSION') || '',
                  sessionIndex: String(c.get('SESSION_INDEX') != null ? c.get('SESSION_INDEX') : '0')
                });
              } catch(e) { return JSON.stringify({ok:false}); }
            })();
        """.trimIndent()
        view.evaluateJavascript(js) { raw ->
            val parsed = runCatching {
                val unquoted = if (raw != null && raw.startsWith("\"") && raw.endsWith("\"")) {
                    JSONObject("{\"v\":$raw}").optString("v")
                } else raw.orEmpty()
                if (unquoted.startsWith("{")) JSONObject(unquoted) else null
            }.getOrNull()
            val ok = parsed?.optBoolean("ok", false) == true
            val loggedIn = parsed?.optBoolean("loggedIn", false) == true
            if (ok) {
                finishCapture(
                    visitorData = parsed?.optString("visitorData"),
                    dataSyncId = parsed?.optString("dataSyncId"),
                    clientVersion = parsed?.optString("clientVersion"),
                    authUser = parsed?.optString("sessionIndex", "0").orEmpty(),
                    requireLoggedInFlag = requireLoggedIn,
                    loggedInFlag = loggedIn,
                )
            } else if (!requireLoggedIn) {
                finishCapture()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0D12))
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                    YouTubeMusicBrandIcon(size = 26.dp)
                    Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 8.dp)) {
                        Text(
                            text = "Kết nối YouTube Music",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Đăng nhập Google để ghi Lịch sử & Thời gian nghe YT",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(OledColors.Accent)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(99.dp))
                        .clickable { inspectWebViewAndCapture(webViewRef, requireLoggedIn = false) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "Hoàn tất",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = Color(0xFFFF0033),
                    trackColor = Color.White.copy(alpha = 0.1f),
                )
            }

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewRef = this
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                val host = runCatching { Uri.parse(url.orEmpty()).host.orEmpty() }.getOrDefault("")
                                val isYtHost = host.equals("www.youtube.com", ignoreCase = true) ||
                                    host.equals("m.youtube.com", ignoreCase = true) ||
                                    host.equals("music.youtube.com", ignoreCase = true)
                                if (isYtHost) {
                                    // Đợi ngắn 500ms để YouTube khởi tạo xong ytcfg & đầy đủ cookie phiên đăng nhập
                                    view?.postDelayed({
                                        inspectWebViewAndCapture(view, requireLoggedIn = true)
                                    }, 500L)
                                }
                            }
                        }
                        loadUrl("https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fwww.youtube.com%2F")
                    }
                },
            )
        }
    }
}

/**
 * Hộp thoại đăng nhập tài khoản Spotify trực tiếp qua WebView để kết nối & nhập nhanh Playlist / Album.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SpotifyLoginDialog(
    onDismiss: () -> Unit,
    onCookieCaptured: (String) -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var captured by remember { mutableStateOf(false) }

    fun tryCaptureCookie(): Boolean {
        if (captured) return true
        val cm = CookieManager.getInstance()
        cm.flush()
        val spCookie = YouTubeWatchSync.mergeCookies(
            cm.getCookie("https://open.spotify.com").orEmpty(),
            cm.getCookie("https://accounts.spotify.com").orEmpty(),
        )
        if (YouTubeWatchSync.isValidSpotifyCookie(spCookie)) {
            captured = true
            onCookieCaptured(spCookie)
            return true
        }
        return false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0D12))
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                    SpotifyBrandIcon(size = 26.dp)
                    Column(modifier = Modifier.weight(1f).padding(start = 10.dp, end = 8.dp)) {
                        Text(
                            text = "Kết nối Spotify",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Đăng nhập để kết nối tài khoản & nhập Playlist Spotify",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1DB954))
                        .clickable { tryCaptureCookie() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "Hoàn tất",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = Color(0xFF1DB954),
                    trackColor = Color.White.copy(alpha = 0.1f),
                )
            }

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                if (url != null && url.contains("open.spotify.com")) {
                                    tryCaptureCookie()
                                }
                            }
                        }
                        loadUrl("https://accounts.spotify.com/vi/login?continue=https%3A%2F%2Fopen.spotify.com%2F")
                    }
                },
            )
        }
    }
}
