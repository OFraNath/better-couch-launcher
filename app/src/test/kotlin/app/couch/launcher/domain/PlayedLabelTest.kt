package app.couch.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayedLabelTest {
    private val now = 10_000_000_000L
    private val en = Language.EN
    private val pt = Language.PT_BR

    @Test fun neverPlayedHasNoLabel() = assertNull(PlayedLabel.of(0, now, en))
    @Test fun underAMinuteIsJustNow() = assertEquals("Just now", PlayedLabel.of(now - 30_000, now, en))
    @Test fun minutes() = assertEquals("5 minutes ago", PlayedLabel.of(now - 5 * 60_000, now, en))
    @Test fun oneHour() = assertEquals("1 hour ago", PlayedLabel.of(now - 61 * 60_000, now, en))
    @Test fun days() = assertEquals("3 days ago", PlayedLabel.of(now - 3 * 86_400_000L, now, en))
    @Test fun yesterday() = assertEquals("Yesterday", PlayedLabel.of(now - 30 * 3_600_000L, now, en))

    @Test fun englishIsTheDefault() = assertEquals("Just now", PlayedLabel.of(now - 30_000, now))
    @Test fun portugueseNeverPlayedHasNoLabel() = assertNull(PlayedLabel.of(0, now, pt))
    @Test fun portugueseMinutes() = assertEquals("Há 5 minutos", PlayedLabel.of(now - 5 * 60_000, now, pt))
    @Test fun portugueseOneHour() = assertEquals("Há 1 hora", PlayedLabel.of(now - 61 * 60_000, now, pt))
    @Test fun portugueseDays() = assertEquals("Há 3 dias", PlayedLabel.of(now - 3 * 86_400_000L, now, pt))
    @Test fun portugueseYesterday() = assertEquals("Ontem", PlayedLabel.of(now - 30 * 3_600_000L, now, pt))
}
