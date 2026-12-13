package app.couch.launcher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.domain.LibraryBuilder
import app.couch.launcher.domain.PlayedLabel
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.Shelf

private val RecentHeight = 212.dp
private val ShelfHeight = 176.dp

private class RowRequest(val row: Int)

@Composable
fun HomeScreen(
    entries: List<LibraryEntry>,
    art: ArtRepository,
    focusedId: String?,
    onFocus: (String) -> Unit,
    onOpen: (LibraryEntry) -> Unit,
) {
    val strings = LocalStrings.current
    val recent = remember(entries) { LibraryBuilder.homeRow(entries) }
    val shelves = remember(entries) { LibraryBuilder.homeShelves(entries).filterNot { it.title == "Recent games" } }
    val focusedEntry = entries.firstOrNull { it.id == focusedId } ?: recent.firstOrNull()
    val backdropArt = focusedEntry?.let { rememberArt(it, art) }
    val firstFocus = remember { FocusRequester() }
    var focusedOnce by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val inputMode = LocalInputModeManager.current
    var rowRequest by remember { mutableStateOf<RowRequest?>(null) }
    val alignRow: (Int) -> Unit = { row -> if (inputMode.inputMode == InputMode.Keyboard) rowRequest = RowRequest(row) }
    val shelfBase = if (recent.isNotEmpty()) 3 else 0
    LaunchedEffect(listState) {
        snapshotFlow { rowRequest }.collectLatest { request ->
            val row = request?.row ?: return@collectLatest
            withFrameNanos { }
            listState.animateScrollToItem(row)
        }
    }

    Box(Modifier.fillMaxSize()) {
        GameBackdrop(backdropArt, 420.dp)
        LazyColumn(
            Modifier.fillMaxSize().testTag("home"),
            state = listState,
            contentPadding = PaddingValues(top = 72.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (recent.isNotEmpty()) {
                item("recent") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 40.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        itemsIndexed(recent, key = { _, e -> e.id }) { i, e ->
                            val a = rememberArt(e, art)
                            val m = Modifier
                                .then(if (i == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                .focusCard(onFocused = { alignRow(0); onFocus(e.id) }) { onOpen(e) }
                            if (i == 0) LandscapeCover(e, a, m.size(width = RecentHeight * 16f / 9f, height = RecentHeight))
                            else PortraitCover(e, a, m.size(width = RecentHeight * 2f / 3f, height = RecentHeight))
                        }
                    }
                }
                item("focused-title") {
                    Column(Modifier.padding(horizontal = 44.dp)) {
                        Text(focusedEntry?.title.orEmpty(), style = CouchType.Title, maxLines = 1)
                        Text(subtitle(focusedEntry, strings), style = CouchType.Body)
                    }
                }
                item("gap") { Spacer(Modifier.height(18.dp)) }
            }
            shelves.forEachIndexed { i, shelf ->
                // Without a home row, the first shelf takes the initial focus.
                val requester = if (recent.isEmpty() && i == 0) firstFocus else null
                item(shelf.title) { ShelfRow(shelf, art, { alignRow(shelfBase + i); onFocus(it) }, onOpen, requester) }
            }
        }
    }
    LaunchedEffect(entries.isNotEmpty()) {
        if (entries.isNotEmpty() && !focusedOnce) {
            // Lazy rows compose a frame later; retry briefly until the first card exists.
            repeat(10) {
                if (runCatching { firstFocus.requestFocus() }.isSuccess) { focusedOnce = true; return@LaunchedEffect }
                kotlinx.coroutines.delay(50)
            }
        }
    }
}

@Composable
private fun ShelfRow(
    shelf: Shelf,
    art: ArtRepository,
    onFocus: (String) -> Unit,
    onOpen: (LibraryEntry) -> Unit,
    firstFocus: FocusRequester? = null,
) {
    val strings = LocalStrings.current
    Column {
        Text(strings.shelf(shelf.title), style = CouchType.Section, modifier = Modifier.padding(start = 44.dp, top = 10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 40.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(shelf.entries, key = { _, e -> shelf.title + e.id }) { i, e ->
                PortraitCover(
                    e, rememberArt(e, art),
                    Modifier.then(if (i == 0 && firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier)
                        .focusCard(onFocused = { onFocus(e.id) }) { onOpen(e) }
                        .size(width = ShelfHeight * 2f / 3f, height = ShelfHeight),
                )
            }
        }
    }
}

fun subtitle(entry: LibraryEntry?, strings: Strings): String = when {
    entry == null -> ""
    entry.lastPlayed > 0 -> strings.lastPlayed(PlayedLabel.of(entry.lastPlayed, System.currentTimeMillis(), strings.language).orEmpty())
    else -> kindLabel(entry, strings)
}

fun kindLabel(entry: LibraryEntry, strings: Strings): String = strings.kind(entry)
