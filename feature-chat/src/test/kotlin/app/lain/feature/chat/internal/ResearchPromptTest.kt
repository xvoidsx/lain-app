package app.lain.feature.chat.internal

import app.lain.llm.internal.AnswerMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-275: the research lines ask for a direct answer with backed facts, no talk about sources. */
class ResearchPromptTest {
    @Test
    fun finalAndThoroughLinesAskForADirectAnswerWithoutMetaTalk() {
        val final = ChatEngine.finalHint()
        val thorough = ChatEngine.researchHint(AnswerMode.THOROUGH).orEmpty()
        assertTrue(final.contains("[1]"))
        assertTrue(final.contains("directly"))
        listOf("point out contradictions", "say when sources")
            .forEach { assertFalse(it, final.contains(it) || thorough.contains(it)) }
    }
}
