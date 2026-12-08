package ru.spo.dashboard.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Бывший объект `titles` + кнопки навигации из HTML. */
enum class Page(val label: String, val title: String, val subtitle: String, val icon: ImageVector) {
    Home("Главная", "Добро пожаловать 👋", "Твоя учёба — в одном месте", Icons.Filled.Home),
    Schedule("Расписание", "Расписание", "План занятий на неделю", Icons.Filled.DateRange),
    Grades("Оценки", "Оценки", "История твоей успеваемости", Icons.Filled.Star),
    Tasks("Задания", "Задания", "Не забудь про дедлайны", Icons.Filled.Check),
    Settings("Настройки", "Настройки", "Персонализируй приложение", Icons.Filled.Settings),
}

@Composable
fun SpoApp(vm: AppViewModel) {
    val data by vm.data.collectAsState()
    val accent by vm.accent.collectAsState()
    val dark by vm.dark.collectAsState()
    val portalDone by vm.portalDone.collectAsState()
    var page by rememberSaveable { mutableStateOf(Page.Home) }
    var showPortal by rememberSaveable { mutableStateOf(false) }

    SpoTheme(accent = Color(accent), dark = dark) {
        // 1) Первый запуск / после выхода: вход через сайт АСУ РСО
        if (!portalDone) {
            PortalScreen(
                hint = "Войди на сайте АСУ РСО. Пароль вводится только на сайте — приложение его не видит.",
                confirmLabel = "Я вошёл — продолжить",
                onConfirm = vm::finishPortal,
                skipLabel = "Пропустить (демо)",
                onSkip = vm::finishPortal,
            )
            return@SpoTheme
        }
        // 2) Сайт АСУ РСО внутри приложения (Настройки → Открыть АСУ РСО)
        if (showPortal) {
            PortalScreen(
                hint = "АСУ РСО",
                confirmLabel = "Закрыть",
                onConfirm = { showPortal = false },
            )
            return@SpoTheme
        }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Page.entries.forEach { p ->
                        NavigationBarItem(
                            selected = p == page,
                            onClick = { page = p },
                            icon = { Icon(p.icon, contentDescription = p.label) },
                            label = { Text(p.label, fontSize = 11.sp) },
                        )
                    }
                }
            },
        ) { inner ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
            ) {
                // Шапка (.top)
                if (page == Page.Home) {
                    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru")))
                    Text(today, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
                Text(page.title, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text(page.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 20.dp))

                when (page) {
                    Page.Home -> HomeScreen(data, go = { page = it })
                    Page.Schedule -> ScheduleScreen(data)
                    Page.Grades -> GradesScreen(data)
                    Page.Tasks -> TasksScreen(data)
                    Page.Settings -> SettingsScreen(
                        accent = accent,
                        dark = dark,
                        onAccent = vm::setAccent,
                        onDark = vm::setDark,
                        onImportText = vm::importText,
                        onReset = vm::resetDemo,
                        onOpenPortal = { showPortal = true },
                        onLogout = vm::logoutPortal,
                    )
                }
            }
        }
    }
}
