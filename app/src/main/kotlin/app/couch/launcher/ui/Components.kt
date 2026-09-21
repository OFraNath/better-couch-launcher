package app.couch.launcher.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The shell's focus treatment: a springy lift, a white outline and a soft glow, the same
 * whether focus arrived from the D-pad or a tap.
 */
@Composable
fun Modifier.focusCard(
    shape: Shape = RoundedCornerShape(6.dp),
    focusedScale: Float = 1.06f,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) focusedScale else 1f, spring(dampingRatio = 0.7f, stiffness = 500f), label = "scale")
    val border by animateColorAsState(if (focused) Color.White else Color.Transparent, label = "border")
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .shadow(if (focused) 18.dp else 0.dp, shape, ambientColor = Couch.Accent, spotColor = Couch.Accent)
        .border(2.5.dp, border, shape)
        .clip(shape)
        .onFocusChanged { if (it.isFocused) onFocused() }
        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
}

/** A round controller-button glyph such as Ⓐ or Ⓑ. */
@Composable
fun ButtonGlyph(label: String, size: Dp = 22.dp) {
    Box(
        Modifier.size(size).background(Color(0xFF3A3F48), CircleShape).border(1.dp, Color(0x55FFFFFF), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = CouchType.Status.copy(fontSize = (size.value * 0.5f).sp, fontWeight = FontWeight.Bold))
    }
}

/** A pill glyph for shoulder and system buttons (L1, R1, ☰, ⋯). */
@Composable
fun PillGlyph(label: String) {
    Box(
        Modifier.background(Color(0xFF3A3F48), RoundedCornerShape(5.dp))
            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(5.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = CouchType.Status.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
fun Hint(glyph: @Composable () -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        glyph()
        Spacer(Modifier.width(7.dp))
        Text(label, style = CouchType.Status.copy(fontWeight = FontWeight.Medium))
    }
}

/** Tappable, but skipped by D-pad navigation: shoulder buttons and hints already cover these. */
@Composable
fun Modifier.touchOnly(onClick: () -> Unit): Modifier = this
    .focusProperties { canFocus = false }
    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
