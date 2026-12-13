package app.couch.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.couch.launcher.data.AppSource
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.data.Launcher
import app.couch.launcher.data.SystemStatus
import app.couch.launcher.data.UserPrefs
import app.couch.launcher.domain.ControllerAction
import app.couch.launcher.domain.Language
import app.couch.launcher.domain.LibraryAssembler
import app.couch.launcher.domain.NavState
import app.couch.launcher.domain.Screen
import app.couch.launcher.domain.ShellNav
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CouchViewModel(app: Application) : AndroidViewModel(app) {
    private val source = AppSource(app)
    private val prefs = UserPrefs(app)
    private val launcher = Launcher(app)
    val art = ArtRepository(source)
    val system = SystemStatus(app)

    private val refreshes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val installed = merge(source.changes(), refreshes)
        .onStart { emit(Unit) }
        .map { source.apps() to source.shortcuts() }
        .flowOn(Dispatchers.IO)

    val entries: StateFlow<List<LibraryEntry>?> = combine(installed, prefs.state) { (apps, shortcuts), state ->
        LibraryAssembler.assemble(apps, shortcuts, state)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val language: StateFlow<Language> = prefs.language.stateIn(viewModelScope, SharingStarted.Eagerly, Language.Default)

    fun toggleLanguage() { viewModelScope.launch { prefs.setLanguage(language.value.next()) } }

    private val _nav = MutableStateFlow(NavState())
    val nav: StateFlow<NavState> = _nav.asStateFlow()

    private val _focused = MutableStateFlow<String?>(null)
    val focused: StateFlow<String?> = _focused.asStateFlow()

    fun refresh() { refreshes.tryEmit(Unit) }

    fun onFocus(entryId: String) { _focused.value = entryId }

    fun onAction(action: ControllerAction) {
        when (action) {
            ControllerAction.FAVORITE -> focusedEntry()?.let(::toggleFavorite)
            ControllerAction.DETAILS -> focusedEntry()?.let { open(Screen.Detail(it.id)) }
            else -> _nav.update { ShellNav.reduce(it, action) }
        }
    }

    fun open(screen: Screen) = _nav.update { ShellNav.open(it, screen) }
    fun goTo(screen: Screen) = _nav.update { ShellNav.goTo(it, screen) }

    /** Tab switches replace the library screen instead of stacking. */
    fun goToTab(tab: app.couch.launcher.model.LibraryTab) =
        _nav.update { if (it.screen is Screen.Library) it.copy(screen = Screen.Library(tab)) else ShellNav.open(it, Screen.Library(tab)) }
    fun closeOverlay() = _nav.update { it.copy(overlay = app.couch.launcher.domain.Overlay.NONE) }

    fun entry(id: String): LibraryEntry? = entries.value?.firstOrNull { it.id == id }
    private fun focusedEntry(): LibraryEntry? = _focused.value?.let(::entry)

    fun launch(entry: LibraryEntry) {
        if (launcher.launch(entry)) viewModelScope.launch { prefs.recordLaunch(entry.id) }
    }

    fun toggleFavorite(entry: LibraryEntry) { viewModelScope.launch { prefs.toggleFavorite(entry.id) } }
    fun toggleHidden(entry: LibraryEntry) { viewModelScope.launch { prefs.toggleHidden(entry.id) } }

    /** Moves an app between the games and apps shelves; the default classification is restored with null. */
    fun setKind(entry: LibraryEntry, kind: EntryKind?) {
        viewModelScope.launch { prefs.setOverride(entry.packageName, kind) }
    }

    fun appInfo(entry: LibraryEntry) = launcher.openAppInfo(entry.packageName)
    fun uninstall(entry: LibraryEntry) = launcher.uninstall(entry.packageName)
    fun openSettings() = launcher.openSettings()
    fun openWifi() = launcher.openWifi()
    fun openBluetooth() = launcher.openBluetooth()
    fun openDisplay() = launcher.openDisplay()
    fun openHomeChooser() = launcher.openHomeChooser()
    fun requestWriteSettings() = launcher.requestWriteSettings()
}
