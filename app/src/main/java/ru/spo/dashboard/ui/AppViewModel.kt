package ru.spo.dashboard.ui

import android.app.Application
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.spo.dashboard.data.AppData
import ru.spo.dashboard.data.DemoData
import ru.spo.dashboard.data.ImportParser
import ru.spo.dashboard.data.SettingsStore

/** Бывшие глобальные `data`, `render()`, setColor(), darkToggle из HTML. */
class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)

    private val _data = MutableStateFlow(store.loadData() ?: DemoData.data)
    val data: StateFlow<AppData> = _data.asStateFlow()

    private val _accent = MutableStateFlow(store.accent)
    val accent: StateFlow<Int> = _accent.asStateFlow()

    private val _dark = MutableStateFlow(store.dark)
    val dark: StateFlow<Boolean> = _dark.asStateFlow()

    private val _portalDone = MutableStateFlow(store.portalDone)
    val portalDone: StateFlow<Boolean> = _portalDone.asStateFlow()

    fun finishPortal() {
        store.portalDone = true
        _portalDone.value = true
    }

    /** Выход: стираем cookie и localStorage сайта в WebView и возвращаем экран входа. */
    fun logoutPortal() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
        store.portalDone = false
        _portalDone.value = false
    }

    /** true — импорт удался. */
    fun importText(text: String): Boolean = try {
        val merged = ImportParser.merge(_data.value, text)
        _data.value = merged
        store.saveData(merged)
        true
    } catch (e: Exception) {
        false
    }

    fun resetDemo() {
        _data.value = DemoData.data
        store.clearData()
    }

    fun setAccent(argb: Int) {
        _accent.value = argb
        store.accent = argb
    }

    fun setDark(value: Boolean) {
        _dark.value = value
        store.dark = value
    }
}
