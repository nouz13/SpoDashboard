package ru.spo.dashboard.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Разбор импорта (JSON или CSV) + сохранение/загрузка всего AppData как JSON.
 * Логика та же, что в importFile.onchange в HTML: что есть в файле — заменяет, чего нет — остаётся.
 */
object ImportParser {

    private class Partial(
        val schedule: Map<String, List<Lesson>>?,
        val grades: List<Grade>?,
        val tasks: List<Task>?,
    )

    /** Бросает исключение, если формат не читается (ViewModel поймает и покажет ошибку). */
    fun merge(current: AppData, text: String): AppData {
        val p = if (text.trimStart().startsWith("{")) parseJson(text) else parseCsv(text)
        return AppData(
            schedule = p.schedule ?: current.schedule,
            grades = p.grades ?: current.grades,
            tasks = p.tasks ?: current.tasks,
        )
    }

    fun fromJson(text: String): AppData {
        val p = parseJson(text)
        return AppData(p.schedule ?: emptyMap(), p.grades ?: emptyList(), p.tasks ?: emptyList())
    }

    private fun parseJson(text: String): Partial {
        val o = JSONObject(text)
        val grades = o.optJSONArray("grades")?.mapObjects { g ->
            Grade(
                subject = g.optString("subject", ""),
                value = g.optInt("value", 0),
                date = g.optString("date", "—"),
                type = g.optString("type", "—"),
            )
        }
        val schedule = o.optJSONObject("schedule")?.let { s ->
            s.keys().asSequence().associateWith { day ->
                s.optJSONArray(day)?.mapObjects { l ->
                    Lesson(
                        time = l.optString("time", "—"),
                        subject = l.optString("subject", "Занятие"),
                        room = l.optString("room", ""),
                        teacher = l.optString("teacher", ""),
                    )
                } ?: emptyList()
            }
        }
        val tasks = o.optJSONArray("tasks")?.mapObjects { t ->
            Task(
                subject = t.optString("subject", "Предмет"),
                title = t.optString("title", ""),
                due = t.optString("due", "Без срока"),
            )
        }
        return Partial(schedule, grades, tasks)
    }

    /** CSV — только оценки, заголовки: subject,value,date,type */
    private fun parseCsv(text: String): Partial {
        val lines = text.trim().lines().toMutableList()
        val headers = lines.removeAt(0).split(",").map { it.trim() }
        val grades = lines.filter { it.isNotBlank() }.map { line ->
            val vals = line.split(",").map { it.trim() }
            val row = headers.zip(vals).toMap()
            Grade(
                subject = row["subject"] ?: "",
                value = row["value"]?.toIntOrNull() ?: 0,
                date = row["date"] ?: "—",
                type = row["type"] ?: "—",
            )
        }
        return Partial(null, grades, null)
    }

    fun toJson(d: AppData): String {
        val grades = JSONArray()
        d.grades.forEach {
            grades.put(JSONObject().put("subject", it.subject).put("value", it.value).put("date", it.date).put("type", it.type))
        }
        val schedule = JSONObject()
        d.schedule.forEach { (day, lessons) ->
            val arr = JSONArray()
            lessons.forEach {
                arr.put(JSONObject().put("time", it.time).put("subject", it.subject).put("room", it.room).put("teacher", it.teacher))
            }
            schedule.put(day, arr)
        }
        val tasks = JSONArray()
        d.tasks.forEach {
            tasks.put(JSONObject().put("subject", it.subject).put("title", it.title).put("due", it.due))
        }
        return JSONObject().put("grades", grades).put("schedule", schedule).put("tasks", tasks).toString()
    }

    private fun <T> JSONArray.mapObjects(f: (JSONObject) -> T): List<T> =
        (0 until length()).map { f(getJSONObject(it)) }
}
