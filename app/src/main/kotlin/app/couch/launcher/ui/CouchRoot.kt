package app.couch.launcher.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.couch.launcher.CouchViewModel
import app.couch.launcher.domain.ControllerAction
import app.couch.launcher.domain.Overlay
import app.couch.launcher.domain.Screen
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.LibraryTab

@Composable
fun CouchRoot(vm: CouchViewModel) {
    val entries by vm.entries.collectAsState()
    val nav by vm.nav.collectAsState()
    val focused by vm.focused.collectAsState()
    val language by vm.language.collectAsState()
    val s = Strings.of(language)

    // Games open their page first, like a console library; plain apps start straight away.
    val open: (LibraryEntry) -> Unit = { e ->
        if (e.kind == EntryKind.APP) vm.launch(e) else vm.open(Screen.Detail(e.id))
    }

    CompositionLocalProvider(LocalStrings provides s) {
        CouchTheme {
            Box(Modifier.fillMaxSize().background(Couch.Background)) {
                val list = entries
                if (list == null) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = Couch.Accent)
                } else {
                    AnimatedContent(nav.screen, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { screen ->
                        when (screen) {
                            Screen.Home -> HomeScreen(list, vm.art, focused, vm::onFocus, open)
                            is Screen.Library -> LibraryScreen(
                                list, screen.tab, vm.art,
                                onTab = { vm.goToTab(it) }, onFocus = vm::onFocus, onOpen = open,
                            )
                            is Screen.Detail -> {
                                val e = list.firstOrNull { it.id == screen.entryId }
                                if (e == null) HomeScreen(list, vm.art, focused, vm::onFocus, open)
                                else DetailScreen(
                                    e, vm.art,
                                    DetailActions(
                                        play = { vm.launch(e) },
                                        favorite = { vm.toggleFavorite(e) },
                                        hide = { vm.toggleHidden(e) },
                                        toggleGame = { vm.setKind(e, if (e.kind == EntryKind.APP) EntryKind.GAME else EntryKind.APP) },
                                        info = { vm.appInfo(e) },
                                        uninstall = { vm.uninstall(e) },
                                    ),
                                )
                            }
                        }
                    }
                }

                TopBar(title = titleFor(nav.screen, s), system = vm.system)
                Box(Modifier.align(Alignment.BottomCenter)) {
                    HintBar(
                        left = listOf(HintSpec({ PillGlyph("☰") }, s.hintMenu) { vm.onAction(ControllerAction.MAIN_MENU) }),
                        right = buildList {
                            add(HintSpec({ ButtonGlyph("A") }, s.hintSelect))
                            if (nav.screen != Screen.Home || nav.overlay != Overlay.NONE) {
                                add(HintSpec({ ButtonGlyph("B") }, s.hintBack) { vm.onAction(ControllerAction.BACK) })
                            }
                            if (nav.overlay == Overlay.NONE) add(HintSpec({ ButtonGlyph("Y") }, s.hintFavorite))
                            add(HintSpec({ PillGlyph("⋯") }, s.hintQuickAccess) { vm.onAction(ControllerAction.QUICK_ACCESS) })
                        },
                    )
                }

                MainMenu(
                    visible = nav.overlay == Overlay.MAIN_MENU,
                    items = listOf(
                        MenuItem(Icons.Rounded.Home, s.home) { vm.goTo(Screen.Home) },
                        MenuItem(Icons.Rounded.GridView, s.library) { vm.goTo(Screen.Library(LibraryTab.GAMES)) },
                        MenuItem(Icons.Rounded.Settings, s.settings) { vm.closeOverlay(); vm.openSettings() },
                        MenuItem(Icons.Rounded.SwapHoriz, s.switchToAndroidHome) { vm.closeOverlay(); vm.openHomeChooser() },
                    ),
                    onDismiss = vm::closeOverlay,
                )
                QuickAccess(
                    visible = nav.overlay == Overlay.QUICK_ACCESS,
                    system = vm.system,
                    actions = QuickActions(
                        wifi = vm::openWifi,
                        bluetooth = vm::openBluetooth,
                        display = vm::openDisplay,
                        settings = vm::openSettings,
                        allowBrightness = vm::requestWriteSettings,
                        toggleLanguage = vm::toggleLanguage,
                    ),
                    onDismiss = vm::closeOverlay,
                )
            }
        }
    }
}

private fun titleFor(screen: Screen, s: Strings): String? = when (screen) {
    Screen.Home -> null
    is Screen.Library -> s.library
    is Screen.Detail -> null
}
