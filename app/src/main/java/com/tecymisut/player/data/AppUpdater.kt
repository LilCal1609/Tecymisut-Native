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
import okhttp3.CacheControl
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.Locale

@Immutable
data class UpdateInfo(
    val buildNumber: Int,
    val tagName: String,
    val apkUrl: String,
    val sizeBytes: Long,
    val releaseNotes: String = "",
) {
    val versionName: String get() = AppUpdater.versionNameForBuild(buildNumber)
}

@Immutable
data class ReleaseNoteItem(
    val title: String,
    val detail: String,
)

@Immutable
data class ParsedReleaseNotes(
    val headline: String,
    val items: List<ReleaseNoteItem>,
    val plainBody: String,
)

@Immutable
data class UpdateUiState(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val currentBuild: Int = BuildConfig.VERSION_CODE,
    val available: UpdateInfo? = null,
    val showStartupDialog: Boolean = false,
    val showWhatsNewDialog: Boolean = false,
    val whatsNew: ParsedReleaseNotes = ParsedReleaseNotes("", emptyList(), ""),
    val checking: Boolean = false,
    val downloading: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String? = null,
    val error: String? = null,
)

/**
 * Tự kiểm tra bản phát hành mới mỗi khi mở app:
 * - Nếu có bản mới hơn BuildConfig.VERSION_CODE → hiện hộp thoại thông báo cập nhật.
 * - Hỗ trợ nút "Không hiện lại trong hôm nay" (lưu ngày YYYY-MM-DD, sang ngày mai tự nhắc lại).
 */
class AppUpdater(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prefsFile = File(context.filesDir, "tecymisut_update_prefs.json")
    private val http = InnerTubeClient.httpClient

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()
    @Volatile private var lastCheckMs: Long = 0L

    init {
        val parsed = extractLatestSection(BuildConfig.WHATS_NEW_MARKDOWN)
        val notesSig = releaseNotesSignature(BuildConfig.WHATS_NEW_MARKDOWN)
        val seenSig = readSeenWhatsNewSig()
        val shouldShowWhatsNew = parsed.items.isNotEmpty() && notesSig.isNotBlank() && seenSig != notesSig
        _state.update {
            it.copy(
                whatsNew = parsed,
                showWhatsNewDialog = shouldShowWhatsNew,
            )
        }
        checkForUpdate(manual = false)
    }

    fun dismissWhatsNew() {
        val prefs = readPrefs()
        savePrefs(
            dismissedDate = prefs.dismissedDate,
            dismissedBuild = prefs.dismissedBuild,
            seenWhatsNewSig = releaseNotesSignature(BuildConfig.WHATS_NEW_MARKDOWN),
        )
        _state.update { it.copy(showWhatsNewDialog = false) }
    }

    /** Kiểm tra lại khi mở app từ nền (nếu đã quá 25s từ lần kiểm tra gần nhất). */
    fun checkOnResumeIfStale() {
        val st = _state.value
        if (st.checking || st.downloading || st.showStartupDialog) return
        if (System.currentTimeMillis() - lastCheckMs > 25_000L) {
            checkForUpdate(manual = false)
        }
    }

    /** Đóng hộp thoại trong phiên hiện tại (mở lại app vẫn sẽ nhắc). */
    fun dismissForSession() {
        _state.update { it.copy(showStartupDialog = false) }
    }

    /** Ẩn thông báo cập nhật cho đúng bản hiện tại trong hết ngày hôm nay (có bản mới hơn vẫn nhắc ngay). */
    fun dismissForToday() {
        val prefs = readPrefs()
        val availBuild = _state.value.available?.buildNumber ?: 0
        savePrefs(
            dismissedDate = todayKey(),
            dismissedBuild = maxOf(prefs.dismissedBuild, availBuild),
            seenWhatsNewSig = prefs.seenWhatsNewSig,
        )
        _state.update { it.copy(showStartupDialog = false) }
    }

    fun checkForUpdate(manual: Boolean = true) {
        if (_state.value.checking || _state.value.downloading) return
        lastCheckMs = System.currentTimeMillis()
        _state.update {
            it.copy(
                checking = true,
                error = null,
                statusMessage = if (manual) "Đang kiểm tra bản mới..." else null,
            )
        }
        scope.launch {
            try {
                // Ưu tiên /releases/latest (không bị GitHub CDN cache chậm như danh sách /releases?per_page=30)
                val latestInfo = runCatching {
                    val reqLatest = Request.Builder()
                        .url(RELEASE_LATEST_API)
                        .cacheControl(CacheControl.FORCE_NETWORK)
                        .header("User-Agent", "Tecymisut-Android/${BuildConfig.VERSION_NAME}")
                        .header("Accept", "application/vnd.github+json")
                        .build()
                    http.newCall(reqLatest).execute().use { resp ->
                        if (resp.isSuccessful) parseLatestRelease(JSONObject(resp.body?.string().orEmpty())) else null
                    }
                }.getOrNull()

                val info = latestInfo ?: runCatching {
                    val req = Request.Builder()
                        .url(RELEASES_LIST_API)
                        .cacheControl(CacheControl.FORCE_NETWORK)
                        .header("User-Agent", "Tecymisut-Android/${BuildConfig.VERSION_NAME}")
                        .header("Accept", "application/vnd.github+json")
                        .build()
                    http.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) parseLatestAndroidRelease(JSONArray(resp.body?.string().orEmpty())) else null
                    }
                }.getOrNull() ?: runCatching {
                    // Tuyến dự phòng KHÔNG giới hạn rate-limit & KHÔNG bị cắt 10 mục như Atom:
                    // GET https://github.com/.../releases/latest tự redirect 302 sang /releases/tag/native-build-XXX
                    val reqHtml = Request.Builder()
                        .url("https://github.com/LilCal1609/Tecymisut-Native/releases/latest")
                        .cacheControl(CacheControl.FORCE_NETWORK)
                        .header("User-Agent", "Tecymisut-Android/${BuildConfig.VERSION_NAME}")
                        .build()
                    val redirectInfo = http.newCall(reqHtml).execute().use { resp ->
                        val finalUrl = resp.request.url.toString()
                        val m = Regex("""/releases/tag/native-build-(\d+)""").find(finalUrl)
                        val bNum = m?.groupValues?.getOrNull(1)?.toIntOrNull()
                        if (bNum != null && bNum > 0) {
                            val tag = "native-build-$bNum"
                            UpdateInfo(
                                buildNumber = bNum,
                                tagName = tag,
                                apkUrl = "https://github.com/LilCal1609/Tecymisut-Native/releases/download/$tag/Tecymisut.apk",
                                sizeBytes = 0L,
                                releaseNotes = "",
                            )
                        } else null
                    }
                    if (redirectInfo != null) {
                        val notes = runCatching {
                            val reqNotes = Request.Builder()
                                .url(RAW_RELEASE_NOTES_URL)
                                .cacheControl(CacheControl.FORCE_NETWORK)
                                .build()
                            http.newCall(reqNotes).execute().use { r -> if (r.isSuccessful) r.body?.string().orEmpty().trim() else "" }
                        }.getOrDefault("")
                        redirectInfo.copy(releaseNotes = notes)
                    } else null
                }.getOrNull() ?: run {
                    // Dự phòng không giới hạn rate-limit qua Atom feed khi GitHub API 60 req/h bị 403
                    val reqAtom = Request.Builder()
                        .url(RELEASES_ATOM_URL)
                        .cacheControl(CacheControl.FORCE_NETWORK)
                        .header("User-Agent", "Tecymisut-Android/${BuildConfig.VERSION_NAME}")
                        .build()
                    val atomInfo = http.newCall(reqAtom).execute().use { resp ->
                        if (!resp.isSuccessful) error("Không kiểm tra được cập nhật (${resp.code})")
                        parseLatestAndroidReleaseFromAtom(resp.body?.string().orEmpty())
                    }
                    if (atomInfo != null && atomInfo.releaseNotes.isBlank()) {
                        val notes = runCatching {
                            val reqNotes = Request.Builder()
                                .url(RAW_RELEASE_NOTES_URL)
                                .cacheControl(CacheControl.FORCE_NETWORK)
                                .build()
                            http.newCall(reqNotes).execute().use { r -> if (r.isSuccessful) r.body?.string().orEmpty().trim() else "" }
                        }.getOrDefault("")
                        atomInfo.copy(releaseNotes = notes)
                    } else atomInfo
                }
                if (info != null && info.buildNumber > BuildConfig.VERSION_CODE) {
                    val prefs = readPrefs()
                    val muted = isMutedForBuild(
                        savedDate = prefs.dismissedDate,
                        savedBuild = prefs.dismissedBuild,
                        today = todayKey(),
                        candidateBuild = info.buildNumber,
                    )
                    _state.update {
                        it.copy(
                            checking = false,
                            available = info,
                            showStartupDialog = manual || !muted,
                            statusMessage = null,
                            error = null,
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            checking = false,
                            available = null,
                            showStartupDialog = false,
                            statusMessage = if (manual) "Bạn đang dùng bản mới nhất (${BuildConfig.VERSION_NAME})" else null,
                            error = null,
                        )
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
                statusMessage = "Đang tải bản v${info.versionName}...",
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
                        showStartupDialog = false,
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

    private data class StoredPrefs(
        val dismissedDate: String? = null,
        val dismissedBuild: Int = 0,
        val seenWhatsNewSig: String = "",
    )

    private fun readPrefs(): StoredPrefs {
        if (!prefsFile.exists()) return StoredPrefs()
        return runCatching {
            val obj = JSONObject(prefsFile.readText())
            StoredPrefs(
                dismissedDate = obj.optString("dismissedDate").takeIf { it.isNotBlank() },
                dismissedBuild = obj.optInt("dismissedBuild", 0),
                seenWhatsNewSig = obj.optString("seenWhatsNewSig", ""),
            )
        }.getOrDefault(StoredPrefs())
    }

    private fun readSeenWhatsNewSig(): String = readPrefs().seenWhatsNewSig

    private fun savePrefs(dismissedDate: String?, dismissedBuild: Int, seenWhatsNewSig: String) {
        runCatching {
            val obj = JSONObject()
            if (!dismissedDate.isNullOrBlank()) obj.put("dismissedDate", dismissedDate)
            if (dismissedBuild > 0) obj.put("dismissedBuild", dismissedBuild)
            if (seenWhatsNewSig.isNotBlank()) obj.put("seenWhatsNewSig", seenWhatsNewSig)
            prefsFile.writeText(obj.toString())
        }
    }

    companion object {
        private const val RELEASE_LATEST_API =
            "https://api.github.com/repos/LilCal1609/Tecymisut-Native/releases/latest"
        private const val RELEASES_LIST_API =
            "https://api.github.com/repos/LilCal1609/Tecymisut-Native/releases?per_page=30"
        private const val RELEASES_ATOM_URL =
            "https://github.com/LilCal1609/Tecymisut-Native/releases.atom"
        private const val RAW_RELEASE_NOTES_URL =
            "https://raw.githubusercontent.com/LilCal1609/Tecymisut-Native/main/RELEASE_NOTES.md"

        fun todayKey(nowMs: Long = System.currentTimeMillis()): String {
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun isDismissedToday(savedDate: String?, today: String): Boolean =
            !savedDate.isNullOrBlank() && savedDate == today

        /** Chỉ ẩn thông báo hôm nay cho đúng build đã bấm ẩn; có build mới hơn trong cùng ngày vẫn bật ngay. */
        fun isMutedForBuild(
            savedDate: String?,
            savedBuild: Int,
            today: String,
            candidateBuild: Int,
        ): Boolean = isDismissedToday(savedDate, today) && savedBuild >= candidateBuild

        fun releaseNotesSignature(markdown: String): String {
            val clean = markdown.trim()
            if (clean.isEmpty()) return ""
            return clean.hashCode().toUInt().toString(16) + ":" + clean.length
        }

        /** Trích duy nhất mục cập nhật mới nhất (phần `### ...` đầu tiên) để hiển thị gọn, không lẫn lịch sử cũ. */
        fun extractLatestSection(rawMarkdown: String): ParsedReleaseNotes {
            val trimmed = rawMarkdown.trim()
            if (trimmed.isEmpty()) return ParsedReleaseNotes("", emptyList(), "")
            val sectionLines = mutableListOf<String>()
            var started = false
            for (rawLine in trimmed.lines()) {
                val line = rawLine.trim()
                if (line.startsWith("### ")) {
                    if (started) break
                    started = true
                    sectionLines += line
                } else if (line == "---") {
                    if (started) break
                } else if (started || line.isNotEmpty()) {
                    sectionLines += rawLine
                }
            }
            var headline = ""
            val items = mutableListOf<ReleaseNoteItem>()
            for (rawLine in sectionLines) {
                val line = rawLine.trim()
                if (line.isEmpty()) continue
                if (line.startsWith("#")) {
                    if (headline.isEmpty()) {
                        headline = line
                            .removePrefix("###")
                            .removePrefix("##")
                            .removePrefix("#")
                            .trim()
                            .replace(Regex("^Có gì mới\\s*[—–:-]?\\s*", RegexOption.IGNORE_CASE), "")
                            .trim()
                    }
                    continue
                }
                if (line.startsWith("- ") || line.startsWith("* ")) {
                    val body = line.drop(2).trim()
                    val boldMatch = Regex("^\\*\\*(.+?)\\*\\*\\s*[:—–-]?\\s*(.*)$").find(body)
                    if (boldMatch != null) {
                        val title = boldMatch.groupValues[1].trim()
                        val detail = boldMatch.groupValues[2].replace("**", "").replace("`", "").trim()
                        items += ReleaseNoteItem(title = title, detail = detail)
                    } else {
                        val clean = body.replace("**", "").replace("`", "").trim()
                        if (clean.isNotEmpty()) items += ReleaseNoteItem(title = clean, detail = "")
                    }
                }
            }
            val plain = buildString {
                if (headline.isNotBlank()) append(headline)
                items.forEach { it ->
                    if (isNotEmpty()) append('\n')
                    append("• ").append(it.title)
                    if (it.detail.isNotBlank()) append(": ").append(it.detail)
                }
            }.trim()
            return ParsedReleaseNotes(
                headline = headline.ifBlank { "Cập nhật mới" },
                items = items.take(6),
                plainBody = plain,
            )
        }

        /** Quy tắc đánh phiên bản: 1..35 → 1.0.1..1.0.35; 36..71 → 1.2.0..1.2.35; 72..107 → 1.3.0..1.3.35... */
        fun versionNameForBuild(buildNumber: Int): String {
            val n = buildNumber.coerceAtLeast(1)
            if (n <= 35) return "1.0.$n"
            val offset = n - 36
            val minor = 2 + (offset / 36)
            val patch = offset % 36
            return "1.$minor.$patch"
        }

        fun parseBuildNumber(tag: String): Int {
            val m = Regex("(\\d+)$").find(tag.trim()) ?: return 0
            return m.groupValues[1].toIntOrNull() ?: 0
        }

        /** Chọn bản phát hành Android (.apk) có số build cao nhất (bỏ qua các bản Windows). */
        fun parseLatestAndroidRelease(releases: JSONArray): UpdateInfo? {
            var best: UpdateInfo? = null
            for (i in 0 until releases.length()) {
                val obj = releases.optJSONObject(i) ?: continue
                val info = parseLatestRelease(obj) ?: continue
                if (best == null || info.buildNumber > best.buildNumber) {
                    best = info
                }
            }
            return best
        }

        /** Dự phòng phân tích Atom feed công khai (không giới hạn rate-limit GitHub API) để lấy bản Android mới nhất. */
        fun parseLatestAndroidReleaseFromAtom(xml: String): UpdateInfo? {
            if (xml.isBlank()) return null
            val tagRegex = Regex("releases/tag/(native-build-(\\d+))")
            var bestBuild = 0
            var bestTag = ""
            tagRegex.findAll(xml).forEach { m ->
                val b = m.groupValues[2].toIntOrNull() ?: 0
                if (b > bestBuild) {
                    bestBuild = b
                    bestTag = m.groupValues[1]
                }
            }
            if (bestBuild <= 0) return null
            return UpdateInfo(
                buildNumber = bestBuild,
                tagName = bestTag,
                apkUrl = "https://github.com/LilCal1609/Tecymisut-Native/releases/download/$bestTag/Tecymisut.apk",
                sizeBytes = 0L,
                releaseNotes = "",
            )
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
                        releaseNotes = root.optString("body").trim(),
                    )
                }
            }
            return null
        }
    }
}
