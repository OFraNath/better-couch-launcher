package app.couch.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayedLabelTest {
    private val now = 10_000_000_000L

    @Test fun neverPlayedHasNoLabel() = assertNull(PlayedLabel.of(0, now))
    @Test fun underAMinuteIsJustNow() = assertEquals("Just now", PlayedLabel.of(now - 30_000, now))
    @Test fun minutes() = assertEquals("5 minutes ago", PlayedLabel.of(now - 5 * 60_000, now))
    @Test fun oneHour() = assertEquals("1 hour ago", PlayedLabel.of(now - 61 * 60_000, now))
    @Test fun days() = assertEquals("3 days ago", PlayedLabel.of(now - 3 * 86_400_000L, now))
    @Test fun yesterday() = assertEquals("Yesterday", PlayedLabel.of(now - 30 * 3_600_000L, now))
}
