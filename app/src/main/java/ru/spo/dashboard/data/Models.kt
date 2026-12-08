package ru.spo.dashboard.data

data class Lesson(val time: String, val subject: String, val room: String, val teacher: String)
data class Grade(val subject: String, val value: Int, val date: String, val type: String)
data class Task(val subject: String, val title: String, val due: String)

/** Всё, что в HTML лежало в объекте `data`. */
data class AppData(
    val schedule: Map<String, List<Lesson>>,
    val grades: List<Grade>,
    val tasks: List<Task>,
) {
    /** Аналог `average` из HTML: null = «—». */
    val average: Double?
        get() = if (grades.isEmpty()) null else grades.sumOf { it.value }.toDouble() / grades.size
}

val WEEK_DAYS = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница")
