package cl.jussox.appestudiante.ui.subjects

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.jussox.appestudiante.data.local.AppDatabase
import cl.jussox.appestudiante.data.repository.SubjectRepositoryImpl
import cl.jussox.appestudiante.domain.model.Subject
import cl.jussox.appestudiante.domain.usecase.DeleteSubjectUseCase
import cl.jussox.appestudiante.domain.usecase.ObserveSubjectsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveSubjectUseCase
import cl.jussox.appestudiante.ui.components.EmptyStateCard
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppText

@Composable
fun SubjectsScreen(contentPadding: PaddingValues, onOpenSubject: (Subject) -> Unit = {}) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).subjectDao() }
    val repository = remember(dao) { SubjectRepositoryImpl(dao) }
    val factory = remember(repository) { SubjectsViewModelFactory(ObserveSubjectsUseCase(repository), SaveSubjectUseCase(repository), DeleteSubjectUseCase(repository)) }
    val vm: SubjectsViewModel = viewModel(factory = factory)
    val subjects by vm.subjects.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Subject?>(null) }
    var deleting by remember { mutableStateOf<Subject?>(null) }

    Scaffold(
        modifier = Modifier.padding(contentPadding),
        containerColor = AppBackground,
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showForm = true }, containerColor = AppLilac, contentColor = AppBackground) {
                Icon(Icons.Default.Add, contentDescription = "Agregar asignatura")
            }
        }
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner).padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Mis asignaturas", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppText)
            Text("Organiza cada ramo en su propio espacio.", color = AppMuted)
            if (subjects.isEmpty()) {
                EmptyStateCard("Todavía no tienes asignaturas", "Presiona el botón + para agregar tu primer ramo.", Icons.Default.MenuBook)
            } else {
                Text("Tus ramos (${subjects.size})", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = AppText)
                LazyColumn(contentPadding = PaddingValues(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(subjects, key = { it.id }) { subject ->
                        SubjectCard(subject, { editing = subject; showForm = true }, { deleting = subject }, { onOpenSubject(subject) })
                    }
                }
            }
        }
    }
    if (showForm) SubjectFormDialog(editing, { showForm = false; editing = null }, { vm.save(it); showForm = false; editing = null })
    deleting?.let { subject ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Eliminar asignatura") },
            text = { Text("¿Quieres eliminar «${subject.name}»? Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = { vm.delete(subject); deleting = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SubjectCard(subject: Subject, onEdit: () -> Unit, onDelete: () -> Unit, onOpen: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(subject.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppText)
                val details = listOf(subject.code, subject.section.takeIf { it.isNotBlank() }?.let { "Sección $it" }).filterNotNull().filter { it.isNotBlank() }
                if (details.isNotEmpty()) { Spacer(Modifier.height(4.dp)); Text(details.joinToString(" · "), color = AppMuted, fontSize = 12.sp) }
                if (subject.professor.isNotBlank()) Text("Profesor: ${subject.professor}", color = AppMuted, fontSize = 12.sp)
                if (subject.schedule.isNotBlank()) Text(subject.schedule, color = AppMuted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Text("Abrir asignatura  →", color = AppLilac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AppLilac) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = AppMuted) }
        }
    }
}

@Composable
private fun SubjectFormDialog(initial: Subject?, onDismiss: () -> Unit, onSave: (Subject) -> Unit) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var code by remember(initial) { mutableStateOf(initial?.code.orEmpty()) }
    var professor by remember(initial) { mutableStateOf(initial?.professor.orEmpty()) }
    var section by remember(initial) { mutableStateOf(initial?.section.orEmpty()) }
    var semester by remember(initial) { mutableStateOf(initial?.semester.orEmpty()) }
    var schedule by remember(initial) { mutableStateOf(initial?.schedule.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nueva asignatura" else "Editar asignatura") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(name, { name = it; error = false }, label = { Text("Nombre del ramo *") }, singleLine = true, isError = error) }
                item { OutlinedTextField(code, { code = it }, label = { Text("Sigla") }, singleLine = true) }
                item { OutlinedTextField(professor, { professor = it }, label = { Text("Profesor") }, singleLine = true) }
                item { OutlinedTextField(section, { section = it }, label = { Text("Sección") }, singleLine = true) }
                item { OutlinedTextField(semester, { semester = it }, label = { Text("Semestre") }, singleLine = true) }
                item { OutlinedTextField(schedule, { schedule = it }, label = { Text("Horario") }) }
                item { OutlinedTextField(notes, { notes = it }, label = { Text("Información adicional") }, minLines = 2) }
                if (error) item { Text("El nombre del ramo es obligatorio.", color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank()) error = true
                else onSave(Subject(initial?.id ?: 0, name.trim(), code.trim(), professor.trim(), section.trim(), semester.trim(), schedule.trim(), notes.trim()))
            }, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
