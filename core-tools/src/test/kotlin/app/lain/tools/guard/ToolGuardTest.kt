package app.lain.tools.guard

import app.lain.tools.api.ToolGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-263: weather and news only when the message asks for them; other tools are the brain's call. */
class ToolGuardTest {
    @Test
    fun weatherAndNewsOffTopicAreLeftOut() {
        val moved = listOf("I just moved to Cologne, what do I do")
        assertFalse(ToolGuard.fits("weather", moved))
        assertFalse(ToolGuard.fits("news", moved))
        assertTrue(ToolGuard.fits("wikipedia", moved))
        assertTrue(ToolGuard.fits("web_search", moved))
        assertFalse(ToolGuard.fits("weather", listOf("What can I do in Hamburg this weekend?")))
        assertFalse(ToolGuard.fits("news", listOf("I just moved to Bristol, any tips?")))
    }

    @Test
    fun ownKnowledgeAsksNeedNoLookup() {
        assertFalse(ToolGuard.fits("web_search", listOf("Give me 3 vocab words to learn for today")))
        assertFalse(ToolGuard.fits("wikipedia", listOf("Translate “good morning” into Spanish")))
        assertFalse(ToolGuard.fits("web_search", listOf("tell me a joke")))
        assertTrue(ToolGuard.fits("web_search", listOf("Search the internet for Spanish word apps")))
        assertTrue(ToolGuard.fits("calculate", listOf("Give me 3 vocab words to learn for today")))
        assertFalse(ToolGuard.hint(listOf("web_search")).contains("use web_search"))
        assertTrue(ToolGuard.hint(listOf("weather")).contains("use web_search"))
    }

    @Test
    fun askedForWeatherOrNews() {
        assertTrue(ToolGuard.fits("weather", listOf("What will the weather be tomorrow in Cologne?")))
        assertTrue(ToolGuard.fits("weather", listOf("do I need an umbrella today")))
        assertTrue(ToolGuard.fits("weather", listOf("Do I need a jacket today?")))
        assertTrue(ToolGuard.fits("news", listOf("What's new?")))
        assertTrue(ToolGuard.fits("news", listOf("today's headlines please")))
        assertTrue(ToolGuard.fits("news", listOf("what's the latest news")))
    }

    @Test
    fun aShortFollowUpKeepsTheTopic() {
        assertTrue(ToolGuard.fits("weather", listOf("What is the weather in Cologne?", "and tomorrow?")))
        assertTrue(ToolGuard.fits("weather", listOf("weather in Leeds", "and in York?")))
        assertFalse(
            ToolGuard.fits(
                "weather",
                listOf("What is the weather in Cologne?", "Now explain photosynthesis to me in detail"),
            ),
        )
    }

    @Test
    fun aWebSearchForTheWeatherCountsAsWeather() {
        val moved = listOf("I just moved to Bristol, any tips?")
        assertFalse(ToolGuard.fits("web_search", moved, "Bristol weather November 4 2026"))
        assertTrue(ToolGuard.fits("web_search", moved, "things to do in Bristol"))
        assertTrue(
            ToolGuard.fits("web_search", listOf("Will it rain in Cologne tomorrow?"), "Cologne weather tomorrow"),
        )
    }

    @Test
    fun plainWeatherAndNewsQuestionsGetANudge() {
        assertEquals("weather", ToolGuard.asked("I just moved to Cologne. Do I need a jacket today?"))
        assertEquals("weather", ToolGuard.asked("what will the weather be tomorrow?"))
        assertEquals("news", ToolGuard.asked("What's new?"))
        assertEquals("news", ToolGuard.asked("any news today?"))
        assertNull(ToolGuard.asked("I just moved to Cologne, what do I do"))
        assertNull(ToolGuard.asked("I like warm food"))
        assertTrue(ToolGuard.nudge("weather").contains("call weather"))
        assertTrue(ToolGuard.nudge("news").contains("call news"))
    }

    @Test
    fun noMessageMeansNoGuard() {
        assertTrue(ToolGuard.fits("weather", emptyList()))
        assertTrue(ToolGuard.fits("calculate", listOf("hello")))
    }

    @Test
    fun theHintNamesTheTools() {
        val hint = ToolGuard.hint(listOf("weather", "news", "weather"))
        assertTrue(hint.startsWith("The question does not need weather, news."))
        assertTrue(ToolGuard.hint(listOf("news")).startsWith("The question does not need news."))
    }
}
