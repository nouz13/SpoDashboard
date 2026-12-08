package ru.spo.dashboard.data

import android.content.Context
import androidx.core.content.edit

/**
 * Замена того, чего в HTML не было: после перезапуска приложения выбранный цвет,
 * тёмная тема и импортированные данные сохраняются (SharedPreferences).
 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("spo_prefs", Context.MODE_PRIVATE)

    var accent: Int
        get() = prefs.getInt("accent", 0xFF6750A4.toInt())
        set(v) = prefs.edit { putInt("accent", v) }

    var dark: Boolean
        get() = prefs.getBoolean("dark", false)
        set(v) = prefs.edit { putBoolean("dark", v) }

    /** Прошёл ли пользователь экран входа (вошёл на сайте или выбрал «пропустить»). */
    var portalDone: Boolean
        get() = prefs.getBoolean("portal_done", false)
        set(v) = prefs.edit { putBoolean("portal_done", v) }

    fun loadData(): AppData? =
        prefs.getString("data", null)?.let { runCatching { ImportParser.fromJson(it) }.getOrNull() }

    fun saveData(d: AppData) = prefs.edit { putString("data", ImportParser.toJson(d)) }

    fun clearData() = prefs.edit { remove("data") }
}
