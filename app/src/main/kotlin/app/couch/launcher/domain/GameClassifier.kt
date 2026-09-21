package app.couch.launcher.domain

import app.couch.launcher.model.AppInfo
import app.couch.launcher.model.EntryKind

object GameClassifier {
    const val SELF_PACKAGE = "app.couch.launcher"

    /** Game hubs and emulators that launch other games; shown apart from plain apps. */
    private val launcherPackages = setOf(
        "app.gamenative",
        "gamehub.lite",
        "com.xiaoji.egggame",
        "com.retroarch",
        "com.retroarch.aarch64",
        "com.retroarch.ra32",
        "org.ppsspp.ppsspp",
        "org.ppsspp.ppssppgold",
        "org.dolphinemu.dolphinemu",
        "com.github.stenzek.duckstation",
        "xyz.aethersx2.android",
        "com.dsemu.drastic",
        "me.magnum.melonds",
        "io.github.lime3ds.android",
        "io.github.azahar_emu.azahar",
        "dev.eden.eden_emulator",
        "org.citron.citron_emu",
        "com.antutu.ABenchMark.flycast",
        "com.flycast.emulator",
        "com.winlator",
        "com.ludashi.benchmark",
    )

    fun isSelf(app: AppInfo): Boolean = app.packageName == SELF_PACKAGE

    fun kindOf(app: AppInfo, overrides: Map<String, EntryKind> = emptyMap()): EntryKind =
        overrides[app.packageName]
            ?: when {
                app.packageName in launcherPackages -> EntryKind.LAUNCHER
                app.isGameCategory -> EntryKind.GAME
                else -> EntryKind.APP
            }
}
