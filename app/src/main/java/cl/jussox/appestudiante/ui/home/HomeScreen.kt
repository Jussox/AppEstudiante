package cl.jussox.appestudiante.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.ui.components.EmptyStateCard
import cl.jussox.appestudiante.ui.components.SectionHeading
import cl.jussox.appestudiante.ui.components.SummaryTile
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppText

@Composable
fun HomeScreen(contentPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("¡Hola! 👋", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = AppText)
                    Text("Tu espacio académico", color = AppMuted, fontSize = 13.sp)
                }
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = AppText)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Resumen académico", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryTile("Pruebas", "0", Icons.Default.Assignment, Modifier.weight(1f))
                    SummaryTile("Entregas", "0", Icons.Default.EventAvailable, Modifier.weight(1f))
                    SummaryTile("Avisos", "0", Icons.Default.Notifications, Modifier.weight(1f))
                }
            }
        }
        item { SectionHeading("Próximos eventos", "Ver calendario") }
        item { EmptyStateCard("Todo tranquilo por ahora", "Cuando agregues pruebas y entregas aparecerán aquí.") }
        item { SectionHeading("Mis asignaturas", "Ver todas") }
        item { EmptyStateCard("Tu espacio académico", "Agrega tus ramos para organizar notas, asistencia y material.", Icons.Default.MenuBook) }
        item {
            Spacer(Modifier.fillMaxWidth().height(2.dp))
        }
    }
}
