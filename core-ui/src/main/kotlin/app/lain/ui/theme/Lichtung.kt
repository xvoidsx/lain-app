package app.lain.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * Lain's one style, nightshadeNeon (clearing, minimal): pure black pages, hairline edges,
 * almost no shadow, small radii (8/12/16 dp), calm line icons and a flat Lain.
 * Neon pink only where you act (send, selection, links).
 */
object Lichtung {
    /** Shadow under cards and tiles: barely there, the hairline does the work. */
    const val TILE_SHADOW_DP = 1

    /** Shadow under menus and popovers. */
    const val FLOATING_SHADOW_DP = 10

    /** Chips and rows. */
    const val RADIUS_SMALL = 8

    /** Cards, bubbles, buttons, menus, tiles. */
    const val RADIUS_CARD = 12

    /** The message box and sheets. */
    const val RADIUS_LARGE = 16
}

/** The shape tokens of Lichtung: calm rounded rectangles, no pills. */
val LichtungShapes: HainShapes =
    run {
        val small = ContinuousRoundedRectangle(Lichtung.RADIUS_SMALL.dp)
        val card = ContinuousRoundedRectangle(Lichtung.RADIUS_CARD.dp)
        val large = ContinuousRoundedRectangle(Lichtung.RADIUS_LARGE.dp)
        HainShapes(
            composer = large,
            userBubble = card,
            card = card,
            chip = small,
            button = card,
            row = small,
            menu = card,
            sheet = large,
            tile = card,
        )
    }

/** Lichtung palette for the light or dark page. */
fun lichtungColors(dark: Boolean): HainColors = if (dark) LichtungDark else LichtungLight

/** Light: pure white, neutral greys, pink only where you act. */
val LichtungLight =
    LightHainColors.copy(
        surface = Color(color = 0xFFF4F4F4),
        surfaceHigh = Color(color = 0xFFECECEC),
        border = Color(color = 0xFFE4E4E4),
        text = Color(color = 0xFF0D0D0D),
        textMuted = Color(color = 0xFF5F5F5F),
        accentSoft = Color(color = 0xFFFDE7FC),
        icon = Color(color = 0xFF7A7A7A),
        glass = Color(color = 0xFAFFFFFF),
        shadow = Color(color = 0x14000000),
    )

val LichtungDark =
    DarkHainColors.copy(
        bg = Color(color = 0xFF000000),
        surface = Color(color = 0xFF0A0A0A),
        surfaceHigh = Color(color = 0xFF141414),
        border = Color(color = 0xFF1F1F1F),
        accent = Color(color = 0xFFFF10F0),
        accentSoft = Color(color = 0xFF2A0A28),
        glass = Color(color = 0xF20A0A0A),
        glassEdge = Color(color = 0x14FFFFFF),
    )
