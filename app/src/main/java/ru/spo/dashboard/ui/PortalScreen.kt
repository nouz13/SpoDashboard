package ru.spo.dashboard.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Официальная страница входа https://spo.asurso.ru внутри приложения (WebView).
 * Логин/пароль вводятся на самом сайте — приложение их не перехватывает и не хранит.
 * Cookie сессии WebView хранит сам, поэтому повторно вводить пароль обычно не нужно.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalScreen(
    hint: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    skipLabel: String? = null,
    onSkip: () -> Unit = {},
) {
    val context = LocalContext.current
    var web by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        val w = web
        if (w != null && w.canGoBack()) w.goBack()
        else if (skipLabel != null) (context as? Activity)?.finish() // на экране входа «назад» = выйти
        else onConfirm()                                              // в просмотре «назад» = закрыть
    }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Text(
                hint,
                modifier = Modifier.padding(12.dp),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    // нужно для перехода на Госуслуги (ЕСИА) и обратно
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val scheme = request.url.scheme
                            if (scheme == "http" || scheme == "https") return false // остаёмся в окне
                            // другие схемы (например, ссылка в приложение Госуслуги) — отдаём системе
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                            } catch (_: Exception) {
                            }
                            return true
                        }

                        override fun onPageFinished(view: WebView, url: String?) {
                            CookieManager.getInstance().flush() // сохранить сессию на диск
                        }
                    }
                    loadUrl(PORTAL_URL)
                    web = this
                }
            },
        )

        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (skipLabel != null) {
                OutlinedButton(onClick = onSkip, modifier = Modifier.weight(1f)) { Text(skipLabel) }
            }
            Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text(confirmLabel) }
        }
    }
}
