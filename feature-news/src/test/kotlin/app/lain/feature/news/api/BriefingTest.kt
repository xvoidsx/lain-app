package app.lain.feature.news.api

import app.lain.tools.internal.news.NewsItem
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** T-079: picking the day's stories, the once-a-day cache, "Make again" and the brain's sentences. */
class BriefingTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private var now = Instant.parse("2026-11-04T17:00:00Z").toEpochMilli()

    private fun item(
        feed: String,
        title: String,
        hoursAgo: Double,
        teaser: String = "",
    ) = NewsItem(
        feedId = feed,
        source = feed,
        title = title,
        link = "https://example.org/$feed/${title.hashCode()}",
        guid = "$feed/$title",
        published = now - (hoursAgo * HOUR).toLong(),
        fetchedAt = now,
        summary = teaser,
    )

    private val items =
        listOf(
            item("bbc", "Democrats win US midterm elections", 2.0, "Trump loses control of Congress."),
            item("guardian", "Democrats win the US midterms", 3.0, "Trump loses the House."),
            item("npr", "US midterms: Democrats take Congress", 4.0, "A defeat for the president."),
            item("dw_en", "US midterms: Democrats win Congress", 1.0, "The Democrats take the majority."),
            item("aje", "Ford workers strike at the plant", 5.0, "The workers stop work."),
            item("democracynow", "Ford strike: workers stop work", 6.0, "The union demands more protection."),
            item("guardian", "Heatwave records tumble in southern Europe", 7.0, "Scientists see the climate crisis."),
            item("bbc", "Rail fares rise in long-distance travel", 8.0, "Tickets get more expensive in December."),
            item("npr", "New rules for e-scooters in cities", 9.0, "Cities may set zones."),
            item("jacobin", "NASA delays moon mission again", 10.0, "The launch moves to next year."),
            item("fullfact", "Floods hit Pakistan after monsoon rain", 30.0, "Old news from yesterday."),
        )

    @Test fun storiesReportedByManySourcesComeFirst() {
        val stories = BriefingPicker.stories(items, now)
        assertTrue(stories.size in BriefingPicker.MIN_POINTS..BriefingPicker.MAX_POINTS)
        val first = stories.first()
        assertTrue(first.sources.size >= 2)
        assertTrue(first.lead.title.contains("midterm"))
        // the Ford strike from Al Jazeera and Democracy Now! is one story with two sources
        val ford = stories.first { "Ford" in it.lead.title }
        assertEquals(setOf("aje", "democracynow"), ford.sources.toSet())
        // older than 24 hours is left out when there is enough news of today
        assertTrue(stories.none { it.lead.feedId == "fullfact" })
    }

    @Test fun firstSentenceOrHeadline() {
        val a = item("x", "Title", 1.0, "First sentence. Second sentence.")
        assertEquals("First sentence.", BriefingPicker.firstSentence(a))
        assertEquals("Title", BriefingPicker.firstSentence(item("x", "Title", 1.0)))
    }

    @Test fun madeOnceADayAndKept() =
        runTest {
            var calls = 0
            val maker =
                BriefingMaker(
                    MemoryBriefingStore(),
                    brain =
                        BrainCall { _, user ->
                            calls++
                            user.lines().mapIndexed { i, _ -> "${i + 1}. Sentence ${i + 1}" }.joinToString("\n")
                        },
                    clock = { now },
                    zone = { zone },
                )
            val first = maker.today(items)
            assertNotNull(first)
            assertTrue(first!!.byBrain)
            assertEquals("2026-11-04", first.day)
            assertEquals("Sentence 1", first.points.first().text)
            assertTrue(first.points.all { it.sources.isNotEmpty() })
            // later the same day: the kept one, no new brain call
            now += 3 * HOUR
            assertSame(first, maker.today(items))
            assertEquals(1, calls)
            // "Make again"
            val again = maker.today(items, force = true)
            assertEquals(2, calls)
            assertTrue(again!!.createdAt > first.createdAt)
            // the next day: a new one
            now += 24 * HOUR
            val tomorrow = maker.today(items.map { it.copy(published = now - HOUR) })
            assertEquals("2026-11-05", tomorrow!!.day)
            assertEquals(3, calls)
        }

    @Test fun stepsAreReportedReadingThenSummingUp() =
        runTest {
            // T-265: the card shows "Reading articles", then "Summing up" (only with a brain)
            val steps = mutableListOf<BriefingStep>()
            val brain = BrainCall { _, user -> user.lines().mapIndexed { i, _ -> "${i + 1}. S" }.joinToString("\n") }
            BriefingMaker(MemoryBriefingStore(), brain = brain, clock = { now }, zone = { zone })
                .today(items, onStep = { steps += it })
            assertEquals(listOf(BriefingStep.READING, BriefingStep.SUMMING_UP), steps)
            steps.clear()
            BriefingMaker(MemoryBriefingStore(), brain = null, clock = { now }, zone = { zone })
                .today(items, onStep = { steps += it })
            assertEquals(listOf(BriefingStep.READING), steps)
        }

    @Test fun withoutBrainTheStoriesOwnSentencesAreUsed() =
        runTest {
            val maker = BriefingMaker(MemoryBriefingStore(), brain = null, clock = { now }, zone = { zone })
            val b = maker.today(items)!!
            assertFalse(b.byBrain)
            assertTrue(b.points.size >= BriefingPicker.MIN_POINTS)
            val strike = "The workers stop work."
            assertTrue(b.points.any { it.text == strike || it.text.startsWith("The union") })
        }

    @Test fun quickBrainThatIsNotLoadedDoesNotRewriteTodaysBriefing() =
        runTest {
            val store = MemoryBriefingStore()
            val plain = BriefingMaker(store, brain = null, clock = { now }, zone = { zone }).today(items)!!
            val maker =
                BriefingMaker(
                    store,
                    brain =
                        BrainCall {
                            _,
                            _,
                            ->
                            "1. x"
                        },
                    quickBrain = BrainCall { _, _ -> null },
                    clock = { now },
                    zone = { zone },
                )
            assertSame(plain, maker.today(items))
        }

    @Test fun tooFewHeadlinesGiveNoBriefing() =
        runTest {
            val maker = BriefingMaker(MemoryBriefingStore(), clock = { now }, zone = { zone })
            assertNull(maker.today(items.take(1)))
        }

    @Test fun germanItemsAreLeftOutOfTheBriefing() =
        runTest {
            // English only: a German story never makes it into the briefing, even with enough of them
            val german = item("tagesschau", "Streik bei der Bahn", 1.0, "Die Bahn streikt.")
            val maker = BriefingMaker(MemoryBriefingStore(), brain = null, clock = { now }, zone = { zone })
            val b = maker.today(items + german.copy(lang = "de"))!!
            assertTrue(b.points.none { it.title.contains("Streik bei der Bahn") })
        }

    @Test fun numberedLinesOfTheBrain() {
        val raw = "<think>hm</think>\nHere is your briefing:\n1. One\n2) **Two**\n4. Four\n9. too many"
        assertEquals(listOf("One", "Two", null, "Four"), BriefingMaker.numbered(raw, 4))
    }

    @Test fun briefingSurvivesJson() {
        val point = BriefingPoint("Sentence", "Title", listOf("aje", "democracynow"), "https://aje.io/1")
        val b = Briefing("2026-11-04", 5, true, listOf(point))
        assertEquals(b, BriefingJson.decode(BriefingJson.encode(b)))
    }

    @Test fun morningNoteRunsAtSevenTodayOrTomorrow() {
        val early = ZonedDateTime.of(2026, 11, 4, 5, 30, 0, 0, zone)
        assertEquals(90, BriefingDaily.delayUntilNext(early).toMinutes())
        val late = ZonedDateTime.of(2026, 11, 4, 22, 0, 0, 0, zone)
        assertEquals(9 * 60, BriefingDaily.delayUntilNext(late).toMinutes())
    }

    private companion object {
        const val HOUR = 60 * 60 * 1000L
    }
}
