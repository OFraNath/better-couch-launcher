package app.couch.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.domain.LibraryBuilder
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.LibraryTab

@Composable
fun LibraryScreen(
    entries: List<LibraryEntry>,
    tab: LibraryTab,
    art: ArtRepository,
    onTab: (LibraryTab) -> Unit,
    onFocus: (String) -> Unit,
    onOpen: (LibraryEntry) -> Unit,
) {
    val items = remember(entries, tab) { LibraryBuilder.tab(entries, tab) }
    val firstFocus = remember { FocusRequester() }
    Column(Modifier.fillMaxSize().background(Couch.backdrop).testTag("library")) {
        Spacer(Modifier.height(58.dp))
        TabStrip(tab, onTab)
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(emptyText(tab), style = CouchType.Body)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(140.dp),
                contentPadding = PaddingValues(start = 40.dp, end = 40.dp, top = 18.dp, bottom = 80.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                itemsIndexed(items, key = { _, e -> e.id }) { i, e ->
                    PortraitCover(
                        e, rememberArt(e, art),
                        Modifier.fillMaxWidth().aspectRatio(2f / 3f)
                            .then(if (i == 0) Modifier.focusRequester(firstFocus) else Modifier)
                            .focusCard(onFocused = { onFocus(e.id) }) { onOpen(e) },
                    )
                }
            }
        }
    }
    LaunchedEffect(tab, items.isNotEmpty()) { if (items.isNotEmpty()) runCatching { firstFocus.requestFocus() } }
}

@Composable
private fun TabStrip(current: LibraryTab, onTab: (LibraryTab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.clickable { onTab(current.previous()) }.padding(8.dp)) { PillGlyph("L1") }
        Spacer(Modifier.width(10.dp))
        LibraryTab.entries.forEach { t ->
            val selected = t == current
            Column(
                Modifier.clickable { onTab(t) }.padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    t.label.uppercase(),
                    style = CouchType.Caps.copy(
                        color = if (selected) Couch.Text else Couch.TextMuted,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier.width(if (selected) 28.dp else 0.dp).height(3.dp)
                        .background(Couch.Accent, RoundedCornerShape(2.dp)),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.clickable { onTab(current.next()) }.padding(8.dp)) { PillGlyph("R1") }
    }
}

private fun emptyText(tab: LibraryTab) = when (tab) {
    LibraryTab.GAMES -> "No games yet. Install a game, or use \"Add to home screen\" in GameNative or GameHub."
    LibraryTab.FAVORITES -> "Press Y on any game to add it to your favorites."
    LibraryTab.LAUNCHERS -> "No emulators or game hubs installed."
    LibraryTab.APPS -> "No apps."
    LibraryTab.HIDDEN -> "Nothing hidden."
}
