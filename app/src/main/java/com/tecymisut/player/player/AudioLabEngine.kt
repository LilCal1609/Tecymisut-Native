package com.tecymisut.player.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import com.tecymisut.player.model.AudioLabSettings
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Bộ xử lý âm thanh Audio Lab (Equalizer 5 băng tần + Bass Boost + Virtualizer 3D + Volume Normalization)
 * gắn đồng thời vào cả 2 audioSessionId của Deck A & Deck B để không bao giờ ngắt DSP
 * hay gây vọt âm lượng trên bài cũ khi đang Crossfade.
 */
object AudioLabEngine {
    private data class SessionFx(
        val equalizer: Equalizer?,
        val bassBoost: BassBoost?,
        val virtualizer: Virtualizer?,
        val loudnessEnhancer: LoudnessEnhancer?,
    ) {
        fun release() {
            runCatching { equalizer?.release() }
            runCatching { bassBoost?.release() }
            runCatching { virtualizer?.release() }
            runCatching { loudnessEnhancer?.release() }
        }
    }

    private const val MAX_SESSIONS = 4
    private val sessions = LinkedHashMap<Int, SessionFx>()
    @Volatile private var latestSettings: AudioLabSettings = AudioLabSettings()
    @Volatile private var normalizationEnabled: Boolean = true
    @Volatile private var currentMakeupGainMb: Int = 0

    fun isEnabled(): Boolean = latestSettings.enabled

    /**
     * Tính hệ số cân bằng âm lượng chuẩn EBU R128 (-14 LUFS) từ chỉ số loudnessDb của YouTube:
     * - Bài quá to (loudnessDb > 0): hạ nhẹ volumeScale [0.45..1.0], không nâng LoudnessEnhancer.
     * - Bài quá nhỏ (loudnessDb < 0): giữ volumeScale = 1.0 và bù nhẹ LoudnessEnhancer [0..+600 mB] chống rè/clipping.
     */
    internal fun computeNormalization(loudnessDb: Float?, enabled: Boolean): Pair<Float, Int> {
        if (!enabled || loudnessDb == null || !loudnessDb.isFinite()) return 1.0f to 0
        val clamped = loudnessDb.coerceIn(-12f, 12f)
        return if (clamped > 0.4f) {
            val scale = 10.0.pow((-clamped * 0.85) / 20.0).toFloat().coerceIn(0.45f, 1.0f)
            scale to 0
        } else if (clamped < -0.6f) {
            val boostMb = ((-clamped) * 85f).roundToInt().coerceIn(0, 600)
            1.0f to boostMb
        } else {
            1.0f to 0
        }
    }

    @Synchronized
    fun setNormalizationMakeupGain(enabled: Boolean, makeupGainMb: Int) {
        normalizationEnabled = enabled
        currentMakeupGainMb = if (enabled) makeupGainMb.coerceIn(0, 600) else 0
        sessions.values.forEach { applyLoudness(it) }
    }

    @Synchronized
    fun attachToSession(newSessionId: Int) {
        if (newSessionId <= 0) return
        val existing = sessions[newSessionId]
        if (existing != null && existing.equalizer != null) {
            applyToFx(existing, latestSettings)
            applyLoudness(existing)
            return
        }
        existing?.release()
        while (sessions.size >= MAX_SESSIONS) {
            val oldestKey = sessions.keys.firstOrNull() ?: break
            sessions.remove(oldestKey)?.release()
        }
        val fx = SessionFx(
            equalizer = runCatching { Equalizer(0, newSessionId) }.getOrNull(),
            bassBoost = runCatching { BassBoost(0, newSessionId) }.getOrNull(),
            virtualizer = runCatching { Virtualizer(0, newSessionId) }.getOrNull(),
            loudnessEnhancer = runCatching { LoudnessEnhancer(newSessionId) }.getOrNull(),
        )
        sessions[newSessionId] = fx
        applyToFx(fx, latestSettings)
        applyLoudness(fx)
    }

    @Synchronized
    fun apply(settings: AudioLabSettings) {
        latestSettings = settings
        sessions.values.forEach {
            applyToFx(it, settings)
            applyLoudness(it)
        }
    }

    private fun applyLoudness(fx: SessionFx) {
        runCatching {
            fx.loudnessEnhancer?.let { le ->
                val active = normalizationEnabled && currentMakeupGainMb > 0
                le.enabled = active
                if (active) {
                    le.setTargetGain(currentMakeupGainMb)
                }
            }
        }
    }

    private fun applyToFx(fx: SessionFx, s: AudioLabSettings) {
        runCatching {
            fx.equalizer?.let { eq ->
                eq.enabled = s.enabled
                if (s.enabled) {
                    val bands = eq.numberOfBands.toInt().coerceAtLeast(0)
                    val range = eq.bandLevelRange
                    val minMb = range.getOrNull(0)?.toInt() ?: -1200
                    val maxMb = range.getOrNull(1)?.toInt() ?: 1200
                    for (i in 0 until bands) {
                        val db = s.bandLevels.getOrNull(i) ?: 0
                        val mb = (db * 100).coerceIn(minMb, maxMb).toShort()
                        eq.setBandLevel(i.toShort(), mb)
                    }
                }
            }
        }
        runCatching {
            fx.bassBoost?.let { bb ->
                bb.enabled = s.enabled && s.bassBoost > 0
                if (bb.strengthSupported && s.enabled) {
                    bb.setStrength((s.bassBoost * 10).coerceIn(0, 1000).toShort())
                }
            }
        }
        runCatching {
            fx.virtualizer?.let { v ->
                v.enabled = s.enabled && s.virtualizer > 0
                if (v.strengthSupported && s.enabled) {
                    v.setStrength((s.virtualizer * 10).coerceIn(0, 1000).toShort())
                }
            }
        }
    }

    @Synchronized
    fun release() {
        sessions.values.forEach { it.release() }
        sessions.clear()
    }
}
