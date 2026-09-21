package app.couch.launcher.domain

import app.couch.launcher.model.EntryKind

/** Encodes maps as string sets for DataStore; the unit separator never appears in ids. */
object PrefsCodec {
    private const val SEP = '\u001F'

    fun encodeHistory(history: Map<String, Long>, cap: Int = 300): Set<String> =
        history.entries.sortedByDescending { it.value }.take(cap).map { "${it.key}$SEP${it.value}" }.toSet()

    fun decodeHistory(raw: Set<String>): Map<String, Long> = raw.mapNotNull { item ->
        val cut = item.lastIndexOf(SEP)
        if (cut <= 0) return@mapNotNull null
        item.substring(cut + 1).toLongOrNull()?.let { item.substring(0, cut) to it }
    }.toMap()

    fun encodeOverrides(overrides: Map<String, EntryKind>): Set<String> =
        overrides.map { "${it.key}$SEP${it.value.name}" }.toSet()

    fun decodeOverrides(raw: Set<String>): Map<String, EntryKind> = raw.mapNotNull { item ->
        val cut = item.lastIndexOf(SEP)
        if (cut <= 0) return@mapNotNull null
        EntryKind.entries.firstOrNull { it.name == item.substring(cut + 1) }?.let { item.substring(0, cut) to it }
    }.toMap()
}
