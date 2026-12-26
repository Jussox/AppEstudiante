package cl.jussox.appestudiante.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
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
fun CalendarScreen(contentPadding: PaddingValues) {
    Column(
        Modifier.fillMaxSize().padding(contentPadding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Calendario", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Pruebas, trabajos y fechas importantes en un solo lugar.", color = AppMuted)
        SectionHeading("Próximas actividades")
        EmptyStateCard(
            "No hay actividades registradas",
            "Tus evaluaciones y entregas aparecerán aquí cuando las agregues.",
            Icons.Default.CalendarMonth
        )
    }
}
