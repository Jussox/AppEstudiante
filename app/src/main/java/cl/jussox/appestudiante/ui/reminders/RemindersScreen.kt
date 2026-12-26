package cl.jussox.appestudiante.ui.reminders

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import cl.jussox.appestudiante.notifications.ReminderNotificationScheduler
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
import cl.jussox.appestudiante.ui.calendar.AcademicEventsViewModel
import cl.jussox.appestudiante.ui.calendar.AcademicEventsViewModelFactory
import cl.jussox.appestudiante.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun RemindersScreen(contentPadding: PaddingValues, onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        ReminderNotificationScheduler.createChannel(context)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val database = remember { AppDatabase.getInstance(context) }
    val vm: AcademicEventsViewModel = viewModel(factory = AcademicEventsViewModelFactory(database.academicEventDao()))
    val events by vm.events.collectAsState()
    val subjects by database.subjectDao().observeAll().collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AcademicEventEntity?>(null) }
    val today = LocalDate.now().toString()
    val reminders = events.filter { it.type == "Recordatorio" && it.date >= today }
    Column(Modifier.fillMaxSize().padding(contentPadding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {\n            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = AppLilac) }\n            Text("Recordatorios", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppText)\n        }
        Text("Crea y administra tus recordatorios.", color = AppMuted)
        Button(onClick = { editing = null; showEditor = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("  Crear recordatorio")
        }
        if (reminders.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = AppLilac)
                    Text("Todavía no tienes recordatorios", color = AppText, fontWeight = FontWeight.SemiBold)
                    Text("Crea uno y también aparecerá en el día correspondiente del Calendario.", color = AppMuted)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(reminders, key = { it.id }) { reminder ->
                    val subject = subjects.firstOrNull { it.id == reminder.subjectId }?.name ?: "Sin asignatura"
                    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("RECORDATORIO", color = AppLilac, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Row {
                                    IconButton(onClick = { editing = reminder; showEditor = true }) { Icon(Icons.Default.Edit, "Editar", tint = AppLilac) }
                                    IconButton(onClick = { deleting = reminder }) { Icon(Icons.Default.DeleteOutline, "Eliminar", tint = AppMuted) }
                                }
                            }
                            Text(reminder.title, color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(subject + " · " + reminder.date + if (reminder.time.isNotBlank()) " · " + reminder.time else "", color = AppMuted)
                            if (reminder.notes.isNotBlank()) Text(reminder.notes, color = AppMuted)
                        }
                    }
                }
            }
        }
    }
    if (showEditor) {
        ReminderEditorDialog(editing, subjects, { showEditor = false; editing = null }) { reminder ->
            vm.save(reminder) { savedReminder -> ReminderNotificationScheduler.schedule(context, savedReminder) }
            showEditor = false
            editing = null
        }
    }
    deleting?.let { reminder ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Eliminar recordatorio") },
            text = { Text("¿Quieres eliminar " + reminder.title + "?") },
            confirmButton = { TextButton(onClick = { vm.delete(reminder); ReminderNotificationScheduler.cancel(context, reminder.id); deleting = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderEditorDialog(initial: AcademicEventEntity?, subjects: List<SubjectEntity>, onDismiss: () -> Unit, onSave: (AcademicEventEntity) -> Unit) {
    val context = LocalContext.current
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var subjectId by remember(initial) { mutableStateOf(initial?.subjectId) }
    var date by remember(initial) { mutableStateOf(initial?.date ?: LocalDate.now().toString()) }
    var time by remember(initial) { mutableStateOf(initial?.time ?: "09:00") }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var subjectExpanded by remember { mutableStateOf(false) }
    val dateValue = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
    val dateLabel = dateValue.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Nuevo recordatorio" else "Editar recordatorio") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("¿Qué necesitas recordar?") }, singleLine = true)
            ExposedDropdownMenuBox(expanded = subjectExpanded, onExpandedChange = { subjectExpanded = !subjectExpanded }) {
                OutlinedTextField(value = subjects.firstOrNull { it.id == subjectId }?.name ?: "Sin asignatura", onValueChange = {}, readOnly = true, label = { Text("Asignatura (opcional)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(subjectExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = subjectExpanded, onDismissRequest = { subjectExpanded = false }) {
                    DropdownMenuItem(text = { Text("Sin asignatura") }, onClick = { subjectId = null; subjectExpanded = false })
                    subjects.forEach { subject -> DropdownMenuItem(text = { Text(subject.name) }, onClick = { subjectId = subject.id; subjectExpanded = false }) }
                }
            }
            Button(onClick = {
                DatePickerDialog(context, { _, year, month, day -> date = LocalDate.of(year, month + 1, day).toString() }, dateValue.year, dateValue.monthValue - 1, dateValue.dayOfMonth).show()
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AppSurface)) { Text("Fecha: " + dateLabel, color = AppText) }
            Button(onClick = {
                val parts = time.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
                TimePickerDialog(context, { _, h, m -> time = "%02d:%02d".format(h, m) }, hour, minute, true).show()
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AppSurface)) { Text("Hora: " + time, color = AppText) }
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Detalles (opcional)") }, minLines = 2)
        }
    }, confirmButton = {
        Button(enabled = title.isNotBlank(), onClick = {
            onSave(AcademicEventEntity(id = initial?.id ?: 0, title = title.trim(), type = "Recordatorio", subjectId = subjectId, date = date, time = time, notes = notes.trim()))
        }, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Text("Guardar") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
