package app.couch.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.couch.launcher.domain.Language
import app.couch.launcher.domain.PrefsCodec
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.UserState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore(name = "couch")

class UserPrefs(private val context: Context) {
    private val favoritesKey = stringSetPreferencesKey("favorites")
    private val hiddenKey = stringSetPreferencesKey("hidden")
    private val historyKey = stringSetPreferencesKey("history")
    private val overridesKey = stringSetPreferencesKey("overrides")
    private val languageKey = stringPreferencesKey("language")

    val state: Flow<UserState> = context.store.data.map { p ->
        UserState(
            favorites = p[favoritesKey].orEmpty(),
            hidden = p[hiddenKey].orEmpty(),
            history = PrefsCodec.decodeHistory(p[historyKey].orEmpty()),
            overrides = PrefsCodec.decodeOverrides(p[overridesKey].orEmpty()),
        )
    }

    val language: Flow<Language> = context.store.data.map { Language.fromTag(it[languageKey]) }

    suspend fun setLanguage(language: Language) {
        context.store.edit { it[languageKey] = language.tag }
    }

    private suspend fun toggle(key: Preferences.Key<Set<String>>, id: String) {
        context.store.edit { p ->
            val cur = p[key].orEmpty()
            p[key] = if (id in cur) cur - id else cur + id
        }
    }

    suspend fun toggleFavorite(id: String) = toggle(favoritesKey, id)
    suspend fun toggleHidden(id: String) = toggle(hiddenKey, id)

    suspend fun recordLaunch(id: String, now: Long = System.currentTimeMillis()) {
        context.store.edit { p ->
            val history = PrefsCodec.decodeHistory(p[historyKey].orEmpty()) + (id to now)
            p[historyKey] = PrefsCodec.encodeHistory(history)
        }
    }

    suspend fun setOverride(packageName: String, kind: EntryKind?) {
        context.store.edit { p ->
            val cur = PrefsCodec.decodeOverrides(p[overridesKey].orEmpty())
            p[overridesKey] = PrefsCodec.encodeOverrides(if (kind == null) cur - packageName else cur + (packageName to kind))
        }
    }
}
