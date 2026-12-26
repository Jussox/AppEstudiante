package cl.jussox.appestudiante.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.data.local.AppDatabase
import cl.jussox.appestudiante.data.local.entity.AcademicEventEntity
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
import cl.jussox.appestudiante.data.preferences.AppPreferences
import cl.jussox.appestudiante.data.preferences.SettingsDataStore
import cl.jussox.appestudiante.ui.components.EmptyStateCard
import cl.jussox.appestudiante.ui.components.SectionHeading
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppSurfaceAlt
import cl.jussox.appestudiante.ui.theme.AppText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onOpenSubjects: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenReminders: () -> Unit
) {
    val context = LocalContext.current
    val database = androidx.compose.runtime.remember { AppDatabase.getInstance(context) }
    val subjects by database.subjectDao().observeAll().collectAsState(initial = emptyList())
    val preferences by SettingsDataStore.observe(context).collectAsState(initial = AppPreferences())
    val events by database.academicEventDao().observeAll().collectAsState(initial = emptyList())
    val today = LocalDate.now()
    val upcoming = events.filter {
        runCatching { !LocalDate.parse(it.date).isBefore(today) }.getOrDefault(false)
    }.sortedWith(compareBy<AcademicEventEntity> { it.date }.thenBy { it.time })
    val tests = upcoming.count { it.type.equals("Prueba", true) }
    val deliveries = upcoming.count {
        it.type.equals("Entrega", true) || it.type.equals("Trabajo", true) || it.type.equals("Presentación", true)
    }
    val reminders = upcoming.count { it.type.equals("Recordatorio", true) }
    val formatter = DateTimeFormatter.ofPattern("EEE d MMM", Locale("es", "CL"))

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground).padding(contentPadding),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).background(AppSurfaceAlt, CircleShape), contentAlignment = Alignment.Center) {
                    Text("🐈", fontSize = 25.sp)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        if (preferences.profileName.isBlank()) "¡Hola! 👋" else "¡Hola, ${preferences.profileName}! 👋",
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppText
                    )
                    Text(
                        today.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "CL")))
                            .replaceFirstChar { it.uppercase(Locale("es", "CL")) },
                        color = AppMuted, fontSize = 12.sp
                    )
                }
                Box(
                    Modifier.size(42.dp).background(AppSurface, CircleShape).clickable(onClick = onOpenReminders),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Notifications, contentDescription = "Recordatorios", tint = AppLilac) }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Resumen académico", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = AppText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricCard("Pruebas", tests.toString(), Icons.Default.Assignment, Modifier.weight(1f), onOpenCalendar)
                    MetricCard("Entregas", deliveries.toString(), Icons.Default.EventAvailable, Modifier.weight(1f), onOpenCalendar)
                    MetricCard("Avisos", reminders.toString(), Icons.Default.Notifications, Modifier.weight(1f), onOpenReminders)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Accesos rápidos", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = AppText)
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    QuickAccessCard("Notas", Icons.Default.Assignment, Modifier.weight(1f), onOpenSubjects)
                    QuickAccessCard("Asistencia", Icons.Default.Person, Modifier.weight(1f), onOpenSubjects)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    QuickAccessCard("Materiales", Icons.Default.FolderOpen, Modifier.weight(1f), onOpenSubjects)
                    QuickAccessCard("Recordatorios", Icons.Default.Notifications, Modifier.weight(1f), onOpenReminders)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar), verticalAlignment = Alignment.CenterVertically) {
                SectionHeading("Próximos eventos", "Ver calendario")
            }
        }
        if (upcoming.isEmpty()) {
            item {
                EmptyStateCard(
                    "Todo tranquilo por ahora",
                    "Cuando agregues pruebas, entregas y recordatorios aparecerán aquí.",
                    Icons.Default.CalendarMonth
                )
            }
        } else {
            items(upcoming.take(5), key = { "home-event-${it.id}" }) { event ->
                val subject = subjects.firstOrNull { it.id == event.subjectId }?.name ?: "Sin asignatura"
                UpcomingEventCard(event, subject, formatter)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clickable(onClick = onOpenSubjects), verticalAlignment = Alignment.CenterVertically) {
                SectionHeading("Mis asignaturas", "Ver todas")
            }
        }
        if (subjects.isEmpty()) {
            item {
                EmptyStateCard(
                    "Todavía no tienes asignaturas",
                    "Agrega tus ramos para organizar notas, asistencia y material.",
                    Icons.Default.MenuBook
                )
            }
        } else {
            items(subjects.take(5), key = { "home-subject-${it.id}" }) { subject -> SubjectSummaryCard(subject) }
            if (subjects.size > 5) {
                item {
                    Text("Y ${subjects.size - 5} asignatura(s) más · Ver todas", color = AppLilac,
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSubjects).padding(8.dp))
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun MetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.background(AppSurface, RoundedCornerShape(17.dp)).clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = AppLilac, modifier = Modifier.size(21.dp))
        Text(value, color = AppText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = AppMuted, fontSize = 11.sp)
    }
}

@Composable
private fun QuickAccessCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().background(AppSurface, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(38.dp).background(AppSurfaceAlt, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = AppLilac, modifier = Modifier.size(21.dp))
        }
        Text(label, color = AppText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
private fun UpcomingEventCard(event: AcademicEventEntity, subject: String, formatter: DateTimeFormatter) {
    val dateLabel = runCatching { LocalDate.parse(event.date).format(formatter) }.getOrDefault(event.date)
    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(42.dp).background(AppSurfaceAlt, CircleShape), contentAlignment = Alignment.Center) {
                Icon(if (event.type == "Recordatorio") Icons.Default.Notifications else Icons.Default.EventAvailable, null, tint = AppLilac)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(event.title, color = AppText, fontWeight = FontWeight.SemiBold)
                Text("$subject · ${event.type}", color = AppMuted, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(dateLabel, color = AppLilac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                if (event.time.isNotBlank()) Text(event.time, color = AppMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SubjectSummaryCard(subject: SubjectEntity) {
    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(40.dp).background(AppSurfaceAlt, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.MenuBook, null, tint = AppLilac)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(subject.name, color = AppText, fontWeight = FontWeight.SemiBold)
                Text(listOf(subject.code, subject.section).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Asignatura" },
                    color = AppMuted, fontSize = 12.sp)
            }
        }
    }
}
