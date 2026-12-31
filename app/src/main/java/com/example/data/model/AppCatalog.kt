package com.example.data.model

data class CatalogApp(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val category: String,
    val description: String,
    val runtimeType: String,
    val iconKey: String,
    val accentHex: String,
    val sizeKb: Long,
    val isSystemDefault: Boolean = false,
    val htmlSource: String? = null
)

object AppCatalog {

    val systemApps: List<CatalogApp> = listOf(
        CatalogApp(
            packageName = "com.isodroid.files",
            appName = "Files",
            versionName = "2.4.0",
            category = "System",
            description = "Isolated virtual filesystem explorer with real folder and file CRUD.",
            runtimeType = "SYSTEM",
            iconKey = "files",
            accentHex = "#38BDF8",
            sizeKb = 2480,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.shell",
            appName = "IsoShell",
            versionName = "1.9.2",
            category = "System",
            description = "Local sandboxed shell wired to the active container filesystem and pm.",
            runtimeType = "SYSTEM",
            iconKey = "terminal",
            accentHex = "#3DDC84",
            sizeKb = 1840,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.notes",
            appName = "Notes",
            versionName = "1.6.1",
            category = "System",
            description = "Private encrypted-feel scratchpad isolated per virtual instance.",
            runtimeType = "SYSTEM",
            iconKey = "notes",
            accentHex = "#FBBF24",
            sizeKb = 1620,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.browser",
            appName = "WebBox",
            versionName = "3.1.0",
            category = "System",
            description = "Restricted sandboxed WebView browser with isolated session rules.",
            runtimeType = "SYSTEM",
            iconKey = "browser",
            accentHex = "#60A5FA",
            sizeKb = 4120,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.calculator",
            appName = "Calc",
            versionName = "1.4.0",
            category = "System",
            description = "Fast floating-point virtual calculator.",
            runtimeType = "SYSTEM",
            iconKey = "calc",
            accentHex = "#A78BFA",
            sizeKb = 920,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.settings",
            appName = "Settings",
            versionName = "15.0",
            category = "System",
            description = "Configure OS profile, DPI, memory cap, network toggles, and storage.",
            runtimeType = "SYSTEM",
            iconKey = "settings",
            accentHex = "#94A3B8",
            sizeKb = 3100,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.clock",
            appName = "Clock",
            versionName = "2.1.0",
            category = "System",
            description = "World clocks, working countdown timer, and stopwatch.",
            runtimeType = "SYSTEM",
            iconKey = "clock",
            accentHex = "#FB923C",
            sizeKb = 1140,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.vault",
            appName = "Vault",
            versionName = "1.5.0",
            category = "System",
            description = "Isolated media vault using zero-permission Photo Picker.",
            runtimeType = "SYSTEM",
            iconKey = "vault",
            accentHex = "#F472B6",
            sizeKb = 1780,
            isSystemDefault = true
        ),
        CatalogApp(
            packageName = "com.isodroid.store",
            appName = "IsoStore",
            versionName = "2.0.5",
            category = "System",
            description = "Install and remove verified local sandbox apps into this instance.",
            runtimeType = "SYSTEM",
            iconKey = "store",
            accentHex = "#34D399",
            sizeKb = 2890,
            isSystemDefault = true
        )
    )

    val storeApps: List<CatalogApp> = listOf(
        CatalogApp(
            packageName = "io.sandbox.tasks",
            appName = "TaskBoard",
            versionName = "1.3.0",
            category = "Productivity",
            description = "Lightweight local todo & checklist isolated to this container.",
            runtimeType = "LOCAL_NATIVE",
            iconKey = "tasks",
            accentHex = "#38BDF8",
            sizeKb = 1540
        ),
        CatalogApp(
            packageName = "io.sandbox.canvas",
            appName = "SketchPad",
            versionName = "2.1.0",
            category = "Creative",
            description = "Touch drawing canvas with brush colors, stroke sizes, and clear/undo.",
            runtimeType = "LOCAL_NATIVE",
            iconKey = "canvas",
            accentHex = "#F472B6",
            sizeKb = 2210
        ),
        CatalogApp(
            packageName = "io.sandbox.timer",
            appName = "Chrono",
            versionName = "1.1.4",
            category = "Utility",
            description = "Precision millisecond stopwatch with lap recording.",
            runtimeType = "LOCAL_NATIVE",
            iconKey = "timer",
            accentHex = "#FB923C",
            sizeKb = 880
        ),
        CatalogApp(
            packageName = "io.sandbox.converter",
            appName = "UnitLab",
            versionName = "1.5.2",
            category = "Utility",
            description = "Convert storage bytes, temperature, length, and screen DP/PX.",
            runtimeType = "LOCAL_NATIVE",
            iconKey = "converter",
            accentHex = "#2DD4BF",
            sizeKb = 1120
        ),
        CatalogApp(
            packageName = "io.sandbox.snake",
            appName = "ByteSnake",
            versionName = "1.0.8",
            category = "Games",
            description = "Classic retro arcade grid game running inside the virtual display.",
            runtimeType = "LOCAL_NATIVE",
            iconKey = "snake",
            accentHex = "#3DDC84",
            sizeKb = 1360
        ),
        CatalogApp(
            packageName = "io.sandbox.habits",
            appName = "PulseTrack",
            versionName = "1.2.0",
            category = "Lifestyle",
            description = "Daily counter and habit streak tracker stored per container.",
            runtimeType = "LOCAL_NATIVE",
            iconKey = "habits",
            accentHex = "#C084FC",
            sizeKb = 1050
        ),
        CatalogApp(
            packageName = "io.sandbox.webcalc",
            appName = "JS ColorLab",
            versionName = "1.0.0",
            category = "HTML5",
            description = "Sandboxed HTML5/JS palette generator running in the isolated WebView runtime.",
            runtimeType = "HTML5_SANDBOX",
            iconKey = "html5",
            accentHex = "#F59E0B",
            sizeKb = 320,
            htmlSource = DEFAULT_COLORLAB_HTML
        )
    )

    val defaultWallpapers = listOf(
        "emerald" to "Obsidian Silk",
        "cobalt" to "Smoked Glass",
        "matrix" to "Deep Terminal",
        "aurora" to "Nordic Slate"
    )

    val androidProfiles = listOf(
        Triple("Android 16", 36, "google/isodroid_emu64/emu64a:16/BP2A.250605/eng:userdebug"),
        Triple("Android 15", 35, "google/isodroid_emu64/emu64a:15/AP3A.241005/eng:userdebug"),
        Triple("Android 14", 34, "google/isodroid_emu64/emu64a:14/UP1A.231005/eng:userdebug")
    )
}

const val DEFAULT_COLORLAB_HTML = """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width,initial-scale=1.0">
<style>
  body { margin:0; padding:18px; background:#0A0E14; color:#F1F5F9; font-family:sans-serif; }
  h2 { font-size:18px; margin:0 0 6px; color:#3DDC84; }
  p { font-size:12px; color:#94A3B8; margin:0 0 16px; }
  .swatch { height:96px; border-radius:16px; border:1px solid #273244; margin-bottom:14px; display:flex; align-items:end; padding:12px; font-family:monospace; font-size:14px; }
  button { background:#1C2535; color:#F1F5F9; border:1px solid #3DDC84; padding:12px 16px; border-radius:12px; font-weight:bold; width:100%; font-size:14px; }
  .row { display:grid; grid-template-columns:1fr 1fr 1fr; gap:8px; margin-top:14px; }
  .chip { height:56px; border-radius:12px; border:1px solid #273244; display:flex; align-items:center; justify-content:center; font-family:monospace; font-size:10px; }
</style>
</head>
<body>
  <h2>JS ColorLab</h2>
  <p>Sandboxed HTML5/JS app running inside WebBox isolated runtime.</p>
  <div id="main" class="swatch" style="background:#3DDC84;color:#08120B;">#3DDC84</div>
  <button onclick="roll()">Generate Palette</button>
  <div class="row">
    <div id="c1" class="chip" style="background:#0EA5E9;">#0EA5E9</div>
    <div id="c2" class="chip" style="background:#6366F1;">#6366F1</div>
    <div id="c3" class="chip" style="background:#F59E0B;color:#111;">#F59E0B</div>
  </div>
<script>
function rnd(){ return '#'+Math.floor(Math.random()*16777215).toString(16).padStart(6,'0').toUpperCase(); }
function roll(){
  const a=rnd(), b=rnd(), c=rnd(), d=rnd();
  const m=document.getElementById('main'); m.style.background=a; m.style.color='#fff'; m.textContent=a;
  ['c1','c2','c3'].forEach((id,i)=>{ const el=document.getElementById(id); const col=[b,c,d][i]; el.style.background=col; el.textContent=col; });
}
</script>
</body>
</html>"""

const val STARTER_WEB_APP_HTML = """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width,initial-scale=1.0">
<style>
  body { margin:0; padding:20px; background:#0F172A; color:#E2E8F0; font-family:sans-serif; text-align:center; }
  h1 { color:#3DDC84; font-size:22px; }
  #num { font-size:52px; font-weight:bold; margin:20px 0; font-family:monospace; }
  button { background:#3DDC84; color:#062112; border:none; border-radius:14px; padding:14px 26px; font-size:16px; font-weight:bold; margin:6px; }
</style>
</head>
<body>
  <h1>Sandbox Counter</h1>
  <p>Edit this HTML/JS source before installing!</p>
  <div id="num">0</div>
  <button onclick="chg(-1)">-1</button>
  <button onclick="chg(1)">+1</button>
<script>
  let n = 0;
  function chg(d) { n += d; document.getElementById('num').textContent = n; }
</script>
</body>
</html>"""
