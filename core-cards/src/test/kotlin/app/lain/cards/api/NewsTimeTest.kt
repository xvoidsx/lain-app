package app.lain.cards.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

/** T-072: the short time on the NewsCard. */
class NewsTimeTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private val now = Instant.parse("2026-11-04T16:30:00Z").toEpochMilli()

    @Test fun todayShowsTheClock() {
        val at = Instant.parse("2026-11-04T08:05:00Z").toEpochMilli()
        assertEquals("09:05", NewsTime.label(at, now, zone))
    }

    @Test fun earlierDaysShowTheDate() {
        val at = Instant.parse("2026-11-02T08:05:00Z").toEpochMilli()
        // English only: the date is always "2 Nov", whatever the phone's language
        assertEquals("2 Nov", NewsTime.label(at, now, zone))
    }

    @Test fun noDateNoLabel() {
        assertNull(NewsTime.label(null, now, zone))
    }
}
