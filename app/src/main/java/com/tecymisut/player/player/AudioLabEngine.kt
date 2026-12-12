package com.tecymisut.player.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import com.tecymisut.player.model.AudioLabSettings

/**
 * Bộ xử lý âm thanh Audio Lab (Equalizer 5 băng tần + Bass Boost + Virtualizer 3D)
 * gắn đồng thời vào cả 2 audioSessionId của Deck A & Deck B để không bao giờ ngắt DSP
 * hay gây vọt âm lượng trên bài cũ khi đang Crossfade.
 */
object AudioLabEngine {
    private data class SessionFx(
        val equalizer: Equalizer?,
        val bassBoost: BassBoost?,
        val virtualizer: Virtualizer?,
    ) {
        fun release() {
            runCatching { equalizer?.release() }
            runCatching { bassBoost?.release() }
            runCatching { virtualizer?.release() }
        }
    }

    private const val MAX_SESSIONS = 4
    private val sessions = LinkedHashMap<Int, SessionFx>()
    @Volatile private var latestSettings: AudioLabSettings = AudioLabSettings()

    fun isEnabled(): Boolean = latestSettings.enabled

    @Synchronized
    fun attachToSession(newSessionId: Int) {
        if (newSessionId <= 0) return
        val existing = sessions[newSessionId]
        if (existing != null && existing.equalizer != null) {
            applyToFx(existing, latestSettings)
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
        )
        sessions[newSessionId] = fx
        applyToFx(fx, latestSettings)
    }

    @Synchronized
    fun apply(settings: AudioLabSettings) {
        latestSettings = settings
        sessions.values.forEach { applyToFx(it, settings) }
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
