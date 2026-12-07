package com.tecymisut.player

import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticCombo
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileEconomy
import com.tecymisut.player.model.ProfileTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileCosmeticsTest {

    @Test
    fun tenNewTitlesUnlockAndSevenGrantUniqueFrames() {
        val newTen = listOf(
            ProfileTitle.MIDNIGHT_PHANTOM,
            ProfileTitle.SOLAR_EMPEROR,
            ProfileTitle.INFINITE_LOOP,
            ProfileTitle.GRAND_EXPLORER,
            ProfileTitle.DEVOTED_STAN,
            ProfileTitle.IRON_STREAK,
            ProfileTitle.BEAT_ARCHITECT,
            ProfileTitle.WEEKEND_VIBER,
            ProfileTitle.MUSIC_AMBASSADOR,
            ProfileTitle.HEART_CURATOR,
        )
        val rewardedFrames = newTen.mapNotNull { it.rewardFrame }.toSet()
        assertEquals(7, rewardedFrames.size)

        val unlocked = ProfileCosmetics.unlockedTitles(
            totalListenSec = 50 * 3600,
            morningSeconds = 10 * 3600,
            afternoonSeconds = 12 * 3600,
            nightSeconds = 21 * 3600,
            weekendSeconds = 16 * 3600,
            maxSingleTrackPlays = 105,
            uniqueTracks = 310,
            maxArtistPlays = 160,
            likedCount = 155,
            collectionCount = 10,
            longestStreakDays = 30,
            musicChatsSent = 50,
            communityUploads = 25,
        )
        newTen.forEach { title ->
            assertTrue("Expected ${title.name} unlocked", title in unlocked)
        }
    }

    @Test
    fun comboBundleAutoDeductsOwnedItems() {
        val combo = CosmeticCombo.THUNDER_OVERLORD
        val fullPrice = combo.effectivePrice(ProfileEconomy())
        assertTrue(fullPrice > 0 && fullPrice < combo.originalTotalPrice)

        val partialEco = ProfileEconomy(ownedFrames = setOf(combo.frame.name))
        val partialPrice = combo.effectivePrice(partialEco)
        assertTrue(partialPrice > 0 && partialPrice < fullPrice)

        val ownedEco = ProfileEconomy(
            ownedFrames = setOf(combo.frame.name),
            ownedCardEffects = setOf(combo.cardEffect.name),
            ownedNameEffects = setOf(combo.nameEffect.name),
        )
        assertEquals(0, combo.effectivePrice(ownedEco))
    }

    @Test
    fun allCosmeticsAndTitlesHaveEnglishLabels() {
        AvatarFrame.entries.forEach { assertTrue(it.label(AppLanguage.EN).isNotBlank()) }
        ProfileCardEffect.entries.forEach { assertTrue(it.label(AppLanguage.EN).isNotBlank()) }
        NameEffect.entries.forEach { assertTrue(it.label(AppLanguage.EN).isNotBlank()) }
        ProfileTitle.entries.forEach {
            assertTrue(it.badge(AppLanguage.EN).isNotBlank())
            assertTrue(it.requirement(AppLanguage.EN).isNotBlank())
        }
        CosmeticCombo.entries.forEach { assertTrue(it.label(AppLanguage.EN).isNotBlank()) }
    }
}
