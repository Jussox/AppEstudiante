package cl.jussox.appestudiante.ui.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.ui.components.EmptyStateCard
import cl.jussox.appestudiante.ui.components.SectionHeading
import cl.jussox.appestudiante.ui.theme.AppMuted

@Composable
fun SubjectsScreen(contentPadding: PaddingValues) {
    Column(
        Modifier.fillMaxSize().padding(contentPadding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Mis asignaturas", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Organiza cada ramo en su propio espacio.", color = AppMuted)
        SectionHeading("Todos tus ramos")
        EmptyStateCard(
            "Todavía no tienes asignaturas",
            "Aquí podrás agregar tus ramos y acceder a sus notas, asistencia, documentos y apuntes.",
            Icons.Default.MenuBook
        )
    }
}
