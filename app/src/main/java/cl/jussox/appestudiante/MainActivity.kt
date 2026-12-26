package cl.jussox.appestudiante

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import cl.jussox.appestudiante.navigation.AppNavigation
import cl.jussox.appestudiante.ui.theme.AppEstudianteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppEstudianteTheme {
                AppNavigation()
            }
        }
    }
}
