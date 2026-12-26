package cl.jussox.appestudiante

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF171421)
private val Surface = Color(0xFF292538)
private val SurfaceAlt = Color(0xFF342D45)
private val Lilac = Color(0xFFC18BFF)
private val TextMain = Color(0xFFF7F2FC)
private val TextMuted = Color(0xFFBDB5C9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AcademicApp() }
    }
}

@Composable
fun AcademicApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Background,
            surface = Surface,
            primary = Lilac,
            onBackground = TextMain,
            onSurface = TextMain
        )
    ) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = Surface) {
                    val items = listOf(
                        "Inicio" to Icons.Default.Home,
                        "Asignaturas" to Icons.Default.MenuBook,
                        "Calendario" to Icons.Default.CalendarMonth,
                        "Avisos" to Icons.Default.Notifications
                    )
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.second, contentDescription = item.first) },
                            label = { Text(item.first, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lilac,
                                selectedTextColor = Lilac,
                                indicatorColor = SurfaceAlt,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding))
                else -> PlaceholderScreen(
                    title = listOf("Inicio", "Asignaturas", "Calendario", "Recordatorios")[selectedTab],
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("¡Hola! 👋", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    Text("Duoc UC · Ingeniería en Informática", color = TextMuted, fontSize = 13.sp)
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = TextMain)
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(22.dp)).padding(18.dp)
            ) {
                Text("Resumen del semestre", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryItem("Pruebas", "0", Icons.Default.Assignment, Modifier.weight(1f))
                    SummaryItem("Entregas", "0", Icons.Default.EventAvailable, Modifier.weight(1f))
                    SummaryItem("Avisos", "0", Icons.Default.Notifications, Modifier.weight(1f))
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Próximos eventos", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Ver todo", color = Lilac, fontSize = 13.sp)
            }
        }
        item { EmptyCard("Aún no tienes eventos", "Agrega pruebas, trabajos o recordatorios para verlos aquí.", Icons.Default.Event) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Mis asignaturas", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Ver todas", color = Lilac, fontSize = 13.sp)
            }
        }
        item { EmptyCard("Tu espacio académico", "Agrega tu primera asignatura para organizar notas, asistencia y documentos.", Icons.Default.MenuBook) }
        item {
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Color(0xFF24172F))
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar asignatura", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Column(
        modifier.background(SurfaceAlt, RoundedCornerShape(16.dp)).padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Lilac)
        Spacer(Modifier.height(6.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 11.sp, color = TextMuted)
    }
}

@Composable
private fun EmptyCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).background(SurfaceAlt, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Lilac)
        }
        Spacer(Modifier.width(13.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
    }
}
