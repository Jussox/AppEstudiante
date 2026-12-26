package cl.jussox.appestudiante.ui.subjects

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.jussox.appestudiante.data.local.AppDatabase
import cl.jussox.appestudiante.data.repository.EvaluationRepositoryImpl
import cl.jussox.appestudiante.domain.model.Evaluation
import cl.jussox.appestudiante.domain.model.ExamSettings
import cl.jussox.appestudiante.data.repository.ExamSettingsRepositoryImpl
import cl.jussox.appestudiante.domain.usecase.ObserveExamSettingsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveExamSettingsUseCase
import cl.jussox.appestudiante.domain.usecase.DeleteEvaluationUseCase
import cl.jussox.appestudiante.domain.usecase.ObserveEvaluationsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveEvaluationUseCase
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppText
import java.util.Locale

@Composable
fun GradesScreen(subjectId: Long) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).evaluationDao() }
    val repository = remember(dao) { EvaluationRepositoryImpl(dao) }
    val factory = remember(repository, subjectId) {
        EvaluationsViewModelFactory(
            subjectId,
            ObserveEvaluationsUseCase(repository),
            SaveEvaluationUseCase(repository),
            DeleteEvaluationUseCase(repository)
        )
    }
    val vm: EvaluationsViewModel = viewModel(key = "grades-$subjectId", factory = factory)
    val evaluations by vm.evaluations.collectAsState()
    val examRepository = remember { ExamSettingsRepositoryImpl(AppDatabase.getInstance(context).examSettingsDao()) }
    val examFactory = remember(examRepository, subjectId) { ExamSettingsViewModelFactory(subjectId, ObserveExamSettingsUseCase(examRepository), SaveExamSettingsUseCase(examRepository)) }
    val examVm: ExamSettingsViewModel = viewModel(key = "exam-settings-$subjectId", factory = examFactory)
    val storedExamSettings by examVm.settings.collectAsState()
    val examSettings = storedExamSettings ?: ExamSettings(subjectId)
    var showExamDialog by remember { mutableStateOf(false) }
    var showForm by remember { mutableStateOf(false) }
    var presetEvaluationName by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Evaluation?>(null) }
    var deleting by remember { mutableStateOf<Evaluation?>(null) }
    var targetText by remember { mutableStateOf("4,0") }

    val totalWeight = evaluations.sumOf { it.weight }
    val graded = evaluations.filter { it.grade != null }
    val completedWeight = graded.sumOf { it.weight }
    val weightedPoints = graded.sumOf { it.grade!! * it.weight }
    val currentAverage = if (completedWeight > 0.0) weightedPoints / completedWeight else null
    val remainingWeight = (100.0 - completedWeight).coerceAtLeast(0.0)
    val target = targetText.replace(",", ".").toDoubleOrNull()
    val required = if (target != null && remainingWeight > 0.0001) (target * 100.0 - weightedPoints) / remainingWeight else null
    val examFraction = examSettings.examWeight / 100.0
    val requiredExam = if (target != null && currentAverage != null && examFraction > 0.0) (target - currentAverage * (1.0 - examFraction)) / examFraction else null
    val finalWithExam = if (currentAverage != null && examSettings.examGrade != null) currentAverage * (1.0 - examFraction) + examSettings.examGrade * examFraction else null

    Scaffold(
        containerColor = AppBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                containerColor = AppLilac,
                contentColor = AppBackground
            ) { Icon(Icons.Default.Add, contentDescription = "Agregar evaluación") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Calificaciones", color = AppText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Agrega pruebas, exámenes, presentaciones o entregas. Configura sus porcentajes; entre todas deben sumar 100%.", color = AppMuted, fontSize = 13.sp)
            }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resumen de notas", color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        SummaryLine("Promedio ponderado de notas ingresadas", currentAverage?.let { formatGrade(it) } ?: "Sin notas")
                        SummaryLine("Ponderación ingresada", "${formatNumber(totalWeight)}% de 100%")
                        SummaryLine("Ponderación calificada", "${formatNumber(completedWeight)}%")
                        SummaryLine("Ponderación pendiente", "${formatNumber(remainingWeight)}%")
                        if (totalWeight > 100.0001) {
                            Text("La suma de ponderaciones supera el 100%. Edita alguna evaluación.", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Calculadora de nota final", color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it },
                            label = { Text("Nota objetivo para aprobar") },
                            supportingText = { Text("Nota mínima predeterminada: 4,0. Puedes cambiarla para simular.") },
                            singleLine = true
                        )
                        when {
                            totalWeight > 100.0001 -> Text("Ajusta las ponderaciones para poder calcular.", color = AppMuted)
                            remainingWeight <= 0.0001 -> Text("Promedio del ramo: ${currentAverage?.let { formatGrade(it) } ?: "—"}. El examen se calcula por separado abajo.", color = AppLilac)
                            target == null || target !in 1.0..7.0 -> Text("Ingresa una nota objetivo entre 1,0 y 7,0.", color = AppMuted)
                            required != null && required > 7.0 -> Text("Necesitarías ${formatGrade(required)} de promedio en lo pendiente. No alcanza con la escala máxima de 7,0.", color = AppMuted)
                            required != null && required < 1.0 -> Text("Ya tienes el objetivo asegurado, incluso con un 1,0 en lo pendiente.", color = AppLilac)
                            else -> Text(
                                if (onlyPendingIsExam) "Para alcanzar la nota ${formatGrade(target ?: 4.0)}, necesitas ${formatGrade(required ?: 0.0)} en el examen."
                                else "Necesitas aproximadamente ${formatGrade(required ?: 0.0)} de promedio en el ${formatNumber(remainingWeight)}% pendiente.",
                                color = AppLilac, fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Evaluaciones (${evaluations.size})", color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Las evaluaciones del ramo suman el 100%. El examen final tiene una ponderación independiente.", color = AppMuted, fontSize = 12.sp)
                    Button(onClick = { showExamDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) {
                        Text(if (storedExamSettings == null) "＋ Configurar examen final" else "Editar examen final")
                    }
                    if (evaluations.isEmpty()) Text("O presiona + para agregar otra evaluación.", color = AppMuted, fontSize = 13.sp)
                }
            }
            item { ExamCalculatorCard(currentAverage, examSettings, target ?: 4.0, requiredExam, finalWithExam) { showExamDialog = true } }
            items(evaluations, key = { it.id }) { evaluation ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(evaluation.name, color = AppText, fontWeight = FontWeight.SemiBold)
                            Text("Ponderación: ${formatNumber(evaluation.weight)}%", color = AppMuted, fontSize = 12.sp)
                            Text(evaluation.grade?.let { "Nota: ${formatGrade(it)}" } ?: "Pendiente de calificación", color = if (evaluation.grade == null) AppMuted else AppLilac, fontSize = 14.sp)
                            if (evaluation.notes.isNotBlank()) Text(evaluation.notes, color = AppMuted, fontSize = 12.sp)
                        }
                        IconButton(onClick = { editing = evaluation; showForm = true }) { Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AppLilac) }
                        IconButton(onClick = { deleting = evaluation }) { Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = AppMuted) }
                    }
                }
            }
        }
    }

    if (showExamDialog) {
        ExamSettingsDialog(examSettings, { showExamDialog = false }, { examVm.save(it); showExamDialog = false })
    }
    if (showForm) {
        EvaluationFormDialog(
            initial = editing,
            subjectId = subjectId,
            existingWeight = totalWeight - (editing?.weight ?: 0.0),
            initialName = presetEvaluationName,
            onDismiss = { showForm = false; editing = null; presetEvaluationName = "" },
            onSave = { vm.save(it); showForm = false; editing = null; presetEvaluationName = "" }
        )
    }
    deleting?.let { evaluation ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Eliminar evaluación") },
            text = { Text("¿Quieres eliminar «${evaluation.name}»?") },
            confirmButton = { TextButton(onClick = { vm.delete(evaluation); deleting = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = AppMuted, fontSize = 12.sp)
        Text(value, color = AppText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EvaluationFormDialog(
    initial: Evaluation?,
    subjectId: Long,
    existingWeight: Double,
    initialName: String = "",
    onDismiss: () -> Unit,
    onSave: (Evaluation) -> Unit
) {
    var name by remember(initial, initialName) { mutableStateOf(initial?.name ?: initialName) }
    var weightText by remember(initial) { mutableStateOf(initial?.weight?.toString()?.replace(".", ",").orEmpty()) }
    var gradeText by remember(initial) { mutableStateOf(initial?.grade?.toString()?.replace(".", ",").orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nueva evaluación" else "Editar evaluación") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it; error = "" }, label = { Text("Nombre *") }, singleLine = true)
                OutlinedTextField(weightText, { weightText = it; error = "" }, label = { Text("Ponderación (%) *") }, singleLine = true)
                OutlinedTextField(gradeText, { gradeText = it; error = "" }, label = { Text("Nota (opcional)") }, supportingText = { Text("Deja vacío si aún no tienes calificación.") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Observaciones") }, minLines = 2)
                if (error.isNotBlank()) Text(error, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                val weight = weightText.replace(",", ".").toDoubleOrNull()
                val grade = if (gradeText.isBlank()) null else gradeText.replace(",", ".").toDoubleOrNull()
                error = when {
                    name.isBlank() -> "Escribe el nombre de la evaluación."
                    weight == null || weight <= 0.0 || weight > 100.0 -> "La ponderación debe ser mayor que 0 y hasta 100."
                    existingWeight + weight > 100.0001 -> "La suma de ponderaciones no puede superar el 100%."
                    gradeText.isNotBlank() && (grade == null || grade !in 1.0..7.0) -> "La nota debe estar entre 1,0 y 7,0."
                    else -> ""
                }
                if (error.isBlank()) onSave(Evaluation(initial?.id ?: 0, subjectId, name.trim(), weight!!, grade, notes.trim()))
            }, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

private fun formatNumber(value: Double): String = String.format(Locale("es", "CL"), "%.1f", value)
private fun formatGrade(value: Double): String = String.format(Locale("es", "CL"), "%.1f", value)

@Composable
private fun ExamCalculatorCard(courseAverage: Double?, settings: ExamSettings, targetGrade: Double, requiredGrade: Double?, finalGrade: Double?, onConfigure: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Examen final", color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("La ponderación del examen es independiente del 100% de las evaluaciones del ramo.", color = AppMuted, fontSize = 12.sp)
            SummaryLine("Promedio del ramo", courseAverage?.let { formatGrade(it) } ?: "Registra notas primero")
            SummaryLine("Ponderación del examen", "${formatNumber(settings.examWeight)}%")
            SummaryLine("Nota objetivo final", formatGrade(targetGrade))
            when {
                courseAverage == null -> Text("Agrega notas a las evaluaciones del ramo para calcular el examen.", color = AppMuted, fontSize = 13.sp)
                settings.examGrade != null -> {
                    SummaryLine("Nota del examen", formatGrade(settings.examGrade))
                    SummaryLine("Nota final estimada", finalGrade?.let { formatGrade(it) } ?: "—")
                    Text(if ((finalGrade ?: 0.0) >= targetGrade) "¡Alcanzas la nota objetivo!" else "No alcanzas todavía la nota objetivo.", color = AppLilac, fontWeight = FontWeight.SemiBold)
                }
                requiredGrade == null -> Text("Configura una ponderación de examen mayor que 0%.", color = AppMuted)
                requiredGrade > 7.0 -> Text("Necesitarías ${formatGrade(requiredGrade)} en el examen. No es posible con la escala máxima de 7,0.", color = AppMuted, fontWeight = FontWeight.SemiBold)
                requiredGrade <= 1.0 -> Text("Ya tienes el objetivo asegurado incluso con un 1,0 en el examen.", color = AppLilac, fontWeight = FontWeight.SemiBold)
                else -> Text("Para alcanzar un ${formatGrade(targetGrade)} final, necesitas un ${formatGrade(requiredGrade)} en el examen.", color = AppLilac, fontWeight = FontWeight.Bold)
            }
            Button(onClick = onConfigure, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Text(if (settings.examGrade == null) "Configurar examen" else "Editar examen") }
        }
    }
}

@Composable
private fun ExamSettingsDialog(initial: ExamSettings, onDismiss: () -> Unit, onSave: (ExamSettings) -> Unit) {
    var weightText by remember(initial) { mutableStateOf(initial.examWeight.toString().replace(".", ",")) }
    var gradeText by remember(initial) { mutableStateOf(initial.examGrade?.toString()?.replace(".", ",").orEmpty()) }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configurar examen final") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Este porcentaje es independiente del 100% de las evaluaciones del ramo.", color = AppMuted, fontSize = 12.sp)
                OutlinedTextField(weightText, { weightText = it; error = "" }, label = { Text("Ponderación del examen (%)") }, singleLine = true)
                OutlinedTextField(gradeText, { gradeText = it; error = "" }, label = { Text("Nota del examen (opcional)") }, supportingText = { Text("Déjala vacía hasta rendirlo.") }, singleLine = true)
                if (error.isNotBlank()) Text(error, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                val weight = weightText.replace(",", ".").toDoubleOrNull()
                val grade = if (gradeText.isBlank()) null else gradeText.replace(",", ".").toDoubleOrNull()
                error = when {
                    weight == null || weight <= 0.0 || weight > 100.0 -> "La ponderación debe estar entre 0 y 100."
                    gradeText.isNotBlank() && (grade == null || grade !in 1.0..7.0) -> "La nota debe estar entre 1,0 y 7,0."
                    else -> ""
                }
                if (error.isBlank()) onSave(ExamSettings(initial.subjectId, weight!!, grade, initial.targetFinalGrade))
            }, colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
