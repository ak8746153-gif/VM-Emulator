package com.example.data.engine

import com.example.data.model.InstalledApp
import com.example.data.model.VirtualInstance
import com.example.data.model.formatBytes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShellResult(
    val output: String,
    val newCwd: String,
    val shouldClear: Boolean = false,
    val notificationToPost: Pair<String, String>? = null
)

/**
 * Sandboxed virtual shell wired directly to the active container's jailed VirtualFsManager
 * and Room-backed installed package list.
 */
class IsoShellEngine(private val fsManager: VirtualFsManager) {

    suspend fun execute(
        rawCommand: String,
        cwd: String,
        instance: VirtualInstance,
        installedApps: List<InstalledApp>
    ): ShellResult {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return ShellResult("", cwd)

        val parts = trimmed.split(Regex("\\s+"))
        val cmd = parts[0].lowercase(Locale.US)
        val args = parts.drop(1)

        return try {
            when (cmd) {
                "help" -> ShellResult(
                    """
                    IsoShell — Isolated Container Commands
                    ──────────────────────────────────────
                      pwd                 print virtual working dir
                      ls [path]           list directory contents
                      cd <path>           change working dir
                      cat <file>          display text file
                      mkdir <dir>         create directory
                      touch <file>        create empty file
                      echo <txt> > <file> write text to file
                      rm <path>           delete file or directory
                      stat <path>         show virtual file metadata
                      pm list packages    list installed virtual apps
                      pm info <pkg>       inspect installed package
                      notify <message>    post virtual OS notification
                      ps                  list sandboxed processes
                      getprop [key]       read container properties
                      uname -a            show virtual kernel profile
                      whoami              show sandbox user
                      df -h               show real isolated storage
                      free -m             show JVM & VM memory budget
                      date                print container clock
                      env                 print container environment
                      clear               clear terminal buffer
                    """.trimIndent(),
                    cwd
                )

                "clear" -> ShellResult("", cwd, shouldClear = true)
                "pwd" -> ShellResult(cwd, cwd)
                "whoami" -> ShellResult("u0_a${(instance.apiLevel * 7) % 99 + 100} (isodroid-sandbox)", cwd)

                "notify" -> {
                    val msg = trimmed.removePrefix("notify").trim()
                    if (msg.isEmpty()) {
                        ShellResult("usage: notify <message>", cwd)
                    } else {
                        ShellResult(
                            output = "Notification posted to container shade.",
                            newCwd = cwd,
                            notificationToPost = "IsoShell" to msg
                        )
                    }
                }

                "stat" -> {
                    val target = args.firstOrNull()
                        ?: return ShellResult("usage: stat <virtual_path>", cwd)
                    val path = resolveRelative(cwd, target)
                    val file = fsManager.resolveJailedFile(instance.id, path)
                    if (!file.exists()) {
                        ShellResult("stat: cannot stat '$path': No such file or directory", cwd)
                    } else {
                        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                        ShellResult(
                            "  File: $path\n" +
                                "  Type: ${if (file.isDirectory) "directory" else "regular file"}\n" +
                                "  Size: ${formatBytes(file.length())} (${file.length()} B)\n" +
                                "Modify: ${fmt.format(Date(file.lastModified()))}",
                            cwd
                        )
                    }
                }

                "date" -> {
                    val fmt = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US)
                    ShellResult(fmt.format(Date()), cwd)
                }

                "uname" -> ShellResult(
                    "Linux isodroid-${instance.id.take(6)} 6.1.0-sandbox #1 SMP PREEMPT Android/${instance.androidVersion} aarch64 Toybox",
                    cwd
                )

                "env" -> ShellResult(
                    buildString {
                        appendLine("CONTAINER_ID=${instance.id}")
                        appendLine("DISPLAY_PRESET=${instance.displayPreset}")
                        appendLine("ANDROID_VERSION=${instance.androidVersion}")
                        appendLine("ANDROID_API=${instance.apiLevel}")
                        appendLine("HOME=/sdcard")
                        appendLine("PWD=$cwd")
                        appendLine("SANDBOX_JAIL=ENFORCING")
                        appendLine("HOST_ACCESS=BLOCKED")
                    }.trimEnd(),
                    cwd
                )

                "ls" -> {
                    val target = resolveRelative(cwd, args.firstOrNull() ?: ".")
                    val entries = fsManager.listDirectory(instance.id, target)
                    if (entries.isEmpty()) {
                        ShellResult("(empty directory)", cwd)
                    } else {
                        val lines = entries.joinToString("\n") {
                            if (it.isDirectory) "drwxr-x--x  ${it.name}/"
                            else "-rw-r-----  ${formatBytes(it.sizeBytes).padStart(9)}  ${it.name}"
                        }
                        ShellResult(lines, cwd)
                    }
                }

                "cd" -> {
                    val rawTarget = args.firstOrNull() ?: "/sdcard"
                    val next = resolveRelative(cwd, rawTarget)
                    val file = fsManager.resolveJailedFile(instance.id, next)
                    if (!file.exists() || !file.isDirectory) {
                        ShellResult("cd: $rawTarget: No such directory", cwd)
                    } else {
                        ShellResult("", fsManager.toVirtualPath(instance.id, file))
                    }
                }

                "cat" -> {
                    val target = args.firstOrNull()
                        ?: return ShellResult("usage: cat <virtual_path>", cwd)
                    val path = resolveRelative(cwd, target)
                    ShellResult(fsManager.readTextFile(instance.id, path), cwd)
                }

                "mkdir" -> {
                    val target = args.firstOrNull()
                        ?: return ShellResult("usage: mkdir <dir>", cwd)
                    val path = resolveRelative(cwd, target)
                    val ok = fsManager.createDirectory(instance.id, path)
                    ShellResult(if (ok) "created: $path" else "mkdir failed: $path", cwd)
                }

                "touch" -> {
                    val target = args.firstOrNull()
                        ?: return ShellResult("usage: touch <file>", cwd)
                    val path = resolveRelative(cwd, target)
                    fsManager.writeTextFile(instance.id, path, "")
                    ShellResult("created: $path", cwd)
                }

                "echo" -> {
                    val afterEcho = trimmed.removePrefix("echo").trim()
                    if (afterEcho.contains(">")) {
                        val (text, destRaw) = afterEcho.split(">", limit = 2)
                        val dest = resolveRelative(cwd, destRaw.trim())
                        fsManager.writeTextFile(instance.id, dest, text.trim().trim('"', '\''))
                        ShellResult("wrote to $dest", cwd)
                    } else {
                        ShellResult(afterEcho.trim('"', '\''), cwd)
                    }
                }

                "rm" -> {
                    val target = args.firstOrNull()
                        ?: return ShellResult("usage: rm <path>", cwd)
                    val path = resolveRelative(cwd, target)
                    if (path == "/") {
                        ShellResult("rm: refusing to remove container root '/'", cwd)
                    } else {
                        val ok = fsManager.deleteEntry(instance.id, path)
                        ShellResult(if (ok) "removed: $path" else "rm: not found: $path", cwd)
                    }
                }

                "pm" -> {
                    when {
                        args.size >= 2 && args[0] == "list" && args[1] == "packages" -> {
                            val list = installedApps.joinToString("\n") {
                                "package:${it.packageName}  [${it.runtimeType}]"
                            }
                            ShellResult(list.ifEmpty { "(no packages installed)" }, cwd)
                        }
                        args.firstOrNull() == "path" && args.size >= 2 -> {
                            val found = installedApps.firstOrNull { it.packageName == args[1] }
                            if (found != null) ShellResult("package:/data/app/${found.packageName}/base.iso", cwd)
                            else ShellResult("package not found: ${args[1]}", cwd)
                        }
                        args.firstOrNull() == "info" && args.size >= 2 -> {
                            val found = installedApps.firstOrNull { it.packageName == args[1] }
                            if (found != null) {
                                ShellResult(
                                    "Package: ${found.packageName}\n" +
                                        "Name: ${found.appName}\n" +
                                        "Version: ${found.versionName}\n" +
                                        "Runtime: ${found.runtimeType}\n" +
                                        "Size: ${found.sizeKb} KB\n" +
                                        "System: ${found.isSystemApp}",
                                    cwd
                                )
                            } else ShellResult("package not found: ${args[1]}", cwd)
                        }
                        else -> ShellResult("usage: pm list packages | pm path <pkg> | pm info <pkg>", cwd)
                    }
                }

                "ps" -> {
                    val rows = mutableListOf(
                        "PID   USER       STAT  NAME",
                        "1     root       S     init (isodroid-jail)",
                        "42    system     S     system_server",
                        "108   shell      R     isoshell"
                    )
                    installedApps.take(10).forEachIndexed { idx, app ->
                        rows.add("${200 + idx * 17}   u0_a${110 + idx}     S     ${app.packageName}")
                    }
                    ShellResult(rows.joinToString("\n"), cwd)
                }

                "getprop" -> {
                    val props = mapOf(
                        "ro.build.version.release" to instance.androidVersion,
                        "ro.build.version.sdk" to instance.apiLevel.toString(),
                        "ro.build.fingerprint" to instance.buildFingerprint,
                        "ro.product.model" to instance.deviceProfile,
                        "ro.isodroid.container.id" to instance.id,
                        "ro.isodroid.display.preset" to instance.displayPreset,
                        "ro.isodroid.ram.limit_mb" to instance.ramLimitMb.toString(),
                        "ro.isodroid.cpu.cores" to instance.cpuCores.toString(),
                        "ro.isodroid.sf.lcd_density" to instance.screenDpi.toString(),
                        "persist.sys.net.wifi" to instance.wifiEnabled.toString(),
                        "persist.sys.airplane" to instance.airplaneMode.toString()
                    )
                    val key = args.firstOrNull()
                    if (key != null) {
                        ShellResult(props[key] ?: "", cwd)
                    } else {
                        ShellResult(props.entries.joinToString("\n") { "[${it.key}]: [${it.value}]" }, cwd)
                    }
                }

                "df" -> {
                    val used = fsManager.getInstanceSizeBytes(instance.id)
                    ShellResult(
                        "Filesystem         Size      Used     Avail   Mounted on\n" +
                            "isodroid-fs       256 MB   ${formatBytes(used).padStart(8)}    (jail)  /",
                        cwd
                    )
                }

                "free" -> {
                    val rt = Runtime.getRuntime()
                    val total = rt.totalMemory() / (1024 * 1024)
                    val used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024)
                    val max = rt.maxMemory() / (1024 * 1024)
                    ShellResult(
                        "              total      used      free   vm-cap\n" +
                            "Mem:          ${max}MB     ${used}MB    ${(max - used).coerceAtLeast(0)}MB    ${instance.ramLimitMb}MB\n" +
                            "HeapAlloc:    ${total}MB",
                        cwd
                    )
                }

                else -> ShellResult("isoshell: $cmd: command not found (type 'help')", cwd)
            }
        } catch (e: Exception) {
            ShellResult("error: ${e.message}", cwd)
        }
    }

    private fun resolveRelative(cwd: String, raw: String): String {
        val candidate = if (raw.startsWith("/")) raw else "$cwd/$raw"
        val segments = mutableListOf<String>()
        candidate.split("/").forEach { seg ->
            when (seg) {
                "", "." -> Unit
                ".." -> if (segments.isNotEmpty()) segments.removeAt(segments.lastIndex)
                else -> segments.add(seg)
            }
        }
        return if (segments.isEmpty()) "/" else "/" + segments.joinToString("/")
    }
}
