package app.couch.launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.couch.launcher.data.Art
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.domain.CoverColors
import app.couch.launcher.model.LibraryEntry

@Composable
fun rememberArt(entry: LibraryEntry, repo: ArtRepository): Art? {
    val art by produceState(repo.cached(entry.id), entry.id) { value = repo.load(entry) }
    return art
}

fun Art?.baseColor(): Color = Color(this?.color ?: CoverColors.DEFAULT)

private val titleShadow = Shadow(Color(0xCC000000), blurRadius = 8f)

/** Tall 2:3 capsule, like a boxed game on a shelf. */
@Composable
fun PortraitCover(entry: LibraryEntry, art: Art?, modifier: Modifier = Modifier) {
    val base = art.baseColor()
    Box(
        modifier.background(
            Brush.verticalGradient(
                listOf(base.copy(alpha = 1f), Color(CoverColors.darken(art?.color ?: CoverColors.DEFAULT, 0.28f))),
            ),
        ),
    ) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0x33FFFFFF), Color.Transparent))))
        art?.icon?.let {
            Image(
                it, contentDescription = null,
                modifier = Modifier.align(Alignment.Center).padding(bottom = 26.dp).fillMaxWidth(0.58f),
                contentScale = ContentScale.Fit,
            )
        }
        CoverTitle(entry.title, Modifier.align(Alignment.BottomStart))
    }
}

/** Wide 16:9 capsule: an app's TV banner when it has one, else colour + icon. */
@Composable
fun LandscapeCover(entry: LibraryEntry, art: Art?, modifier: Modifier = Modifier) {
    val base = art.baseColor()
    Box(modifier.background(Brush.horizontalGradient(listOf(base, Color(CoverColors.darken(art?.color ?: CoverColors.DEFAULT, 0.3f)))))) {
        val banner = art?.banner
        if (banner != null) {
            Image(banner, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            art?.icon?.let {
                Image(it, null, Modifier.align(Alignment.CenterEnd).padding(end = 28.dp).size(128.dp), contentScale = ContentScale.Fit)
            }
            CoverTitle(entry.title, Modifier.align(Alignment.BottomStart).fillMaxWidth(0.62f), big = true)
        }
    }
}

@Composable
private fun CoverTitle(title: String, modifier: Modifier, big: Boolean = false) {
    Text(
        title,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        style = (if (big) CouchType.Section.copy(fontSize = CouchType.Title.fontSize * 0.8f) else CouchType.Label)
            .copy(shadow = titleShadow),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Backdrop behind Home and game pages: the focused game's colour washing down into the shell. */
@Composable
fun BoxScope.GameBackdrop(art: Art?, height: Dp) {
    val base = art.baseColor()
    Box(Modifier.fillMaxWidth().height(height).background(Brush.verticalGradient(listOf(base.copy(alpha = 0.85f), Couch.Background))))
    val banner = art?.banner
    val icon = art?.icon
    if (banner != null) {
        Image(banner, null, Modifier.fillMaxWidth().height(height), contentScale = ContentScale.Crop, alpha = 0.55f)
        Box(Modifier.fillMaxWidth().height(height).background(Brush.verticalGradient(listOf(Color.Transparent, Couch.Background))))
    } else if (icon != null) {
        Image(icon, null, Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 70.dp).size(height * 0.62f), alpha = 0.2f)
    }
}
