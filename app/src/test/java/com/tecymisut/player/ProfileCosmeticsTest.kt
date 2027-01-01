package com.tecymisut.player

import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.AutoMixEntry
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.CosmeticCombo
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.NowPlayingStatus
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.ProfileCosmetics
import com.tecymisut.player.model.ProfileEconomy
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.QuestEngine
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.UserProfile
import com.tecymisut.player.ui.TecyGlyph
import com.tecymisut.player.ui.hasAaaBadge
import com.tecymisut.player.ui.hasAaaCardVfx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
        NameFont.entries.forEach { assertTrue(it.label(AppLanguage.EN).isNotBlank()) }
        ProfileTitle.entries.forEach {
            assertTrue(it.badge(AppLanguage.EN).isNotBlank())
            assertTrue(it.requirement(AppLanguage.EN).isNotBlank())
        }
        CosmeticCombo.entries.forEach { assertTrue(it.label(AppLanguage.EN).isNotBlank()) }
    }

    @Test
    fun explicitRenameNeverResetsOnCloudMergeEvenWhenNamedCal() {
        val local = LibrarySnapshot(
            profile = UserProfile(
                name = "Cal",
                profileUpdatedAtMs = 5_000L,
                nameUpdatedAtMs = 5_000L,
            )
        )
        val cloudOldGoogle = LibrarySnapshot(
            profile = UserProfile(
                name = "Nguyen Van Old",
                avatarFrame = AvatarFrame.HADES_FLAME,
                profileUpdatedAtMs = 9_000L, // Frame changed later on cloud, but name was NOT changed later!
                nameUpdatedAtMs = 1_000L,
            )
        )
        val merged = LibraryStore.mergeSnapshots(local, cloudOldGoogle)
        assertEquals("Cal", merged.profile.name)
        assertEquals(5_000L, merged.profile.nameUpdatedAtMs)
        assertEquals(AvatarFrame.HADES_FLAME, merged.profile.avatarFrame)

        // Newer rename on another device DOES sync across cleanly
        val cloudNewerRename = cloudOldGoogle.copy(
            profile = cloudOldGoogle.profile.copy(name = "LilCal", nameUpdatedAtMs = 12_000L)
        )
        val merged2 = LibraryStore.mergeSnapshots(merged, cloudNewerRename)
        assertEquals("LilCal", merged2.profile.name)
        assertEquals(12_000L, merged2.profile.nameUpdatedAtMs)
    }

    @Test
    fun supremeTenThousandHourSecretFrameStaysVeiledUntilUnlocked() {
        val before = ProfileCosmetics.unlockedTitles(
            totalListenSec = 9_999 * 3600,
            nightSeconds = 0,
            maxSingleTrackPlays = 0,
            uniqueTracks = 0,
            maxArtistPlays = 0,
            likedCount = 0,
            collectionCount = 0,
        )
        assertTrue(ProfileTitle.ETERNAL_SOVEREIGN !in before)
        assertTrue(AvatarFrame.ETERNAL_SOVEREIGN.displayLabel(AppLanguage.VI, unlocked = false).contains("???"))
        assertTrue(AvatarFrame.ETERNAL_SOVEREIGN.displayLabel(AppLanguage.EN, unlocked = false).contains("???"))

        val after = ProfileCosmetics.unlockedTitles(
            totalListenSec = 10_000 * 3600,
            nightSeconds = 0,
            maxSingleTrackPlays = 0,
            uniqueTracks = 0,
            maxArtistPlays = 0,
            likedCount = 0,
            collectionCount = 0,
        )
        assertTrue(ProfileTitle.ETERNAL_SOVEREIGN in after)
        assertEquals(AvatarFrame.ETERNAL_SOVEREIGN, ProfileTitle.ETERNAL_SOVEREIGN.rewardFrame)
        assertEquals("Eternal Sovereign", AvatarFrame.ETERNAL_SOVEREIGN.displayLabel(AppLanguage.EN, unlocked = true))
    }

    @Test
    fun nameFontsUnlockAndSyncAcrossCloudSnapshots() {
        assertTrue(NameFont.DEFAULT.isUnlocked(emptySet()))
        assertTrue(NameFont.ROYAL_SERIF.isUnlocked(emptySet()))
        assertTrue(NameFont.CYBER_TECH.isUnlocked(emptySet()))
        assertTrue(!NameFont.CALLIGRAPHY.isUnlocked(emptySet()))
        assertTrue(NameFont.CALLIGRAPHY.isUnlocked(setOf(NameFont.CALLIGRAPHY.name)))

        val local = LibrarySnapshot(
            profile = UserProfile(
                name = "Cal",
                nameFont = NameFont.CALLIGRAPHY,
                profileUpdatedAtMs = 10_000L,
                economy = ProfileEconomy(ownedNameFonts = setOf(NameFont.CALLIGRAPHY.name)),
            )
        )
        val cloud = LibrarySnapshot(
            profile = UserProfile(
                name = "Cal",
                nameFont = NameFont.PIXEL_RETRO,
                profileUpdatedAtMs = 20_000L,
                economy = ProfileEconomy(ownedNameFonts = setOf(NameFont.PIXEL_RETRO.name)),
            )
        )
        val merged = LibraryStore.mergeSnapshots(local, cloud)
        assertEquals(NameFont.PIXEL_RETRO, merged.profile.nameFont)
        assertTrue(NameFont.CALLIGRAPHY.name in merged.profile.economy.ownedNameFonts)
        assertTrue(NameFont.PIXEL_RETRO.name in merged.profile.economy.ownedNameFonts)

        val roundTrip = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(merged))
        assertEquals(NameFont.PIXEL_RETRO, roundTrip.profile.nameFont)
        assertEquals(merged.profile.economy.ownedNameFonts, roundTrip.profile.economy.ownedNameFonts)
    }

    @Test
    fun expansionPackAdds25Frames25CardEffects50Titles25CardColors() {
        assertEquals(74, AvatarFrame.entries.size)
        assertEquals(60, AvatarFrame.publicEntries.size)
        val lottieFrames = AvatarFrame.entries.filter { it.lottieAsset != null }
        assertEquals(4, lottieFrames.size)
        lottieFrames.forEach {
            assertTrue(it.lottieAsset!!.endsWith(".json"))
            assertTrue(it.isExperimental)
            assertFalse("Experimental Lottie frames must stay quarantined & locked in production", it.isUnlocked(totalListenSec = 0))
        }
        val peakFrames = AvatarFrame.entries.filter { it.isPeak && !it.eventOnly }
        assertEquals(10, peakFrames.size)
        peakFrames.forEach {
            assertTrue(it.animated)
            assertTrue(it.isExperimental)
            assertFalse("Experimental PEAK frames must stay quarantined & locked in production", it.isUnlocked(totalListenSec = 0))
        }
        val seasonalLimitFrames = AvatarFrame.entries.filter { it.isPeak && it.eventOnly }
        assertEquals(8, seasonalLimitFrames.size)
        assertTrue(seasonalLimitFrames.all { !it.isExperimental && !it.isUnlocked(totalListenSec = 0) })
        assertEquals(32, ProfileCardEffect.entries.size)
        assertEquals(91, ProfileTitle.entries.size)
        assertEquals(33, com.tecymisut.player.model.PROFILE_CARD_PALETTE.size)

        val unlocked = ProfileCosmetics.unlockedTitles(
            totalListenSec = 2_500 * 3600,
            morningSeconds = 20 * 3600,
            afternoonSeconds = 10 * 3600,
            eveningSeconds = 20 * 3600,
            nightSeconds = 55 * 3600,
            totalPlays = 1_200,
            maxSingleTrackPlays = 60,
            uniqueTracks = 220,
            uniqueArtists = 85,
            maxArtistPlays = 60,
            likedCount = 60,
            collectionCount = 4,
            activeDays = 10,
            longestStreakDays = 100,
            profileLikesGiven = 18,
            musicChatsSent = 20,
            economy = ProfileEconomy(
                gems = 2500,
                ownedFrames = setOf("FROST_WYRM", "NEON_NEKO", "RONIN_BLADE", "OCEAN_KOI", "CELESTIAL_ECLIPSE"),
                ownedCardEffects = setOf("CARD_ICE_SHARDS", "CARD_HUD_RADAR"),
                ownedNameEffects = setOf("HELLFIRE_NAME"),
                ownedNameFonts = setOf("CALLIGRAPHY", "PIXEL_RETRO"),
                claimedTitleIds = (1..16).map { "t$it" }.toSet(),
                claimedQuestKeys = (1..25).map { "q$it" }.toSet(),
            ),
        )
        assertTrue(ProfileTitle.FROST_LISTENER in unlocked)
        assertTrue(ProfileTitle.BLADE_OF_RHYTHM in unlocked)
        assertTrue(ProfileTitle.SUN_PHARAOH in unlocked)
        assertTrue(ProfileTitle.ROYAL_AMETHYST in unlocked)
        assertTrue(ProfileTitle.MECHA_PILOT in unlocked)
        assertTrue(ProfileTitle.ECLIPSE_MONARCH in unlocked)
        assertTrue(ProfileTitle.ETERNAL_LISTENER in unlocked)
    }

    @Test
    fun nowPlayingStatusFreshnessAndShowcaseRoundTrip() {
        val now = 1_750_000_000_000L
        val live = NowPlayingStatus(
            trackId = "yt_abc123",
            title = "Chúng Ta Của Hiện Tại",
            artist = "Sơn Tùng M-TP",
            thumbUrl = "https://img.example.com/cover.jpg",
            isPlaying = true,
            updatedAtMs = now - 60_000L,
        )
        assertTrue(live.isLive(now))
        assertFalse(live.copy(isPlaying = false).isLive(now))
        assertFalse(live.copy(updatedAtMs = now - 9 * 60_000L).isLive(now))
        assertFalse(live.copy(title = "   ").isLive(now))

        val showcase = PublicProfileShowcase(
            userId = "user-42",
            friendCode = "USR#USER42",
            displayName = "Cal",
            avatarUrl = null,
            nowPlaying = live,
        )
        val encoded = SocialClient.encodePublicProfileShowcase(showcase)
        val decoded = SocialClient.decodePublicProfileShowcase(
            userId = "user-42",
            friendCode = "USR#USER42",
            displayName = "Cal",
            avatarUrl = null,
            payload = encoded,
        )
        val np = decoded.nowPlaying
        assertNotNull(np)
        assertEquals("yt_abc123", np?.trackId)
        assertEquals("Chúng Ta Của Hiện Tại", np?.title)
        assertEquals("Sơn Tùng M-TP", np?.artist)
        assertEquals("https://img.example.com/cover.jpg", np?.thumbUrl)
        assertEquals(true, np?.isPlaying)
        assertEquals(now - 60_000L, np?.updatedAtMs)
    }

    @Test
    fun allTitlesQuestsAndChangelogUseCustomVectorGlyphsWithNoEmojis() {
        val validKeyPattern = Regex("^[a-z0-9_]+$")
        ProfileTitle.entries.forEach { title ->
            assertTrue("Expected ASCII key for ${title.name}, got '${title.icon}'", validKeyPattern.matches(title.icon))
            assertNotNull(TecyGlyph.fromKey(title.icon))
        }
        val eco = ProfileEconomy()
        val daily = QuestEngine.evaluateDailyQuests(emptyList(), eco)
        val weekly = QuestEngine.evaluateWeeklyQuests(emptyList(), eco)
        (daily + weekly).forEach { q ->
            assertTrue("Expected ASCII key for quest ${q.claimKey}, got '${q.icon}'", validKeyPattern.matches(q.icon))
            assertNotNull(TecyGlyph.fromKey(q.icon))
        }
    }

    @Test
    fun aaaVfxGeometryAndMeshMathStayWithinSafeBounds() {
        // 1) Inner metallic ring must stay 100% rigid (fire weight = 0)
        assertEquals(0f, com.tecymisut.player.ui.AaaVfxMath.fireLayerWeight(0.50f, 0.25f, isAbyssalDemon = true), 0.001f)
        // 2) Both Abyssal Demon horns must stay 100% rigid (fire weight = 0)
        assertTrue(com.tecymisut.player.ui.AaaVfxMath.isInAbyssalHorn(0.11f, 0.14f))
        assertTrue(com.tecymisut.player.ui.AaaVfxMath.isInAbyssalHorn(0.89f, 0.14f))
        assertEquals(0f, com.tecymisut.player.ui.AaaVfxMath.fireLayerWeight(0.11f, 0.14f, isAbyssalDemon = true), 0.001f)
        // 3) Outer side flames must be active (> 0.8)
        assertTrue(com.tecymisut.player.ui.AaaVfxMath.fireLayerWeight(0.08f, 0.50f, isAbyssalDemon = true) > 0.8f)
        // 4) Skull lower jaw cut sits strictly below upper teeth (y >= 0.924)
        assertFalse(com.tecymisut.player.ui.AaaVfxMath.isInSkullLowerJaw(0.50f, 0.910f))
        assertTrue(com.tecymisut.player.ui.AaaVfxMath.isInSkullLowerJaw(0.50f, 0.950f))
        // 5) Elastic mesh vertex count and bounds
        val verts = com.tecymisut.player.ui.AaaVfxMath.buildElasticMeshVerts(0f, 0f, 100f, 100f, 10, 10) { _, _ -> 0f to 0f }
        assertEquals(11 * 11 * 2, verts.size)
        assertEquals(0f, verts[0], 0.001f)
        assertEquals(100f, verts[verts.lastIndex], 0.001f)
        // 6) Jaw open & shark snap stay finite across full phase cycle
        for (i in 0..20) {
            val p = i / 20f
            val jaw = com.tecymisut.player.ui.AaaVfxMath.computeSkullJawOpen(p)
            assertTrue(jaw in 0f..1.1f)
            val (openF, flash) = com.tecymisut.player.ui.AaaVfxMath.computeSharkSnap(p)
            assertTrue(openF in -0.2f..1.05f)
            assertTrue(flash in 0f..1.05f)
        }
        // 7) DPI-normalized VFX scale matches 3x phones (~3.0x raw px vs 1x Preview) & keeps 16:9 Sakura tree anchored bottom-right
        assertEquals(3.0f, com.tecymisut.player.ui.AaaVfxMath.vfxScale(196f * 3f, 3f), 0.01f)
        assertTrue(com.tecymisut.player.ui.AaaVfxMath.vfxScale(196f * 3f, 3f) > com.tecymisut.player.ui.AaaVfxMath.vfxScale(196f, 1f) * 2.5f)
        val wideTree = com.tecymisut.player.ui.AaaVfxMath.sakuraTreeRect(920f, 200f)
        assertEquals(920f, wideTree[0] + wideTree[2], 0.01f) // anchored right edge
        assertTrue(wideTree[2] < 920f && wideTree[2] >= 920f * 0.62f - 1f) // never stretched to full wide banner
        // 8) ALL 45 art frames & ALL 31 non-NONE card effects are upgraded to AAA!
        assertEquals(35, com.tecymisut.player.ui.EXPANDED_FRAME_SPECS.size)
        val totalAaaFrames = AvatarFrame.entries.count { it.hasAaaBadge() }
        assertEquals(45, totalAaaFrames)
        val totalAaaCards = ProfileCardEffect.entries.count { it.hasAaaCardVfx() }
        assertEquals(ProfileCardEffect.entries.size - 1, totalAaaCards)
    }

    @Test
    fun adminAccessAllowsOnlySaltedSha256OwnerEmail() {
        assertFalse(com.tecymisut.player.ui.AdminAccess.isAdminEmail(null))
        assertFalse(com.tecymisut.player.ui.AdminAccess.isAdminEmail(""))
        assertFalse(com.tecymisut.player.ui.AdminAccess.isAdminEmail("stranger@gmail.com"))
        assertFalse(com.tecymisut.player.ui.AdminAccess.isAdminEmail("admin@tecymisut.com"))
        // Verify SHA-256 deterministic hashing & case-insensitive match without hardcoding raw email in test
        val h1 = com.tecymisut.player.ui.AdminAccess.hashEmail("Test@Example.COM")
        val h2 = com.tecymisut.player.ui.AdminAccess.hashEmail("  test@example.com  ")
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
    }

    @Test
    fun radioMixBuilderGeneratesDistinctArtistCardsAndTop50Mix() {
        val tracks = listOf(
            Track("t1", "Bài 1", "Dangrangto, MIN", 200, "https://img/1.jpg"),
            Track("t2", "Bài 2", "Dangrangto", 210, "https://img/2.jpg"),
            Track("t3", "Bài 3", "buitruonglinh", 190, "https://img/3.jpg"),
            Track("t4", "Bài 4", "Obito ft. MCK", 220, "https://img/4.jpg"),
            Track("t5", "Bài 5", "Wren Evans", 180, "https://img/5.jpg"),
        )
        val topMix = tracks.mapIndexed { i, t -> AutoMixEntry(t, rank = i + 1, playCount = 10 - i, totalListenSec = 1000, score = 100.0 - i) }
        val mixes = com.tecymisut.player.data.LibraryStore.buildRadioMixes(tracks, topMix, limit = 5)
        assertEquals(5, mixes.size)
        assertEquals("Top 50", mixes[0].title)
        assertEquals("MIX", mixes[0].badge)
        assertEquals("Dangrangto", mixes[1].title)
        assertEquals("RADIO", mixes[1].badge)
        assertTrue(mixes[1].subtitle.contains("Dangrangto"))
        assertTrue(mixes[1].tracks.size >= 4)
        assertNotNull(mixes[1].centerThumb)
        assertNotNull(mixes[1].leftThumb)
        assertNotNull(mixes[1].rightThumb)
    }

    @Test
    fun rankedTracksBuilderAndMergePreserveAllTiersWithoutDroppingUncompletedTracks() {
        val playlistTrack = Track("t_iron", "Bài Sắt", "Ca sĩ A", 210, "https://img/iron.jpg")
        val snap = LibrarySnapshot(
            playlists = listOf(com.tecymisut.player.model.UserPlaylist(id = "pl1", name = "Chill", tracks = listOf(playlistTrack))),
            listenEvents = listOf(
                com.tecymisut.player.model.ListenEvent("t_silver", "Bài Bạc", "Ca sĩ B", null, timestampMs = 1_000L, listenedSec = 3700, completed = true),
                com.tecymisut.player.model.ListenEvent("t_bronze", "Bài Đồng", "Ca sĩ C", null, timestampMs = 2_000L, listenedSec = 2000, completed = false),
                com.tecymisut.player.model.ListenEvent("t_iron", "", "", null, timestampMs = 3_000L, listenedSec = 700, completed = false),
                com.tecymisut.player.model.ListenEvent("t_gold", "Bài Vàng", "Ca sĩ D", null, timestampMs = 4_000L, listenedSec = 18_500, completed = true),
                com.tecymisut.player.model.ListenEvent("t_under", "Chưa lên hạng", "Ca sĩ E", null, timestampMs = 5_000L, listenedSec = 590, completed = true),
            ),
        )
        val built = LibraryStore.buildRankedTrackStats(snap)
        assertEquals(listOf("t_gold", "t_silver", "t_bronze", "t_iron"), built.map { it.trackId })
        assertEquals("Bài Sắt", built.last().title)

        // Merging a truncated showcase (only Silver from an older Leaderboard sync) must NOT drop Gold/Bronze/Iron
        val truncated = listOf(com.tecymisut.player.model.TrackStat("t_silver", "Bài Bạc", "Ca sĩ B", null, playCount = 2, totalSec = 4300))
        val merged = LibraryStore.mergeRankedTrackStats(truncated, built)
        assertEquals(listOf("t_gold", "t_silver", "t_bronze", "t_iron"), merged.map { it.trackId })
        assertEquals(4300, merged.first { it.trackId == "t_silver" }.totalSec)

        // Showcase round-trip & fingerprint sensitivity to tier upgrades
        val sc1 = PublicProfileShowcase(userId = "u1", friendCode = "USR#U1", displayName = "Test", avatarUrl = null, rankedTracks = built)
        val sc2 = sc1.copy(rankedTracks = merged)
        assertTrue(SocialClient.showcaseFingerprint(sc1) != SocialClient.showcaseFingerprint(sc2))
        val decoded = SocialClient.decodePublicProfileShowcase("u1", "USR#U1", "Test", null, SocialClient.encodePublicProfileShowcase(sc2))
        assertEquals(4, decoded.rankedTracks.size)
        assertEquals(setOf(
            com.tecymisut.player.model.TrackMasteryTier.GOLD,
            com.tecymisut.player.model.TrackMasteryTier.SILVER,
            com.tecymisut.player.model.TrackMasteryTier.BRONZE,
            com.tecymisut.player.model.TrackMasteryTier.IRON,
        ), decoded.rankedTracks.mapNotNull { com.tecymisut.player.model.TrackMasteryTier.fromListenSeconds(it.totalSec) }.toSet())
    }
}
