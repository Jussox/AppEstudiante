package cl.jussox.appestudiante

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import cl.jussox.appestudiante.data.preferences.AppPreferences
import cl.jussox.appestudiante.data.preferences.SettingsDataStore
import cl.jussox.appestudiante.navigation.AppNavigation
import cl.jussox.appestudiante.ui.home.WelcomeScreen
import cl.jussox.appestudiante.ui.theme.AppEstudianteTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences by SettingsDataStore.observe(this).collectAsState(initial = AppPreferences())
            val scope = rememberCoroutineScope()
            AppEstudianteTheme(themeMode = preferences.theme, accent = preferences.accent) {
                if (preferences.welcomeCompleted) {
                    AppNavigation()
                } else {
                    WelcomeScreen(
                        onContinue = {
                            scope.launch { SettingsDataStore.completeWelcome(this@MainActivity) }
                        }
                    )
                }
            }
        }
    }
}
