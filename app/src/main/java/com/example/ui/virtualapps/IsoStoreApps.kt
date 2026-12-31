package com.example.ui.virtualapps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.CatalogApp
import com.example.data.model.InstalledApp
import com.example.data.model.VirtualHabit
import com.example.data.model.VirtualTask
import com.example.ui.components.GlassCard
import com.example.ui.components.VirtualAppIcon
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

@Composable
fun VirtualStoreApp(
    installedApps: List<InstalledApp>,
    onInstall: (CatalogApp) -> Unit,
    onUninstall: (String) -> Unit,
    onLaunch: (String) -> Unit
) {
    val installedPkgs = remember(installedApps) { installedApps.map { it.packageName }.toSet() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(AppCatalog.storeApps, key = { it.packageName }) { app ->
            val installed = app.packageName in installedPkgs
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.appName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(app.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (installed) {
                        Button(onClick = { onLaunch(app.packageName) }, modifier = Modifier.weight(1f)) { Text("Open") }
                        FilledTonalButton(onClick = { onUninstall(app.packageName) }) { Text("Remove", color = RoseError) }
                    } else {
                        Button(onClick = { onInstall(app) }, modifier = Modifier.fillMaxWidth()) { Text("Install") }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualTasksApp(
    tasks: List<VirtualTask>,
    onAdd: (String) -> Unit,
    onToggle: (VirtualTask) -> Unit,
    onDelete: (Long) -> Unit
) {
    var input by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("New task") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onAdd(input); input = "" }) {
                Icon(Icons.Rounded.Add, "Add task", tint = EmeraldPrimary)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tasks, key = { it.id }) { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = task.isDone, onCheckedChange = { onToggle(task) })
                    Text(
                        text = task.title,
                        modifier = Modifier.weight(1f),
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.isDone) Color(0xFF64748B) else Color.White
                    )
                    IconButton(onClick = { onDelete(task.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, "Delete task", tint = RoseError, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private data class DrawStroke(val color: Color, val points: List<Offset>)

@Composable
fun VirtualSketchPadApp() {
    val palette = listOf(EmeraldPrimary, CyanSecondary, Color(0xFFF472B6), AmberTertiary, Color.White)
    var color by remember { mutableStateOf(EmeraldPrimary) }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                palette.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(if (c == color) 2.5.dp else 1.dp, if (c == color) Color.White else Color.Transparent, CircleShape)
                            .clickable { color = c }
                    )
                }
            }
            FilledTonalButton(onClick = { strokes.clear() }) { Text("Clear") }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF070C14))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                .pointerInput(color) {
                    detectDragGestures(
                        onDragStart = { start -> activePoints = listOf(start) },
                        onDrag = { change, _ ->
                            activePoints = activePoints + change.position
                        },
                        onDragEnd = {
                            if (activePoints.isNotEmpty()) {
                                strokes.add(DrawStroke(color, activePoints))
                                activePoints = emptyList()
                            }
                        }
                    )
                }
        ) {
            val all = strokes + if (activePoints.isNotEmpty()) listOf(DrawStroke(color, activePoints)) else emptyList()
            all.forEach { stroke ->
                if (stroke.points.size > 1) {
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path, stroke.color, style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

@Composable
fun VirtualChronoApp() {
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        while (running) {
            delay(50L)
            elapsedMs += 50L
        }
    }

    fun fmt(ms: Long): String {
        val m = (ms / 60000L)
        val s = (ms / 1000L) % 60L
        val cs = (ms % 1000L) / 10L
        return String.format(Locale.US, "%02d:%02d.%02d", m, s, cs)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            fmt(elapsedMs),
            style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 44.sp),
            color = EmeraldPrimary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { running = !running }) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                Spacer(Modifier.width(4.dp))
                Text(if (running) "Pause" else "Start")
            }
            FilledTonalButton(onClick = { if (elapsedMs > 0L) laps.add(0, elapsedMs) }) { Text("Lap") }
            IconButton(onClick = { running = false; elapsedMs = 0L; laps.clear() }) {
                Icon(Icons.Rounded.Refresh, "Reset stopwatch", tint = RoseError)
            }
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(laps.size) { idx ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.05f)).padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lap ${laps.size - idx}", style = MaterialTheme.typography.labelMedium, color = CyanSecondary)
                    Text(fmt(laps[idx]), style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily))
                }
            }
        }
    }
}

@Composable
fun VirtualUnitLabApp() {
    var input by remember { mutableStateOf("1024") }
    val num = input.toDoubleOrNull() ?: 0.0
    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Value") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        val conversions = listOf(
            "KB -> MB" to String.format(Locale.US, "%.4f MB", num / 1024.0),
            "MB -> GB" to String.format(Locale.US, "%.4f GB", num / 1024.0),
            "°C -> °F" to String.format(Locale.US, "%.2f °F", num * 9.0 / 5.0 + 32.0),
            "dp -> px (420dpi)" to String.format(Locale.US, "%.1f px", num * (420.0 / 160.0)),
            "km -> mi" to String.format(Locale.US, "%.3f mi", num * 0.621371)
        )
        conversions.forEach { (label, result) ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(result, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldPrimary)
                }
            }
        }
    }
}

@Composable
fun VirtualSnakeGameApp() {
    val grid = 12
    var snake by remember { mutableStateOf(listOf(6 to 6, 5 to 6, 4 to 6)) }
    var dir by remember { mutableStateOf(1 to 0) }
    var food by remember { mutableStateOf(9 to 6) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun reset() {
        snake = listOf(6 to 6, 5 to 6, 4 to 6)
        dir = 1 to 0
        food = Random.nextInt(grid) to Random.nextInt(grid)
        score = 0
        gameOver = false
    }

    LaunchedEffect(gameOver, dir) {
        while (!gameOver) {
            delay(260L)
            val head = snake.first()
            val next = (head.first + dir.first).mod(grid) to (head.second + dir.second).mod(grid)
            if (next in snake) {
                gameOver = true
            } else {
                val grew = next == food
                snake = listOf(next) + if (grew) snake else snake.dropLast(1)
                if (grew) {
                    score += 10
                    food = (0 until grid).flatMap { x -> (0 until grid).map { y -> x to y } }
                        .filter { it !in snake }
                        .randomOrNull() ?: (0 to 0)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SCORE: $score", style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldPrimary)
            if (gameOver) Text("GAME OVER", style = MaterialTheme.typography.labelMedium, color = RoseError)
            FilledTonalButton(onClick = { reset() }) { Text("Restart") }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF060B12))
                .border(1.dp, EmeraldPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        ) {
            val cellW = size.width / grid
            val cellH = size.height / grid
            drawRect(
                color = RoseError,
                topLeft = Offset(food.first * cellW + 3f, food.second * cellH + 3f),
                size = Size(cellW - 6f, cellH - 6f)
            )
            snake.forEachIndexed { idx, (x, y) ->
                drawRect(
                    color = if (idx == 0) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.65f),
                    topLeft = Offset(x * cellW + 2f, y * cellH + 2f),
                    size = Size(cellW - 4f, cellH - 4f)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { if (dir.second != 1) dir = 0 to -1 }) {
                Icon(Icons.Rounded.KeyboardArrowUp, "Up", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                IconButton(onClick = { if (dir.first != 1) dir = -1 to 0 }) {
                    Icon(Icons.Rounded.KeyboardArrowLeft, "Left", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                IconButton(onClick = { if (dir.first != -1) dir = 1 to 0 }) {
                    Icon(Icons.Rounded.KeyboardArrowRight, "Right", tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
            IconButton(onClick = { if (dir.second != -1) dir = 0 to 1 }) {
                Icon(Icons.Rounded.KeyboardArrowDown, "Down", tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }
    }
}

@Composable
fun VirtualHabitsApp(
    habits: List<VirtualHabit>,
    onAdd: (String, Int) -> Unit,
    onIncrement: (VirtualHabit, Int) -> Unit,
    onDelete: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("New habit") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onAdd(name, 5); name = "" }) {
                Icon(Icons.Rounded.Add, "Add habit", tint = EmeraldPrimary)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(habits, key = { it.id }) { habit ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.name, style = MaterialTheme.typography.titleSmall)
                            Text("${habit.count} / ${habit.target}", style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                        }
                        Row {
                            IconButton(onClick = { onIncrement(habit, -1) }) {
                                Icon(Icons.Rounded.Remove, "Decrement", tint = Color.White)
                            }
                            IconButton(onClick = { onIncrement(habit, 1) }) {
                                Icon(Icons.Rounded.Add, "Increment", tint = EmeraldPrimary)
                            }
                            IconButton(onClick = { onDelete(habit.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete habit", tint = RoseError)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (habit.count.toFloat() / habit.target.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        color = EmeraldPrimary,
                        trackColor = EmeraldPrimary.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
