package app.couch.launcher.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performClick

fun SemanticsNodeInteraction.performClickCompat(): SemanticsNodeInteraction = performClick()
