package cl.jussox.appestudiante.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")

data class AppPreferences(
    val theme: String = "Oscuro",
    val accent: String = "Lila",
    val iconStyle: String = "Relleno",
    val profileName: String = "",
    val career: String = "",
    val welcomeCompleted: Boolean = false
)

object SettingsDataStore {
    private val themeKey = stringPreferencesKey("theme")
    private val accentKey = stringPreferencesKey("accent")
    private val iconStyleKey = stringPreferencesKey("icon_style")
    private val profileNameKey = stringPreferencesKey("profile_name")
    private val careerKey = stringPreferencesKey("career")
    private val welcomeKey = booleanPreferencesKey("welcome_completed")

    fun observe(context: Context) = context.settingsDataStore.data.map { prefs ->
        AppPreferences(
            theme = prefs[themeKey] ?: "Oscuro",
            accent = prefs[accentKey] ?: "Lila",
            iconStyle = prefs[iconStyleKey] ?: "Relleno",
            profileName = prefs[profileNameKey] ?: "",
            career = prefs[careerKey] ?: "",
            welcomeCompleted = prefs[welcomeKey] ?: false
        )
    }

    suspend fun updateTheme(context: Context, value: String) {
        context.settingsDataStore.edit { it[themeKey] = value }
    }

    suspend fun updateAccent(context: Context, value: String) {
        context.settingsDataStore.edit { it[accentKey] = value }
    }

    suspend fun updateIconStyle(context: Context, value: String) {
        context.settingsDataStore.edit { it[iconStyleKey] = value }
    }

    suspend fun updateProfile(context: Context, name: String, career: String) {
        context.settingsDataStore.edit {
            it[profileNameKey] = name
            it[careerKey] = career
        }
    }

    suspend fun completeWelcome(context: Context) {
        context.settingsDataStore.edit { it[welcomeKey] = true }
    }
}
