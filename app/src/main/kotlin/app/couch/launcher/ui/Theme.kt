package app.couch.launcher.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.couch.launcher.R

/** Console-shell palette: deep blue-black surfaces, one bright blue accent, green for Play. */
object Couch {
    val Background = Color(0xFF0E1116)
    val BackgroundTop = Color(0xFF1B2433)
    val Panel = Color(0xFF1C2028)
    val PanelRaised = Color(0xFF262B35)
    val Rail = Color(0xFF14171D)
    val Divider = Color(0x1FFFFFFF)
    val Text = Color(0xFFFFFFFF)
    val TextDim = Color(0xFFB8BCC2)
    val TextMuted = Color(0xFF7D848F)
    val Accent = Color(0xFF1A9FFF)
    val AccentDeep = Color(0xFF0B6FC2)
    val Highlight = Color(0xFFDCDEE0)
    val OnHighlight = Color(0xFF0E1116)
    val PlayTop = Color(0xFF6FCF2A)
    val PlayBottom = Color(0xFF3E9A1E)
    val Scrim = Color(0xB3000000)

    val play = Brush.verticalGradient(listOf(PlayTop, PlayBottom))
    val backdrop = Brush.verticalGradient(listOf(BackgroundTop, Background))
}

private fun figtree(weight: Int) = Font(
    R.font.figtree,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val CouchFont = FontFamily(figtree(400), figtree(500), figtree(600), figtree(700), figtree(800))

object CouchType {
    val Title = TextStyle(fontFamily = CouchFont, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = Couch.Text)
    val Section = TextStyle(fontFamily = CouchFont, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Couch.Text)
    val Label = TextStyle(fontFamily = CouchFont, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Couch.Text)
    val Body = TextStyle(fontFamily = CouchFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, color = Couch.TextDim)
    val Caps = TextStyle(fontFamily = CouchFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, color = Couch.TextMuted)
    val Status = TextStyle(fontFamily = CouchFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Couch.Text)
}

@Composable
fun CouchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Couch.Accent,
            background = Couch.Background,
            surface = Couch.Panel,
            onPrimary = Color.White,
            onBackground = Couch.Text,
            onSurface = Couch.Text,
        ),
        content = content,
    )
}
