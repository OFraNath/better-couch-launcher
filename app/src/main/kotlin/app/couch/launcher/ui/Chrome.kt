package app.couch.launcher.ui

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Battery2Bar
import androidx.compose.material.icons.rounded.Battery4Bar
import androidx.compose.material.icons.rounded.Battery6Bar
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.couch.launcher.data.Battery
import app.couch.launcher.data.SystemStatus
import java.util.Date

@Composable
fun StatusCluster(system: SystemStatus, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val now by remember { system.clock }.collectAsState(System.currentTimeMillis())
    val battery by remember { system.battery }.collectAsState(null)
    val wifi by remember { system.wifiConnected }.collectAsState(false)
    val timeFormat = remember { DateFormat.getTimeFormat(context) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(if (wifi) Icons.Rounded.Wifi else Icons.Rounded.WifiOff, "Wi-Fi", tint = Couch.Text, modifier = Modifier.size(20.dp))
        battery?.let { BatteryIndicator(it) }
        Text(timeFormat.format(Date(now)), style = CouchType.Status)
    }
}

@Composable
private fun BatteryIndicator(b: Battery) {
    val icon = when {
        b.charging -> Icons.Rounded.BatteryChargingFull
        b.percent >= 90 -> Icons.Rounded.BatteryFull
        b.percent >= 60 -> Icons.Rounded.Battery6Bar
        b.percent >= 30 -> Icons.Rounded.Battery4Bar
        else -> Icons.Rounded.Battery2Bar
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, "Battery", tint = if (b.percent < 15 && !b.charging) Color(0xFFFF5B5B) else Couch.Text, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(3.dp))
        Text("${b.percent}%", style = CouchType.Status)
    }
}

/** Top edge: screen title on the left, system status on the right. */
@Composable
fun TopBar(title: String?, system: SystemStatus) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (title != null) Text(title, style = CouchType.Section.copy(fontSize = CouchType.Title.fontSize * 0.7f))
        Spacer(Modifier.weight(1f))
        StatusCluster(system)
    }
}

data class HintSpec(val glyph: @Composable () -> Unit, val label: String, val onTap: (() -> Unit)? = null)

/** Bottom edge: what each button does right now. Every hint is also a touch target. */
@Composable
fun HintBar(left: List<HintSpec>, right: List<HintSpec>) {
    Box(
        Modifier.fillMaxWidth().height(52.dp)
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6090B0F)))),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            left.forEach { HintItem(it) }
            Spacer(Modifier.weight(1f))
            right.forEachIndexed { i, h ->
                if (i > 0) Spacer(Modifier.width(22.dp))
                HintItem(h)
            }
        }
    }
}

@Composable
private fun HintItem(h: HintSpec) {
    val m = if (h.onTap != null) Modifier.clickable(onClick = h.onTap).padding(6.dp) else Modifier.padding(6.dp)
    Box(m) { Hint(h.glyph, h.label) }
}
