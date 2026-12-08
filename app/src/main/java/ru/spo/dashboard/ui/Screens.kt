package ru.spo.dashboard.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.spo.dashboard.WebReferenceActivity
import ru.spo.dashboard.data.AppData
import ru.spo.dashboard.data.WEEK_DAYS
import java.time.LocalDate

const val PORTAL_URL = "https://spo.asurso.ru"

// ───────────────────────── Главная ─────────────────────────
@Composable
fun HomeScreen(data: AppData, go: (Page) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Ближайшие занятия: как в HTML — первые 3 урока из всех дней
        SpoCard {
            CardHead("Ближайшие занятия") { Pill("Сегодня") }
            val lessons = data.schedule.values.flatten().take(3)
            if (lessons.isEmpty()) EmptyText("Импортируй расписание, чтобы увидеть занятия")
            lessons.forEachIndexed { i, l ->
                if (i > 0) Divider()
                LessonRow(l)
            }
        }

        // Успеваемость
        SpoCard {
            CardHead("Успеваемость") { Pill("Средний балл") }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(58.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) { Text("★", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary) }
                Column {
                    Text(
                        data.average?.let { "%.2f".format(java.util.Locale.US, it) } ?: "—",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text("по текущим оценкам", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Notice("Показатель рассчитан по оценкам, загруженным в приложение.")
        }

        SpoCard {
            CardHead("Последние оценки") { TextButton(onClick = { go(Page.Grades) }) { Text("Все →") } }
            val g = data.grades.take(4)
            if (g.isEmpty()) EmptyText("Нет оценок")
            g.forEachIndexed { i, it -> if (i > 0) Divider(); GradeShortRow(it) }
        }

        SpoCard {
            CardHead("Задания") { TextButton(onClick = { go(Page.Tasks) }) { Text("Все →") } }
            val t = data.tasks.take(3)
            if (t.isEmpty()) EmptyText("Нет заданий")
            t.forEachIndexed { i, it -> if (i > 0) Divider(); TaskShortRow(it) }
        }

        SpoCard {
            CardHead("Быстрые действия")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { go(Page.Schedule) }, modifier = Modifier.fillMaxWidth()) { Text("Посмотреть расписание") }
                OutlinedButton(onClick = { go(Page.Grades) }, modifier = Modifier.fillMaxWidth()) { Text("Открыть журнал") }
                OutlinedButton(onClick = { go(Page.Settings) }, modifier = Modifier.fillMaxWidth()) { Text("Настроить оформление") }
            }
        }
    }
}

// ───────────────────────── Расписание ─────────────────────────
@Composable
fun ScheduleScreen(data: AppData) {
    // По умолчанию — сегодняшний день (пн–пт), иначе понедельник
    val todayIdx = LocalDate.now().dayOfWeek.value - 1
    var day by rememberSaveable { mutableStateOf(WEEK_DAYS.getOrElse(todayIdx) { WEEK_DAYS[0] }) }

    SpoCard {
        CardHead("Расписание занятий") { Pill("Демо-данные") }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WEEK_DAYS.forEach { d ->
                FilterChip(selected = d == day, onClick = { day = d }, label = { Text(d) })
            }
        }
        val lessons = data.schedule[day].orEmpty()
        Column(Modifier.padding(top = 8.dp)) {
            if (lessons.isEmpty()) EmptyText("На этот день занятий нет")
            lessons.forEachIndexed { i, l -> if (i > 0) Divider(); LessonRow(l) }
        }
    }
}

// ───────────────────────── Оценки ─────────────────────────
@Composable
fun GradesScreen(data: AppData) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("") } // "" = все
    val shown = data.grades.filter {
        it.subject.contains(query, ignoreCase = true) && (filter.isEmpty() || it.value.toString() == filter)
    }

    SpoCard {
        CardHead("Журнал оценок") { Pill("${shown.size} записей") }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Поиск по предмету…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("" to "Все оценки", "5" to "5", "4" to "4", "3" to "3", "2" to "2").forEach { (v, label) ->
                FilterChip(selected = filter == v, onClick = { filter = v }, label = { Text(label) })
            }
        }
        if (shown.isEmpty()) EmptyText("Ничего не найдено")
        shown.forEachIndexed { i, g ->
            if (i > 0) Divider()
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(g.subject, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${g.date} · ${g.type}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
                GradeBadge(g.value)
            }
        }
    }
}

// ───────────────────────── Задания ─────────────────────────
@Composable
fun TasksScreen(data: AppData) {
    SpoCard {
        CardHead("Домашние задания") { Pill("Список") }
        if (data.tasks.isEmpty()) EmptyText("Заданий пока нет")
        data.tasks.forEachIndexed { i, t -> if (i > 0) Divider(); TaskFullRow(t) }
    }
}

// ───────────────────────── Настройки ─────────────────────────
@Composable
fun SettingsScreen(
    accent: Int,
    dark: Boolean,
    onAccent: (Int) -> Unit,
    onDark: (Boolean) -> Unit,
    onImportText: (String) -> Boolean,
    onReset: () -> Unit,
    onOpenPortal: () -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val ok = runCatching {
                val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
                onImportText(text)
            }.getOrDefault(false)
            Toast.makeText(
                context,
                if (ok) "Данные импортированы в это приложение." else "Не удалось прочитать файл. Проверь формат JSON или CSV.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }
    val pick = { picker.launch(arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "application/octet-stream")) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SpoCard {
            CardHead("Внешний вид")
            Text("Цветовая тема", fontWeight = FontWeight.SemiBold)
            Text("Выбери акцент приложения", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                Modifier.padding(vertical = 12.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                AccentColors.forEach { c ->
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(c))
                            .border(
                                width = if (c == accent) 3.dp else 1.dp,
                                color = if (c == accent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                shape = CircleShape,
                            )
                            .clickable { onAccent(c) },
                    )
                }
            }
            Divider()
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Тёмная тема", fontWeight = FontWeight.SemiBold)
                    Text("Переключить оформление", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = dark, onCheckedChange = onDark)
            }
        }

        SpoCard {
            CardHead("Данные")
            Text(
                "Импортируй JSON с оценками, расписанием и заданиями. Файл обрабатывается локально на устройстве.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { pick() }, modifier = Modifier.fillMaxWidth()) { Text("Выбрать файл") }
                OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("Вернуть демо-данные") }
                OutlinedButton(onClick = onOpenPortal, modifier = Modifier.fillMaxWidth()) { Text("Открыть АСУ РСО") }
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Выйти из АСУ РСО") }
            }
            Notice("Логин и пароль вводятся только на сайте АСУ РСО в окне входа. Приложение их не видит и не сохраняет.")
        }

        SpoCard {
            CardHead("Формат импорта JSON")
            Text(
                """{
  "grades":[{"subject":"Математика","value":5,"date":"08.12.2026","type":"Практическая"}],
  "schedule":{"Понедельник":[{"time":"09:00","subject":"Математика","room":"204","teacher":"Иванов И.И."}]},
  "tasks":[{"subject":"История","title":"Подготовить конспект","due":"10.12.2026"}]
}""",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "CSV (только оценки): первая строка — заголовки subject,value,date,type",
                modifier = Modifier.padding(top = 10.dp),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SpoCard {
            CardHead("Для разработчика")
            Text("Исходный HTML в WebView — для сравнения с нативной версией.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(
                onClick = { context.startActivity(Intent(context, WebReferenceActivity::class.java)) },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) { Text("Открыть веб-версию (эталон)") }
        }
    }
}
