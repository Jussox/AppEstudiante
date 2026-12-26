package cl.jussox.appestudiante.ui.reminders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.jussox.appestudiante.data.local.AppDatabase
import cl.jussox.appestudiante.ui.calendar.AcademicEventsViewModel
import cl.jussox.appestudiante.ui.calendar.AcademicEventsViewModelFactory
import cl.jussox.appestudiante.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun RemindersScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val vm: AcademicEventsViewModel = viewModel(factory = AcademicEventsViewModelFactory(database.academicEventDao()))
    val events by vm.events.collectAsState()
    val subjects by database.subjectDao().observeAll().collectAsState(initial = emptyList())
    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    val upcoming = events.filter { it.date >= today }
    Column(Modifier.fillMaxSize().padding(contentPadding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Avisos y recordatorios", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppText)
        Text("Aquí verás las actividades que se acercan.", color = AppMuted)
        if (upcoming.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = AppLilac)
                    Text("Todavía no tienes actividades", color = AppText, fontWeight = FontWeight.SemiBold)
                    Text("Agrega pruebas y entregas desde Calendario para verlas aquí.", color = AppMuted)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(upcoming, key = { it.id }) { event ->
                    val subject = subjects.firstOrNull { it.id == event.subjectId }?.name ?: "Sin asignatura"
                    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(event.type, color = AppLilac, fontWeight = FontWeight.Bold)
                            Text(event.title, color = AppText, fontWeight = FontWeight.SemiBold)
                            Text(subject + " · " + event.date + if (event.time.isNotBlank()) " · " + event.time else "", color = AppMuted)
                        }
                    }
                }
            }
        }
    }
}
