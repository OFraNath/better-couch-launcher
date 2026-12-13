package app.couch.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.domain.LibraryBuilder
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.LibraryTab
import kotlinx.coroutines.flow.collectLatest

private class ItemRequest(val key: String)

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
    val strings = LocalStrings.current
    val firstFocus = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    val inputMode = LocalInputModeManager.current
    var request by remember { mutableStateOf<ItemRequest?>(null) }
    LaunchedEffect(gridState) {
        snapshotFlow { request }.collectLatest { r ->
            if (r == null) return@collectLatest
            withFrameNanos { }
            val info = gridState.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.key == r.key } ?: return@collectLatest
            val top = info.viewportStartOffset + info.beforeContentPadding
            val bottom = info.viewportEndOffset - info.afterContentPadding
            val delta = when {
                item.offset.y < top -> item.offset.y - top
                item.offset.y + item.size.height > bottom -> item.offset.y + item.size.height - bottom
                else -> 0
            }
            if (delta != 0) gridState.animateScrollBy(delta.toFloat())
        }
    }
    Column(Modifier.fillMaxSize().background(Couch.backdrop).testTag("library")) {
        Spacer(Modifier.height(58.dp))
        TabStrip(tab, onTab)
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.emptyText(tab), style = CouchType.Body)
            }
        } else {
            LazyVerticalGrid(
                state = gridState,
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
                            .focusCard(onFocused = {
                                if (inputMode.inputMode == InputMode.Keyboard) request = ItemRequest(e.id)
                                onFocus(e.id)
                            }) { onOpen(e) },
                    )
                }
            }
        }
    }
    LaunchedEffect(tab, items.isNotEmpty()) { if (items.isNotEmpty()) runCatching { firstFocus.requestFocus() } }
}

@Composable
private fun TabStrip(current: LibraryTab, onTab: (LibraryTab) -> Unit) {
    val strings = LocalStrings.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.touchOnly { onTab(current.previous()) }.padding(8.dp)) { PillGlyph("L1") }
        Spacer(Modifier.width(10.dp))
        LibraryTab.entries.forEach { t ->
            val selected = t == current
            Column(
                Modifier.touchOnly { onTab(t) }.padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    strings.tab(t).uppercase(),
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
        Box(Modifier.touchOnly { onTab(current.next()) }.padding(8.dp)) { PillGlyph("R1") }
    }
}
