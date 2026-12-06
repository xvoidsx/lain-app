package app.lain.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Colour tokens, ported verbatim from DESIGN_SYSTEM.md §2 (+ the glass/shadow tokens of T-010,
 * docs/design/DESIGN_LANGUAGE.md). Do not invent or tweak values here — the spec table is the
 * source of truth.
 */
data class HainColors(
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color,
    val text: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val online: Color,
    val danger: Color,
    /** Quiet grey for action icons (copy, share, thumbs). */
    val icon: Color,
    /** Fill of floating glass tiles (menus): almost opaque so text stays crisp. */
    val glass: Color,
    /** Thin light edge on the top of glass tiles. */
    val glassEdge: Color,
    /** Colour of the one soft shadow the app uses. */
    val shadow: Color,
    /** Dim layer behind the drawer and dialogs. */
    val scrim: Color,
)

val LightHainColors =
    HainColors(
        bg = Color(color = 0xFFFFFFFF),
        surface = Color(color = 0xFFF4F4F4),
        surfaceHigh = Color(color = 0xFFECECEC),
        border = Color(color = 0xFFE4E4E4),
        text = Color(color = 0xFF0D0D0D),
        textMuted = Color(color = 0xFF5F5F5F),
        accent = Color(color = 0xFFFF10F0),
        onAccent = Color(color = 0xFF000000),
        accentSoft = Color(color = 0xFFFDE7FC),
        online = Color(color = 0xFF00A8A8),
        danger = Color(color = 0xFFD92D2D),
        icon = Color(color = 0xFF7A7A7A),
        glass = Color(color = 0xF5FFFFFF),
        glassEdge = Color(color = 0xFFFFFFFF),
        shadow = Color(color = 0x1F000000),
        scrim = Color(color = 0x42000000),
    )

val DarkHainColors =
    HainColors(
        bg = Color(color = 0xFF000000),
        surface = Color(color = 0xFF0A0A0A),
        surfaceHigh = Color(color = 0xFF141414),
        border = Color(color = 0xFF1F1F1F),
        text = Color(color = 0xFFFFFFFF),
        textMuted = Color(color = 0xFF9A9A9A),
        accent = Color(color = 0xFFFF10F0),
        onAccent = Color(color = 0xFF000000),
        accentSoft = Color(color = 0xFF2A0A28),
        online = Color(color = 0xFF00FFFF),
        danger = Color(color = 0xFFFF3131),
        icon = Color(color = 0xFF8A8A8A),
        glass = Color(color = 0xF20A0A0A),
        glassEdge = Color(color = 0x1FFFFFFF),
        shadow = Color(color = 0x66000000),
        scrim = Color(color = 0x8C000000),
    )
