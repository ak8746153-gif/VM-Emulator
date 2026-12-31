package com.example.ui.virtualapps

import android.annotation.SuppressLint
import android.os.Build
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AmberTertiary

/**
 * Restricted WebView sandbox for running user-authored or catalog HTML5/JS mini-apps
 * strictly isolated from the host filesystem and content providers.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VirtualHtmlRunnerApp(
    title: String,
    htmlSource: String
) {
    val safeHtml = remember(title, htmlSource) {
        htmlSource.ifBlank {
            "<html><body style='background:#0A0E14;color:#F1F5F9;font-family:sans-serif;padding:24px'><h3>$title</h3><p>Empty HTML5 package.</p></body></html>"
        }
    }

    var rendererCrashed by remember { mutableStateOf(false) }
    var sessionKey by remember { mutableIntStateOf(0) }
    var lastLoadedHtml by remember(sessionKey) { mutableStateOf<String?>(null) }

    if (rendererCrashed) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Warning, null, tint = AmberTertiary, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(10.dp))
            Text("HTML5 runtime stopped", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text(
                "The sandboxed WebView renderer exited unexpectedly. Tap below to restart '$title'.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Button(onClick = {
                rendererCrashed = false
                sessionKey++
            }) {
                Text("Restart App")
            }
        }
        return
    }

    key(sessionKey) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    // Software layer prevents GPU/ANGLE renderer crashes inside streaming emulators
                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                    setBackgroundColor(android.graphics.Color.parseColor("#0A0E14"))
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.allowFileAccessFromFileURLs = false
                    settings.allowUniversalAccessFromFileURLs = false
                    settings.setGeolocationEnabled(false)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        settings.safeBrowsingEnabled = true
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            return true // Keep HTML5 mini-apps strictly offline inside sandbox
                        }

                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: RenderProcessGoneDetail?
                        ): Boolean {
                            safelyDestroyWebView(view)
                            rendererCrashed = true
                            return true
                        }
                    }
                    lastLoadedHtml = safeHtml
                    loadDataWithBaseURL("https://webapp.sandbox.local/", safeHtml, "text/html", "UTF-8", null)
                }
            },
            update = { view ->
                // Only reload when the HTML source actually changes, avoiding constant renderer thrash
                if (lastLoadedHtml != safeHtml) {
                    lastLoadedHtml = safeHtml
                    runCatching {
                        view.loadDataWithBaseURL("https://webapp.sandbox.local/", safeHtml, "text/html", "UTF-8", null)
                    }
                }
            },
            onRelease = { view ->
                safelyDestroyWebView(view)
            }
        )
    }
}
