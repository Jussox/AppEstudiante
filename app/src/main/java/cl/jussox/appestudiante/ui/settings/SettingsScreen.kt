package cl.jussox.appestudiante.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.data.preferences.AppPreferences
import cl.jussox.appestudiante.data.preferences.SettingsDataStore
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppSurfaceAlt
import cl.jussox.appestudiante.ui.theme.AppText
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(contentPadding: PaddingValues, onOpenReminders: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by SettingsDataStore.observe(context).collectAsState(initial = AppPreferences())
    var name by remember(prefs.profileName) { mutableStateOf(prefs.profileName) }
    var career by remember(prefs.career) { mutableStateOf(prefs.career) }
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0" }.getOrDefault("1.0")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground).padding(contentPadding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Perfil", color = AppText, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Personaliza tu espacio de estudio.", color = AppMuted)
        }
        item {
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Person, null, tint = AppLilac, modifier = Modifier.background(AppSurfaceAlt, CircleShape).padding(12.dp))
                    Column {
                        Text(name.ifBlank { "Tu perfil" }, color = AppText, fontWeight = FontWeight.Bold)
                        Text(career.ifBlank { "Agrega tu carrera o programa" }, color = AppMuted, fontSize = 12.sp)
                    }
                }
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(career, { career = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Carrera") }, singleLine = true)
                Button(
                    onClick = { scope.launch { SettingsDataStore.updateProfile(context, name.trim(), career.trim()) } },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppLilac)
                ) { Text("Guardar perfil", color = AppBackground) }
            }
        }
        item {
            SettingsCard {
                SettingsHeading(Icons.Default.Palette, "Apariencia")
                Text("Tema", color = AppMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Oscuro", "Claro", "Sistema").forEach { option ->
                        FilterChip(selected = prefs.theme == option, onClick = { scope.launch { SettingsDataStore.updateTheme(context, option) } }, label = { Text(option) })
                    }
                }
                Text("Color de acento", color = AppMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Lila", "Rosa", "Azul", "Verde", "Naranja").forEach { option ->
                        FilterChip(selected = prefs.accent == option, onClick = { scope.launch { SettingsDataStore.updateAccent(context, option) } }, label = { Text(option) })
                    }
                }
                Text("Estilo de iconos", color = AppMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Relleno", "Contorno").forEach { option ->
                        FilterChip(selected = prefs.iconStyle == option, onClick = { scope.launch { SettingsDataStore.updateIconStyle(context, option) } }, label = { Text(option) })
                    }
                }
            }
        }
        item {
            SettingsCard {
                SettingsHeading(Icons.Default.Notifications, "Notificaciones")
                Text("Administra tus recordatorios y permisos de notificación.", color = AppMuted, fontSize = 13.sp)
                SettingsAction("Abrir recordatorios", "Crear y revisar avisos", Icons.Default.ChevronRight, onOpenReminders)
                SettingsAction("Permisos del teléfono", "Configurar notificaciones de AppEstudiante", Icons.Default.ChevronRight) {
                    val intent = Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
                    context.startActivity(intent)
                }
            }
        }
        item {
            SettingsCard {
                SettingsHeading(Icons.Default.Backup, "Copia de seguridad")
                Text("Tus datos se almacenan localmente en este dispositivo. La exportación e importación se incorporarán en una próxima mejora.", color = AppMuted, fontSize = 13.sp)
            }
        }
        item {
            SettingsCard {
                SettingsHeading(Icons.Default.Storage, "Datos de la aplicación")
                Text("AppEstudiante funciona sin cuenta y conserva tus asignaturas, notas, asistencia y archivos en este dispositivo.", color = AppMuted, fontSize = 13.sp)
            }
        }
        item {
            SettingsCard {
                SettingsHeading(Icons.Default.Info, "Acerca de")
                Text("AppEstudiante · versión $version", color = AppText, fontWeight = FontWeight.SemiBold)
                Text("Organizador académico personal.", color = AppMuted, fontSize = 13.sp)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun SettingsHeading(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = AppLilac)
        Text(title, color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
private fun SettingsAction(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = AppText, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = AppMuted, fontSize = 12.sp)
        }
        Icon(icon, null, tint = AppLilac)
    }
}
