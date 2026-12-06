package app.lain.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Locks the DESIGN_SYSTEM.md §2 colour table. If this test fails, either the
 * spec changed (then update both spec and test) or someone tweaked a value.
 */
class HainColorsTest {
    @Test
    fun `light palette matches spec`() {
        assertEquals(Color(0xFFFFFFFF), LightHainColors.bg)
        assertEquals(Color(0xFFF4F4F4), LightHainColors.surface)
        assertEquals(Color(0xFFECECEC), LightHainColors.surfaceHigh)
        assertEquals(Color(0xFFE4E4E4), LightHainColors.border)
        assertEquals(Color(0xFF0D0D0D), LightHainColors.text)
        assertEquals(Color(0xFF5F5F5F), LightHainColors.textMuted)
        assertEquals(Color(0xFFFF10F0), LightHainColors.accent)
        assertEquals(Color(0xFF000000), LightHainColors.onAccent)
        assertEquals(Color(0xFFFDE7FC), LightHainColors.accentSoft)
        assertEquals(Color(0xFF00A8A8), LightHainColors.online)
        assertEquals(Color(0xFFD92D2D), LightHainColors.danger)
        assertEquals(Color(0xFF7A7A7A), LightHainColors.icon)
        assertEquals(Color(0xF5FFFFFF), LightHainColors.glass)
    }

    @Test
    fun `dark palette matches spec`() {
        assertEquals(Color(0xFF000000), DarkHainColors.bg)
        assertEquals(Color(0xFF0A0A0A), DarkHainColors.surface)
        assertEquals(Color(0xFF141414), DarkHainColors.surfaceHigh)
        assertEquals(Color(0xFF1F1F1F), DarkHainColors.border)
        assertEquals(Color(0xFFFFFFFF), DarkHainColors.text)
        assertEquals(Color(0xFF9A9A9A), DarkHainColors.textMuted)
        assertEquals(Color(0xFFFF10F0), DarkHainColors.accent)
        assertEquals(Color(0xFF000000), DarkHainColors.onAccent)
        assertEquals(Color(0xFF2A0A28), DarkHainColors.accentSoft)
        assertEquals(Color(0xFF00FFFF), DarkHainColors.online)
        assertEquals(Color(0xFFFF3131), DarkHainColors.danger)
        assertEquals(Color(0xFF8A8A8A), DarkHainColors.icon)
        assertEquals(Color(0xF20A0A0A), DarkHainColors.glass)
    }
}
