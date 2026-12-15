package com.tecymisut.player

import com.tecymisut.player.data.GachaEngine
import com.tecymisut.player.model.CosmeticRarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GachaEngineTest {
    @Test
    fun poolHasExact50FramesWithRequestedTierDistribution() {
        assertEquals(50, GachaEngine.pool.size)
        assertEquals(5, GachaEngine.mythicPool.size)
        assertEquals(10, GachaEngine.legendaryPool.size)
        assertEquals(20, GachaEngine.epicPool.size)
        assertEquals(15, GachaEngine.uncommonPool.size)
    }

    @Test
    fun hardPity60GuaranteesMythicAndResetsBothPityCounters() {
        val state = GachaEngine.State(gems = 1000, pityMythic = 59, pityLegendary = 10)
        val out = GachaEngine.pull(state, count = 1, random = Random(42))
        assertTrue(out.success)
        assertEquals(1, out.results.size)
        assertEquals(CosmeticRarity.MYTHIC, out.results.first().frame.rarity)
        assertTrue(out.results.first().triggeredPity)
        assertEquals(0, out.state.pityMythic)
        assertEquals(0, out.state.pityLegendary)
        assertEquals(1000 - GachaEngine.SINGLE_COST, out.state.gems)
    }

    @Test
    fun hardPity15GuaranteesAtLeastLegendary() {
        val state = GachaEngine.State(gems = 1000, pityMythic = 14, pityLegendary = 14)
        val out = GachaEngine.pull(state, count = 1, random = Random(99))
        assertTrue(out.success)
        val rar = out.results.first().frame.rarity
        assertTrue(rar == CosmeticRarity.LEGENDARY || rar == CosmeticRarity.MYTHIC)
        assertEquals(0, out.state.pityLegendary)
    }

    @Test
    fun tenPullAlwaysGuaranteesEpicOrBetterAndRefundsDuplicates() {
        val alreadyOwned = GachaEngine.pool.map { it.name }.toSet()
        val state = GachaEngine.State(gems = 2000, ownedFrames = alreadyOwned)
        val out = GachaEngine.pull(state, count = 10, random = Random(7))
        assertTrue(out.success)
        assertEquals(10, out.results.size)
        assertTrue(out.results.any { it.frame.rarity != CosmeticRarity.UNCOMMON })
        assertTrue(out.results.all { !it.isNew && it.refundGems > 0 })
        assertEquals(2000 - GachaEngine.TEN_COST + out.totalRefund, out.state.gems)
        assertEquals(50, out.state.ownedFrames.size)
    }

    @Test
    fun insufficientGemsFailsWithoutMutatingStateAndJsonRoundTrips() {
        val initial = GachaEngine.State(gems = 100, pityMythic = 7, pityLegendary = 3)
        val fail = GachaEngine.pull(initial, count = 1)
        assertFalse(fail.success)
        assertEquals(initial, fail.state)

        val rich = GachaEngine.pull(initial.copy(gems = 5000), count = 10, random = Random(123)).state
        val roundTrip = GachaEngine.decodeState(GachaEngine.encodeState(rich))
        assertEquals(rich.gems, roundTrip.gems)
        assertEquals(rich.pityMythic, roundTrip.pityMythic)
        assertEquals(rich.pityLegendary, roundTrip.pityLegendary)
        assertEquals(rich.ownedFrames, roundTrip.ownedFrames)
        assertEquals(rich.history.size, roundTrip.history.size)
    }
}
