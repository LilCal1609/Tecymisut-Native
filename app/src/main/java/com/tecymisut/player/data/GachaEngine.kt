package com.tecymisut.player.data

import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticRarity
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/**
 * Hệ thống Gacha khung Avatar độc lập (tách riêng khỏi Cửa hàng Gem).
 * Pool chuẩn 50 khung 3D: 5 Mythical · 10 Legendary · 20 Epic · 15 Uncommon.
 */
object GachaEngine {
    const val SINGLE_COST = 150
    const val TEN_COST = 1350
    const val PITY_MYTHIC_MAX = 60
    const val PITY_LEGENDARY_MAX = 15

    const val RATE_MYTHIC = 0.015      // 1.5%
    const val RATE_LEGENDARY = 0.065   // 6.5%
    const val RATE_EPIC = 0.270        // 27.0%
    const val RATE_UNCOMMON = 0.650    // 65.0%

    const val MAX_HISTORY = 100

    val pool: List<AvatarFrame> by lazy { AvatarFrame.entries.filter { it.isPeak } }
    val mythicPool: List<AvatarFrame> by lazy { pool.filter { it.rarity == CosmeticRarity.MYTHIC } }
    val legendaryPool: List<AvatarFrame> by lazy { pool.filter { it.rarity == CosmeticRarity.LEGENDARY } }
    val epicPool: List<AvatarFrame> by lazy { pool.filter { it.rarity == CosmeticRarity.EPIC } }
    val uncommonPool: List<AvatarFrame> by lazy { pool.filter { it.rarity == CosmeticRarity.UNCOMMON } }

    fun duplicateRefund(rarity: CosmeticRarity): Int = when (rarity) {
        CosmeticRarity.MYTHIC -> 400
        CosmeticRarity.LEGENDARY -> 180
        CosmeticRarity.EPIC -> 60
        else -> 25
    }

    data class PullResult(
        val frame: AvatarFrame,
        val isNew: Boolean,
        val refundGems: Int,
        val triggeredPity: Boolean,
    )

    data class HistoryEntry(
        val frameId: String,
        val rarity: CosmeticRarity,
        val isNew: Boolean,
        val refundGems: Int,
        val timestampMs: Long,
    )

    data class State(
        val gems: Int = 5000,
        val pityMythic: Int = 0,
        val pityLegendary: Int = 0,
        val totalPulls: Int = 0,
        val ownedFrames: Set<String> = emptySet(),
        val equippedFrame: AvatarFrame = AvatarFrame.NONE,
        val history: List<HistoryEntry> = emptyList(),
    )

    data class Outcome(
        val success: Boolean,
        val state: State,
        val results: List<PullResult> = emptyList(),
        val costPaid: Int = 0,
        val totalRefund: Int = 0,
        val error: String? = null,
    )

    fun pull(
        current: State,
        count: Int,
        random: Random = Random.Default,
        nowMs: Long = System.currentTimeMillis(),
    ): Outcome {
        val n = if (count >= 10) 10 else 1
        val cost = if (n == 10) TEN_COST else SINGLE_COST
        if (current.gems < cost) {
            return Outcome(success = false, state = current, error = "Không đủ Gem (cần $cost Gem)")
        }
        var gems = current.gems - cost
        var pityMythic = current.pityMythic
        var pityLegendary = current.pityLegendary
        val owned = current.ownedFrames.toMutableSet()
        val results = ArrayList<PullResult>(n)
        var totalRefund = 0
        var gotEpicOrBetter = false

        for (step in 0 until n) {
            pityMythic += 1
            pityLegendary += 1
            val isLastOfTen = (n == 10 && step == 9 && !gotEpicOrBetter)

            var triggeredPity = false
            val rarity = when {
                pityMythic >= PITY_MYTHIC_MAX -> {
                    triggeredPity = true
                    CosmeticRarity.MYTHIC
                }
                pityLegendary >= PITY_LEGENDARY_MAX -> {
                    triggeredPity = true
                    // Still allow natural Mythic roll on Legendary pity
                    if (random.nextDouble() < RATE_MYTHIC) CosmeticRarity.MYTHIC else CosmeticRarity.LEGENDARY
                }
                else -> {
                    val roll = random.nextDouble()
                    when {
                        roll < RATE_MYTHIC -> CosmeticRarity.MYTHIC
                        roll < RATE_MYTHIC + RATE_LEGENDARY -> CosmeticRarity.LEGENDARY
                        roll < RATE_MYTHIC + RATE_LEGENDARY + RATE_EPIC -> CosmeticRarity.EPIC
                        isLastOfTen -> {
                            triggeredPity = true
                            CosmeticRarity.EPIC
                        }
                        else -> CosmeticRarity.UNCOMMON
                    }
                }
            }

            if (rarity == CosmeticRarity.MYTHIC) {
                pityMythic = 0
                pityLegendary = 0
                gotEpicOrBetter = true
            } else if (rarity == CosmeticRarity.LEGENDARY) {
                pityLegendary = 0
                gotEpicOrBetter = true
            } else if (rarity == CosmeticRarity.EPIC) {
                gotEpicOrBetter = true
            }

            val bucket = when (rarity) {
                CosmeticRarity.MYTHIC -> mythicPool
                CosmeticRarity.LEGENDARY -> legendaryPool
                CosmeticRarity.EPIC -> epicPool
                else -> uncommonPool
            }
            val frame = bucket[random.nextInt(bucket.size)]
            val isNew = owned.add(frame.name)
            val refund = if (isNew) 0 else duplicateRefund(rarity)
            if (refund > 0) {
                gems += refund
                totalRefund += refund
            }
            results.add(PullResult(frame = frame, isNew = isNew, refundGems = refund, triggeredPity = triggeredPity))
        }

        val newHist = (results.reversed().map {
            HistoryEntry(
                frameId = it.frame.name,
                rarity = it.frame.rarity,
                isNew = it.isNew,
                refundGems = it.refundGems,
                timestampMs = nowMs,
            )
        } + current.history).take(MAX_HISTORY)

        val nextState = current.copy(
            gems = gems,
            pityMythic = pityMythic,
            pityLegendary = pityLegendary,
            totalPulls = current.totalPulls + n,
            ownedFrames = owned,
            history = newHist,
        )
        return Outcome(
            success = true,
            state = nextState,
            results = results,
            costPaid = cost,
            totalRefund = totalRefund,
        )
    }

    fun encodeState(s: State): String {
        val obj = JSONObject()
        obj.put("gems", s.gems)
        obj.put("pityMythic", s.pityMythic)
        obj.put("pityLegendary", s.pityLegendary)
        obj.put("totalPulls", s.totalPulls)
        obj.put("equippedFrame", s.equippedFrame.name)
        val ownedArr = JSONArray()
        s.ownedFrames.forEach { ownedArr.put(it) }
        obj.put("ownedFrames", ownedArr)
        val histArr = JSONArray()
        s.history.take(MAX_HISTORY).forEach { h ->
            histArr.put(
                JSONObject().apply {
                    put("frameId", h.frameId)
                    put("rarity", h.rarity.name)
                    put("isNew", h.isNew)
                    put("refundGems", h.refundGems)
                    put("ts", h.timestampMs)
                }
            )
        }
        obj.put("history", histArr)
        return obj.toString()
    }

    fun decodeState(raw: String?): State {
        if (raw.isNullOrBlank()) return State()
        return runCatching {
            val obj = JSONObject(raw)
            val owned = mutableSetOf<String>()
            val ownedArr = obj.optJSONArray("ownedFrames")
            if (ownedArr != null) {
                for (i in 0 until ownedArr.length()) {
                    ownedArr.optString(i).takeIf { it.isNotBlank() }?.let { owned.add(it) }
                }
            }
            val eqName = obj.optString("equippedFrame", AvatarFrame.NONE.name)
            val eq = AvatarFrame.entries.firstOrNull { it.name == eqName } ?: AvatarFrame.NONE
            val hist = mutableListOf<HistoryEntry>()
            val histArr = obj.optJSONArray("history")
            if (histArr != null) {
                for (i in 0 until histArr.length()) {
                    val item = histArr.optJSONObject(i) ?: continue
                    val fid = item.optString("frameId")
                    val rar = CosmeticRarity.entries.firstOrNull { it.name == item.optString("rarity") } ?: CosmeticRarity.UNCOMMON
                    if (fid.isNotBlank()) {
                        hist.add(
                            HistoryEntry(
                                frameId = fid,
                                rarity = rar,
                                isNew = item.optBoolean("isNew", true),
                                refundGems = item.optInt("refundGems", 0),
                                timestampMs = item.optLong("ts", 0L),
                            )
                        )
                    }
                }
            }
            State(
                gems = obj.optInt("gems", 5000).coerceAtLeast(0),
                pityMythic = obj.optInt("pityMythic", 0).coerceIn(0, PITY_MYTHIC_MAX),
                pityLegendary = obj.optInt("pityLegendary", 0).coerceIn(0, PITY_LEGENDARY_MAX),
                totalPulls = obj.optInt("totalPulls", 0).coerceAtLeast(0),
                ownedFrames = owned,
                equippedFrame = eq,
                history = hist.take(MAX_HISTORY),
            )
        }.getOrElse { State() }
    }
}
