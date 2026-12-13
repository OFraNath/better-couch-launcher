package app.couch.launcher.ui

import androidx.compose.runtime.staticCompositionLocalOf
import app.couch.launcher.domain.Language
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.LibraryTab

class Strings private constructor(val language: Language) {
    private fun t(pt: String, en: String) = if (language == Language.EN) en else pt

    val home get() = t("Início", "Home")
    val library get() = t("Biblioteca", "Library")
    val settings get() = t("Configurações", "Settings")
    val switchToAndroidHome get() = t("Trocar para a tela inicial do Android", "Switch to Android home")

    val hintMenu get() = t("Menu", "Menu")
    val hintSelect get() = t("Selecionar", "Select")
    val hintBack get() = t("Voltar", "Back")
    val hintFavorite get() = t("Favoritar", "Favorite")
    val hintQuickAccess get() = t("Acesso rápido", "Quick Access")

    fun tab(tab: LibraryTab) = when (tab) {
        LibraryTab.GAMES -> t("Todos os jogos", "All games")
        LibraryTab.FAVORITES -> t("Favoritos", "Favorites")
        LibraryTab.LAUNCHERS -> t("Emuladores e hubs", "Emulators & hubs")
        LibraryTab.APPS -> t("Apps", "Apps")
        LibraryTab.HIDDEN -> t("Ocultos", "Hidden")
    }

    fun shelf(title: String) = when (title) {
        "Recent games" -> t("Jogos recentes", title)
        "Favorites" -> t("Favoritos", title)
        "Your games" -> t("Seus jogos", title)
        "Emulators & game hubs" -> t("Emuladores e hubs de jogos", title)
        "Apps" -> t("Apps", title)
        else -> title
    }

    fun emptyText(tab: LibraryTab) = when (tab) {
        LibraryTab.GAMES -> t(
            "Nenhum jogo ainda. Instale um jogo ou use \"Adicionar à tela inicial\" no GameNative ou GameHub.",
            "No games yet. Install a game, or use \"Add to home screen\" in GameNative or GameHub.",
        )
        LibraryTab.FAVORITES -> t("Pressione Y em qualquer jogo para adicioná-lo aos favoritos.", "Press Y on any game to add it to your favorites.")
        LibraryTab.LAUNCHERS -> t("Nenhum emulador ou hub de jogos instalado.", "No emulators or game hubs installed.")
        LibraryTab.APPS -> t("Nenhum app.", "No apps.")
        LibraryTab.HIDDEN -> t("Nada oculto.", "Nothing hidden.")
    }

    val quickSettingsTitle get() = t("CONFIGURAÇÕES RÁPIDAS", "QUICK SETTINGS")
    val aboutTitle get() = t("BOTÕES E SOBRE", "BUTTONS & ABOUT")

    val wifi get() = "Wi-Fi"
    val wifiConnected get() = t("Conectado", "Connected")
    val wifiDisconnected get() = t("Não conectado", "Not connected")
    val bluetooth get() = "Bluetooth"
    val bluetoothDetail get() = t("Parear e conectar dispositivos", "Pair and connect devices")
    val brightness get() = t("Brilho", "Brightness")
    val allowBrightness get() = t("Permitir controle de brilho", "Allow brightness control")
    val allowBrightnessDetail get() = t("Conceda \"Modificar configurações do sistema\"", "Grant \"Modify system settings\"")
    val volume get() = t("Volume", "Volume")
    val battery get() = t("Bateria", "Battery")
    val charging get() = t("Carregando", "Charging")
    val display get() = t("Tela", "Display")
    val displayDetail get() = t("Resolução, taxa de atualização, modo escuro", "Resolution, refresh rate, dark mode")
    val languageTitle get() = t("Idioma", "Language")
    val allSettings get() = t("Todas as configurações", "All settings")
    val allSettingsDetail get() = t("Abrir configurações do Android", "Open Android settings")

    val aboutRows
        get() = listOf(
            "A" to t("Selecionar / abrir", "Select / open"),
            "B" to t("Voltar, fechar menus", "Back, close menus"),
            "X" to t("Detalhes do jogo", "Game details"),
            "Y" to t("Adicionar aos / remover dos favoritos", "Add to / remove from favorites"),
            "L1 R1" to t("Trocar abas da biblioteca", "Switch library tabs"),
            "START" to t("Menu principal", "Main menu"),
            "SELECT" to t("Acesso rápido", "Quick access"),
        )

    val play get() = t("JOGAR", "PLAY")
    val open get() = t("ABRIR", "OPEN")
    val favorite get() = t("Favoritar", "Favorite")
    val hide get() = t("Ocultar", "Hide")
    val unhide get() = t("Reexibir", "Unhide")
    val markAsGame get() = t("Marcar como jogo", "Mark as game")
    val moveToApps get() = t("Mover para apps", "Move to apps")
    val appInfo get() = t("Informações do app", "App info")
    val uninstall get() = t("Desinstalar", "Uninstall")
    val lastPlayedCaps get() = t("ÚLTIMA VEZ JOGADO", "LAST PLAYED")
    val typeCaps get() = t("TIPO", "TYPE")
    val never get() = t("Nunca", "Never")

    fun lastPlayed(label: String) = t("Última vez jogado: $label", "Last played $label")

    fun kind(entry: LibraryEntry) = when (entry.kind) {
        EntryKind.GAME -> t("Jogo Android", "Android game")
        EntryKind.SHORTCUT -> t("Adicionado de ${entry.packageName.substringAfterLast('.')}", "Added from ${entry.packageName.substringAfterLast('.')}")
        EntryKind.LAUNCHER -> t("Emulador / hub de jogos", "Emulator / game hub")
        EntryKind.APP -> t("App", "App")
    }

    companion object {
        private val pt = Strings(Language.PT_BR)
        private val en = Strings(Language.EN)

        fun of(language: Language): Strings = if (language == Language.EN) en else pt
    }
}

val LocalStrings = staticCompositionLocalOf { Strings.of(Language.Default) }
