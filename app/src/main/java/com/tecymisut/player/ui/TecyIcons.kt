package com.tecymisut.player.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke hand-drawn multi-tone vector icon set for Tecymisut.
 * Drawn directly on Compose Canvas in a normalized 24x24 viewport so every
 * icon stays tack-sharp at any DPI with zero system emoji font fallback.
 */
enum class TecyGlyph {
    GEM,
    HEADPHONES,
    TARGET,
    TROPHY,
    MEDAL,
    CROWN,
    SUPREME_CREST,
    SHOP,
    FRAME,
    CARD_VFX,
    SPARKLES,
    FLAME,
    LIGHTNING,
    HEART,
    HEART_OUTLINE,
    HEART_BROKEN,
    USERS,
    CHAT,
    SEND,
    GIFT,
    LOCK,
    MUSIC_NOTE,
    VINYL,
    MIC,
    PIANO,
    GUITAR,
    CLOUD,
    EQUALIZER,
    EYE,
    REFRESH,
    FONT,
    PALETTE,
    CAMERA,
    COPY,
    CHART,
    DOOR_OUT,
    SUN,
    MOON,
    CALENDAR,
    CLOCK,
    HOURGLASS,
    GALAXY,
    SWORD,
    SHIELD,
    WING,
    WAND,
    COMPASS,
    SNOWFLAKE,
    SAKURA,
    BUTTERFLY,
    WAVE,
    LEAF,
    GEAR,
    GAMEPAD,
    ORB,
    SIGNAL,
    MYSTERY,
    STAR,
    CHECK,
    CLOSE,
    COFFEE,
    ROCKET,
    CAT,
    GHOST,
    DRAGON,
    INFINITY,
    VOLCANO,
    BERRY,
    ROBOT;

    companion object {
        /**
         * Maps semantic keys (stored in models) or legacy icon keys to a [TecyGlyph].
         * Never falls back to raw system emojis.
         */
        fun fromKey(raw: String): TecyGlyph {
            val k = raw.trim().lowercase().replace("-", "_")
            return when (k) {
                "gem", "diamond", "crystal" -> GEM
                "headphones", "headset", "listening" -> HEADPHONES
                "target", "quest", "bullseye" -> TARGET
                "trophy", "cup", "award" -> TROPHY
                "medal", "leaderboard", "rank" -> MEDAL
                "crown", "royal", "legend" -> CROWN
                "supreme_crest", "fleur", "sovereign" -> SUPREME_CREST
                "shop", "store", "bag" -> SHOP
                "frame", "portrait" -> FRAME
                "card_vfx", "firework", "burst" -> CARD_VFX
                "sparkles", "sparkle", "magic_stars", "vfx" -> SPARKLES
                "flame", "fire", "streak", "burn" -> FLAME
                "lightning", "bolt", "thunder", "zap", "flash" -> LIGHTNING
                "heart", "love", "like", "heart_pink", "heart_purple" -> HEART
                "heart_outline", "unlike" -> HEART_OUTLINE
                "heart_broken", "sad" -> HEART_BROKEN
                "users", "friends", "group", "social" -> USERS
                "chat", "message", "comment" -> CHAT
                "send", "share", "envelope", "mail" -> SEND
                "gift", "reward", "present" -> GIFT
                "lock", "locked", "sealed" -> LOCK
                "music_note", "music", "note", "melody" -> MUSIC_NOTE
                "vinyl", "disc", "cd", "tape", "retro" -> VINYL
                "mic", "microphone", "studio_mic", "vocal", "lyrics" -> MIC
                "piano", "keys", "beat" -> PIANO
                "guitar", "rock", "strings" -> GUITAR
                "cloud", "community", "rain" -> CLOUD
                "equalizer", "eq", "sliders" -> EQUALIZER
                "eye", "preview", "view" -> EYE
                "refresh", "reload", "sync" -> REFRESH
                "font", "typography", "text" -> FONT
                "palette", "colors", "paint" -> PALETTE
                "camera", "photo", "avatar" -> CAMERA
                "copy", "clipboard" -> COPY
                "chart", "recap", "stats" -> CHART
                "door_out", "logout", "signout" -> DOOR_OUT
                "sun", "solar", "sunrise", "dawn", "day" -> SUN
                "moon", "night", "eclipse", "dark_moon" -> MOON
                "calendar", "week", "days" -> CALENDAR
                "clock", "timer", "stopwatch" -> CLOCK
                "hourglass", "chrono", "time" -> HOURGLASS
                "galaxy", "planet", "cosmos", "globe", "universe", "vortex" -> GALAXY
                "sword", "blades", "ronin", "ninja", "warrior" -> SWORD
                "shield", "aegis", "guard" -> SHIELD
                "wing", "angel", "dove", "feather" -> WING
                "wand", "wizard", "mage", "arcane", "party" -> WAND
                "compass", "explorer", "discover" -> COMPASS
                "snowflake", "frost", "ice", "winter" -> SNOWFLAKE
                "sakura", "blossom", "lotus", "flower", "rose" -> SAKURA
                "butterfly", "moth", "bat" -> BUTTERFLY
                "wave", "ocean", "tide", "siren", "shell", "koi" -> WAVE
                "leaf", "forest", "nature", "herb" -> LEAF
                "gear", "mech", "wrench", "cog" -> GEAR
                "gamepad", "arcade", "pixel", "joystick" -> GAMEPAD
                "orb", "crystal_ball", "fate", "lantern" -> ORB
                "signal", "radio", "antenna", "broadcast", "biohazard" -> SIGNAL
                "mystery", "question", "secret" -> MYSTERY
                "star", "superfan", "rating" -> STAR
                "check", "done", "verified" -> CHECK
                "close", "cancel", "remove" -> CLOSE
                "coffee", "chill", "lofi", "drink" -> COFFEE
                "rocket", "boost", "space" -> ROCKET
                "cat", "neko", "paw" -> CAT
                "ghost", "phantom", "spirit" -> GHOST
                "dragon", "wyrm", "beast" -> DRAGON
                "infinity", "loop", "eternal" -> INFINITY
                "volcano", "lava", "boom", "prism", "city" -> VOLCANO
                "berry", "strawberry", "sweet" -> BERRY
                "robot", "mecha", "cyber" -> ROBOT
                else -> entries.firstOrNull { it.name.equals(k, ignoreCase = true) } ?: SPARKLES
            }
        }
    }
}

@Composable
fun TecyIcon(
    glyph: TecyGlyph,
    size: Dp = 18.dp,
    tint: Color? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val u = this.size.minDimension / 24f
        drawTecyGlyph(glyph, u, tint)
    }
}

@Composable
fun TecyIcon(
    iconKey: String,
    size: Dp = 18.dp,
    tint: Color? = null,
    modifier: Modifier = Modifier
) {
    TecyIcon(glyph = TecyGlyph.fromKey(iconKey), size = size, tint = tint, modifier = modifier)
}

/**
 * Compact inline Gem price/reward row using our hand-drawn faceted [TecyGlyph.GEM] icon.
 */
@Composable
fun GemAmountLabel(
    text: String,
    color: Color = Color(0xFF7DD3FC),
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    iconSize: Dp = 14.dp,
    iconFirst: Boolean = false,
    textDecoration: TextDecoration? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (iconFirst) {
            TecyIcon(TecyGlyph.GEM, size = iconSize)
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textDecoration = textDecoration,
            maxLines = 1
        )
        if (!iconFirst) {
            Spacer(Modifier.width(4.dp))
            TecyIcon(TecyGlyph.GEM, size = iconSize)
        }
    }
}

private fun DrawScope.drawTecyGlyph(glyph: TecyGlyph, u: Float, tint: Color?) {
    fun c(default: Color): Color = tint ?: default
    fun hi(default: Color): Color = tint?.copy(alpha = 0.85f) ?: default
    fun lo(default: Color): Color = tint?.copy(alpha = 0.55f) ?: default
    fun p(x: Float, y: Float) = Offset(x * u, y * u)

    when (glyph) {
        TecyGlyph.GEM -> {
            val outer = Path().apply {
                moveTo(6.5f * u, 3.5f * u)
                lineTo(17.5f * u, 3.5f * u)
                lineTo(22f * u, 9.5f * u)
                lineTo(12f * u, 21f * u)
                lineTo(2f * u, 9.5f * u)
                close()
            }
            drawPath(
                outer,
                brush = Brush.linearGradient(
                    listOf(c(Color(0xFFA5F3FC)), c(Color(0xFF38BDF8)), lo(Color(0xFF0284C7))),
                    start = p(4f, 3f),
                    end = p(19f, 21f)
                )
            )
            // Top table bright facet
            val topFacet = Path().apply {
                moveTo(6.5f * u, 3.5f * u)
                lineTo(17.5f * u, 3.5f * u)
                lineTo(15.5f * u, 9.5f * u)
                lineTo(8.5f * u, 9.5f * u)
                close()
            }
            drawPath(topFacet, color = Color.White.copy(alpha = 0.42f))
            // Center bottom facet
            val centerBot = Path().apply {
                moveTo(8.5f * u, 9.5f * u)
                lineTo(15.5f * u, 9.5f * u)
                lineTo(12f * u, 21f * u)
                close()
            }
            drawPath(centerBot, color = Color.White.copy(alpha = 0.16f))
            // Facet lines
            val stroke = Stroke(width = 1.1f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(outer, color = Color.White.copy(alpha = 0.65f), style = stroke)
            drawLine(Color.White.copy(alpha = 0.55f), p(2.4f, 9.5f), p(21.6f, 9.5f), 1.0f * u)
            drawLine(Color.White.copy(alpha = 0.50f), p(6.5f, 3.5f), p(8.5f, 9.5f), 0.9f * u)
            drawLine(Color.White.copy(alpha = 0.50f), p(17.5f, 3.5f), p(15.5f, 9.5f), 0.9f * u)
            drawLine(Color.White.copy(alpha = 0.45f), p(8.5f, 9.5f), p(12f, 20.5f), 0.9f * u)
            drawLine(Color.White.copy(alpha = 0.45f), p(15.5f, 9.5f), p(12f, 20.5f), 0.9f * u)
        }

        TecyGlyph.HEADPHONES -> {
            drawArc(
                brush = Brush.linearGradient(listOf(c(Color(0xFF4ADE80)), c(Color(0xFF1ED760)))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = p(4f, 3.5f),
                size = Size(16f * u, 16f * u),
                style = Stroke(width = 2.4f * u, cap = StrokeCap.Round)
            )
            // Left earcup
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c(Color(0xFF34D399)), lo(Color(0xFF059669)))),
                topLeft = p(2.5f, 11.5f),
                size = Size(4.6f * u, 8.2f * u),
                cornerRadius = CornerRadius(2.3f * u, 2.3f * u)
            )
            // Right earcup
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c(Color(0xFF34D399)), lo(Color(0xFF059669)))),
                topLeft = p(16.9f, 11.5f),
                size = Size(4.6f * u, 8.2f * u),
                cornerRadius = CornerRadius(2.3f * u, 2.3f * u)
            )
            // Specular cushion strips
            drawLine(Color.White.copy(alpha = 0.55f), p(5.9f, 13.2f), p(5.9f, 18.0f), 1.0f * u, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.55f), p(18.1f, 13.2f), p(18.1f, 18.0f), 1.0f * u, StrokeCap.Round)
        }

        TecyGlyph.TARGET -> {
            drawCircle(c(Color(0xFFFF4D6D)), radius = 9.5f * u, center = p(12f, 12f))
            drawCircle(Color(0xFFFFF1F2), radius = 6.7f * u, center = p(12f, 12f))
            drawCircle(c(Color(0xFFFF4D6D)), radius = 4.0f * u, center = p(12f, 12f))
            drawCircle(Color(0xFFFFD54F), radius = 1.8f * u, center = p(12f, 12f))
            // Dart shaft + fletching
            drawLine(Color(0xFFFFF8DC), p(12.2f, 11.8f), p(20.5f, 3.5f), 1.6f * u, StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), p(17.5f, 3.2f), p(20.5f, 3.5f), 1.5f * u, StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), p(20.8f, 6.5f), p(20.5f, 3.5f), 1.5f * u, StrokeCap.Round)
        }

        TecyGlyph.TROPHY -> {
            val gold = Brush.linearGradient(
                listOf(c(Color(0xFFFFF3B0)), c(Color(0xFFFFC107)), lo(Color(0xFFD97706))),
                start = p(5f, 3f),
                end = p(19f, 20f)
            )
            // Handles
            drawArc(gold, 90f, 180f, false, p(3f, 5.5f), Size(5f * u, 6.5f * u), style = Stroke(1.8f * u, cap = StrokeCap.Round))
            drawArc(gold, 270f, 180f, false, p(16f, 5.5f), Size(5f * u, 6.5f * u), style = Stroke(1.8f * u, cap = StrokeCap.Round))
            // Cup body
            val cup = Path().apply {
                moveTo(6.2f * u, 3.8f * u)
                lineTo(17.8f * u, 3.8f * u)
                lineTo(16.6f * u, 11.2f * u)
                cubicTo(16.2f * u, 14.5f * u, 14.2f * u, 15.8f * u, 12f * u, 15.8f * u)
                cubicTo(9.8f * u, 15.8f * u, 7.8f * u, 14.5f * u, 7.4f * u, 11.2f * u)
                close()
            }
            drawPath(cup, brush = gold)
            // Shine band
            drawLine(Color.White.copy(alpha = 0.55f), p(9f, 5.8f), p(9.5f, 11.8f), 1.3f * u, StrokeCap.Round)
            // Stem & pedestal
            drawRect(gold, topLeft = p(10.6f, 15.4f), size = Size(2.8f * u, 3.6f * u))
            drawRoundRect(gold, topLeft = p(7.2f, 18.6f), size = Size(9.6f * u, 2.4f * u), cornerRadius = CornerRadius(1.2f * u, 1.2f * u))
        }

        TecyGlyph.MEDAL -> {
            // Ribbon V
            val leftRib = Path().apply {
                moveTo(6.5f * u, 2.5f * u)
                lineTo(10.5f * u, 2.5f * u)
                lineTo(12.2f * u, 9.5f * u)
                lineTo(8.8f * u, 9.5f * u)
                close()
            }
            val rightRib = Path().apply {
                moveTo(13.5f * u, 2.5f * u)
                lineTo(17.5f * u, 2.5f * u)
                lineTo(15.2f * u, 9.5f * u)
                lineTo(11.8f * u, 9.5f * u)
                close()
            }
            drawPath(leftRib, color = c(Color(0xFFEF4444)))
            drawPath(rightRib, color = hi(Color(0xFF3B82F6)))
            // Gold coin
            val coinBrush = Brush.linearGradient(listOf(Color(0xFFFFF59D), c(Color(0xFFFFB300)), lo(Color(0xFFD97706))))
            drawCircle(coinBrush, radius = 6.8f * u, center = p(12f, 14.8f))
            drawCircle(Color.White.copy(alpha = 0.45f), radius = 5.2f * u, center = p(12f, 14.8f), style = Stroke(1.0f * u))
            drawFiveStar(p(12f, 14.8f), 3.2f * u, 1.4f * u, Color(0xFFFFFDE7))
        }

        TecyGlyph.CROWN -> {
            val crown = Path().apply {
                moveTo(3f * u, 18.5f * u)
                lineTo(3.5f * u, 8.2f * u)
                lineTo(8.2f * u, 12.2f * u)
                lineTo(12f * u, 5.2f * u)
                lineTo(15.8f * u, 12.2f * u)
                lineTo(20.5f * u, 8.2f * u)
                lineTo(21f * u, 18.5f * u)
                close()
            }
            drawPath(
                crown,
                brush = Brush.linearGradient(listOf(Color(0xFFFFF3B0), c(Color(0xFFFFCA28)), lo(Color(0xFFD97706))))
            )
            drawRoundRect(
                color = lo(Color(0xFFB45309)),
                topLeft = p(3f, 17.5f),
                size = Size(18f * u, 2.5f * u),
                cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
            )
            // Jewels
            drawCircle(Color(0xFFFF4D6D), 1.3f * u, p(12f, 4.4f))
            drawCircle(Color(0xFF38BDF8), 1.1f * u, p(3.5f, 7.4f))
            drawCircle(Color(0xFF4ADE80), 1.1f * u, p(20.5f, 7.4f))
            drawCircle(Color(0xFFFF4D6D), 1.1f * u, p(12f, 15.2f))
        }

        TecyGlyph.SUPREME_CREST -> {
            val gold = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), c(Color(0xFFFFE57F)), lo(Color(0xFFD97706))))
            // Central fleur-de-lis spear
            val center = Path().apply {
                moveTo(12f * u, 2.2f * u)
                cubicTo(15.2f * u, 6.2f * u, 15.0f * u, 11.2f * u, 12f * u, 15.5f * u)
                cubicTo(9.0f * u, 11.2f * u, 8.8f * u, 6.2f * u, 12f * u, 2.2f * u)
                close()
            }
            drawPath(center, brush = gold)
            // Side petals
            val leftPetal = Path().apply {
                moveTo(11f * u, 14.5f * u)
                cubicTo(5.2f * u, 14.2f * u, 3.2f * u, 9.2f * u, 6.2f * u, 7.2f * u)
                cubicTo(8.2f * u, 6.0f * u, 9.4f * u, 9.8f * u, 8.5f * u, 12.2f * u)
                close()
            }
            val rightPetal = Path().apply {
                moveTo(13f * u, 14.5f * u)
                cubicTo(18.8f * u, 14.2f * u, 20.8f * u, 9.2f * u, 17.8f * u, 7.2f * u)
                cubicTo(15.8f * u, 6.0f * u, 14.6f * u, 9.8f * u, 15.5f * u, 12.2f * u)
                close()
            }
            drawPath(leftPetal, brush = gold)
            drawPath(rightPetal, brush = gold)
            // Horizontal collar bar & base
            drawRoundRect(Color(0xFFFFF8DC), p(6.5f, 14.6f), Size(11f * u, 2.0f * u), CornerRadius(1f * u, 1f * u))
            val base = Path().apply {
                moveTo(12f * u, 21.8f * u)
                lineTo(9.2f * u, 16.6f * u)
                lineTo(14.8f * u, 16.6f * u)
                close()
            }
            drawPath(base, brush = gold)
        }

        TecyGlyph.SHOP -> {
            // Bag handle
            drawArc(
                color = hi(Color(0xFFFFF3B0)),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = p(8.2f, 3.2f),
                size = Size(7.6f * u, 7.2f * u),
                style = Stroke(2.0f * u, cap = StrokeCap.Round)
            )
            // Bag body
            val bag = Path().apply {
                moveTo(5.2f * u, 7.8f * u)
                lineTo(18.8f * u, 7.8f * u)
                lineTo(20.2f * u, 20.2f * u)
                cubicTo(20.3f * u, 21.0f * u, 19.6f * u, 21.6f * u, 18.8f * u, 21.6f * u)
                lineTo(5.2f * u, 21.6f * u)
                cubicTo(4.4f * u, 21.6f * u, 3.7f * u, 21.0f * u, 3.8f * u, 20.2f * u)
                close()
            }
            drawPath(
                bag,
                brush = Brush.linearGradient(listOf(c(Color(0xFF38BDF8)), c(Color(0xFF6366F1))))
            )
            // Mini gem emblem on bag
            drawFourStar(p(12f, 14.5f), 3.6f * u, Color(0xFFFFF8DC))
        }

        TecyGlyph.FRAME -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFFE57F), c(Color(0xFFF59E0B)), Color(0xFFEC4899))),
                topLeft = p(3f, 3f),
                size = Size(18f * u, 18f * u),
                cornerRadius = CornerRadius(3.5f * u, 3.5f * u),
                style = Stroke(2.4f * u)
            )
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = p(5.6f, 5.6f),
                size = Size(12.8f * u, 12.8f * u),
                cornerRadius = CornerRadius(1.8f * u, 1.8f * u)
            )
            // Mountain & sun inside frame
            drawCircle(Color(0xFFFFD54F), 1.6f * u, p(14.8f, 9.2f))
            val hill = Path().apply {
                moveTo(6.2f * u, 17.5f * u)
                lineTo(10.5f * u, 11.5f * u)
                lineTo(13.8f * u, 15.0f * u)
                lineTo(15.6f * u, 13.0f * u)
                lineTo(17.8f * u, 17.5f * u)
                close()
            }
            drawPath(hill, color = c(Color(0xFF38BDF8)))
        }

        TecyGlyph.CARD_VFX -> {
            // Bursting holographic rays
            val center = p(12f, 12f)
            val colors = listOf(Color(0xFFFF4D6D), Color(0xFFFFD54F), Color(0xFF38BDF8), Color(0xFFC084FC))
            for (i in 0 until 8) {
                val ang = i * (PI / 4.0)
                val inner = if (i % 2 == 0) 3.5f else 4.5f
                val outer = if (i % 2 == 0) 10.2f else 8.2f
                drawLine(
                    color = tint ?: colors[i % colors.size],
                    start = Offset(center.x + (cos(ang) * inner * u).toFloat(), center.y + (sin(ang) * inner * u).toFloat()),
                    end = Offset(center.x + (cos(ang) * outer * u).toFloat(), center.y + (sin(ang) * outer * u).toFloat()),
                    strokeWidth = (if (i % 2 == 0) 2.0f else 1.5f) * u,
                    cap = StrokeCap.Round
                )
            }
            drawFourStar(center, 4.4f * u, Color(0xFFFFFBEB))
        }

        TecyGlyph.SPARKLES -> {
            drawFourStar(p(10.2f, 12.2f), 7.8f * u, c(Color(0xFFFFE066)))
            drawFourStar(p(10.2f, 12.2f), 4.0f * u, Color(0xFFFFFBEB))
            drawFourStar(p(18.2f, 6.2f), 3.8f * u, hi(Color(0xFF7DD3FC)))
            drawFourStar(p(18.0f, 18.2f), 2.8f * u, hi(Color(0xFFF472B6)))
        }

        TecyGlyph.FLAME -> {
            val outer = Path().apply {
                moveTo(12.2f * u, 2.2f * u)
                cubicTo(16.8f * u, 6.5f * u, 19.6f * u, 10.2f * u, 19.2f * u, 14.8f * u)
                cubicTo(18.9f * u, 18.8f * u, 15.8f * u, 21.5f * u, 12f * u, 21.5f * u)
                cubicTo(8.0f * u, 21.5f * u, 4.8f * u, 18.6f * u, 4.8f * u, 14.5f * u)
                cubicTo(4.8f * u, 11.4f * u, 6.8f * u, 8.8f * u, 8.2f * u, 7.0f * u)
                cubicTo(8.0f * u, 9.4f * u, 9.4f * u, 10.6f * u, 10.2f * u, 10.0f * u)
                cubicTo(10.0f * u, 7.2f * u, 10.8f * u, 4.5f * u, 12.2f * u, 2.2f * u)
                close()
            }
            drawPath(
                outer,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFB703), c(Color(0xFFFF5722)), lo(Color(0xFFDC2626))))
            )
            val core = Path().apply {
                moveTo(12f * u, 11.2f * u)
                cubicTo(14.5f * u, 13.6f * u, 15.4f * u, 16.0f * u, 14.8f * u, 18.2f * u)
                cubicTo(14.3f * u, 19.8f * u, 13.2f * u, 20.6f * u, 12f * u, 20.6f * u)
                cubicTo(10.6f * u, 20.6f * u, 9.4f * u, 19.4f * u, 9.2f * u, 17.6f * u)
                cubicTo(9.0f * u, 15.4f * u, 10.4f * u, 13.2f * u, 12f * u, 11.2f * u)
                close()
            }
            drawPath(core, color = Color(0xFFFFF3B0))
        }

        TecyGlyph.LIGHTNING -> {
            val bolt = Path().apply {
                moveTo(13.8f * u, 2.2f * u)
                lineTo(5.5f * u, 13.0f * u)
                lineTo(11.4f * u, 13.0f * u)
                lineTo(9.8f * u, 21.8f * u)
                lineTo(18.8f * u, 10.6f * u)
                lineTo(12.8f * u, 10.6f * u)
                close()
            }
            drawPath(
                bolt,
                brush = Brush.linearGradient(listOf(Color(0xFFFFF8B0), c(Color(0xFFFFC107)), lo(Color(0xFFF59E0B))))
            )
            drawPath(bolt, color = Color.White.copy(alpha = 0.5f), style = Stroke(0.9f * u, join = StrokeJoin.Round))
        }

        TecyGlyph.HEART -> {
            val heart = heartPath(u)
            drawPath(
                heart,
                brush = Brush.linearGradient(listOf(Color(0xFFFF85A1), c(Color(0xFFFF2E63)), lo(Color(0xFFBE123C))))
            )
            drawArc(
                color = Color.White.copy(alpha = 0.55f),
                startAngle = 205f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = p(5.3f, 6.2f),
                size = Size(5.0f * u, 4.5f * u),
                style = Stroke(1.3f * u, cap = StrokeCap.Round)
            )
        }

        TecyGlyph.HEART_OUTLINE -> {
            drawPath(
                heartPath(u),
                color = c(Color(0xFFFDA4AF)),
                style = Stroke(2.0f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        TecyGlyph.HEART_BROKEN -> {
            drawPath(
                heartPath(u),
                brush = Brush.linearGradient(listOf(c(Color(0xFFFB7185)), lo(Color(0xFF9F1239))))
            )
            val crack = Path().apply {
                moveTo(12.2f * u, 7.2f * u)
                lineTo(10.5f * u, 11.4f * u)
                lineTo(13.4f * u, 13.6f * u)
                lineTo(11.4f * u, 19.2f * u)
            }
            drawPath(crack, color = Color(0xFF18181B), style = Stroke(1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        TecyGlyph.USERS -> {
            // Back user
            drawCircle(hi(Color(0xFF38BDF8)), 3.0f * u, p(16.6f, 8.2f))
            val backBody = Path().apply {
                moveTo(13.2f * u, 19.2f * u)
                cubicTo(13.5f * u, 15.2f * u, 15.2f * u, 13.6f * u, 17.4f * u, 13.6f * u)
                cubicTo(19.6f * u, 13.6f * u, 21.4f * u, 15.2f * u, 21.6f * u, 19.2f * u)
                close()
            }
            drawPath(backBody, color = lo(Color(0xFF0284C7)))
            // Front user
            drawCircle(c(Color(0xFF4ADE80)), 3.6f * u, p(9.4f, 7.8f))
            val frontBody = Path().apply {
                moveTo(2.8f * u, 20.2f * u)
                cubicTo(3.2f * u, 15.0f * u, 5.8f * u, 13.2f * u, 9.4f * u, 13.2f * u)
                cubicTo(13.0f * u, 13.2f * u, 15.6f * u, 15.0f * u, 16.0f * u, 20.2f * u)
                close()
            }
            drawPath(frontBody, brush = Brush.verticalGradient(listOf(c(Color(0xFF34D399)), lo(Color(0xFF059669)))))
        }

        TecyGlyph.CHAT -> {
            val bubble = Path().apply {
                moveTo(4.2f * u, 5.0f * u)
                lineTo(19.8f * u, 5.0f * u)
                cubicTo(21.2f * u, 5.0f * u, 22f * u, 5.8f * u, 22f * u, 7.2f * u)
                lineTo(22f * u, 15.4f * u)
                cubicTo(22f * u, 16.8f * u, 21.2f * u, 17.6f * u, 19.8f * u, 17.6f * u)
                lineTo(9.4f * u, 17.6f * u)
                lineTo(4.8f * u, 21.2f * u)
                lineTo(5.6f * u, 17.6f * u)
                lineTo(4.2f * u, 17.6f * u)
                cubicTo(2.8f * u, 17.6f * u, 2f * u, 16.8f * u, 2f * u, 15.4f * u)
                lineTo(2f * u, 7.2f * u)
                cubicTo(2f * u, 5.8f * u, 2.8f * u, 5.0f * u, 4.2f * u, 5.0f * u)
                close()
            }
            drawPath(bubble, brush = Brush.linearGradient(listOf(c(Color(0xFF38BDF8)), lo(Color(0xFF2563EB)))))
            drawCircle(Color.White, 1.25f * u, p(8.2f, 11.4f))
            drawCircle(Color.White, 1.25f * u, p(12.0f, 11.4f))
            drawCircle(Color.White, 1.25f * u, p(15.8f, 11.4f))
        }

        TecyGlyph.SEND -> {
            val plane = Path().apply {
                moveTo(21.4f * u, 3.2f * u)
                lineTo(2.6f * u, 10.6f * u)
                lineTo(9.8f * u, 13.6f * u)
                lineTo(12.8f * u, 20.8f * u)
                close()
            }
            drawPath(plane, brush = Brush.linearGradient(listOf(c(Color(0xFF4ADE80)), c(Color(0xFF06B6D4)))))
            drawLine(Color.White.copy(alpha = 0.7f), p(9.8f, 13.6f), p(20.6f, 3.8f), 1.2f * u, StrokeCap.Round)
        }

        TecyGlyph.GIFT -> {
            // Box
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c(Color(0xFFFF5C8A)), lo(Color(0xFFBE185D)))),
                topLeft = p(4.0f, 10.6f),
                size = Size(16.0f * u, 10.4f * u),
                cornerRadius = CornerRadius(2.0f * u, 2.0f * u)
            )
            // Lid
            drawRoundRect(
                color = hi(Color(0xFFFF7597)),
                topLeft = p(2.8f, 7.4f),
                size = Size(18.4f * u, 3.6f * u),
                cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
            )
            // Golden vertical & horizontal ribbon
            drawRect(Color(0xFFFFD54F), topLeft = p(10.6f, 7.4f), size = Size(2.8f * u, 13.6f * u))
            // Bow loops
            drawArc(Color(0xFFFFE57F), 0f, 360f, false, p(6.6f, 3.2f), Size(5.0f * u, 4.2f * u), style = Stroke(1.8f * u))
            drawArc(Color(0xFFFFE57F), 0f, 360f, false, p(12.4f, 3.2f), Size(5.0f * u, 4.2f * u), style = Stroke(1.8f * u))
        }

        TecyGlyph.LOCK -> {
            drawArc(
                color = hi(Color(0xFFCBD5E1)),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = p(7.2f, 3.0f),
                size = Size(9.6f * u, 9.6f * u),
                style = Stroke(2.4f * u, cap = StrokeCap.Round)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c(Color(0xFFFBBF24)), lo(Color(0xFFD97706)))),
                topLeft = p(4.8f, 10.2f),
                size = Size(14.4f * u, 10.8f * u),
                cornerRadius = CornerRadius(2.6f * u, 2.6f * u)
            )
            drawCircle(Color(0xFF1F2937), 1.6f * u, p(12f, 14.8f))
            drawLine(Color(0xFF1F2937), p(12f, 15.6f), p(12f, 18.2f), 1.6f * u, StrokeCap.Round)
        }

        TecyGlyph.MUSIC_NOTE -> {
            val brush = Brush.linearGradient(listOf(c(Color(0xFF7DD3FC)), c(Color(0xFF38BDF8)), lo(Color(0xFF818CF8))))
            // Stems & beam
            val beam = Path().apply {
                moveTo(9.2f * u, 16.5f * u)
                lineTo(9.2f * u, 5.4f * u)
                lineTo(19.6f * u, 3.4f * u)
                lineTo(19.6f * u, 14.5f * u)
            }
            drawPath(beam, brush = brush, style = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(brush, p(9.2f, 8.8f), p(19.6f, 6.8f), 2.0f * u, StrokeCap.Round)
            // Note heads
            drawOval(brush, topLeft = p(4.4f, 14.6f), size = Size(5.6f * u, 4.4f * u))
            drawOval(brush, topLeft = p(14.8f, 12.6f), size = Size(5.6f * u, 4.4f * u))
            drawCircle(Color.White.copy(alpha = 0.45f), 0.9f * u, p(6.4f, 16.0f))
        }

        TecyGlyph.VINYL -> {
            drawCircle(Color(0xFF1E293B), 9.6f * u, p(12f, 12f))
            drawCircle(c(Color(0xFF38BDF8)).copy(alpha = 0.35f), 7.6f * u, p(12f, 12f), style = Stroke(1.0f * u))
            drawCircle(Color(0xFFC084FC).copy(alpha = 0.35f), 5.6f * u, p(12f, 12f), style = Stroke(1.0f * u))
            drawCircle(c(Color(0xFF38BDF8)), 3.4f * u, p(12f, 12f))
            drawCircle(Color(0xFF0F172A), 1.2f * u, p(12f, 12f))
            drawArc(Color.White.copy(alpha = 0.4f), 210f, 50f, false, p(4f, 4f), Size(16f * u, 16f * u), style = Stroke(1.4f * u, cap = StrokeCap.Round))
        }

        TecyGlyph.MIC -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), c(Color(0xFF38BDF8)))),
                topLeft = p(8.4f, 2.8f),
                size = Size(7.2f * u, 10.6f * u),
                cornerRadius = CornerRadius(3.6f * u, 3.6f * u)
            )
            // Grille lines
            drawLine(Color(0xFF0F172A).copy(alpha = 0.35f), p(9.5f, 6.2f), p(14.5f, 6.2f), 1.0f * u, StrokeCap.Round)
            drawLine(Color(0xFF0F172A).copy(alpha = 0.35f), p(9.5f, 8.6f), p(14.5f, 8.6f), 1.0f * u, StrokeCap.Round)
            // Cradle
            drawArc(hi(Color(0xFFCBD5E1)), 0f, 180f, false, p(5.6f, 6.8f), Size(12.8f * u, 10.0f * u), style = Stroke(2.0f * u, cap = StrokeCap.Round))
            drawLine(hi(Color(0xFFCBD5E1)), p(12f, 16.8f), p(12f, 20.6f), 2.0f * u, StrokeCap.Round)
            drawLine(hi(Color(0xFFCBD5E1)), p(8.2f, 20.6f), p(15.8f, 20.6f), 2.2f * u, StrokeCap.Round)
        }

        TecyGlyph.PIANO -> {
            drawRoundRect(Color(0xFFF8FAFC), p(3f, 5f), Size(18f * u, 14f * u), CornerRadius(2.4f * u, 2.4f * u))
            drawRoundRect(c(Color(0xFF38BDF8)), p(3f, 5f), Size(18f * u, 14f * u), CornerRadius(2.4f * u, 2.4f * u), style = Stroke(1.5f * u))
            // Key dividers
            drawLine(Color(0xFF94A3B8), p(7.5f, 5.5f), p(7.5f, 18.5f), 0.9f * u)
            drawLine(Color(0xFF94A3B8), p(12f, 5.5f), p(12f, 18.5f), 0.9f * u)
            drawLine(Color(0xFF94A3B8), p(16.5f, 5.5f), p(16.5f, 18.5f), 0.9f * u)
            // Black keys
            drawRoundRect(Color(0xFF0F172A), p(6.1f, 5.2f), Size(2.7f * u, 8.2f * u), CornerRadius(0.6f * u, 0.6f * u))
            drawRoundRect(Color(0xFF0F172A), p(10.6f, 5.2f), Size(2.7f * u, 8.2f * u), CornerRadius(0.6f * u, 0.6f * u))
            drawRoundRect(Color(0xFF0F172A), p(15.1f, 5.2f), Size(2.7f * u, 8.2f * u), CornerRadius(0.6f * u, 0.6f * u))
        }

        TecyGlyph.GUITAR -> {
            rotate(-42f, pivot = p(12f, 12f)) {
                drawLine(Color(0xFFFDE68A), p(12f, 3.0f), p(12f, 13.0f), 2.2f * u, StrokeCap.Round)
                drawRoundRect(c(Color(0xFFEF4444)), p(10.4f, 2.0f), Size(3.2f * u, 2.6f * u), CornerRadius(0.8f * u, 0.8f * u))
                drawCircle(c(Color(0xFFEF4444)), 3.6f * u, p(12f, 13.6f))
                drawCircle(c(Color(0xFFDC2626)), 4.6f * u, p(12f, 17.5f))
                drawCircle(Color(0xFF18181B), 1.6f * u, p(12f, 14.5f))
            }
        }

        TecyGlyph.CLOUD -> {
            val cloud = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), c(Color(0xFF38BDF8))))
            drawCircle(cloud, 4.6f * u, p(9.5f, 12.2f))
            drawCircle(cloud, 5.6f * u, p(14.0f, 11.2f))
            drawCircle(cloud, 3.8f * u, p(6.4f, 14.2f))
            drawRoundRect(cloud, p(4.2f, 13.4f), Size(15.6f * u, 5.2f * u), CornerRadius(2.6f * u, 2.6f * u))
        }

        TecyGlyph.EQUALIZER -> {
            val cols = listOf(6.2f to 9.0f, 12.0f to 14.8f, 17.8f to 7.4f)
            val dotCols = listOf(Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFFC084FC))
            cols.forEachIndexed { i, (x, knobY) ->
                drawLine(Color.White.copy(alpha = 0.28f), p(x, 4.2f), p(x, 19.8f), 2.2f * u, StrokeCap.Round)
                drawLine(tint ?: dotCols[i], p(x, knobY), p(x, 19.8f), 2.2f * u, StrokeCap.Round)
                drawCircle(Color.White, 2.2f * u, p(x, knobY))
                drawCircle(tint ?: dotCols[i], 1.2f * u, p(x, knobY))
            }
        }

        TecyGlyph.EYE -> {
            val eye = Path().apply {
                moveTo(2.4f * u, 12f * u)
                cubicTo(5.8f * u, 6.2f * u, 18.2f * u, 6.2f * u, 21.6f * u, 12f * u)
                cubicTo(18.2f * u, 17.8f * u, 5.8f * u, 17.8f * u, 2.4f * u, 12f * u)
                close()
            }
            drawPath(eye, color = Color(0xFFE0F2FE).copy(alpha = 0.22f))
            drawPath(eye, color = c(Color(0xFF38BDF8)), style = Stroke(1.9f * u, join = StrokeJoin.Round))
            drawCircle(c(Color(0xFF38BDF8)), 3.4f * u, p(12f, 12f))
            drawCircle(Color(0xFF0F172A), 1.6f * u, p(12f, 12f))
            drawCircle(Color.White, 0.9f * u, p(13.1f, 10.9f))
        }

        TecyGlyph.REFRESH -> {
            val col = c(Color(0xFF38BDF8))
            drawArc(col, -45f, 250f, false, p(4.2f, 4.2f), Size(15.6f * u, 15.6f * u), style = Stroke(2.2f * u, cap = StrokeCap.Round))
            val arrow = Path().apply {
                moveTo(19.6f * u, 4.2f * u)
                lineTo(19.6f * u, 9.6f * u)
                lineTo(14.2f * u, 9.6f * u)
            }
            drawPath(arrow, color = col, style = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        TecyGlyph.FONT -> {
            val col = c(Color(0xFFE2E8F0))
            // Stylized "A"
            val aPath = Path().apply {
                moveTo(4.0f * u, 18.8f * u)
                lineTo(9.2f * u, 5.2f * u)
                lineTo(14.4f * u, 18.8f * u)
            }
            drawPath(aPath, color = col, style = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(c(Color(0xFF38BDF8)), p(6.0f, 14.2f), p(12.4f, 14.2f), 2.0f * u, StrokeCap.Round)
            // Small "a" accent
            drawCircle(hi(Color(0xFFC084FC)), 2.8f * u, p(17.6f, 15.6f), style = Stroke(2.0f * u))
            drawLine(hi(Color(0xFFC084FC)), p(20.4f, 12.6f), p(20.4f, 18.6f), 2.0f * u, StrokeCap.Round)
        }

        TecyGlyph.PALETTE -> {
            drawCircle(c(Color(0xFFFDE68A)), 8.8f * u, p(12f, 12f))
            drawCircle(Color(0xFF0F172A), 2.0f * u, p(16.2f, 15.2f))
            drawCircle(Color(0xFFEF4444), 1.7f * u, p(8.2f, 9.2f))
            drawCircle(Color(0xFF3B82F6), 1.7f * u, p(12.2f, 7.2f))
            drawCircle(Color(0xFF22C55E), 1.7f * u, p(16.2f, 9.6f))
            drawCircle(Color(0xFFA855F7), 1.7f * u, p(8.0f, 14.2f))
        }

        TecyGlyph.CAMERA -> {
            drawRoundRect(c(Color(0xFF64748B)), p(8.2f, 4.4f), Size(7.6f * u, 3.6f * u), CornerRadius(1.4f * u, 1.4f * u))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c(Color(0xFF94A3B8)), lo(Color(0xFF475569)))),
                topLeft = p(2.8f, 6.8f),
                size = Size(18.4f * u, 13.0f * u),
                cornerRadius = CornerRadius(3.0f * u, 3.0f * u)
            )
            drawCircle(Color(0xFF0F172A), 4.0f * u, p(12f, 13.3f))
            drawCircle(Color(0xFF38BDF8), 2.5f * u, p(12f, 13.3f))
            drawCircle(Color.White.copy(alpha = 0.75f), 0.9f * u, p(13.0f, 12.3f))
            drawCircle(Color(0xFFEF4444), 1.0f * u, p(18.0f, 9.4f))
        }

        TecyGlyph.COPY -> {
            drawRoundRect(hi(Color(0xFF94A3B8)), p(8.2f, 3.6f), Size(11.6f * u, 14.2f * u), CornerRadius(2.2f * u, 2.2f * u), style = Stroke(1.9f * u))
            drawRoundRect(c(Color(0xFF38BDF8)), p(4.2f, 6.6f), Size(11.6f * u, 14.2f * u), CornerRadius(2.2f * u, 2.2f * u))
            drawLine(Color.White.copy(alpha = 0.75f), p(7.0f, 11.2f), p(13.0f, 11.2f), 1.4f * u, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.75f), p(7.0f, 14.8f), p(11.6f, 14.8f), 1.4f * u, StrokeCap.Round)
        }

        TecyGlyph.CHART -> {
            drawRoundRect(c(Color(0xFF38BDF8)), p(3.6f, 12.6f), Size(4.2f * u, 8.0f * u), CornerRadius(1.2f * u, 1.2f * u))
            drawRoundRect(hi(Color(0xFF4ADE80)), p(9.9f, 7.2f), Size(4.2f * u, 13.4f * u), CornerRadius(1.2f * u, 1.2f * u))
            drawRoundRect(hi(Color(0xFFF472B6)), p(16.2f, 3.6f), Size(4.2f * u, 17.0f * u), CornerRadius(1.2f * u, 1.2f * u))
        }

        TecyGlyph.DOOR_OUT -> {
            val col = c(Color(0xFFF87171))
            val frame = Path().apply {
                moveTo(11.5f * u, 4.0f * u)
                lineTo(5.4f * u, 4.0f * u)
                lineTo(5.4f * u, 20.0f * u)
                lineTo(11.5f * u, 20.0f * u)
            }
            drawPath(frame, color = col, style = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(col, p(10.0f, 12f), p(20.2f, 12f), 2.2f * u, StrokeCap.Round)
            val arrow = Path().apply {
                moveTo(16.4f * u, 8.2f * u)
                lineTo(20.4f * u, 12.0f * u)
                lineTo(16.4f * u, 15.8f * u)
            }
            drawPath(arrow, color = col, style = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        TecyGlyph.SUN -> {
            val sun = c(Color(0xFFFFB703))
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF8B0), sun)), 5.0f * u, p(12f, 12f))
            for (i in 0 until 8) {
                val a = i * (PI / 4.0)
                drawLine(
                    sun,
                    Offset(12f * u + (cos(a) * 6.8f * u).toFloat(), 12f * u + (sin(a) * 6.8f * u).toFloat()),
                    Offset(12f * u + (cos(a) * 9.8f * u).toFloat(), 12f * u + (sin(a) * 9.8f * u).toFloat()),
                    2.0f * u,
                    StrokeCap.Round
                )
            }
        }

        TecyGlyph.MOON -> {
            val moon = Path().apply {
                moveTo(14.8f * u, 3.4f * u)
                cubicTo(8.2f * u, 3.8f * u, 3.6f * u, 9.6f * u, 5.2f * u, 15.8f * u)
                cubicTo(6.6f * u, 21.0f * u, 13.4f * u, 22.4f * u, 18.6f * u, 18.6f * u)
                cubicTo(13.2f * u, 19.2f * u, 9.8f * u, 14.8f * u, 10.6f * u, 9.8f * u)
                cubicTo(11.1f * u, 6.8f * u, 12.8f * u, 4.6f * u, 14.8f * u, 3.4f * u)
                close()
            }
            drawPath(moon, brush = Brush.linearGradient(listOf(Color(0xFFE9D5FF), c(Color(0xFFA78BFA)), lo(Color(0xFF6366F1)))))
            drawFourStar(p(17.8f, 7.4f), 2.8f * u, Color(0xFFFFE57F))
        }

        TecyGlyph.CALENDAR -> {
            drawRoundRect(Color(0xFFF1F5F9), p(3.4f, 5.2f), Size(17.2f * u, 15.6f * u), CornerRadius(2.6f * u, 2.6f * u))
            drawRoundRect(c(Color(0xFFEF4444)), p(3.4f, 5.2f), Size(17.2f * u, 5.0f * u), CornerRadius(2.2f * u, 2.2f * u))
            drawLine(Color(0xFFCBD5E1), p(8.0f, 3.0f), p(8.0f, 6.6f), 2.0f * u, StrokeCap.Round)
            drawLine(Color(0xFFCBD5E1), p(16.0f, 3.0f), p(16.0f, 6.6f), 2.0f * u, StrokeCap.Round)
            for (r in 0..1) {
                for (col in 0..2) {
                    drawCircle(
                        if (r == 0 && col == 1) c(Color(0xFFEF4444)) else Color(0xFF64748B),
                        1.2f * u,
                        p(7.6f + col * 4.4f, 13.6f + r * 3.8f)
                    )
                }
            }
        }

        TecyGlyph.CLOCK -> {
            drawLine(hi(Color(0xFF94A3B8)), p(9.5f, 2.6f), p(14.5f, 2.6f), 2.0f * u, StrokeCap.Round)
            drawCircle(Color(0xFF1E293B), 8.2f * u, p(12f, 13.0f))
            drawCircle(c(Color(0xFF38BDF8)), 8.2f * u, p(12f, 13.0f), style = Stroke(2.0f * u))
            drawLine(Color.White, p(12f, 13.0f), p(12f, 8.2f), 1.8f * u, StrokeCap.Round)
            drawLine(Color(0xFFFFD54F), p(12f, 13.0f), p(15.6f, 14.8f), 1.8f * u, StrokeCap.Round)
            drawCircle(Color.White, 1.2f * u, p(12f, 13.0f))
        }

        TecyGlyph.HOURGLASS -> {
            val frameCol = c(Color(0xFF38BDF8))
            drawLine(frameCol, p(6.0f, 3.2f), p(18.0f, 3.2f), 2.2f * u, StrokeCap.Round)
            drawLine(frameCol, p(6.0f, 20.8f), p(18.0f, 20.8f), 2.2f * u, StrokeCap.Round)
            val glass = Path().apply {
                moveTo(7.2f * u, 4.0f * u)
                lineTo(16.8f * u, 4.0f * u)
                lineTo(12.8f * u, 12.0f * u)
                lineTo(16.8f * u, 20.0f * u)
                lineTo(7.2f * u, 20.0f * u)
                lineTo(11.2f * u, 12.0f * u)
                close()
            }
            drawPath(glass, color = frameCol.copy(alpha = 0.25f))
            drawPath(glass, color = frameCol, style = Stroke(1.6f * u, join = StrokeJoin.Round))
            // Golden sand pile
            val sand = Path().apply {
                moveTo(8.8f * u, 19.2f * u)
                lineTo(12f * u, 14.8f * u)
                lineTo(15.2f * u, 19.2f * u)
                close()
            }
            drawPath(sand, color = Color(0xFFFFD54F))
            drawLine(Color(0xFFFFE57F), p(12f, 11.4f), p(12f, 16.0f), 1.0f * u)
        }

        TecyGlyph.GALAXY -> {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF8DC), c(Color(0xFFC084FC)), lo(Color(0xFF4F46E5)))), 5.2f * u, p(12f, 12f))
            rotate(-24f, pivot = p(12f, 12f)) {
                drawOval(
                    brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFFFD54F))),
                    topLeft = p(2.0f, 8.6f),
                    size = Size(20.0f * u, 6.8f * u),
                    style = Stroke(1.9f * u)
                )
            }
            drawFourStar(p(19.0f, 5.2f), 2.2f * u, Color(0xFFFFF8DC))
        }

        TecyGlyph.SWORD -> {
            // Two crossed blades
            drawLine(Color(0xFFE2E8F0), p(4.5f, 4.5f), p(17.0f, 17.0f), 2.3f * u, StrokeCap.Round)
            drawLine(c(Color(0xFFFFD54F)), p(14.5f, 19.2f), p(19.2f, 14.5f), 2.2f * u, StrokeCap.Round)
            drawLine(lo(Color(0xFF94A3B8)), p(17.0f, 17.0f), p(20.0f, 20.0f), 2.4f * u, StrokeCap.Round)

            drawLine(Color(0xFFF8FAFC), p(19.5f, 4.5f), p(7.0f, 17.0f), 2.3f * u, StrokeCap.Round)
            drawLine(c(Color(0xFFFFD54F)), p(4.8f, 14.5f), p(9.5f, 19.2f), 2.2f * u, StrokeCap.Round)
            drawLine(lo(Color(0xFF94A3B8)), p(7.0f, 17.0f), p(4.0f, 20.0f), 2.4f * u, StrokeCap.Round)
        }

        TecyGlyph.SHIELD -> {
            val shield = Path().apply {
                moveTo(12f * u, 2.6f * u)
                lineTo(20.0f * u, 5.8f * u)
                lineTo(19.4f * u, 13.0f * u)
                cubicTo(19.0f * u, 17.2f * u, 15.6f * u, 20.0f * u, 12f * u, 21.6f * u)
                cubicTo(8.4f * u, 20.0f * u, 5.0f * u, 17.2f * u, 4.6f * u, 13.0f * u)
                lineTo(4.0f * u, 5.8f * u)
                close()
            }
            drawPath(shield, brush = Brush.linearGradient(listOf(c(Color(0xFF38BDF8)), lo(Color(0xFF1D4ED8)))))
            val half = Path().apply {
                moveTo(12f * u, 3.6f * u)
                lineTo(19.0f * u, 6.4f * u)
                lineTo(18.5f * u, 12.8f * u)
                cubicTo(18.2f * u, 16.4f * u, 15.0f * u, 19.0f * u, 12f * u, 20.4f * u)
                close()
            }
            drawPath(half, color = Color.White.copy(alpha = 0.22f))
            drawPath(shield, color = Color(0xFFFFE57F), style = Stroke(1.3f * u, join = StrokeJoin.Round))
        }

        TecyGlyph.WING -> {
            val wing = Path().apply {
                moveTo(4.0f * u, 19.5f * u)
                cubicTo(5.0f * u, 10.2f * u, 11.4f * u, 4.2f * u, 20.6f * u, 4.2f * u)
                cubicTo(19.4f * u, 8.8f * u, 16.6f * u, 11.6f * u, 13.4f * u, 13.0f * u)
                cubicTo(15.6f * u, 13.2f * u, 16.6f * u, 15.0f * u, 12.2f * u, 16.8f * u)
                cubicTo(9.4f * u, 18.0f * u, 6.6f * u, 18.6f * u, 4.0f * u, 19.5f * u)
                close()
            }
            drawPath(wing, brush = Brush.linearGradient(listOf(Color(0xFFFFFFFF), c(Color(0xFFBAE6FD)), lo(Color(0xFF38BDF8)))))
        }

        TecyGlyph.WAND -> {
            drawLine(c(Color(0xFFC084FC)), p(4.2f, 19.8f), p(15.4f, 8.6f), 2.5f * u, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.7f), p(12.2f, 11.8f), p(15.4f, 8.6f), 2.5f * u, StrokeCap.Round)
            drawFiveStar(p(17.4f, 6.6f), 4.2f * u, 1.8f * u, Color(0xFFFFE57F))
            drawFourStar(p(8.2f, 6.0f), 2.0f * u, Color(0xFF7DD3FC))
        }

        TecyGlyph.COMPASS -> {
            drawCircle(Color(0xFF1E293B), 9.2f * u, p(12f, 12f))
            drawCircle(c(Color(0xFF34D399)), 9.2f * u, p(12f, 12f), style = Stroke(2.0f * u))
            val north = Path().apply {
                moveTo(16.2f * u, 7.8f * u)
                lineTo(13.2f * u, 13.2f * u)
                lineTo(10.8f * u, 10.8f * u)
                close()
            }
            val south = Path().apply {
                moveTo(7.8f * u, 16.2f * u)
                lineTo(10.8f * u, 10.8f * u)
                lineTo(13.2f * u, 13.2f * u)
                close()
            }
            drawPath(north, color = Color(0xFFFF4D6D))
            drawPath(south, color = Color(0xFFE2E8F0))
            drawCircle(Color(0xFFFFD54F), 1.3f * u, p(12f, 12f))
        }

        TecyGlyph.SNOWFLAKE -> {
            val col = c(Color(0xFF7DD3FC))
            for (i in 0 until 6) {
                val a = i * (PI / 3.0)
                val x2 = 12f + (cos(a) * 9.0).toFloat()
                val y2 = 12f + (sin(a) * 9.0).toFloat()
                drawLine(col, p(12f, 12f), p(x2, y2), 1.8f * u, StrokeCap.Round)
                val bx = 12f + (cos(a) * 5.8).toFloat()
                val by = 12f + (sin(a) * 5.8).toFloat()
                val a1 = a + 0.65
                val a2 = a - 0.65
                drawLine(Color.White.copy(alpha = 0.85f), p(bx, by), p(bx + (cos(a1) * 2.6).toFloat(), by + (sin(a1) * 2.6).toFloat()), 1.2f * u, StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.85f), p(bx, by), p(bx + (cos(a2) * 2.6).toFloat(), by + (sin(a2) * 2.6).toFloat()), 1.2f * u, StrokeCap.Round)
            }
            drawCircle(Color.White, 1.8f * u, p(12f, 12f))
        }

        TecyGlyph.SAKURA -> {
            val pink = c(Color(0xFFF472B6))
            for (i in 0 until 5) {
                rotate(i * 72f, pivot = p(12f, 12f)) {
                    val petal = Path().apply {
                        moveTo(12f * u, 11.4f * u)
                        cubicTo(8.6f * u, 9.2f * u, 8.8f * u, 3.6f * u, 11.2f * u, 3.2f * u)
                        lineTo(12f * u, 4.6f * u)
                        lineTo(12.8f * u, 3.2f * u)
                        cubicTo(15.2f * u, 3.6f * u, 15.4f * u, 9.2f * u, 12f * u, 11.4f * u)
                        close()
                    }
                    drawPath(petal, brush = Brush.verticalGradient(listOf(Color(0xFFFBCFE8), pink)))
                }
            }
            drawCircle(Color(0xFFFFD54F), 2.1f * u, p(12f, 12f))
        }

        TecyGlyph.BUTTERFLY -> {
            val w1 = Brush.linearGradient(listOf(c(Color(0xFF38BDF8)), Color(0xFFC084FC)))
            drawOval(w1, p(3.0f, 4.6f), Size(8.4f * u, 7.6f * u))
            drawOval(w1, p(12.6f, 4.6f), Size(8.4f * u, 7.6f * u))
            drawOval(hi(Color(0xFFF472B6)), p(4.8f, 12.0f), Size(6.4f * u, 6.8f * u))
            drawOval(hi(Color(0xFFF472B6)), p(12.8f, 12.0f), Size(6.4f * u, 6.8f * u))
            drawRoundRect(Color(0xFF1E293B), p(11.1f, 6.6f), Size(1.8f * u, 11.6f * u), CornerRadius(0.9f * u, 0.9f * u))
        }

        TecyGlyph.WAVE -> {
            val wave = Path().apply {
                moveTo(2.4f * u, 16.5f * u)
                cubicTo(5.0f * u, 8.0f * u, 12.5f * u, 4.4f * u, 17.2f * u, 7.8f * u)
                cubicTo(19.6f * u, 9.6f * u, 18.8f * u, 13.0f * u, 15.8f * u, 12.8f * u)
                cubicTo(13.6f * u, 12.6f * u, 13.4f * u, 10.6f * u, 14.8f * u, 10.0f * u)
                cubicTo(11.6f * u, 9.4f * u, 9.2f * u, 12.6f * u, 11.4f * u, 15.8f * u)
                cubicTo(14.0f * u, 19.2f * u, 19.2f * u, 17.8f * u, 21.6f * u, 16.2f * u)
                lineTo(21.6f * u, 19.6f * u)
                lineTo(2.4f * u, 19.6f * u)
                close()
            }
            drawPath(wave, brush = Brush.linearGradient(listOf(Color(0xFF7DD3FC), c(Color(0xFF0EA5E9)), lo(Color(0xFF0369A1)))))
        }

        TecyGlyph.LEAF -> {
            val leaf = Path().apply {
                moveTo(4.2f * u, 19.8f * u)
                cubicTo(4.6f * u, 9.6f * u, 10.4f * u, 4.4f * u, 19.8f * u, 4.2f * u)
                cubicTo(19.6f * u, 13.6f * u, 14.4f * u, 19.4f * u, 4.2f * u, 19.8f * u)
                close()
            }
            drawPath(leaf, brush = Brush.linearGradient(listOf(Color(0xFF86EFAC), c(Color(0xFF22C55E)), lo(Color(0xFF15803D)))))
            drawLine(Color.White.copy(alpha = 0.65f), p(4.8f, 19.2f), p(16.0f, 8.0f), 1.4f * u, StrokeCap.Round)
        }

        TecyGlyph.GEAR -> {
            val col = c(Color(0xFF94A3B8))
            for (i in 0 until 8) {
                val a = i * (PI / 4.0)
                drawLine(
                    col,
                    Offset(12f * u + (cos(a) * 6.0f * u).toFloat(), 12f * u + (sin(a) * 6.0f * u).toFloat()),
                    Offset(12f * u + (cos(a) * 9.8f * u).toFloat(), 12f * u + (sin(a) * 9.8f * u).toFloat()),
                    3.0f * u,
                    StrokeCap.Round
                )
            }
            drawCircle(col, 6.8f * u, p(12f, 12f))
            drawCircle(Color(0xFF0F172A), 3.0f * u, p(12f, 12f))
        }

        TecyGlyph.GAMEPAD -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(c(Color(0xFF818CF8)), lo(Color(0xFF4F46E5)))),
                topLeft = p(2.4f, 6.8f),
                size = Size(19.2f * u, 11.0f * u),
                cornerRadius = CornerRadius(5.2f * u, 5.2f * u)
            )
            // D-pad
            drawLine(Color.White, p(6.2f, 12.2f), p(10.0f, 12.2f), 1.6f * u, StrokeCap.Round)
            drawLine(Color.White, p(8.1f, 10.3f), p(8.1f, 14.1f), 1.6f * u, StrokeCap.Round)
            // Buttons
            drawCircle(Color(0xFF4ADE80), 1.2f * u, p(15.2f, 13.4f))
            drawCircle(Color(0xFFFF4D6D), 1.2f * u, p(17.6f, 11.2f))
        }

        TecyGlyph.ORB -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFF5D0FE), c(Color(0xFFA855F7)), lo(Color(0xFF4C1D95))), center = p(10f, 8.5f)),
                radius = 7.4f * u,
                center = p(12f, 10.5f)
            )
            drawArc(Color.White.copy(alpha = 0.65f), 205f, 55f, false, p(6.6f, 5.2f), Size(10.8f * u, 10.8f * u), style = Stroke(1.3f * u, cap = StrokeCap.Round))
            drawRoundRect(Color(0xFFFFD54F), p(6.8f, 18.0f), Size(10.4f * u, 2.8f * u), CornerRadius(1.4f * u, 1.4f * u))
        }

        TecyGlyph.SIGNAL -> {
            val col = c(Color(0xFF34D399))
            drawCircle(col, 2.2f * u, p(12f, 12f))
            drawArc(col, -45f, 90f, false, p(6.6f, 6.6f), Size(10.8f * u, 10.8f * u), style = Stroke(1.8f * u, cap = StrokeCap.Round))
            drawArc(col, 135f, 90f, false, p(6.6f, 6.6f), Size(10.8f * u, 10.8f * u), style = Stroke(1.8f * u, cap = StrokeCap.Round))
            drawArc(col.copy(alpha = 0.65f), -45f, 90f, false, p(3.2f, 3.2f), Size(17.6f * u, 17.6f * u), style = Stroke(1.6f * u, cap = StrokeCap.Round))
            drawArc(col.copy(alpha = 0.65f), 135f, 90f, false, p(3.2f, 3.2f), Size(17.6f * u, 17.6f * u), style = Stroke(1.6f * u, cap = StrokeCap.Round))
            drawLine(col, p(12f, 14.2f), p(12f, 20.6f), 2.0f * u, StrokeCap.Round)
        }

        TecyGlyph.MYSTERY -> {
            drawCircle(Brush.radialGradient(listOf(c(Color(0xFFC084FC)), lo(Color(0xFF581C87)))), 9.4f * u, p(12f, 12f))
            drawArc(Color.White, 200f, 220f, false, p(8.6f, 6.6f), Size(6.8f * u, 6.0f * u), style = Stroke(2.2f * u, cap = StrokeCap.Round))
            drawLine(Color.White, p(12f, 12.8f), p(12f, 14.4f), 2.2f * u, StrokeCap.Round)
            drawCircle(Color.White, 1.3f * u, p(12f, 17.6f))
        }

        TecyGlyph.STAR -> {
            drawFiveStar(p(12f, 12.2f), 9.6f * u, 4.4f * u, c(Color(0xFFFFD54F)))
            drawFiveStar(p(12f, 12.2f), 5.2f * u, 2.4f * u, Color(0xFFFFF8DC).copy(alpha = 0.65f))
        }

        TecyGlyph.CHECK -> {
            val check = Path().apply {
                moveTo(4.6f * u, 12.4f * u)
                lineTo(9.8f * u, 17.6f * u)
                lineTo(19.6f * u, 6.8f * u)
            }
            drawPath(check, color = c(Color(0xFF4ADE80)), style = Stroke(2.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        TecyGlyph.CLOSE -> {
            val col = c(Color(0xFFE2E8F0))
            drawLine(col, p(6.0f, 6.0f), p(18.0f, 18.0f), 2.4f * u, StrokeCap.Round)
            drawLine(col, p(18.0f, 6.0f), p(6.0f, 18.0f), 2.4f * u, StrokeCap.Round)
        }

        TecyGlyph.COFFEE -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c(Color(0xFFD97706)), lo(Color(0xFF78350F)))),
                topLeft = p(4.4f, 9.6f),
                size = Size(12.0f * u, 10.2f * u),
                cornerRadius = CornerRadius(2.4f * u, 2.4f * u)
            )
            drawArc(c(Color(0xFFD97706)), -90f, 180f, false, p(14.0f, 11.2f), Size(5.6f * u, 6.0f * u), style = Stroke(2.0f * u))
            drawLine(Color(0xFFFDE68A), p(8.2f, 4.4f), p(8.2f, 7.6f), 1.6f * u, StrokeCap.Round)
            drawLine(Color(0xFFFDE68A), p(12.2f, 3.6f), p(12.2f, 7.6f), 1.6f * u, StrokeCap.Round)
        }

        TecyGlyph.ROCKET -> {
            rotate(45f, pivot = p(12f, 12f)) {
                val body = Path().apply {
                    moveTo(12f * u, 2.4f * u)
                    cubicTo(15.6f * u, 5.8f * u, 16.0f * u, 11.4f * u, 15.2f * u, 16.2f * u)
                    lineTo(8.8f * u, 16.2f * u)
                    cubicTo(8.0f * u, 11.4f * u, 8.4f * u, 5.8f * u, 12f * u, 2.4f * u)
                    close()
                }
                drawPath(body, brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), c(Color(0xFF38BDF8)))))
                drawCircle(Color(0xFF0F172A), 2.0f * u, p(12f, 9.6f))
                drawCircle(Color(0xFF7DD3FC), 1.1f * u, p(12f, 9.6f))
                val exhaust = Path().apply {
                    moveTo(9.8f * u, 16.4f * u)
                    lineTo(12f * u, 21.8f * u)
                    lineTo(14.2f * u, 16.4f * u)
                    close()
                }
                drawPath(exhaust, color = Color(0xFFFF9100))
            }
        }

        TecyGlyph.CAT -> {
            val head = Path().apply {
                moveTo(4.6f * u, 5.0f * u)
                lineTo(9.4f * u, 8.2f * u)
                lineTo(14.6f * u, 8.2f * u)
                lineTo(19.4f * u, 5.0f * u)
                lineTo(19.8f * u, 14.2f * u)
                cubicTo(19.8f * u, 18.4f * u, 16.4f * u, 20.6f * u, 12f * u, 20.6f * u)
                cubicTo(7.6f * u, 20.6f * u, 4.2f * u, 18.4f * u, 4.2f * u, 14.2f * u)
                close()
            }
            drawPath(head, brush = Brush.verticalGradient(listOf(c(Color(0xFFF472B6)), lo(Color(0xFF9333EA)))))
            drawCircle(Color(0xFF38F9FF), 1.4f * u, p(9.0f, 13.8f))
            drawCircle(Color(0xFF38F9FF), 1.4f * u, p(15.0f, 13.8f))
            drawCircle(Color(0xFFFFE57F), 0.9f * u, p(12f, 16.2f))
        }

        TecyGlyph.GHOST -> {
            val ghost = Path().apply {
                moveTo(5.0f * u, 11.4f * u)
                cubicTo(5.0f * u, 5.6f * u, 8.2f * u, 3.4f * u, 12f * u, 3.4f * u)
                cubicTo(15.8f * u, 3.4f * u, 19.0f * u, 5.6f * u, 19.0f * u, 11.4f * u)
                lineTo(19.0f * u, 20.2f * u)
                lineTo(16.0f * u, 18.0f * u)
                lineTo(12.0f * u, 20.4f * u)
                lineTo(8.0f * u, 18.0f * u)
                lineTo(5.0f * u, 20.2f * u)
                close()
            }
            drawPath(ghost, brush = Brush.verticalGradient(listOf(Color(0xFFF3E8FF), c(Color(0xFFC084FC)))))
            drawCircle(Color(0xFF1E1B4B), 1.5f * u, p(9.6f, 11.0f))
            drawCircle(Color(0xFF1E1B4B), 1.5f * u, p(14.4f, 11.0f))
        }

        TecyGlyph.DRAGON -> {
            val crest = Path().apply {
                moveTo(4.0f * u, 5.2f * u)
                lineTo(9.2f * u, 8.8f * u)
                lineTo(12f * u, 3.6f * u)
                lineTo(14.8f * u, 8.8f * u)
                lineTo(20.0f * u, 5.2f * u)
                lineTo(18.0f * u, 15.8f * u)
                lineTo(12f * u, 21.0f * u)
                lineTo(6.0f * u, 15.8f * u)
                close()
            }
            drawPath(crest, brush = Brush.verticalGradient(listOf(c(Color(0xFF4ADE80)), lo(Color(0xFF059669)))))
            drawCircle(Color(0xFFFFE57F), 1.4f * u, p(9.4f, 13.2f))
            drawCircle(Color(0xFFFFE57F), 1.4f * u, p(14.6f, 13.2f))
        }

        TecyGlyph.INFINITY -> {
            val col = Brush.linearGradient(listOf(c(Color(0xFF38F9FF)), Color(0xFFC084FC), Color(0xFFFFD54F)))
            drawCircle(col, 4.4f * u, p(7.6f, 12f), style = Stroke(2.4f * u))
            drawCircle(col, 4.4f * u, p(16.4f, 12f), style = Stroke(2.4f * u))
        }

        TecyGlyph.VOLCANO -> {
            val peak = Path().apply {
                moveTo(3.2f * u, 20.2f * u)
                lineTo(9.2f * u, 8.4f * u)
                lineTo(14.8f * u, 8.4f * u)
                lineTo(20.8f * u, 20.2f * u)
                close()
            }
            drawPath(peak, brush = Brush.verticalGradient(listOf(Color(0xFF57534E), Color(0xFF1C1917))))
            val lava = Path().apply {
                moveTo(9.4f * u, 8.4f * u)
                lineTo(14.6f * u, 8.4f * u)
                lineTo(13.2f * u, 13.4f * u)
                lineTo(11.6f * u, 11.4f * u)
                lineTo(10.0f * u, 14.2f * u)
                close()
            }
            drawPath(lava, color = c(Color(0xFFFF5722)))
            drawCircle(Color(0xFFFFD54F), 1.6f * u, p(12f, 5.2f))
            drawCircle(Color(0xFFFF5722), 1.1f * u, p(8.8f, 4.4f))
            drawCircle(Color(0xFFFF5722), 1.1f * u, p(15.2f, 4.6f))
        }

        TecyGlyph.BERRY -> {
            val body = Path().apply {
                moveTo(12f * u, 20.8f * u)
                cubicTo(6.2f * u, 17.6f * u, 5.2f * u, 11.4f * u, 7.6f * u, 8.2f * u)
                cubicTo(9.4f * u, 6.6f * u, 14.6f * u, 6.6f * u, 16.4f * u, 8.2f * u)
                cubicTo(18.8f * u, 11.4f * u, 17.8f * u, 17.6f * u, 12f * u, 20.8f * u)
                close()
            }
            drawPath(body, brush = Brush.verticalGradient(listOf(c(Color(0xFFFF4D8D)), lo(Color(0xFFBE123C)))))
            // Leaf crown
            drawLine(Color(0xFF4ADE80), p(7.6f, 6.8f), p(16.4f, 6.8f), 2.2f * u, StrokeCap.Round)
            drawLine(Color(0xFF22C55E), p(12f, 4.0f), p(12f, 7.6f), 2.0f * u, StrokeCap.Round)
            drawCircle(Color(0xFFFFF3B0), 0.8f * u, p(9.6f, 12.0f))
            drawCircle(Color(0xFFFFF3B0), 0.8f * u, p(14.2f, 12.6f))
            drawCircle(Color(0xFFFFF3B0), 0.8f * u, p(11.8f, 16.0f))
        }

        TecyGlyph.ROBOT -> {
            drawLine(c(Color(0xFF38F9FF)), p(12f, 3.0f), p(12f, 6.4f), 2.0f * u, StrokeCap.Round)
            drawCircle(Color(0xFFFF4D6D), 1.5f * u, p(12f, 3.0f))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF64748B))),
                topLeft = p(4.2f, 6.4f),
                size = Size(15.6f * u, 13.4f * u),
                cornerRadius = CornerRadius(3.4f * u, 3.4f * u)
            )
            drawRoundRect(Color(0xFF0F172A), p(6.4f, 9.6f), Size(11.2f * u, 5.2f * u), CornerRadius(1.8f * u, 1.8f * u))
            drawCircle(c(Color(0xFF38F9FF)), 1.4f * u, p(9.6f, 12.2f))
            drawCircle(c(Color(0xFF38F9FF)), 1.4f * u, p(14.4f, 12.2f))
        }
    }
}

private fun heartPath(u: Float): Path = Path().apply {
    moveTo(12f * u, 20.6f * u)
    cubicTo(5.6f * u, 15.8f * u, 2.8f * u, 12.0f * u, 2.8f * u, 8.4f * u)
    cubicTo(2.8f * u, 5.2f * u, 5.4f * u, 3.2f * u, 8.2f * u, 3.2f * u)
    cubicTo(10.0f * u, 3.2f * u, 11.4f * u, 4.2f * u, 12f * u, 5.6f * u)
    cubicTo(12.6f * u, 4.2f * u, 14.0f * u, 3.2f * u, 15.8f * u, 3.2f * u)
    cubicTo(18.6f * u, 3.2f * u, 21.2f * u, 5.2f * u, 21.2f * u, 8.4f * u)
    cubicTo(21.2f * u, 12.0f * u, 18.4f * u, 15.8f * u, 12f * u, 20.6f * u)
    close()
}

private fun DrawScope.drawFourStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawFiveStar(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = -PI / 2.0 + i * (PI / 5.0)
        val x = center.x + (cos(a) * r).toFloat()
        val y = center.y + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
