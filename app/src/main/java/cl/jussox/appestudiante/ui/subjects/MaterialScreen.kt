package cl.jussox.appestudiante.ui.subjects

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.jussox.appestudiante.data.local.AppDatabase
import cl.jussox.appestudiante.data.local.entity.MaterialFileEntity
import cl.jussox.appestudiante.data.local.entity.StudyNoteEntity
import cl.jussox.appestudiante.ui.theme.*

@Composable
fun MaterialScreen(subjectId: Long) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).materialDao() }
    val vm: MaterialViewModel = viewModel(
        key = "material-$subjectId",
        factory = MaterialViewModelFactory(subjectId, dao)
    )
    val files by vm.files.collectAsState()
    val notes by vm.notes.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<StudyNoteEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deletingFile by remember { mutableStateOf<MaterialFileEntity?>(null) }
    var deletingNote by remember { mutableStateOf<StudyNoteEntity?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { picked ->
            runCatching {
                val name = context.contentResolver.query(picked, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)) else null
                } ?: "Archivo adjunto"
                val mime = context.contentResolver.getType(picked) ?: "application/octet-stream"
                val extension = name.substringAfterLast('.', "").takeIf { it.isNotBlank() }?.let { ".$it" } ?: ""
                val directory = File(context.filesDir, "materials").apply { mkdirs() }
                val destination = File(directory, UUID.randomUUID().toString() + extension)
                val input = context.contentResolver.openInputStream(picked)
                    ?: throw IllegalStateException("No se pudo leer el archivo seleccionado")
                input.use { source -> destination.outputStream().use { target -> source.copyTo(target) } }
                vm.addFile(name, mime, destination.absolutePath)
            }.onFailure {
                android.widget.Toast.makeText(context, "No se pudo guardar una copia del archivo", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Material de la asignatura", color = AppText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Guarda tus archivos y organiza tus apuntes por unidad. Todo queda asociado a este ramo.", color = AppMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Documentos") }, leadingIcon = { Icon(Icons.Default.FolderOpen, null) })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Apuntes") }, leadingIcon = { Icon(Icons.Default.MenuBook, null) })
        }

        if (tab == 0) {
            Button(
                onClick = { picker.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppLilac)
            ) {
                Icon(Icons.Default.FolderOpen, null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar documento o foto")
            }
            Text("Puedes adjuntar PDF, Word, PowerPoint, Excel, imágenes y otros archivos.", color = AppMuted, style = MaterialTheme.typography.bodySmall)
            if (files.isEmpty()) EmptyMaterial("Todavía no hay documentos. Agrega archivos desde tu dispositivo.")
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(files, key = { it.id }) { file ->
                    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Description, null, tint = AppLilac)
                            Column(Modifier.weight(1f)) {
                                Text(file.name, color = AppText, fontWeight = FontWeight.SemiBold)
                                Text(file.mimeType.substringAfterLast('/'), color = AppMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = {
                                runCatching {
                                    val storedFile = File(file.uri)
                                    check(storedFile.exists()) { "El archivo ya no está disponible" }
                                    val contentUri = FileProvider.getUriForFile(
                                        context,
                                        context.packageName + ".fileprovider",
                                        storedFile
                                    )
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW).setDataAndType(contentUri, file.mimeType)
                                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    )
                                }.onFailure {
                                    android.widget.Toast.makeText(context, "No se pudo abrir el archivo. Comprueba que tengas una aplicación compatible.", android.widget.Toast.LENGTH_LONG).show()
                                }
                            }) { Icon(Icons.Default.OpenInNew, "Abrir", tint = AppLilac) }
                            IconButton(onClick = { deletingFile = file }) {
                                Icon(Icons.Default.DeleteOutline, "Eliminar", tint = AppMuted)
                            }
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = { editing = null; showEditor = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppLilac)
            ) { Text("+ Nuevo apunte") }
            if (notes.isEmpty()) EmptyMaterial("Todavía no hay apuntes. Puedes crear uno y asignarlo a una unidad.")
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(notes, key = { it.id }) { note ->
                    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(note.unit.ifBlank { "Sin unidad" }, color = AppLilac, style = MaterialTheme.typography.labelMedium)
                                Text(note.title, color = AppText, fontWeight = FontWeight.Bold)
                                Text(note.content, color = AppMuted, maxLines = 3)
                            }
                            Column {
                                TextButton(onClick = { editing = note; showEditor = true }) { Text("Editar") }
                                IconButton(onClick = { deletingNote = note }) {
                                    Icon(Icons.Default.DeleteOutline, "Eliminar", tint = AppMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false; editing = null },
            onSave = { unit, title, body ->
                vm.saveNote(StudyNoteEntity(id = editing?.id ?: 0, subjectId = subjectId, unit = unit, title = title, content = body))
                showEditor = false
                editing = null
            }
        )
    }

    deletingFile?.let { file ->
        AlertDialog(
            onDismissRequest = { deletingFile = null },
            title = { Text("Eliminar documento") },
            text = { Text("Se eliminará la copia guardada en AppEstudiante. El archivo original del teléfono no se modificará.") },
            confirmButton = {
                TextButton(onClick = { File(file.uri).delete(); vm.deleteFile(file); deletingFile = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deletingFile = null }) { Text("Cancelar") } }
        )
    }

    deletingNote?.let { note ->
        AlertDialog(
            onDismissRequest = { deletingNote = null },
            title = { Text("Eliminar apunte") },
            text = { Text("¿Quieres eliminar este apunte?") },
            confirmButton = {
                TextButton(onClick = { vm.deleteNote(note); deletingNote = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deletingNote = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun EmptyMaterial(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = AppSurface), shape = RoundedCornerShape(16.dp)) {
        Text(message, Modifier.padding(18.dp), color = AppMuted)
    }
}

@Composable
private fun NoteEditorDialog(
    initial: StudyNoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var unit by remember(initial) { mutableStateOf(initial?.unit.orEmpty()) }
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var body by remember(initial) { mutableStateOf(initial?.content.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo apunte" else "Editar apunte") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unidad o tema") }, singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true)
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Contenido") }, minLines = 5)
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = { onSave(unit.trim(), title.trim(), body.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = AppLilac)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
