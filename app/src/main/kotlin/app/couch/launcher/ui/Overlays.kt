package app.couch.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import app.couch.launcher.BuildConfig
import app.couch.launcher.data.SystemStatus

/** Dims the shell and closes the overlay on a tap outside the panel. */
@Composable
private fun BoxScope.Scrim(visible: Boolean, onDismiss: () -> Unit) {
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.matchParentSize()) {
        Box(
            Modifier.fillMaxSize().background(Couch.Scrim)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        )
    }
}

/** Keeps D-pad focus inside a panel, as the console shell does. */
private fun Modifier.trapFocus() = this.focusProperties { onExit = { cancelFocusChange() } }.focusGroup()

data class MenuItem(val icon: ImageVector, val label: String, val onClick: () -> Unit)

@Composable
fun BoxScope.MainMenu(visible: Boolean, items: List<MenuItem>, onDismiss: () -> Unit) {
    Scrim(visible, onDismiss)
    val first = remember { FocusRequester() }
    AnimatedVisibility(
        visible,
        enter = slideInHorizontally { -it },
        exit = slideOutHorizontally { -it },
        modifier = Modifier.align(Alignment.CenterStart),
    ) {
        var panelHasFocus by remember { mutableStateOf(false) }
        Column(
            Modifier.fillMaxHeight().width(320.dp).background(Couch.Panel).padding(vertical = 30.dp).onFocusChanged { panelHasFocus = it.hasFocus }.trapFocus().testTag("main-menu"),
        ) {
            Text("BETTER COUCH", style = CouchType.Caps.copy(color = Couch.Accent), modifier = Modifier.padding(start = 30.dp, bottom = 22.dp))
            items.forEachIndexed { i, item ->
                MenuRow(item, if (i == 0) Modifier.focusRequester(first) else Modifier)
            }
        }
        LaunchedEffect(Unit) { requestFocusUntilFocused(first) { panelHasFocus } }
    }
}

/**
 * [FocusRequester.requestFocus] can "succeed" (no exception) while the panel is still sliding in
 * and yet focus ends up staying on the screen behind it. So instead of stopping at the first
 * call that doesn't throw, keep trying until [hasFocus] confirms the panel really got focus.
 */
private suspend fun requestFocusUntilFocused(requester: FocusRequester, hasFocus: () -> Boolean) {
    kotlinx.coroutines.delay(60)
    repeat(30) {
        if (hasFocus()) return
        runCatching { requester.requestFocus() }
        kotlinx.coroutines.delay(50)
    }
}

@Composable
private fun MenuRow(item: MenuItem, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp)
            .background(if (focused) Couch.Highlight else Color.Transparent, RoundedCornerShape(3.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (focused) Couch.OnHighlight else Couch.Text
        Icon(item.icon, null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(18.dp))
        Text(item.label, style = CouchType.Label.copy(fontSize = CouchType.Section.fontSize, color = tint))
    }
}

data class QuickActions(
    val wifi: () -> Unit,
    val bluetooth: () -> Unit,
    val display: () -> Unit,
    val settings: () -> Unit,
    val allowBrightness: () -> Unit,
)

private enum class QaTab(val icon: ImageVector, val title: String) {
    QUICK(Icons.Rounded.Tune, "QUICK SETTINGS"),
    ABOUT(Icons.Rounded.Info, "BUTTONS & ABOUT"),
}

@Composable
fun BoxScope.QuickAccess(visible: Boolean, system: SystemStatus, actions: QuickActions, onDismiss: () -> Unit) {
    Scrim(visible, onDismiss)
    AnimatedVisibility(
        visible,
        enter = slideInHorizontally { it },
        exit = slideOutHorizontally { it },
        modifier = Modifier.align(Alignment.CenterEnd),
    ) {
        var tab by remember { mutableStateOf(QaTab.QUICK) }
        val firstRail = remember { FocusRequester() }
        var panelHasFocus by remember { mutableStateOf(false) }
        Row(Modifier.fillMaxHeight().width(460.dp).onFocusChanged { panelHasFocus = it.hasFocus }.trapFocus().testTag("quick-access")) {
            Column(
                Modifier.fillMaxHeight().width(64.dp).background(Couch.Rail).padding(top = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QaTab.entries.forEachIndexed { i, t -> RailButton(t.icon, t == tab, if (i == 0) Modifier.focusRequester(firstRail) else Modifier) { tab = t } }
            }
            Column(
                Modifier.fillMaxSize().background(Couch.Panel).verticalScroll(rememberScrollState()).padding(22.dp),
            ) {
                Text(tab.title, style = CouchType.Caps)
                Spacer(Modifier.height(16.dp))
                when (tab) {
                    QaTab.QUICK -> QuickSettings(system, actions)
                    QaTab.ABOUT -> About()
                }
            }
        }
        LaunchedEffect(Unit) { requestFocusUntilFocused(firstRail) { panelHasFocus } }
    }
}

@Composable
private fun RailButton(icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        modifier.size(46.dp)
            .background(
                when {
                    focused -> Couch.Highlight
                    selected -> Couch.AccentDeep
                    else -> Color.Transparent
                },
                RoundedCornerShape(4.dp),
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (focused) Couch.OnHighlight else Couch.Text, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun QuickSettings(system: SystemStatus, actions: QuickActions) {
    val wifi by remember { system.wifiConnected }.collectAsState(false)
    val battery by remember { system.battery }.collectAsState(null)
    // Observed, not snapshotted: reflects changes made outside the launcher (hardware keys, a
    // key mapper, another app) while the panel is open, not just changes made from here.
    val brightness by remember { system.brightnessChanges }.collectAsState(system.brightness())
    val volume by remember { system.volumeChanges }.collectAsState(system.volume())

    SettingRow(Icons.Rounded.Wifi, "Wi-Fi", if (wifi) "Connected" else "Not connected", actions.wifi)
    SettingRow(Icons.Rounded.Bluetooth, "Bluetooth", "Pair and connect devices", actions.bluetooth)
    Spacer(Modifier.height(10.dp))
    SliderRow(Icons.Rounded.BrightnessMedium, "Brightness", brightness, enabled = system.canWriteSettings(), onChange = system::setBrightness)
    if (!system.canWriteSettings()) SettingRow(Icons.Rounded.BrightnessMedium, "Allow brightness control", "Grant \"Modify system settings\"", actions.allowBrightness)
    SliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volume, enabled = true, onChange = system::setVolume)
    Spacer(Modifier.height(10.dp))
    battery?.let { SettingRow(Icons.Rounded.BatteryStd, "Battery", "${it.percent}%" + if (it.charging) " · Charging" else "", null) }
    SettingRow(Icons.Rounded.DisplaySettings, "Display", "Resolution, refresh rate, dark mode", actions.display)
    SettingRow(Icons.Rounded.Settings, "All settings", "Open Android settings", actions.settings)
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, detail: String, onClick: (() -> Unit)?) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val m = if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick) else Modifier
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .background(if (focused) Couch.PanelRaised else Color.Transparent, RoundedCornerShape(4.dp))
            .then(if (focused) Modifier.background(Color.Transparent) else Modifier)
            .then(m).padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (focused) Couch.Accent else Couch.Text, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = CouchType.Label)
            Text(detail, style = CouchType.Body)
        }
    }
}

/** How much one D-pad press changes a slider's value while it's armed for editing. */
private const val SliderStep = 0.05f

@Composable
private fun SliderRow(icon: ImageVector, title: String, value: Float, enabled: Boolean, onChange: (Float) -> Unit) {
    // Focused but not "editing" is just a selectable row, same as any other setting: the D-pad
    // still moves between rows. Pressing A/Enter arms it; only then do Left/Right change the
    // value, and A/Enter or B disarm it again without leaving the panel.
    var editing by remember { mutableStateOf(false) }
    // Tracks whether the confirm key is already held, so the OS's key-repeat (which resends
    // KeyDown with no KeyUp in between) can't toggle `editing` back and forth while held.
    var confirmHeld by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    BackHandler(enabled = editing) { editing = false }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp)
            .background(
                when {
                    editing -> Couch.Highlight
                    focused -> Couch.PanelRaised
                    else -> Color.Transparent
                },
                RoundedCornerShape(4.dp),
            )
            .focusable(enabled = enabled, interactionSource = interaction)
            .onFocusChanged { if (!it.isFocused) { editing = false; confirmHeld = false } }
            .onKeyEvent { event ->
                val isConfirm = event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.ButtonA
                when {
                    isConfirm && event.type == KeyEventType.KeyUp -> { confirmHeld = false; true }
                    isConfirm && event.type == KeyEventType.KeyDown -> {
                        if (!confirmHeld) { confirmHeld = true; editing = !editing }
                        true
                    }
                    event.type != KeyEventType.KeyDown -> false
                    editing && event.key == Key.DirectionLeft -> { onChange((value - SliderStep).coerceIn(0f, 1f)); true }
                    editing && event.key == Key.DirectionRight -> { onChange((value + SliderStep).coerceIn(0f, 1f)); true }
                    // Swallow Up/Down while armed so a stray press can't bump focus mid-edit.
                    editing && (event.key == Key.DirectionUp || event.key == Key.DirectionDown) -> true
                    else -> false
                }
            }
            .padding(horizontal = 18.dp, vertical = 11.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Couch.Text, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Text(title, style = CouchType.Label)
        }
        Slider(
            // The slider visual stays, but it's no longer its own focus target: the Column
            // above is the one focusable/keyable node for this row, so D-pad input can never
            // be "grabbed" by the slider itself the moment it comes into view.
            value = value, onValueChange = onChange, enabled = enabled,
            modifier = Modifier.focusProperties { canFocus = false },
            colors = SliderDefaults.colors(
                thumbColor = if (editing) Couch.Accent else Color.White,
                activeTrackColor = Couch.Accent,
                inactiveTrackColor = Couch.PanelRaised,
            ),
        )
    }
}

@Composable
private fun About() {
    val rows = listOf(
        "A" to "Select / open",
        "B" to "Back, close menus",
        "X" to "Game details",
        "Y" to "Add to / remove from favorites",
        "L1 R1" to "Switch library tabs",
        "START" to "Main menu",
        "SELECT" to "Quick access",
    )
    rows.forEach { (button, action) ->
        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(76.dp)) { if (button.length == 1) ButtonGlyph(button) else PillGlyph(button) }
            Text(action, style = CouchType.Body)
        }
    }
    Spacer(Modifier.height(18.dp))
    Text("Better Couch ${BuildConfig.VERSION_NAME}", style = CouchType.Label)
    Text("Games added with \"Add to home screen\" in GameNative, GameHub or emulators appear in your library.", style = CouchType.Body)
}
