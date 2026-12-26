package cl.jussox.appestudiante.ui.subjects

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.domain.model.Subject
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppText

private val sections = listOf("Resumen", "Notas", "Asistencia", "Material")

@Composable
fun SubjectDetailScreen(subject: Subject, contentPadding: PaddingValues, onBack: () -> Unit) {
    var selectedSection by remember(subject.id) { mutableIntStateOf(0) }
    Scaffold(modifier = Modifier.padding(contentPadding), containerColor = AppBackground) { inner ->
        Column(
            Modifier.fillMaxSize().padding(inner).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = AppLilac)
                    Text("Asignaturas", color = AppLilac)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(subject.name, color = AppText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                val subtitle = listOf(subject.code, subject.section.takeIf { it.isNotBlank() }?.let { "Sección $it" })
                    .filterNotNull().filter { it.isNotBlank() }.joinToString(" · ")
                if (subtitle.isNotBlank()) Text(subtitle, color = AppMuted, fontSize = 13.sp)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sections.forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedSection == index,
                        onClick = { selectedSection = index },
                        label = { Text(label) },
                        leadingIcon = {
                            when (index) {
                                0 -> Icon(Icons.Default.MenuBook, contentDescription = null)
                                1 -> Icon(Icons.Default.Assignment, contentDescription = null)
                                2 -> Icon(Icons.Default.CalendarMonth, contentDescription = null)
                                else -> Icon(Icons.Default.Description, contentDescription = null)
                            }
                        }
                    )
                }
            }
            when (selectedSection) {
                0 -> SubjectOverview(subject)
                1 -> FeaturePlaceholder("Calificaciones", "Aquí podrás registrar evaluaciones, porcentajes y calcular tu promedio y la nota que necesitas.", Icons.Default.Assignment)
                2 -> FeaturePlaceholder("Asistencia", "Aquí podrás registrar cada clase, configurar el mínimo de asistencia y revisar cuántas inasistencias te quedan.", Icons.Default.CalendarMonth)
                else -> FeaturePlaceholder("Material y apuntes", "Aquí podrás guardar documentos, archivos, fotos y apuntes organizados por unidades.", Icons.Default.Description)
            }
        }
    }
}

@Composable
private fun SubjectOverview(subject: Subject) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("Profesor", subject.professor.ifBlank { "Sin registrar" })
        InfoCard("Horario", subject.schedule.ifBlank { "Sin registrar" })
        InfoCard("Semestre", subject.semester.ifBlank { "Sin registrar" })
        InfoCard("Información adicional", subject.notes.ifBlank { "Puedes agregar información editando la asignatura." })
        Text("Espacio de la asignatura", color = AppLilac, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Text("Desde las pestañas superiores podrás acceder a sus notas, asistencia y material.", color = AppMuted, fontSize = 13.sp)
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = AppMuted, fontSize = 12.sp)
            Text(value, color = AppText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun FeaturePlaceholder(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = AppLilac)
            Text(title, color = AppText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(description, color = AppMuted, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("En desarrollo", color = AppLilac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
