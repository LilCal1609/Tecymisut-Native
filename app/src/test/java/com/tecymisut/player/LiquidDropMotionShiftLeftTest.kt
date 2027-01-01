package com.tecymisut.player

import com.tecymisut.player.ui.LiquidDropPhysics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LiquidDropMotionShiftLeftTest {

    @Test
    fun `zero or invalid velocity produces exact identity deform`() {
        assertEquals(LiquidDropPhysics.IdentityDeform, LiquidDropPhysics.computeDeform(0f))
        assertEquals(LiquidDropPhysics.IdentityDeform, LiquidDropPhysics.computeDeform(12f))
        assertEquals(LiquidDropPhysics.IdentityDeform, LiquidDropPhysics.computeDeform(-15f))
        assertEquals(LiquidDropPhysics.IdentityDeform, LiquidDropPhysics.computeDeform(Float.NaN))
        assertEquals(LiquidDropPhysics.IdentityDeform, LiquidDropPhysics.computeDeform(Float.POSITIVE_INFINITY))
    }

    @Test
    fun `horizontal velocity stretches X, squashes Y, and activates trailing water drop`() {
        val right = LiquidDropPhysics.computeDeform(1200f, maxVelocityRef = 1500f, horizontal = true)
        assertTrue("scaleX must stretch > 1", right.scaleX in 1.15f..1.25f)
        assertTrue("scaleY must squash < 1", right.scaleY in 0.84f..0.96f)
        assertTrue("trailing droplet must appear during glide", right.trailAlpha > 0.3f && right.trailScale > 0.5f)
        assertTrue("sheen must shift forward with positive velocity", right.sheenShift > 0.5f)

        val left = LiquidDropPhysics.computeDeform(-1200f, maxVelocityRef = 1500f, horizontal = true)
        assertEquals(right.scaleX, left.scaleX, 0.0001f)
        assertEquals(right.scaleY, left.scaleY, 0.0001f)
        assertTrue("sheen must shift backward with negative velocity", left.sheenShift < -0.5f)
    }

    @Test
    fun `vertical axis swaps stretch to Y and squash to X`() {
        val vert = LiquidDropPhysics.computeDeform(1400f, maxVelocityRef = 1500f, horizontal = false)
        assertTrue("vertical scaleY must stretch > 1", vert.scaleY > 1.18f)
        assertTrue("vertical scaleX must squash < 1", vert.scaleX < 0.95f)
    }

    @Test
    fun `lowSpecMode forces identity deformation and identity icon fx`() {
        assertEquals(
            LiquidDropPhysics.IdentityDeform,
            LiquidDropPhysics.computeDeform(2500f, maxVelocityRef = 1500f, horizontal = true, lowSpec = true),
        )
        assertEquals(
            LiquidDropPhysics.IdentityIcon,
            LiquidDropPhysics.computeTabIconFx(tabOrdinal = 1, selected = true, impulse = 1f, lowSpec = true),
        )
    }

    @Test
    fun `tab icon micro-motion stays bounded and monochrome-clean`() {
        for (ord in 0..3) {
            val fx = LiquidDropPhysics.computeTabIconFx(tabOrdinal = ord, selected = true, impulse = 0.8f, lowSpec = false)
            assertTrue("scale bounded", fx.scale in 1.0f..1.20f)
            assertTrue("lift bounded", fx.translationY in -3f..0f)
            assertTrue("tilt bounded", fx.rotationZ in -10f..10f)
        }
    }

    @Test
    fun `liquid glass shaders and theme remain strictly monochrome without cyan or purple tints`() {
        val candidates = listOf(
            File("src/main/java/com/tecymisut/player/ui/LiquidGlassMotion.kt"),
            File("app/src/main/java/com/tecymisut/player/ui/LiquidGlassMotion.kt"),
        )
        val motionFile = candidates.firstOrNull { it.exists() }
        assertTrue("LiquidGlassMotion.kt should exist", motionFile != null)
        val src = motionFile!!.readText()
        assertFalse("No cyan rim color", src.contains("0x52A8E4FF"))
        assertFalse("No purple rim color", src.contains("0x4AD4B8FF"))
        assertFalse("No cyan shader dispersion", src.contains("float3(0.76, 0.92, 1.0)"))
        assertFalse("No purple shader dispersion", src.contains("float3(0.95, 0.82, 1.0)"))
    }

    @Test
    fun `floating dock uses real GPU backdrop blur, bottom scrim, directional specular border and unified tokens`() {
        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val motionSrc = File("$rootPrefix/com/tecymisut/player/ui/LiquidGlassMotion.kt").readText()
        val appRootSrc = File("$rootPrefix/com/tecymisut/player/ui/AppRoot.kt").readText()
        val compSrc = File("$rootPrefix/com/tecymisut/player/ui/Components.kt").readText()

        assertTrue("Must create hardware Gaussian blur RenderEffect on API 31+", motionSrc.contains("AndroidRenderEffect.createBlurEffect"))
        assertFalse("Host must avoid 2-FBO createChainEffect GPU stall on Mali/Immortalis 120Hz", motionSrc.contains("AndroidRenderEffect.createChainEffect"))
        assertTrue("Must define directional specular border gradient", motionSrc.contains("fun directionalSpecularBorderBrush"))
        assertTrue("AppRoot must host liquidGlassBackdropHost with bottom scrim", appRootSrc.contains("liquidGlassBackdropHost(") && appRootSrc.contains("scrimEnabled"))
        assertTrue("MiniPlayerBar must use unified liquidGlassDockSurface", compSrc.contains("liquidGlassDockSurface(") && compSrc.contains("slotId = \"mini_player\""))
        assertTrue("BottomNavBar must use unified liquidGlassDockSurface", appRootSrc.contains("liquidGlassDockSurface(") && appRootSrc.contains("slotId = \"bottom_nav\""))
        assertTrue("BottomNavBar must detach Home orb and elastic pop-out Profile orb", appRootSrc.contains("orbSurfaceModifier(\"home_orb\")") && appRootSrc.contains("orbSurfaceModifier(\"profile_orb\""))
    }

    @Test
    fun `AGSL shaders avoid undefined pow on zero or negative bases and cache RuntimeShader via remember`() {
        val motionFile = listOf(
            File("src/main/java/com/tecymisut/player/ui/LiquidGlassMotion.kt"),
            File("app/src/main/java/com/tecymisut/player/ui/LiquidGlassMotion.kt"),
        ).first { it.exists() }
        val src = motionFile.readText()
        assertFalse("Surface shader must not pass 0.0 to pow()", src.contains("clamp(1.0 - uv.y * 1.45, 0.0, 1.0)"))
        assertFalse("Water field shader must not pass negative base to pow()", src.contains("pow((uv.y -"))
        assertTrue("Surface shader must be pooled & cached via remember", src.contains("LiquidGlassShader.cachedSurfaceShader("))
        assertTrue("Water field shader must be pooled & cached via remember", src.contains("LiquidGlassShader.cachedWaterFieldShader("))
        assertTrue("Water field shader must use smooth-min metaball fusion", src.contains("float smin(float a, float b, float k)"))

        // Verify pure sminCubic smooth blending and metaball radii scaling
        val blended = LiquidDropPhysics.sminCubic(2f, 2f, 16f)
        assertTrue("sminCubic must blend smoothly below min(a,b)", blended < 2f)
        val idleR = LiquidDropPhysics.computeMetaballRadii(0f, 0f, 24f, lowSpec = false)
        assertEquals(0f, idleR.drop1RadiusPx, 0.001f)
        assertEquals(0f, idleR.drop2RadiusPx, 0.001f)
        val activeR = LiquidDropPhysics.computeMetaballRadii(64f, 120f, 24f, lowSpec = false)
        assertTrue("Active metaball separation spawns drop1 & drop2", activeR.drop1RadiusPx > 8f && activeR.drop2RadiusPx > 4f)
        val lowR = LiquidDropPhysics.computeMetaballRadii(64f, 120f, 24f, lowSpec = true)
        assertEquals(0f, lowR.drop1RadiusPx, 0.001f)
    }

    @Test
    fun `singleflight stream resolver and crossfade pause cancellation guards stay intact`() {
        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val innerTube = File("$rootPrefix/com/tecymisut/player/data/InnerTubeClient.kt").readText()
        assertTrue(
            "InnerTubeClient singleflight must resolve on independent SupervisorJob scope so prefetch cancel never poisons active playback",
            innerTube.contains("streamResolveScope.launch"),
        )
        val service = File("$rootPrefix/com/tecymisut/player/player/PlaybackService.kt").readText()
        assertTrue(
            "PlaybackService must cancel crossfade when pausing mid-transition",
            service.contains("override fun pause()") && service.contains("cancelCrossfadeInternal(keepActiveVolume = false)"),
        )
        val libraryStore = File("$rootPrefix/com/tecymisut/player/data/LibraryStore.kt").readText()
        assertTrue(
            "LibraryStore must serialize disk writes and capture target file per commit",
            libraryStore.contains("limitedParallelism(1)") && libraryStore.contains("saveToDisk(withJoin, targetFile)"),
        )
        val offlineMgr = File("$rootPrefix/com/tecymisut/player/data/OfflineDownloadManager.kt").readText()
        assertTrue(
            "OfflineDownloadManager must guard index mutations with indexLock",
            offlineMgr.contains("synchronized(indexLock)"),
        )
    }

    @Test
    fun `Motion Pro theme exists as separate UiStyle isolated from Liquid Glass 26`() {
        assertTrue(com.tecymisut.player.model.UiStyle.MOTION_PRO.isMotionPro())
        assertTrue(com.tecymisut.player.model.UiStyle.MOTION_PRO.isAnyGlass())
        assertFalse(com.tecymisut.player.model.UiStyle.MOTION_PRO.isLiquid26())
        assertFalse(com.tecymisut.player.model.UiStyle.LIQUID_GLASS_26.isMotionPro())
        assertFalse(com.tecymisut.player.model.UiStyle.DEFAULT.isMotionPro())
    }

    @Test
    fun `continuousSlotToPager maps continuous drag slots into valid Compose PagerState range without jumps`() {
        val samples = listOf(0f, 0.25f, 0.49f, 0.5f, 0.51f, 1.0f, 1.5f, 2.35f, 2.99f, 3.0f)
        for (slot in samples) {
            val (page, frac) = LiquidDropPhysics.continuousSlotToPager(slot, pageCount = 4)
            assertTrue("page in 0..3 for slot=$slot", page in 0..3)
            assertTrue("offsetFraction in -0.5..0.5 for slot=$slot, got $frac", frac in -0.5f..0.5f)
            assertEquals("round-trip continuous position for slot=$slot", slot, page + frac, 0.0001f)
        }
        assertEquals(0 to 0f, LiquidDropPhysics.continuousSlotToPager(-2f, pageCount = 4))
        assertEquals(3 to 0f, LiquidDropPhysics.continuousSlotToPager(9f, pageCount = 4))
        assertEquals(0 to 0f, LiquidDropPhysics.continuousSlotToPager(Float.NaN, pageCount = 4))

        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val appRootSrc = File("$rootPrefix/com/tecymisut/player/ui/AppRoot.kt").readText()
        assertTrue("AppRoot must use HorizontalPager for continuous 4-tab sliding", appRootSrc.contains("HorizontalPager("))
        assertTrue("BottomNavBar must scrub HorizontalPager continuously via onScrubPage", appRootSrc.contains("onScrubPage = { continuous -> navScrubSlot = continuous }"))
    }

    @Test
    fun `AppUpdater extracts only latest release section and never mutes newer builds on the same day`() {
        val sampleMd = """
            ### Có gì mới — Kéo 4 trang liên mạch
            - **Kéo 4 trang**: Mượt 1:1 không chớp.
            - **Sửa thông báo**: Tự đọc ghi chú mới.

            ### Có gì mới ở bản cũ v1.2.34
            - **Khung AVT cũ**: Không được hiển thị nữa.
        """.trimIndent()
        val parsed = com.tecymisut.player.data.AppUpdater.extractLatestSection(sampleMd)
        assertEquals("Kéo 4 trang liên mạch", parsed.headline)
        assertEquals(2, parsed.items.size)
        assertEquals("Kéo 4 trang", parsed.items[0].title)
        assertFalse("Old release section must be excluded", parsed.plainBody.contains("Khung AVT cũ"))

        assertTrue("Same day + same build stays muted", com.tecymisut.player.data.AppUpdater.isMutedForBuild("2026-12-24", 113, "2026-12-24", 113))
        assertFalse("Same day + newer build must pop up immediately", com.tecymisut.player.data.AppUpdater.isMutedForBuild("2026-12-24", 113, "2026-12-24", 114))
        assertFalse("Next day must unmute", com.tecymisut.player.data.AppUpdater.isMutedForBuild("2026-12-24", 113, "2026-12-25", 113))

        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val econSrc = File("$rootPrefix/com/tecymisut/player/model/ProfileEconomy.kt").readText()
        assertFalse("Stale hardcoded Avatar Frame changelog must be removed", econSrc.contains("Remake AAA 10 Khung AVT"))
        val appRootSrc = File("$rootPrefix/com/tecymisut/player/ui/AppRoot.kt").readText()
        assertFalse("WhatsNewDialog must not force-open avatar store", appRootSrc.contains("onExploreNow = {"))
    }

    @Test
    fun `GenreFeedFilter rejects old bolero or long medleys for modern genres and never empties on dislike`() {
        val fresh = com.tecymisut.player.model.Track(id = "t1", title = "Đừng Làm Trái Tim Anh Đau", artist = "Sơn Tùng M-TP", durationSec = 278)
        val oldMedley = com.tecymisut.player.model.Track(id = "t2", title = "Liên Khúc Nhạc Xưa Phòng Trà 2 Giờ", artist = "Bolero Tuyển Tập", durationSec = 7200)
        val longMix = com.tecymisut.player.model.Track(id = "t3", title = "Top V-Pop Mix 1 giờ", artist = "Various", durationSec = 3600)

        val kept = com.tecymisut.player.model.GenreFeedFilter.filterForGenre(
            genre = "V-Pop",
            tracks = listOf(fresh, oldMedley, longMix),
            dislikedIds = emptySet(),
        )
        assertEquals(listOf("t1"), kept.map { it.id })

        // Bolero genre explicitly allows Bolero tracks
        val boleroKept = com.tecymisut.player.model.GenreFeedFilter.filterForGenre(
            genre = "Bolero & Trữ Tình",
            tracks = listOf(com.tecymisut.player.model.Track(id = "b1", title = "Duyên Phận Bolero", artist = "Như Quỳnh", durationSec = 310)),
            dislikedIds = emptySet(),
        )
        assertEquals(1, boleroKept.size)

        // Legacy alias from Web maps cleanly to modern Android genre
        assertEquals("Rap Việt", com.tecymisut.player.model.GenreFeedFilter.canonicalGenre("Hip-Hop"))
        assertTrue(com.tecymisut.player.model.GenreFeedFilter.queriesFor("Jazz").first().contains("Laufey"))

        // AppRoot must keep fallback & empty-recs UI so disliking tracks never wipes out recommendations
        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val appRootSrc = File("$rootPrefix/com/tecymisut/player/ui/AppRoot.kt").readText()
        assertTrue("HomeScreen must render recovery card when sections are empty", appRootSrc.contains("key = \"empty_recs\""))
        assertTrue("AppRoot must auto-refill genre mix when dislikes deplete a section", appRootSrc.contains("LaunchedEffect(library.dislikedIds.size)"))
    }

    @Test
    fun `computePagerPageVisuals harmonizes scale, opacity and parallax smoothly across seams`() {
        assertEquals(LiquidDropPhysics.IdentityPagerVisuals, LiquidDropPhysics.computePagerPageVisuals(0f, lowSpec = false))
        assertEquals(LiquidDropPhysics.IdentityPagerVisuals, LiquidDropPhysics.computePagerPageVisuals(0.75f, lowSpec = true))
        val half = LiquidDropPhysics.computePagerPageVisuals(0.5f, lowSpec = false)
        assertTrue("mid-transition scale gently retreats", half.scale in 0.97f..0.99f)
        assertTrue("mid-transition opacity stays bright and blended", half.alpha in 0.80f..0.90f)
        assertTrue("parallax pulls gently inward", half.parallaxFraction < 0f)
        val full = LiquidDropPhysics.computePagerPageVisuals(1f, lowSpec = false)
        assertTrue("off-center page softens smoothly", full.alpha in 0.42f..0.50f && full.scale < half.scale)

        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val profileSrc = File("$rootPrefix/com/tecymisut/player/ui/ProfileAndRecap.kt").readText()
        assertTrue("ProfileScreen must show Google Sign-In menu row when signed out", profileSrc.contains("Đăng nhập bằng Google"))
        assertTrue("ProfileScreen must confirm before signing out", profileSrc.contains("showSignOutConfirm"))
        val settingsSrc = File("$rootPrefix/com/tecymisut/player/ui/SettingsAndSocial.kt").readText()
        assertTrue("SettingsScreen must expose Google Sign-In when signed out", settingsSrc.contains("onSignInGoogle: () -> Unit"))
    }

    @Test
    fun `TrackMasteryTier thresholds match 10m Iron through 25h Diamond with empty slot below 10m`() {
        val fn = com.tecymisut.player.model.TrackMasteryTier.Companion::fromListenSeconds
        assertEquals(null, fn(0))
        assertEquals(null, fn(599))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.IRON, fn(600))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.IRON, fn(1799))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.BRONZE, fn(1800))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.BRONZE, fn(3599))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.SILVER, fn(3600))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.SILVER, fn(5 * 3600 - 1))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.GOLD, fn(5 * 3600))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.PLATINUM, fn(10 * 3600))
        assertEquals(com.tecymisut.player.model.TrackMasteryTier.DIAMOND, fn(25 * 3600))
        assertEquals("Sắt", com.tecymisut.player.model.TrackMasteryTier.IRON.labelVi)
        assertEquals("Kim Cương", com.tecymisut.player.model.TrackMasteryTier.DIAMOND.labelVi)
        assertEquals("1g30p", com.tecymisut.player.model.TrackMasteryTier.formatListenShort(5400))

        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val showcaseSrc = File("$rootPrefix/com/tecymisut/player/ui/TrackRankShowcase.kt").readText()
        assertTrue("Android must provide Valorant-style rank emblem & Vinyl Showcase room", showcaseSrc.contains("fun ValorantRankEmblem(") && showcaseSrc.contains("fun VinylShowcaseGallery("))
        assertTrue("VinylShowcaseGallery must filter to ranked tracks only", showcaseSrc.contains("entries.filter { it.tier != null }"))
    }

    @Test
    fun `Christmas 2026 LIMIT event and halved Name Style Gacha engine enforce rarity and unlock rules`() {
        val xmasFrames = com.tecymisut.player.model.AvatarFrame.entries.filter { it.name.startsWith("XMAS_2026_") }
        assertEquals(4, xmasFrames.size)
        assertTrue(xmasFrames.all { it.isLimit && it.eventOnly && !it.isUnlocked(totalListenSec = 999_999, ownedFrames = emptySet()) })
        assertTrue(com.tecymisut.player.model.XmasEventEngine.SHOP_ITEMS.all { it.limitTag.contains("LIMIT") })
        assertTrue("Rebalanced Christmas Mythic LIMIT reward must cost >= 1000 snowballs", com.tecymisut.player.model.XmasEventEngine.SHOP_ITEMS.first().snowballCost >= 1000)
        val xQuests = com.tecymisut.player.model.XmasEventEngine.evaluateQuests(emptyList(), com.tecymisut.player.model.ProfileEconomy())
        assertTrue("Daily Christmas check-in must be immediately claimable", xQuests.first().canClaim && xQuests.first().ticketReward == 1)

        val rootPrefixCheck = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val appRootSrc = File("$rootPrefixCheck/com/tecymisut/player/ui/AppRoot.kt").readText()
        assertTrue("Bottom nav bar must include dedicated Rank tab", appRootSrc.contains("RANK(Icons.Rounded.EmojiEvents)"))
        assertTrue("Home screen must render compact falling-snow event tile", appRootSrc.contains("HomeSnowEventTile("))
        val eventUiSrc = File("$rootPrefixCheck/com/tecymisut/player/ui/EventAndGachaUi.kt").readText()
        assertTrue("Snowball mini-game must use vsync withFrameNanos for 60-120fps smoothness", eventUiSrc.contains("withFrameNanos"))
        val pubSc = com.tecymisut.player.model.PublicProfileShowcase(
            userId = "u1",
            friendCode = "#ABC123",
            displayName = "Tester",
            profileBanner = "BANNER_XMAS_2026_AURORA",
            rankedTracks = listOf(com.tecymisut.player.model.TrackStat("t1", "Song", "Artist", null, 5, 3600)),
        )
        val encodedPub = com.tecymisut.player.data.SocialClient.encodePublicProfileShowcase(pubSc)
        val decodedPub = com.tecymisut.player.data.SocialClient.decodePublicProfileShowcase("u1", "#ABC123", "Tester", null, encodedPub)
        assertEquals("BANNER_XMAS_2026_AURORA", decodedPub.profileBanner)
        assertEquals(1, decodedPub.rankedTracks.size)
        assertEquals(3600, decodedPub.rankedTracks.first().totalSec)

        // Adjacent skip-middle jump (e.g., 1 -> 3 skips page 2)
        assertFalse(LiquidDropPhysics.shouldUseAdjacentSkipJump(0, 1, lowSpec = false))
        assertTrue(LiquidDropPhysics.shouldUseAdjacentSkipJump(0, 2, lowSpec = false))
        assertTrue(LiquidDropPhysics.shouldUseAdjacentSkipJump(4, 1, lowSpec = false))
        assertFalse(LiquidDropPhysics.shouldUseAdjacentSkipJump(0, 4, lowSpec = true))
        val fwdStart = LiquidDropPhysics.computeAdjacentJumpOffsets(0f, forward = true, widthPx = 1000f, spacingPx = 20f)
        assertEquals(0f, fwdStart.outgoingTx, 0.01f)
        assertEquals(1020f, fwdStart.incomingTx, 0.01f)
        val fwdEnd = LiquidDropPhysics.computeAdjacentJumpOffsets(1f, forward = true, widthPx = 1000f, spacingPx = 20f)
        assertEquals(-1020f, fwdEnd.outgoingTx, 0.01f)
        assertEquals(0f, fwdEnd.incomingTx, 0.01f)
        val bwdStart = LiquidDropPhysics.computeAdjacentJumpOffsets(0f, forward = false, widthPx = 1000f, spacingPx = 20f)
        assertEquals(0f, bwdStart.outgoingTx, 0.01f)
        assertEquals(-1020f, bwdStart.incomingTx, 0.01f)

        // Retired Christmas 2026 frames stay preserved for existing owners; active event is Tết Đinh Mùi 2027 (81 name fonts)
        assertEquals(81, com.tecymisut.player.model.NameFont.entries.size)
        assertEquals(88, com.tecymisut.player.model.NameEffect.entries.size)
        val gachaFonts = com.tecymisut.player.model.NameFont.entries.filter { it.gachaPool }
        assertTrue("Gacha fonts must NEVER be unlocked for free", gachaFonts.all { !it.isUnlocked(emptySet()) && !it.isStoreItem })
        val shopUiSrc = File("$rootPrefixCheck/com/tecymisut/player/ui/ProfileGamificationUi.kt").readText()
        assertTrue("Android Shop must exclude gachaPool & eventOnly fonts", shopUiSrc.contains("NameFont.entries.filter { it.isStoreItem && !it.gachaPool && !it.eventOnly }"))
        assertTrue("Tet 2027 Event must embed Lucky Capsule Gacha machine & Firework Timing mini-game", eventUiSrc.contains("GumballGachaMachineCanvas") && eventUiSrc.contains("TetBloomKind.FIREWORK_FEVER"))

        val tetFxPool = com.tecymisut.player.model.NameStyleGachaEngine.pool(com.tecymisut.player.model.NameGachaBannerMode.FX)
        val tetFontPool = com.tecymisut.player.model.NameStyleGachaEngine.pool(com.tecymisut.player.model.NameGachaBannerMode.FONT)
        val pool = com.tecymisut.player.model.NameStyleGachaEngine.pool(com.tecymisut.player.model.NameGachaBannerMode.XMAS)
        assertEquals(6, tetFxPool.size)
        assertEquals(8, tetFontPool.size)
        assertEquals(14, pool.size)
        assertTrue("Active seasonal gacha pool must contain only TET_2027 items (0 Xmas)", pool.all { it.id.startsWith("TET_GACHA_") })
        assertEquals(4, pool.count { it.rarity == com.tecymisut.player.model.CosmeticRarity.MYTHIC })
        assertEquals(4, pool.count { it.rarity == com.tecymisut.player.model.CosmeticRarity.LEGENDARY })
        assertEquals(3, pool.count { it.rarity == com.tecymisut.player.model.CosmeticRarity.EPIC })
        assertEquals(3, pool.count { it.rarity == com.tecymisut.player.model.CosmeticRarity.UNCOMMON })

        val out = com.tecymisut.player.model.NameStyleGachaEngine.pull(
            eco = com.tecymisut.player.model.ProfileEconomy(gems = 1080),
            count = 10,
            mode = com.tecymisut.player.model.NameGachaBannerMode.XMAS,
            useTicket = false,
            rng = kotlin.random.Random(42),
        )
        assertTrue(out.success && out.results.size == 10)
        assertTrue("x10 pull must guarantee at least one Epic+", out.results.any { it.entry.rarity != com.tecymisut.player.model.CosmeticRarity.UNCOMMON })

        // Verify rate-limit-free GitHub Atom fallback parses latest Android build accurately
        val sampleAtom = """
            <feed>
              <entry><link href="https://github.com/LilCal1609/Tecymisut-Native/releases/tag/windows-build-64"/></entry>
              <entry><link href="https://github.com/LilCal1609/Tecymisut-Native/releases/tag/native-build-122"/></entry>
              <entry><link href="https://github.com/LilCal1609/Tecymisut-Native/releases/tag/native-build-121"/></entry>
            </feed>
        """.trimIndent()
        val parsed = com.tecymisut.player.data.AppUpdater.parseLatestAndroidReleaseFromAtom(sampleAtom)
        assertEquals(122, parsed?.buildNumber)
        assertEquals("native-build-122", parsed?.tagName)
        assertTrue(parsed?.apkUrl?.endsWith("/native-build-122/Tecymisut.apk") == true)

        // Verify HTTP 403 search anti-WAF visitorData & ytInitialData HTML fallback parsers
        val swSample = """)]}\'[["CgtXb3dmN3ZtN0RjQSiEnsrZBjIKCgJWThIEGgAg",123]]"""
        assertEquals(
            "CgtXb3dmN3ZtN0RjQSiEnsrZBjIKCgJWThIEGgAg",
            com.tecymisut.player.data.InnerTubeClient.extractVisitorDataFromSwJs(swSample),
        )
        val htmlSample = """<html><script>var ytInitialData = {"contents":{"title":"hello}world"}};</script></html>"""
        val initJson = com.tecymisut.player.data.InnerTubeClient.extractYtInitialDataJson(htmlSample)
        assertEquals("hello}world", initJson?.optJSONObject("contents")?.optString("title"))
    }

    @Test
    fun `expressive wavy seekbar runs on all themes in portrait and landscape with elastic scrub flatten`() {
        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val motionSrc = File("$rootPrefix/com/tecymisut/player/ui/LiquidGlassMotion.kt").readText()
        val compSrc = File("$rootPrefix/com/tecymisut/player/ui/Components.kt").readText()

        assertTrue("Seekbar must track scrubbing state to flatten wave and swell bar/thumb", motionSrc.contains("var isScrubbing by remember { mutableStateOf(false) }"))
        assertTrue("Seekbar must flatten wave during scrubbing", motionSrc.contains("if (isPlaying && !isScrubbing && !lowSpec) 1f else 0f"))
        assertTrue("Seekbar must expand active stroke elastically while scrubbing", motionSrc.contains("if (isScrubbing) 6.5f else 3.6f"))
        assertTrue("Seekbar must expand vertical pill thumb while scrubbing", motionSrc.contains("if (isScrubbing) 21.0f else 15.0f"))
        assertFalse("Portrait player must not gate wavy seekbar behind Motion Pro only", compSrc.contains("if (isMotionPro && !lowSpec) {\n                        MotionProWavySeekbar("))
        val wavyCount = Regex("MotionProWavySeekbar\\(").findAll(compSrc).count()
        assertTrue("Both Portrait and Landscape FullPlayerSheet must use MotionProWavySeekbar, found=$wavyCount", wavyCount >= 2)

        val appRootSrc = File("$rootPrefix/com/tecymisut/player/ui/AppRoot.kt").readText()
        assertTrue("AppRoot must drive continuous 1:1 MiniPlayer <-> FullPlayer morph progress", appRootSrc.contains("val playerSheetProgress = remember { Animatable(") && appRootSrc.contains("onDragExpandDelta = dragPlayerSheetDelta"))
        assertTrue("FullPlayerSheet must receive continuous expandProgress and drag callbacks", compSrc.contains("expandProgress: Float = 1f") && compSrc.contains("onDragSheetDelta: ((Float) -> Unit)? = null"))

        // Verify Translucent Glass is an isolated theme while 1:1 drag applies to all themes
        assertTrue(com.tecymisut.player.model.UiStyle.TRANSLUCENT_GLASS.isTranslucentGlass())
        assertTrue(com.tecymisut.player.model.UiStyle.TRANSLUCENT_GLASS.isAnyGlass())
        assertFalse(com.tecymisut.player.model.UiStyle.LIQUID_GLASS_26.isTranslucentGlass())
        assertFalse(com.tecymisut.player.model.UiStyle.DEFAULT.isTranslucentGlass())
        assertTrue("AppRoot must live-blur outside content only for Translucent Glass", appRootSrc.contains("if (uiStyle.isTranslucentGlass())") && appRootSrc.contains("createBlurEffect"))
        assertTrue("FullPlayerSheet must omit opaque background only when translucentActive", compSrc.contains("if (translucentActive) m else m.background(OledColors.Bg)"))

        // Verify switchable Classic 5-tab lightweight nav bar vs Liquid 3+1 dock
        assertEquals(2, com.tecymisut.player.model.NavBarStyle.entries.size)
        assertTrue("BottomNavBar must render lightweight Classic 5-tab bar when NavBarStyle.CLASSIC", appRootSrc.contains("if (navBarStyle == NavBarStyle.CLASSIC)"))
        val settingsSrc = File("$rootPrefix/com/tecymisut/player/ui/SettingsAndSocial.kt").readText()
        assertTrue("SettingsScreen must expose Bottom Navigation Bar style switcher", settingsSrc.contains("onChangeNavBarStyle: (NavBarStyle) -> Unit"))
    }

    @Test
    fun `editorial 2026 recap defaults to 2026 on Jan 1 2027, flips cleanly in 3D, and stays strictly Anti-AI`() {
        // 1. Smart 2026 default: on Jan 1, 2027 with 2026 listening history, must auto-open Year 2026 instead of empty 0s Jan 2027
        val jan1_2027 = java.util.Calendar.getInstance().apply { set(2027, java.util.Calendar.JANUARY, 1, 9, 0, 0) }.timeInMillis
        val dec15_2026 = java.util.Calendar.getInstance().apply { set(2026, java.util.Calendar.DECEMBER, 15, 22, 30, 0) }.timeInMillis
        val sample2026 = listOf(
            com.tecymisut.player.model.ListenEvent(
                trackId = "t2026",
                title = "Chạy Ngay Đi",
                artist = "Sơn Tùng M-TP",
                thumbUrl = null,
                listenedSec = 240,
                completed = true,
                timestampMs = dec15_2026,
            ),
        )
        val (period, year) = com.tecymisut.player.data.LibraryStore.resolveDefaultRecapSelection(sample2026, jan1_2027)
        assertEquals(com.tecymisut.player.model.RecapPeriod.YEAR, period)
        assertEquals(2026, year)

        // 2. 3D Book-Flip physics: bounded spine rotation, fold shadow, scale, NaN safety & lowSpec flat fallback
        val flat = com.tecymisut.player.ui.RecapPageFlipPhysics.computeBookFlip(0f, lowSpec = false)
        assertEquals(0f, flat.rotationYDeg, 0.001f)
        assertEquals(1f, flat.scale, 0.001f)
        assertEquals(0f, flat.foldShadowAlpha, 0.001f)

        val turning = com.tecymisut.player.ui.RecapPageFlipPhysics.computeBookFlip(0.5f, lowSpec = false)
        assertTrue("Turning page rotates around left spine in -68..0 deg", turning.rotationYDeg in -68f..-20f)
        assertEquals(0f, turning.pivotX, 0.001f)
        assertTrue("Fold crease shadow bounded 0..0.5", turning.foldShadowAlpha in 0.1f..0.5f)
        assertTrue("Coated paper sheen peaks mid-turn", turning.paperSheenAlpha in 0.15f..0.24f)
        assertTrue("Turning page sits above underneath page", turning.zIndex > 1f)

        val beneath = com.tecymisut.player.ui.RecapPageFlipPhysics.computeBookFlip(-0.5f, lowSpec = false)
        assertEquals(0f, beneath.rotationYDeg, 0.001f)
        assertTrue("Incoming page underneath scales smoothly 0.94..1.0", beneath.scale in 0.94f..1.0f)

        val lowSpecTurn = com.tecymisut.player.ui.RecapPageFlipPhysics.computeBookFlip(0.5f, lowSpec = true)
        assertEquals(0f, lowSpecTurn.rotationYDeg, 0.001f)
        assertEquals(0f, lowSpecTurn.foldShadowAlpha, 0.001f)
        assertEquals(0f, lowSpecTurn.paperSheenAlpha, 0.001f)
        assertEquals(com.tecymisut.player.ui.RecapPageFlipPhysics.Identity, com.tecymisut.player.ui.RecapPageFlipPhysics.computeBookFlip(Float.NaN))

        // 2b. Deterministic concert stub barcode generator
        val bcA1 = com.tecymisut.player.ui.RecapPageFlipPhysics.buildDeterministicBarcode("2026-14800-1942-User", 34)
        val bcA2 = com.tecymisut.player.ui.RecapPageFlipPhysics.buildDeterministicBarcode("2026-14800-1942-User", 34)
        val bcB = com.tecymisut.player.ui.RecapPageFlipPhysics.buildDeterministicBarcode("2026-99999-500-Other", 34)
        assertEquals(34, bcA1.size)
        assertEquals(bcA1, bcA2)
        assertFalse("Different listening stats must yield distinct barcodes", bcA1 == bcB)
        assertTrue("All barcode bar widths bounded 1..3", bcA1.all { it in 1..3 })

        // 3. Anti-AI guardrail + signature physical editorial chapters present
        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val editorialSrc = File("$rootPrefix/com/tecymisut/player/ui/Recap2026Editorial.kt").readText()
        assertFalse("Editorial Recap must not use AI purple gradient 0xFF7B2FF7", editorialSrc.contains("0xFF7B2FF7"))
        assertFalse("Editorial Recap must not use AI pink gradient 0xFFF107A3", editorialSrc.contains("0xFFF107A3"))
        assertFalse("Editorial Recap must not use AI AutoAwesome sparkle icon", editorialSrc.contains("Icons.Rounded.AutoAwesome"))
        assertTrue("Editorial Recap must use 3D rotationY book flip", editorialSrc.contains("rotationY = vis.rotationYDeg"))
        assertTrue("Chapter 01 must include Japanese LP Obi-Strip", editorialSrc.contains("STEREO · 33⅓ RPM"))
        assertTrue("Chapter 02 must include interactive Studio VU Meter", editorialSrc.contains("STUDIO VU METER"))
        assertTrue("Chapter 03 must include spinning 12-inch vinyl & tonearm", editorialSrc.contains("tonearmDrop"))
        assertTrue("Chapter 04 must include Swiss Festival Billing", editorialSrc.contains("FESTIVAL BILLING"))
        assertTrue("Chapter 05 must include Cassette C-90 & 24H dial", editorialSrc.contains("CASSETTE C-90"))
        assertTrue("Chapter 06 must include perforated stub & barcode", editorialSrc.contains("ADMIT ONE · ARCHIVE STUB"))

        // 4. Interactive quiz builder always includes real #1 track deterministically
        val qTracks = listOf(
            com.tecymisut.player.model.TrackStat("t1", "Song One", "Artist A", null, 40, 9000),
            com.tecymisut.player.model.TrackStat("t2", "Song Two", "Artist B", null, 20, 4200),
            com.tecymisut.player.model.TrackStat("t3", "Song Three", "Artist C", null, 12, 2100),
        )
        val qOpts = com.tecymisut.player.ui.RecapPageFlipPhysics.buildTrackQuizOptions(qTracks, "2026-9000")
        assertEquals(3, qOpts.size)
        assertTrue("Quiz options must contain real #1 track", qOpts.any { it.trackId == "t1" })

        // 5. Real community artist listener standing math (rank + topPercent)
        val mkSc = { uid: String, sec: Int ->
            com.tecymisut.player.model.PublicProfileShowcase(
                userId = uid,
                friendCode = uid,
                displayName = uid,
                avatarUrl = null,
                cardColorHex = 0xFF142E27L,
                avatarFrame = com.tecymisut.player.model.AvatarFrame.NONE,
                nameEffect = com.tecymisut.player.model.NameEffect.DEFAULT,
                profileCardEffect = com.tecymisut.player.model.ProfileCardEffect.NONE,
                titleId = null,
                totalSeconds = sec.toLong(),
                monthSeconds = sec.toLong(),
                totalPlays = 10,
                topArtists = listOf(com.tecymisut.player.model.ArtistStat(artist = "Sơn Tùng M-TP", playCount = 10, totalSec = sec, thumbUrl = null)),
            )
        }
        val standing = com.tecymisut.player.data.SocialClient.computeArtistListenerStanding(
            artistName = "Sơn Tùng M-TP",
            mySeconds = 7200,
            myUserId = "me",
            showcases = mapOf("u1" to mkSc("u1", 12000), "u2" to mkSc("u2", 3600), "u3" to mkSc("u3", 1800)),
        )
        assertEquals(2, standing.rank)
        assertEquals(4, standing.totalListeners)
        assertEquals(50, standing.topPercent)
        assertTrue(standing.shortBadge().contains("#2 / 4"))

        // 6. SavedRecapTicket JSON round-trip in LibraryStore
        val savedTk = com.tecymisut.player.model.SavedRecapTicket(
            id = "YEAR_2026",
            editionYear = "2026",
            periodLabel = "Năm 2026",
            userName = "Cal",
            totalSeconds = 53400,
            totalPlays = 194,
            activeDays = 88,
            longestStreakDays = 14,
            peakHour = 23,
            personaTitle = "Người Gác Đêm",
            topTracks = listOf("Song One", "Song Two"),
            topArtists = listOf("Sơn Tùng M-TP"),
            artistRankLabel = standing.shortBadge(),
            savedAtMs = 1767225600000L,
        )
        val encoded = com.tecymisut.player.data.LibraryStore.encodeSnapshot(
            com.tecymisut.player.data.LibrarySnapshot(savedRecapTickets = listOf(savedTk)),
        )
        val decoded = com.tecymisut.player.data.LibraryStore.decodeSnapshot(encoded)
        assertEquals(1, decoded.savedRecapTickets.size)
        assertEquals("YEAR_2026", decoded.savedRecapTickets[0].id)
        assertEquals(standing.shortBadge(), decoded.savedRecapTickets[0].artistRankLabel)
    }

    @Test
    fun `liquid 3+1 dock uses single-pass cached AGSL backdrop blur and single pager draw pass without orb stalls`() {
        val rootPrefix = if (File("src/main/java").exists()) "src/main/java" else "app/src/main/java"
        val motionSrc = File("$rootPrefix/com/tecymisut/player/ui/LiquidGlassMotion.kt").readText()
        val appRootSrc = File("$rootPrefix/com/tecymisut/player/ui/AppRoot.kt").readText()

        assertTrue("Host must use 1-pass sharedDockBlurLayer for all dock slots", motionSrc.contains("state.sharedDockBlurLayer.record("))
        assertFalse("Host must not recompile newBackdropRefractionShader inside draw loop", motionSrc.contains("val refractShader = LiquidGlassShader.newBackdropRefractionShader()"))
        assertTrue("HorizontalPager must draw cached pagerCaptureLayer instead of double drawContent()", Regex("pagerCaptureLayer\\.record\\s*\\{\\s*this@drawWithContent\\.drawContent\\(\\)\\s*\\}\\s*drawLayer\\(pagerCaptureLayer\\)").containsMatchIn(appRootSrc))
        assertTrue("BottomNavBar must receive deferred pagerPositionProvider so AppRoot does not recompose 120Hz on Search->Home or Library->Profile", appRootSrc.contains("pagerPositionProvider = {"))
        assertTrue("HorizontalPager must only record pagerCaptureLayer on jump snapshots, not every frame", appRootSrc.contains("if (captureJumpSnapshot)"))
        assertTrue("LiquidGlassShader must pool RuntimeShader instances so profile_orb & water drop never recompile mid-animation", motionSrc.contains("cachedSurfaceShader(") && motionSrc.contains("cachedWaterFieldShader("))
        assertTrue("Liquid 3+1 pill must use draw-phase liquidWaterMetaballFieldDeferred instead of BoxWithConstraints subcomposition", appRootSrc.contains("liquidWaterMetaballFieldDeferred("))
        assertTrue("AppRoot must hoist Home & Rank heavy list computations outside HorizontalPager", appRootSrc.contains("val homeAutoTopMix = remember(") && appRootSrc.contains("val rankEntries = remember("))
        assertTrue("HorizontalPager must warm all 5 top-level tabs via pagerKeepAlive so outer->center never composes Rank mid-scroll", appRootSrc.contains("beyondViewportPageCount = pagerKeepAlive"))
        assertTrue("Skip-jump snapshot must deterministically await drawWithContent via pendingJumpCaptureRef", appRootSrc.contains("pendingJumpCaptureRef[0]?.complete(Unit)"))
        assertTrue("BottomNavBar must unify drag across full 3+1 row via computeDockRowContinuousSlot & computePillDropVisibility", appRootSrc.contains("computeDockRowContinuousSlot(") && appRootSrc.contains("computePillDropVisibility("))
        assertTrue("profile_orb must use draw-phase slotVisibilityProvider instead of toggling slotActive DisposableEffect", appRootSrc.contains("slotVisibilityProvider = { popProgress.value }"))
        assertFalse("BottomNavBar must not unmount/remount 3 tab labels mid-spring via if (showPillLabels)", appRootSrc.contains("if (showPillLabels)"))
        assertTrue("selectTab skip-jump must yield 1 frame before starting spring", appRootSrc.contains("androidx.compose.runtime.withFrameNanos { }"))

        // Shift-Left math verification: full 3+1 dock row mapping is strictly monotonic & continuous in BOTH directions (outer->center & center->outer)
        for (openFrac in listOf(0f, 1f)) {
            val rowW = 360f
            val homeEnd = 54f
            val pillStart = 63f
            val pillEnd = if (openFrac > 0.5f) 297f else 360f
            val profileStart = 306f
            var prev = -1f
            for (xInt in 0..360 step 4) {
                val s = LiquidDropPhysics.computeDockRowContinuousSlot(
                    xPx = xInt.toFloat(),
                    rowWidthPx = rowW,
                    homeEndPx = homeEnd,
                    pillStartPx = pillStart,
                    pillEndPx = pillEnd,
                    profileStartPx = profileStart,
                    profileOpenFrac = openFrac,
                )
                assertTrue("Monotonic dock slot at x=$xInt openFrac=$openFrac: $s >= $prev", s >= prev - 0.0001f)
                assertTrue("Bounded dock slot [0..4] at x=$xInt: $s", s in 0f..4f)
                prev = s
            }
            assertEquals("Home center maps to 0.0", 0f, LiquidDropPhysics.computeDockRowContinuousSlot(27f, rowW, homeEnd, pillStart, pillEnd, profileStart, openFrac), 0.001f)
            assertEquals("Right end maps to 4.0", 4f, LiquidDropPhysics.computeDockRowContinuousSlot(360f, rowW, homeEnd, pillStart, pillEnd, profileStart, openFrac), 0.001f)
        }
        // Shift-Left symmetry verification: Home<->Search (0..1) and Library<->Profile (3..4) drop visibility are exact mirrors
        for (step in 0..40) {
            val p = step * 0.1f
            assertEquals(
                "Mirror symmetry of pill drop visibility at p=$p",
                LiquidDropPhysics.computePillDropVisibility(p),
                LiquidDropPhysics.computePillDropVisibility(4f - p),
                0.0001f,
            )
        }
        assertEquals(0f, LiquidDropPhysics.computePillDropVisibility(0f), 0.001f)
        assertTrue("Mid Home->Search drop visibility must smoothly fade in", LiquidDropPhysics.computePillDropVisibility(0.5f) in 0.4f..0.7f)
        assertEquals(1f, LiquidDropPhysics.computePillDropVisibility(2f), 0.001f)
        assertTrue("Mid Profile->Library drop visibility must smoothly fade in", LiquidDropPhysics.computePillDropVisibility(3.5f) in 0.4f..0.7f)
        assertEquals(0f, LiquidDropPhysics.computePillDropVisibility(4f), 0.001f)
    }

    @Test
    fun `monthly leaderboard resets both monthSeconds and monthPlays on new month while preserving all-time totals`() {
        val staleUser = com.tecymisut.player.model.LeaderboardEntry(
            userId = "u_old",
            friendCode = "OLD1",
            displayName = "Alpha",
            avatarUrl = null,
            totalSeconds = 90000L,
            monthSeconds = 12000L,
            monthKey = "2026-12",
            totalPlays = 240,
            monthPlays = 42,
        )
        val freshUser = com.tecymisut.player.model.LeaderboardEntry(
            userId = "u_new",
            friendCode = "NEW1",
            displayName = "Beta",
            avatarUrl = null,
            totalSeconds = 600L,
            monthSeconds = 600L,
            monthKey = "2027-01",
            totalPlays = 3,
            monthPlays = 3,
        )
        val rankedMonth = com.tecymisut.player.data.SocialClient.mergeAndRankLeaderboard(
            remote = listOf(staleUser, freshUser),
            selfEntry = null,
            tab = com.tecymisut.player.model.LeaderboardTab.MONTH,
            currentMonth = "2027-01",
        )
        assertEquals("u_new", rankedMonth[0].userId)
        assertEquals(600L, rankedMonth[0].monthSeconds)
        assertEquals(3, rankedMonth[0].monthPlays)
        // Stale Dec 2026 user must reset BOTH monthSeconds and monthPlays to 0 in Jan 2027, keeping all-time totalPlays intact
        val resetStale = rankedMonth.first { it.userId == "u_old" }
        assertEquals(0L, resetStale.monthSeconds)
        assertEquals(0, resetStale.monthPlays)
        assertEquals(240, resetStale.totalPlays)

        // Stale showcase payload from an older month must zero monthSeconds & monthPlays
        val staleJson = org.json.JSONObject()
            .put("monthKey", "2026-12")
            .put("monthSeconds", 15000L)
            .put("monthPlays", 55)
            .put("totalSeconds", 99000L)
            .put("totalPlays", 300)
        val decoded = com.tecymisut.player.data.SocialClient.decodePublicProfileShowcase(
            userId = "u_old",
            friendCode = "OLD1",
            displayName = "Alpha",
            avatarUrl = null,
            payload = staleJson,
        )
        assertEquals(0L, decoded.monthSeconds)
        assertEquals(0, decoded.monthPlays)
        assertEquals(300, decoded.totalPlays)
    }

    @Test
    fun `Tet Dinh Mui 2027 replaces active Christmas event cleanly while preserving retired Xmas items`() {
        assertEquals("TET_2027", com.tecymisut.player.model.XmasEventEngine.SEASON_ID)
        assertEquals("LIMIT · Xuân 2027", com.tecymisut.player.model.XmasEventEngine.LIMIT_TAG)
        assertEquals(12, com.tecymisut.player.model.XmasEventEngine.SHOP_ITEMS.size)
        assertTrue(
            "Active event shop must contain zero Christmas 2026 items",
            com.tecymisut.player.model.XmasEventEngine.SHOP_ITEMS.none { it.targetId.contains("XMAS", ignoreCase = true) },
        )
        val tetFrames = com.tecymisut.player.model.AvatarFrame.entries.filter { it.name.startsWith("TET_2027_") }
        assertEquals(4, tetFrames.size)
        assertTrue(tetFrames.all { it.isLimit && it.eventOnly && it.seasonTag == "LIMIT · Xuân 2027" })

        val quests = com.tecymisut.player.model.XmasEventEngine.evaluateQuests(emptyList(), com.tecymisut.player.model.ProfileEconomy())
        assertEquals(5, quests.size)
        assertTrue(quests.all { it.claimKey.startsWith("tet27:") })

        // Retired Xmas 2026 frames & banners remain intact for existing collectors
        val retiredFrame = com.tecymisut.player.model.AvatarFrame.XMAS_2026_FROST_CROWN
        assertTrue(retiredFrame.isUnlocked(totalListenSec = 0, ownedFrames = setOf(retiredFrame.name)))
        assertEquals(
            com.tecymisut.player.model.ProfileBanner.BANNER_TET_2027_FIREWORKS,
            com.tecymisut.player.model.ProfileBanner.byId("BANNER_TET_2027_FIREWORKS"),
        )
    }
}
