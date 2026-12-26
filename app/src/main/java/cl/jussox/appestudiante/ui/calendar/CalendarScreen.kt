package cl.jussox.appestudiante.ui.calendar

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.jussox.appestudiante.data.local.AppDatabase
import cl.jussox.appestudiante.data.local.entity.AcademicEventEntity
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
import cl.jussox.appestudiante.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val eventTypes = listOf("Prueba", "Trabajo", "Presentación", "Entrega", "Otro")

@Composable
fun CalendarScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val vm: AcademicEventsViewModel = viewModel(factory = AcademicEventsViewModelFactory(database.academicEventDao()))
    val events by vm.events.collectAsState()
    val subjects by database.subjectDao().observeAll().collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AcademicEventEntity?>(null) }
    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    val upcoming = events.filter { it.date >= today }

    Column(Modifier.fillMaxSize().padding(contentPadding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Calendario", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppText)
        Text("Organiza pruebas, trabajos, presentaciones y entregas.", color = AppMuted)
        Button(onClick = { editing = null; showEditor = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("  Agregar actividad")
        }
        Text("Próximas actividades", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppText)
        if (upcoming.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = AppLilac)
                    Text("No hay actividades próximas", color = AppText, fontWeight = FontWeight.SemiBold)
                    Text("Agrega una prueba, trabajo o entrega para verla aquí.", color = AppMuted)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(upcoming, key = { it.id }) { event ->
                    val subjectName = subjects.firstOrNull { it.id == event.subjectId }?.name ?: "Sin asignatura"
                    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(event.type.uppercase(), color = AppLilac, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row {
                                    IconButton(onClick = { editing = event; showEditor = true }) { Icon(Icons.Default.Edit, "Editar", tint = AppLilac) }
                                    IconButton(onClick = { deleting = event }) { Icon(Icons.Default.DeleteOutline, "Eliminar", tint = AppMuted) }
                                }
                            }
                            Text(event.title, color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(subjectName + " · " + event.date + if (event.time.isNotBlank()) " · " + event.time else "", color = AppMuted)
                            if (event.notes.isNotBlank()) Text(event.notes, color = AppMuted)
                        }
                    }
                }
            }
        }
    }
    if (showEditor) {
        EventEditorDialog(editing, subjects, { showEditor = false; editing = null }) { event ->
            vm.save(event)
            showEditor = false
            editing = null
        }
    }
    deleting?.let { event ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Eliminar actividad") },
            text = { Text("¿Quieres eliminar " + event.title + "?") },
            confirmButton = { TextButton(onClick = { vm.delete(event); deleting = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventEditorDialog(initial: AcademicEventEntity?, subjects: List<SubjectEntity>, onDismiss: () -> Unit, onSave: (AcademicEventEntity) -> Unit) {
    val context = LocalContext.current
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var type by remember(initial) { mutableStateOf(initial?.type ?: eventTypes.first()) }
    var subjectId by remember(initial) { mutableStateOf(initial?.subjectId) }
    var date by remember(initial) { mutableStateOf(initial?.date ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var time by remember(initial) { mutableStateOf(initial?.time.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var typeExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }
    val dateLabel = runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrDefault(date)

    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Nueva actividad" else "Editar actividad") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nombre de la actividad") }, singleLine = true)
            ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
                OutlinedTextField(value = type, onValueChange = {}, readOnly = true, label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                    eventTypes.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { type = option; typeExpanded = false }) }
                }
            }
            ExposedDropdownMenuBox(expanded = subjectExpanded, onExpandedChange = { subjectExpanded = !subjectExpanded }) {
                OutlinedTextField(value = subjects.firstOrNull { it.id == subjectId }?.name ?: "Sin asignatura", onValueChange = {}, readOnly = true,
                    label = { Text("Asignatura") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(subjectExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = subjectExpanded, onDismissRequest = { subjectExpanded = false }) {
                    DropdownMenuItem(text = { Text("Sin asignatura") }, onClick = { subjectId = null; subjectExpanded = false })
                    subjects.forEach { subject -> DropdownMenuItem(text = { Text(subject.name) }, onClick = { subjectId = subject.id; subjectExpanded = false }) }
                }
            }
            Button(onClick = {
                val current = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
                DatePickerDialog(context, { _, year, month, day ->
                    date = LocalDate.of(year, month + 1, day).format(DateTimeFormatter.ISO_LOCAL_DATE)
                }, current.year, current.monthValue - 1, current.dayOfMonth).show()
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AppSurface)) {
                Text("Fecha: " + dateLabel, color = AppText)
            }
            OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Hora (opcional, HH:mm)") }, singleLine = true)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Detalles (opcional)") }, minLines = 2)
        }
    }, confirmButton = {
        Button(enabled = title.isNotBlank() && runCatching { LocalDate.parse(date) }.isSuccess, onClick = {
            onSave(AcademicEventEntity(id = initial?.id ?: 0, title = title.trim(), type = type, subjectId = subjectId, date = date, time = time.trim(), notes = notes.trim()))
        }, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Text("Guardar") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
