package cl.jussox.appestudiante.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.domain.model.Subject
import cl.jussox.appestudiante.ui.calendar.CalendarScreen
import cl.jussox.appestudiante.ui.home.HomeScreen
import cl.jussox.appestudiante.ui.reminders.RemindersScreen
import cl.jussox.appestudiante.ui.settings.SettingsScreen
import cl.jussox.appestudiante.ui.subjects.SubjectDetailScreen
import cl.jussox.appestudiante.ui.subjects.SubjectsScreen
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppSurfaceAlt

private data class NavigationItem(val label: String, val icon: ImageVector)

@Composable
fun AppNavigation() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var openedSubject by remember { mutableStateOf<Subject?>(null) }
    var showingReminders by remember { mutableStateOf(false) }
    val items = listOf(
        NavigationItem("Inicio", Icons.Default.Home),
        NavigationItem("Asignaturas", Icons.Default.MenuBook),
        NavigationItem("Calendario", Icons.Default.CalendarMonth),
        NavigationItem("Perfil", Icons.Default.Person)
    )

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            if (openedSubject == null && !showingReminders) {
                NavigationBar(containerColor = AppSurface) {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppLilac,
                                selectedTextColor = AppLilac,
                                indicatorColor = AppSurfaceAlt,
                                unselectedIconColor = AppMuted,
                                unselectedTextColor = AppMuted
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        when {
            openedSubject != null -> SubjectDetailScreen(
                subject = openedSubject!!,
                contentPadding = padding,
                onBack = { openedSubject = null }
            )
            showingReminders -> RemindersScreen(
                contentPadding = padding,
                onBack = { showingReminders = false }
            )
            else -> when (selectedTab) {
                0 -> HomeScreen(
                    contentPadding = padding,
                    onOpenSubjects = { selectedTab = 1 },
                    onOpenCalendar = { selectedTab = 2 },
                    onOpenReminders = { showingReminders = true }
                )
                1 -> SubjectsScreen(padding, onOpenSubject = { openedSubject = it })
                2 -> CalendarScreen(padding)
                else -> SettingsScreen(
                    contentPadding = padding,
                    onOpenReminders = { showingReminders = true }
                )
            }
        }
    }
}
