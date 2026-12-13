package app.couch.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry

data class DetailActions(
    val play: () -> Unit,
    val favorite: () -> Unit,
    val hide: () -> Unit,
    val toggleGame: () -> Unit,
    val info: () -> Unit,
    val uninstall: () -> Unit,
)

@Composable
fun DetailScreen(entry: LibraryEntry, art: ArtRepository, actions: DetailActions) {
    val a = rememberArt(entry, art)
    val strings = LocalStrings.current
    val playFocus = remember { FocusRequester() }
    Box(Modifier.fillMaxSize().background(Couch.Background).testTag("detail")) {
        GameBackdrop(a, 470.dp)
        Column(Modifier.align(Alignment.BottomStart).padding(start = 44.dp, bottom = 84.dp)) {
            Text(
                entry.title,
                style = CouchType.Title.copy(fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, shadow = Shadow(Color(0xCC000000), blurRadius = 16f)),
                maxLines = 2,
            )
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    Modifier.focusRequester(playFocus)
                        .focusCard(shape = RoundedCornerShape(4.dp), focusedScale = 1.04f, onClick = actions.play)
                        .background(Couch.play)
                        .padding(horizontal = 30.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (entry.kind == EntryKind.APP) strings.open else strings.play, style = CouchType.Section.copy(fontSize = 19.sp, fontWeight = FontWeight.ExtraBold))
                }
                ActionIcon(if (entry.favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, strings.favorite, actions.favorite)
                ActionIcon(if (entry.hidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, if (entry.hidden) strings.unhide else strings.hide, actions.hide)
                if (entry.kind != EntryKind.SHORTCUT) {
                    ActionIcon(
                        if (entry.kind == EntryKind.APP) Icons.Rounded.SportsEsports else Icons.Rounded.Apps,
                        if (entry.kind == EntryKind.APP) strings.markAsGame else strings.moveToApps,
                        actions.toggleGame,
                    )
                    ActionIcon(Icons.Rounded.Info, strings.appInfo, actions.info)
                    ActionIcon(Icons.Rounded.DeleteOutline, strings.uninstall, actions.uninstall)
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(44.dp)) {
                Stat(strings.lastPlayedCaps, app.couch.launcher.domain.PlayedLabel.of(entry.lastPlayed, System.currentTimeMillis(), strings.language) ?: strings.never)
                Stat(strings.typeCaps, kindLabel(entry, strings))
            }
        }
    }
    LaunchedEffect(entry.id) { runCatching { playFocus.requestFocus() } }
}

@Composable
private fun ActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(52.dp)
            .focusCard(shape = RoundedCornerShape(4.dp), focusedScale = 1.08f, onClick = onClick)
            .background(Couch.PanelRaised),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = Couch.Text, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, style = CouchType.Caps)
        Spacer(Modifier.height(4.dp))
        Text(value, style = CouchType.Label.copy(color = Couch.TextDim))
    }
}
