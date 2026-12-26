package cl.jussox.appestudiante.ui.subjects

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import cl.jussox.appestudiante.data.repository.AttendanceRepositoryImpl
import cl.jussox.appestudiante.domain.model.AttendanceRecord
import cl.jussox.appestudiante.domain.repository.AttendanceConfig
import cl.jussox.appestudiante.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AttendanceScreen(subjectId: Long) {
 val context = LocalContext.current
 val dao = remember { AppDatabase.getInstance(context).attendanceDao() }
 val repository = remember(dao) { AttendanceRepositoryImpl(dao) }
 val vm: AttendanceViewModel = viewModel(key = "attendance-$subjectId", factory = AttendanceViewModelFactory(subjectId,repository))
 val records by vm.records.collectAsState()
 val config by vm.config.collectAsState()
 var showConfig by remember { mutableStateOf(false) }
 var showRecord by remember { mutableStateOf(false) }
 var editing by remember { mutableStateOf<AttendanceRecord?>(null) }
 var deleting by remember { mutableStateOf<AttendanceRecord?>(null) }
 val minimum = config?.minimumPercent ?: 70.0
 val held = config?.classesHeld ?: records.size
 val total = config?.totalClasses ?: 0
 val present = records.count { it.status == "PRESENTE" }
 val absent = records.count { it.status == "AUSENTE" }
 val justified = records.count { it.status == "JUSTIFICADA" }
 val percent = if (held > 0) (present * 100.0 / held).coerceAtMost(100.0) else 0.0
 val allowedAbsences = if (total > 0) (total * (1.0 - minimum / 100.0)).toInt() else 0
 val remainingAbsences = (allowedAbsences - absent).coerceAtLeast(0)
 LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 130.dp, top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
  item { Text("Asistencia", color = AppText, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
  item {
   Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
     Text("Asistencia actual", color = AppText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
     Text(String.format(Locale("es","CL"), "%.1f%%", percent), color = AppLilac, fontSize = 30.sp, fontWeight = FontWeight.Bold)
     LinearProgressIndicator(progress = { (percent / 100.0).toFloat() }, modifier = Modifier.fillMaxWidth(), color = AppLilac)
     Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Presentes: $present", color = AppMuted); Text("Ausentes: $absent", color = AppMuted) }
     Text("Justificadas: $justified", color = AppMuted)
     HorizontalDivider(color = AppMuted.copy(alpha = .25f))
     Text(if (total > 0) "Ausencias permitidas restantes: $remainingAbsences de $allowedAbsences" else "Configura el total de clases para calcular tus ausencias permitidas.", color = AppLilac, fontWeight = FontWeight.SemiBold)
     Text("Clases dictadas al corte: $held · Total planificado: ${if(total > 0) total else "Sin configurar"}", color = AppMuted, fontSize = 12.sp)
     Text("Mínimo requerido: ${minimum.toInt()}% · Corte: ${config?.cutoffDate?.ifBlank { "Sin definir" } ?: "Sin definir"}", color = AppMuted, fontSize = 12.sp)
     OutlinedButton(onClick = { showConfig = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Edit, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Configurar asistencia") }
    }
   }
  }
  item { Button(onClick = { editing = null; showRecord = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AppLilac)) { Icon(Icons.Default.Add, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Registrar clase") } }
  item { Text("Historial de clases (${records.size})", color = AppText, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
  if (records.isEmpty()) item { Text("Aún no hay clases registradas. Agrega cada clase para llevar el historial.", color = AppMuted) }
  items(records, key = { it.id }) { record ->
   Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
     Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(record.date, color = AppText, fontWeight = FontWeight.SemiBold)
      Text(record.status.lowercase().replaceFirstChar { it.uppercase() }, color = when(record.status) { "PRESENTE" -> AppLilac; "AUSENTE" -> MaterialTheme.colorScheme.error; else -> AppMuted })
      if(record.note.isNotBlank()) Text(record.note, color = AppMuted, fontSize = 12.sp)
     }
     IconButton(onClick = { editing = record; showRecord = true }) { Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AppLilac) }
     IconButton(onClick = { deleting = record }) { Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = AppMuted) }
    }
   }
  }
 }
 if(showConfig) AttendanceConfigDialog(config, { showConfig = false }) { min, h, t, date -> vm.saveConfig(min,h,t,date); showConfig = false }
 if(showRecord) AttendanceRecordDialog(editing, subjectId, { showRecord = false; editing = null }) { vm.saveRecord(it); showRecord = false; editing = null }
 deleting?.let { record -> AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Eliminar registro") }, text = { Text("¿Eliminar la clase del ${record.date}?") }, confirmButton = { TextButton(onClick = { vm.deleteRecord(record); deleting = null }) { Text("Eliminar") } }, dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }) }
}

@Composable
private fun AttendanceConfigDialog(config: AttendanceConfig?, onDismiss: () -> Unit, onSave: (Double,Int,Int,String) -> Unit) {
 var minimum by remember(config) { mutableStateOf((config?.minimumPercent ?: 70.0).toString()) }
 var held by remember(config) { mutableStateOf((config?.classesHeld ?: 0).toString()) }
 var total by remember(config) { mutableStateOf((config?.totalClasses ?: 0).toString()) }
 var cutoff by remember(config) { mutableStateOf(config?.cutoffDate.orEmpty()) }
 var error by remember { mutableStateOf("") }
 AlertDialog(onDismissRequest = onDismiss, title = { Text("Configurar asistencia") }, text = {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
   OutlinedTextField(minimum,{minimum=it},label={Text("Asistencia mínima (%)")},singleLine=true)
   OutlinedTextField(held,{held=it},label={Text("Clases dictadas al corte")},singleLine=true)
   OutlinedTextField(total,{total=it},label={Text("Total de clases planificadas")},singleLine=true)
   OutlinedTextField(cutoff,{cutoff=it},label={Text("Fecha de corte")},singleLine=true)
   if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error)
  }
 },confirmButton={ Button(onClick={
  val m=minimum.replace(",",".").toDoubleOrNull(); val h=held.toIntOrNull(); val t=total.toIntOrNull()
  error=when { m==null || m !in 1.0..100.0 -> "El mínimo debe estar entre 1 y 100%."; h==null || h<0 -> "Ingresa las clases dictadas."; t==null || t<0 || t<h -> "El total debe ser igual o mayor que las clases dictadas."; else -> "" }
  if(error.isBlank()) onSave(m!!,h!!,t!!,cutoff.trim())
 },colors=ButtonDefaults.buttonColors(containerColor=AppLilac)){Text("Guardar")} },dismissButton={TextButton(onClick=onDismiss){Text("Cancelar")}})
}

@Composable
private fun AttendanceRecordDialog(initial: AttendanceRecord?, subjectId: Long, onDismiss: () -> Unit, onSave: (AttendanceRecord) -> Unit) {
 var date by remember(initial) { mutableStateOf(initial?.date ?: LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))) }
 var status by remember(initial) { mutableStateOf(initial?.status ?: "PRESENTE") }
 var note by remember(initial) { mutableStateOf(initial?.note.orEmpty()) }
 AlertDialog(onDismissRequest=onDismiss,title={Text(if(initial==null) "Registrar clase" else "Editar clase")},text={
  Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
   OutlinedTextField(date,{date=it},label={Text("Fecha (DD-MM-AAAA)")},singleLine=true)
   listOf("PRESENTE","AUSENTE","JUSTIFICADA").forEach { value -> FilterChip(selected=status==value,onClick={status=value},label={Text(value.lowercase().replaceFirstChar { it.uppercase() })}) }
   OutlinedTextField(note,{note=it},label={Text("Observaciones (opcional)")},minLines=2)
  }
 },confirmButton={Button(onClick={onSave(AttendanceRecord(initial?.id ?: 0,subjectId,date.trim(),status,note.trim()))},colors=ButtonDefaults.buttonColors(containerColor=AppLilac)){Text("Guardar")} },dismissButton={TextButton(onClick=onDismiss){Text("Cancelar")}})
}
