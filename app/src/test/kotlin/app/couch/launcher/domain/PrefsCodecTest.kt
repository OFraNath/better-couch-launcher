package app.couch.launcher.domain

import app.couch.launcher.model.EntryKind
import org.junit.Assert.assertEquals
import org.junit.Test

class PrefsCodecTest {
    @Test fun historyRoundTrip() {
        val history = mapOf("app:a/b" to 10L, "sc:c/d|e" to 20L)
        assertEquals(history, PrefsCodec.decodeHistory(PrefsCodec.encodeHistory(history)))
    }

    @Test fun historyKeepsNewestWhenCapped() {
        val history = (1L..5L).associate { "id$it" to it }
        assertEquals(setOf("id4", "id5"), PrefsCodec.decodeHistory(PrefsCodec.encodeHistory(history, cap = 2)).keys)
    }

    @Test fun malformedHistoryItemsAreSkipped() =
        assertEquals(mapOf("ok" to 5L), PrefsCodec.decodeHistory(setOf("ok\u001F5", "broken", "x\u001Fnope")))

    @Test fun overridesRoundTripAndSkipUnknownKinds() {
        val overrides = mapOf("org.a" to EntryKind.GAME, "org.b" to EntryKind.APP)
        assertEquals(overrides, PrefsCodec.decodeOverrides(PrefsCodec.encodeOverrides(overrides)))
        assertEquals(emptyMap<String, EntryKind>(), PrefsCodec.decodeOverrides(setOf("org.c\u001FWHAT")))
    }
}
