package com.example.ui.virtualapps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.engine.BrowserDownload
import com.example.data.engine.DownloadStatus
import com.example.data.model.VirtualBookmark
import com.example.data.model.formatBytes
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import java.net.URLEncoder
import java.util.UUID

private data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New Tab",
    val url: String = "about:sandbox",
    val progress: Int = 100,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false
)

private data class SpeedDialSite(
    val name: String,
    val subtitle: String,
    val url: String,
    val color: Color
)

private val SPEED_DIALS = listOf(
    SpeedDialSite("F-Droid", "Open-source APKs", "https://f-droid.org/packages/", EmeraldPrimary),
    SpeedDialSite("APKMirror", "Browse releases", "https://www.apkmirror.com/", AmberTertiary),
    SpeedDialSite("GitHub", "APK releases", "https://github.com/explore", CyanSecondary),
    SpeedDialSite("MDN Docs", "Web reference", "https://developer.mozilla.org/", Color(0xFF818CF8)),
    SpeedDialSite("Android Dev", "Platform docs", "https://developer.android.com/", Color(0xFF34D399)),
    SpeedDialSite("Wikipedia", "Knowledge", "https://en.m.wikipedia.org/", Color(0xFF94A3B8))
)

private const val MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 15; IsoDroid) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
private const val DESKTOP_UA =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VirtualBrowserApp(
    bookmarks: List<VirtualBookmark>,
    downloads: List<BrowserDownload>,
    airplaneMode: Boolean,
    onAddBookmark: (String, String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDownloadFile: (url: String, contentDisposition: String?, mimeType: String?) -> Unit,
    onInstallDownload: (BrowserDownload) -> Unit,
    onDeleteDownload: (BrowserDownload) -> Unit
) {
    val tabs = remember { mutableStateListOf(BrowserTab(title = "Speed Dial", url = "about:sandbox")) }
    var activeTabId by remember { mutableStateOf(tabs.first().id) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var desktopMode by remember { mutableStateOf(false) }
    var showDownloads by remember { mutableStateOf(false) }
    var showTabs by remember { mutableStateOf(false) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var sessionKey by remember { mutableIntStateOf(0) }

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    val currentTabId by rememberUpdatedState(activeTab.id)
    val currentOnDownloadFile by rememberUpdatedState(onDownloadFile)
    var addressText by remember(activeTab.id, activeTab.url) { mutableStateOf(activeTab.url) }
    val activeDownloadCount = remember(downloads) { downloads.count { it.status == DownloadStatus.DOWNLOADING } }

    fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        val idx = tabs.indexOfFirst { it.id == tabId }
        if (idx >= 0) tabs[idx] = transform(tabs[idx])
    }

    fun normalizeInput(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() || trimmed == "about:sandbox" -> "about:sandbox"
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> "https://" + trimmed.removePrefix("http://")
            !trimmed.contains(" ") && trimmed.contains(".") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=" + URLEncoder.encode(trimmed, "UTF-8")
        }
    }

    fun navigateTo(raw: String) {
        val url = normalizeInput(raw)
        showDownloads = false
        showTabs = false
        addressText = url
        updateTab(activeTab.id) {
            it.copy(
                url = url,
                title = if (url == "about:sandbox") "Speed Dial" else url.removePrefix("https://").substringBefore("/"),
                isLoading = url != "about:sandbox",
                progress = if (url == "about:sandbox") 100 else 10
            )
        }
        if (rendererCrashed) {
            rendererCrashed = false
            sessionKey++
            return
        }
        if (url != "about:sandbox") {
            runCatching { webViewRef?.loadUrl(url) }
        }
    }

    fun openNewTab(url: String = "about:sandbox") {
        val tab = BrowserTab(
            title = if (url == "about:sandbox") "Speed Dial" else url.removePrefix("https://").substringBefore("/"),
            url = url
        )
        tabs.add(tab)
        activeTabId = tab.id
        showTabs = false
        showDownloads = false
        if (url != "about:sandbox") {
            runCatching { webViewRef?.loadUrl(url) }
        }
    }

    fun closeTab(id: String) {
        if (tabs.size == 1) {
            tabs[0] = BrowserTab(title = "Speed Dial", url = "about:sandbox")
            activeTabId = tabs[0].id
            return
        }
        val idx = tabs.indexOfFirst { it.id == id }
        tabs.removeAll { it.id == id }
        if (activeTabId == id) {
            activeTabId = tabs[(idx - 1).coerceAtLeast(0)].id
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Omnibox & Action Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xD9101927))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = {
                    val v = webViewRef
                    if (v != null && v.canGoBack()) v.goBack()
                    else navigateTo("about:sandbox")
                },
                enabled = activeTab.url != "about:sandbox" || activeTab.canGoBack
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Browser back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            OutlinedTextField(
                value = addressText,
                onValueChange = { addressText = it },
                singleLine = true,
                placeholder = { Text("Search or enter URL", fontSize = 11.sp) },
                leadingIcon = {
                    Icon(
                        if (activeTab.url.startsWith("https://")) Icons.Rounded.Lock else Icons.Rounded.Public,
                        null,
                        tint = if (activeTab.url.startsWith("https://")) EmeraldPrimary else CyanSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                },
                textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = Color.White, fontSize = 11.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { navigateTo(addressText) }),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("browser_omnibox")
            )
            IconButton(
                onClick = { showDownloads = !showDownloads; showTabs = false },
                modifier = Modifier.testTag("browser_downloads_button")
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        Icons.Rounded.Download,
                        "Downloads",
                        tint = if (showDownloads || activeDownloadCount > 0) EmeraldPrimary else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    if (downloads.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (activeDownloadCount > 0) AmberTertiary else CyanSecondary)
                        )
                    }
                }
            }
        }

        // Loading progress bar
        if (activeTab.isLoading && activeTab.url != "about:sandbox" && !showDownloads && !showTabs) {
            LinearProgressIndicator(
                progress = { (activeTab.progress / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = EmeraldPrimary,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round
            )
        }

        // Main Browser Content Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                showDownloads -> BrowserDownloadsSheet(
                    downloads = downloads,
                    onDirectDownload = { url -> onDownloadFile(url, null, null) },
                    onInstall = onInstallDownload,
                    onDelete = onDeleteDownload,
                    onClose = { showDownloads = false }
                )

                showTabs -> BrowserTabsSheet(
                    tabs = tabs,
                    activeTabId = activeTab.id,
                    onSelectTab = { id ->
                        activeTabId = id
                        showTabs = false
                        val picked = tabs.firstOrNull { it.id == id }
                        if (picked != null && picked.url != "about:sandbox") {
                            runCatching { webViewRef?.loadUrl(picked.url) }
                        }
                    },
                    onNewTab = { openNewTab() },
                    onCloseTab = { closeTab(it) }
                )

                activeTab.url == "about:sandbox" -> BrowserStartPage(
                    bookmarks = bookmarks,
                    onOpenUrl = { navigateTo(it) },
                    onOpenDownloads = { showDownloads = true },
                    onDeleteBookmark = onDeleteBookmark
                )

                airplaneMode -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.WifiOff, null, tint = AmberTertiary, modifier = Modifier.size(44.dp))
                    Text("Container Network Offline", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "Enable Wi-Fi or disable Airplane Mode in Quick Settings to browse HTTPS websites and download packages.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                }

                rendererCrashed -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Warning, null, tint = AmberTertiary, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("WebBox renderer restarted", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "The isolated browser renderer exited unexpectedly. Your container data and downloads are safe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { rendererCrashed = false; sessionKey++ }) { Text("Reload Page") }
                }

                else -> key(sessionKey) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                // Software layer avoids GPU/ANGLE renderer crashes inside streaming emulators
                                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                setBackgroundColor(android.graphics.Color.parseColor("#090F1A"))
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.allowFileAccessFromFileURLs = false
                                settings.allowUniversalAccessFromFileURLs = false
                                settings.setGeolocationEnabled(false)
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                settings.setSupportZoom(true)
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.userAgentString = if (desktopMode) DESKTOP_UA else MOBILE_UA
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    settings.safeBrowsingEnabled = true
                                }
                                setDownloadListener { url, _, contentDisposition, mimeType, _ ->
                                    currentOnDownloadFile(url, contentDisposition, mimeType)
                                    showDownloads = true
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        updateTab(currentTabId) {
                                            it.copy(progress = newProgress, isLoading = newProgress < 100)
                                        }
                                    }

                                    override fun onReceivedTitle(view: WebView?, title: String?) {
                                        if (!title.isNullOrBlank()) {
                                            updateTab(currentTabId) { it.copy(title = title) }
                                        }
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                        val u = request?.url?.toString() ?: return true
                                        val lower = u.lowercase()
                                        if (lower.endsWith(".apk") || lower.contains(".apk?")) {
                                            currentOnDownloadFile(u, null, "application/vnd.android.package-archive")
                                            showDownloads = true
                                            return true
                                        }
                                        return !u.startsWith("https://")
                                    }

                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        if (!url.isNullOrBlank() && url.startsWith("https://")) {
                                            addressText = url
                                            updateTab(currentTabId) {
                                                it.copy(
                                                    url = url,
                                                    isLoading = true,
                                                    canGoBack = view?.canGoBack() ?: false,
                                                    canGoForward = view?.canGoForward() ?: false
                                                )
                                            }
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        updateTab(currentTabId) {
                                            it.copy(
                                                isLoading = false,
                                                progress = 100,
                                                canGoBack = view?.canGoBack() ?: false,
                                                canGoForward = view?.canGoForward() ?: false
                                            )
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        webViewRef = null
                                        safelyDestroyWebView(view)
                                        rendererCrashed = true
                                        return true
                                    }
                                }
                                if (activeTab.url.startsWith("https://")) loadUrl(activeTab.url)
                                webViewRef = this
                            }
                        },
                        update = { view ->
                            val targetUa = if (desktopMode) DESKTOP_UA else MOBILE_UA
                            if (view.settings.userAgentString != targetUa) {
                                view.settings.userAgentString = targetUa
                                if (activeTab.url.startsWith("https://")) view.reload()
                            }
                        },
                        onRelease = { view ->
                            if (webViewRef === view) webViewRef = null
                            safelyDestroyWebView(view)
                        }
                    )
                }
            }
        }

        // Bottom Browser Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xD9101927))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { navigateTo("about:sandbox") }) {
                Icon(Icons.Rounded.Home, "Start page", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            IconButton(
                onClick = { webViewRef?.goForward() },
                enabled = activeTab.canGoForward
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    "Forward",
                    tint = if (activeTab.canGoForward) Color.White else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = {
                if (activeTab.url.startsWith("https://")) {
                    runCatching { webViewRef?.reload() }
                }
            }) {
                Icon(Icons.Rounded.Refresh, "Reload", tint = CyanSecondary, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = {
                if (activeTab.url.startsWith("https://")) {
                    onAddBookmark(activeTab.title.take(20), activeTab.url)
                }
            }) {
                Icon(Icons.Rounded.BookmarkAdd, "Bookmark page", tint = AmberTertiary, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { desktopMode = !desktopMode }) {
                Icon(
                    if (desktopMode) Icons.Rounded.DesktopWindows else Icons.Rounded.PhoneAndroid,
                    "Toggle desktop site",
                    tint = if (desktopMode) EmeraldPrimary else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            // Tab Count Switcher Button
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { showTabs = !showTabs; showDownloads = false }
                    .testTag("browser_tabs_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, if (showTabs) EmeraldPrimary else Color.White.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("${tabs.size}", style = MaterialTheme.typography.labelSmall, color = if (showTabs) EmeraldPrimary else Color.White)
                }
            }
        }
    }
}

@Composable
private fun BrowserStartPage(
    bookmarks: List<VirtualBookmark>,
    onOpenUrl: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onDeleteBookmark: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF090F1A)),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = EmeraldPrimary) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Shield, null, tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WebBox Browser", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            "HTTPS browser with in-container APK & HTML5 downloads saved to /sdcard/Downloads/.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("APK Sources & Speed Dial", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(
                    "Downloads",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanSecondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenDownloads)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().height(230.dp)
            ) {
                items(SPEED_DIALS) { site ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 12.dp,
                        onClick = { onOpenUrl(site.url) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(10.dp).clip(CircleShape).background(site.color)
                            )
                            Text(site.name, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(site.subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), maxLines = 1)
                    }
                }
            }
        }

        if (bookmarks.isNotEmpty()) {
            item {
                Text("Saved Bookmarks", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(bookmarks, key = { it.id }) { bm ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyanSecondary.copy(alpha = 0.14f))
                                .border(0.75.dp, CyanSecondary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable { onOpenUrl(bm.url) }
                                .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(bm.title, style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                            Icon(
                                Icons.Rounded.Close,
                                "Remove",
                                tint = Color.White.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(16.dp)
                                    .clickable { onDeleteBookmark(bm.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserDownloadsSheet(
    downloads: List<BrowserDownload>,
    onDirectDownload: (String) -> Unit,
    onInstall: (BrowserDownload) -> Unit,
    onDelete: (BrowserDownload) -> Unit,
    onClose: () -> Unit
) {
    var directUrl by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xF0090F1A)),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Container Downloads", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("/sdcard/Downloads/", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = CyanSecondary)
                }
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close downloads", tint = Color.White) }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = directUrl,
                    onValueChange = { directUrl = it },
                    placeholder = { Text("Paste HTTPS .apk or .html URL", fontSize = 11.sp) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = {
                        if (directUrl.isNotBlank()) {
                            onDirectDownload(directUrl.trim())
                            directUrl = ""
                        }
                    }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (directUrl.isNotBlank()) {
                            onDirectDownload(directUrl.trim())
                            directUrl = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp, accentBorder = AmberTertiary) {
                Text(
                    "Downloaded .apk files open in IsoDroid's Package Installer and are safely quarantined as inspectable launcher tiles (no external DEX/SO execution on the host OS). HTML5 apps run live inside WebBox.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
        }

        if (downloads.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Download, null, tint = Color(0xFF64748B), modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(6.dp))
                    Text("No downloads yet", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text("Tap any APK link while browsing or paste an HTTPS URL above.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8), textAlign = TextAlign.Center)
                }
            }
        } else {
            items(downloads, key = { it.id }) { dl ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dl.fileName, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                when (dl.status) {
                                    DownloadStatus.DOWNLOADING -> "${formatBytes(dl.bytesDownloaded)}${if (dl.totalBytes > 0) " / ${formatBytes(dl.totalBytes)}" else ""}"
                                    DownloadStatus.COMPLETED -> formatBytes(dl.bytesDownloaded)
                                    DownloadStatus.FAILED -> dl.error ?: "Failed"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = when (dl.status) {
                                    DownloadStatus.FAILED -> RoseError
                                    DownloadStatus.DOWNLOADING -> CyanSecondary
                                    DownloadStatus.COMPLETED -> EmeraldPrimary
                                }
                            )
                        }
                        IconButton(onClick = { onDelete(dl) }) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete download", tint = RoseError, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (dl.status == DownloadStatus.DOWNLOADING) {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { dl.progressFraction.coerceAtLeast(0.05f) },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                            color = CyanSecondary
                        )
                    } else if (dl.status == DownloadStatus.COMPLETED && dl.isInstallablePackage) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onInstall(dl) },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary.copy(alpha = 0.22f), contentColor = EmeraldPrimary)
                        ) {
                            Icon(Icons.Rounded.InstallMobile, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Install in Container")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserTabsSheet(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onNewTab: () -> Unit,
    onCloseTab: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xF0090F1A)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Open Tabs (${tabs.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Button(onClick = onNewTab, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("New Tab")
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs, key = { it.id }) { tab ->
                val isCurrent = tab.id == activeTabId
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = if (isCurrent) EmeraldPrimary else null,
                    contentPadding = 12.dp,
                    onClick = { onSelectTab(tab.id) }
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(tab.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (isCurrent) StatusPill("ACTIVE", EmeraldPrimary, showDot = false)
                            }
                            Text(tab.url, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onCloseTab(tab.id) }) {
                            Icon(Icons.Rounded.Close, "Close tab", tint = RoseError, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

internal fun safelyDestroyWebView(view: WebView?) {
    if (view == null) return
    runCatching {
        view.stopLoading()
        view.loadUrl("about:blank")
        (view.parent as? ViewGroup)?.removeView(view)
        view.webViewClient = WebViewClient()
        view.destroy()
    }
}
