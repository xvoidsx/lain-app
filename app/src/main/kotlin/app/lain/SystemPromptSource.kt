package app.lain

import android.content.Context
import app.lain.common.api.HainSettings
import app.lain.llm.internal.MessageLanguage
import app.lain.llm.internal.PromptTemplates
import app.lain.llm.internal.ReplyLanguage
import app.lain.llm.internal.ReplyLanguagePolicy
import app.lain.llm.internal.SystemPromptFiller
import app.lain.llm.internal.SystemPromptVars
import app.lain.memory.internal.SelfFacts
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

/**
 * Fills `assets/prompts/system_full.en.txt` for each turn (see `prompts/README.md`). The prompt is
 * always the English one and ends with the language rule; [turnHint] names the language of the
 * next answer right before it is generated.
 */
class SystemPromptSource(
    private val context: Context,
    private val settings: () -> HainSettings = { HainSettings() },
    /**
     * T-262: kept facts that describe the user in one value ("lives in Mena", "is called Mia"), for
     * "About the user"; the home place also fills "Place". Empty while the memory is off or in a private chat.
     */
    private val profile: () -> List<String> = { emptyList() },
) {
    private val templates = mutableMapOf<ReplyLanguage, String>()
    private val toolTexts = mutableMapOf<ReplyLanguage, PromptTemplates>()

    /** Tool rules, examples and the turn nudge from `assets/prompts/tools.en.txt` (4d, T-184). */
    private fun tools(language: ReplyLanguage): PromptTemplates =
        toolTexts.getOrPut(language) {
            PromptTemplates.parse(
                context.assets
                    .open("prompts/tools.${language.tag}.txt")
                    .bufferedReader()
                    .use { it.readText() },
            )
        }

    private fun template(language: ReplyLanguage): String =
        templates.getOrPut(language) {
            context.assets
                .open("prompts/system_full.${language.tag}.txt")
                .bufferedReader()
                .use { it.readText() }
        }

    private fun deviceLocale(): Locale = context.resources.configuration.locales[0] ?: Locale.getDefault()

    /** System prompt with the time [atMillis] (the chat engine moves it on only every half hour). */
    fun current(atMillis: Long = System.currentTimeMillis()): String {
        val device = deviceLocale()
        val current = settings()
        val profile = profile()
        val language = ReplyLanguagePolicy.promptLanguage(current.answerLanguage, ReplyLanguage.fromLocale(device))
        val locale =
            Locale
                .Builder()
                .setLanguage(language.tag)
                .setRegion(device.country)
                .build()
        val at = ZonedDateTime.ofInstant(Instant.ofEpochMilli(atMillis), ZoneId.systemDefault())
        val vars =
            SystemPromptVars
                .of(at, locale, device.country.ifEmpty { null })
                .copy(
                    city = SelfFacts.homePlace(profile),
                    memorySnippets = profile.joinToString("; ").ifBlank { null },
                    userCustomInstructions = instructions(language, current),
                    languageRule = ReplyLanguagePolicy.rule(language, current.answerLanguage),
                )
        return SystemPromptFiller.fill(template(language), vars)
    }

    /** "Answer in English." for the next answer, in the prompt's own language. */
    fun turnHint(userMessages: List<String>): String {
        val current = settings()
        val device = deviceLocale()
        val prompt = ReplyLanguagePolicy.promptLanguage(current.answerLanguage, ReplyLanguage.fromLocale(device))
        val target =
            ReplyLanguagePolicy.replyLanguage(current.answerLanguage, userMessages, MessageLanguage.fromLocale(device))
        // T-088: the clock lives here, right before the answer, and no longer in the system prompt:
        // so the system prompt and the tool list stay the same all day and stay in the brain's memory
        // (before, every half hour about 630 tokens were read again, ~3.6 s on Oskar's phone).
        val hint = clockLine() + " " + ReplyLanguagePolicy.turnHint(prompt, target)
        // Host test 03.11.: without this nudge right before the answer the brain answered
        // "Wer war Ada Lovelace?" from memory in a long chat; with it, it calls the tool again.
        if (current.offlineMode) return hint
        val nudge = tools(prompt)[PromptTemplates.NUDGE]
        return if (nudge.isBlank()) hint else "$hint $nudge"
    }

    /** "Time: 21:07." in the prompt's language. */
    private fun clockLine(): String {
        val time =
            java.time.LocalTime
                .now()
                .format(
                    java.time.format.DateTimeFormatter
                        .ofPattern("HH:mm"),
                )
        return "Time: $time."
    }

    private fun instructions(
        language: ReplyLanguage,
        current: HainSettings,
    ): String =
        buildList {
            add(tools(language).toolRules(current.offlineMode))
            if (current.aboutMe.isNotBlank()) {
                add("The user about themselves: " + current.aboutMe.trim())
            }
            if (current.style.isNotBlank()) {
                add("How the user wants answers: " + current.style.trim())
            }
        }.joinToString("\n")
}
