package com.tecymisut.player.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import com.tecymisut.player.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Request
import org.json.JSONObject
import java.io.File

@Immutable
data class UpdateInfo(
    val buildNumber: Int,
    val tagName: String,
    val apkUrl: String,
    val sizeBytes: Long,
)

@Immutable
data class UpdateUiState(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val currentBuild: Int = BuildConfig.VERSION_CODE,
    val available: UpdateInfo? = null,
    val dismissed: Boolean = false,
    val checking: Boolean = false,
    val downloading: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String? = null,
    val error: String? = null,
)

/**
 * Tự kiểm tra bản phát hành mới trên GitHub Releases và tải + cài đè APK ngay trong app
 * (không cần gỡ app cũ, giữ nguyên dữ liệu cục bộ & đăng nhập).
 */
class AppUpdater(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val http = InnerTubeClient.httpClient

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    init {
        checkForUpdate(manual = false)
    }

    fun dismissBanner() {
        _state.update { it.copy(dismissed = true) }
    }

    fun checkForUpdate(manual: Boolean = true) {
        if (_state.value.checking || _state.value.downloading) return
        _state.update {
            it.copy(
                checking = true,
                error = null,
                statusMessage = if (manual) "Đang kiểm tra bản mới..." else null,
            )
        }
        scope.launch {
            try {
                val req = Request.Builder()
                    .url(LATEST_RELEASE_API)
                    .header("User-Agent", "Tecymisut-Android/${BuildConfig.VERSION_NAME}")
                    .header("Accept", "application/vnd.github+json")
                    .build()
                http.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) error("Không kiểm tra được cập nhật (${resp.code})")
                    val info = parseLatestRelease(JSONObject(raw))
                    if (info != null && info.buildNumber > BuildConfig.VERSION_CODE) {
                        _state.update {
                            it.copy(
                                checking = false,
                                available = info,
                                dismissed = false,
                                statusMessage = null,
                                error = null,
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(
                                checking = false,
                                available = null,
                                statusMessage = if (manual) "Bạn đang dùng bản mới nhất (${BuildConfig.VERSION_NAME})" else null,
                                error = null,
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        checking = false,
                        statusMessage = null,
                        error = if (manual) (e.message ?: "Kiểm tra cập nhật thất bại") else null,
                    )
                }
            }
        }
    }

    fun downloadAndInstall(activityContext: Context) {
        val info = _state.value.available ?: return
        if (_state.value.downloading) return

        // Android 8+ yêu cầu bật quyền cài đặt từ nguồn này một lần duy nhất cho Tecymisut
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            _state.update {
                it.copy(
                    statusMessage = "Hãy bật 'Cho phép từ nguồn này' rồi bấm Cập nhật lại",
                    error = null,
                )
            }
            runCatching {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                activityContext.startActivity(intent)
            }
            return
        }

        _state.update {
            it.copy(
                downloading = true,
                progress = 0f,
                statusMessage = "Đang tải bản v1.0.${info.buildNumber}...",
                error = null,
            )
        }

        scope.launch {
            try {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(dir, "Tecymisut.apk")
                val tmpFile = File(dir, "Tecymisut.apk.part")

                val req = Request.Builder()
                    .url(info.apkUrl)
                    .header("User-Agent", "Tecymisut-Android/${BuildConfig.VERSION_NAME}")
                    .build()

                http.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("Tải APK lỗi (HTTP ${resp.code})")
                    val body = resp.body ?: error("Không nhận được dữ liệu APK")
                    val total = body.contentLength().takeIf { it > 0L } ?: info.sizeBytes.coerceAtLeast(1L)
                    body.byteStream().use { input ->
                        tmpFile.outputStream().use { out ->
                            val buf = ByteArray(16 * 1024)
                            var copied = 0L
                            var lastReport = 0L
                            while (true) {
                                val read = input.read(buf)
                                if (read < 0) break
                                out.write(buf, 0, read)
                                copied += read
                                if (copied - lastReport >= 64 * 1024L || copied >= total) {
                                    lastReport = copied
                                    val frac = (copied.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                    _state.update { it.copy(progress = frac) }
                                }
                            }
                        }
                    }
                }

                if (apkFile.exists()) apkFile.delete()
                if (!tmpFile.renameTo(apkFile)) {
                    tmpFile.copyTo(apkFile, overwrite = true)
                    tmpFile.delete()
                }

                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile,
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activityContext.startActivity(installIntent)

                _state.update {
                    it.copy(
                        downloading = false,
                        progress = 1f,
                        statusMessage = "Đang mở trình cài đặt cập nhật...",
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        downloading = false,
                        progress = 0f,
                        statusMessage = null,
                        error = e.message ?: "Tải bản cập nhật thất bại",
                    )
                }
            }
        }
    }

    companion object {
        private const val LATEST_RELEASE_API =
            "https://api.github.com/repos/LilCal1609/Tecymisut-Native/releases/latest"

        fun parseBuildNumber(tag: String): Int {
            val m = Regex("(\\d+)$").find(tag.trim()) ?: return 0
            return m.groupValues[1].toIntOrNull() ?: 0
        }

        fun parseLatestRelease(root: JSONObject): UpdateInfo? {
            val tag = root.optString("tag_name")
            val build = parseBuildNumber(tag)
            if (build <= 0) return null
            val assets = root.optJSONArray("assets") ?: return null
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name")
                val url = a.optString("browser_download_url")
                if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                    return UpdateInfo(
                        buildNumber = build,
                        tagName = tag,
                        apkUrl = url,
                        sizeBytes = a.optLong("size", 0L),
                    )
                }
            }
            return null
        }
    }
}
