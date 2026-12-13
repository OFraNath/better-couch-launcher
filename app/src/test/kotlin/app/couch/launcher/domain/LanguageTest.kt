package app.couch.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageTest {
    @Test fun englishIsTheDefault() = assertEquals(Language.EN, Language.Default)
    @Test fun missingOrUnknownTagFallsBackToDefault() {
        assertEquals(Language.EN, Language.fromTag(null))
        assertEquals(Language.EN, Language.fromTag("xx"))
    }
    @Test fun tagsRoundTrip() = Language.entries.forEach { assertEquals(it, Language.fromTag(it.tag)) }
    @Test fun nextCyclesBetweenLanguages() {
        assertEquals(Language.EN, Language.PT_BR.next())
        assertEquals(Language.PT_BR, Language.EN.next())
    }
}
