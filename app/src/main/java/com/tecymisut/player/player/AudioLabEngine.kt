package com.tecymisut.player.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import com.tecymisut.player.model.AudioLabSettings

/**
 * Bộ xử lý âm thanh Audio Lab (Equalizer 5 băng tần + Bass Boost + Virtualizer 3D)
 * gắn trực tiếp vào audioSessionId của ExoPlayer — không thêm thư viện ngoài.
 */
object AudioLabEngine {
    private var sessionId: Int = 0
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    @Volatile private var latestSettings: AudioLabSettings = AudioLabSettings()

    @Synchronized
    fun attachToSession(newSessionId: Int) {
        if (newSessionId <= 0) return
        if (sessionId == newSessionId && equalizer != null) {
            applyInternal(latestSettings)
            return
        }
        release()
        sessionId = newSessionId
        runCatching { equalizer = Equalizer(0, newSessionId) }
        runCatching { bassBoost = BassBoost(0, newSessionId) }
        runCatching { virtualizer = Virtualizer(0, newSessionId) }
        applyInternal(latestSettings)
    }

    @Synchronized
    fun apply(settings: AudioLabSettings) {
        latestSettings = settings
        applyInternal(settings)
    }

    private fun applyInternal(s: AudioLabSettings) {
        runCatching {
            equalizer?.let { eq ->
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
            bassBoost?.let { bb ->
                bb.enabled = s.enabled && s.bassBoost > 0
                if (bb.strengthSupported && s.enabled) {
                    bb.setStrength((s.bassBoost * 10).coerceIn(0, 1000).toShort())
                }
            }
        }
        runCatching {
            virtualizer?.let { v ->
                v.enabled = s.enabled && s.virtualizer > 0
                if (v.strengthSupported && s.enabled) {
                    v.setStrength((s.virtualizer * 10).coerceIn(0, 1000).toShort())
                }
            }
        }
    }

    @Synchronized
    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        sessionId = 0
    }
}
