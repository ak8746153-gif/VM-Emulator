package com.example.ui.virtualapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import java.util.Locale

@Composable
fun VirtualCalcApp() {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun compute(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun formatNum(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "Error"
        return if (v % 1.0 == 0.0) v.toLong().toString()
        else String.format(Locale.US, "%.6f", v).trimEnd('0').trimEnd('.')
    }

    fun press(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                operand = null
                pendingOp = null
                resetNext = false
            }
            "⌫" -> {
                display = if (display.length <= 1 || resetNext) "0" else display.dropLast(1)
            }
            "%" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                display = formatNum(cur / 100.0)
            }
            "+", "-", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                operand = if (operand != null && pendingOp != null && !resetNext) {
                    compute(operand!!, cur, pendingOp!!)
                } else cur
                pendingOp = key
                display = formatNum(operand!!)
                resetNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (operand != null && pendingOp != null) {
                    display = formatNum(compute(operand!!, cur, pendingOp!!))
                    operand = null
                    pendingOp = null
                    resetNext = true
                }
            }
            "." -> {
                if (resetNext) {
                    display = "0."
                    resetNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                display = if (display == "0" || resetNext) key else display + key
                resetNext = false
            }
        }
    }

    val rows = listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        if (pendingOp != null && operand != null) {
            Text(
                text = "${formatNum(operand!!)} $pendingOp",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = CyanSecondary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
        Text(
            text = display,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 44.sp
            ),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
            maxLines = 1
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("+", "-", "×", "÷")
                        val isEq = key == "="
                        val isClear = key == "C"
                        val bg = when {
                            isEq -> EmeraldPrimary.copy(alpha = 0.85f)
                            isOp -> CyanSecondary.copy(alpha = 0.22f)
                            isClear -> RoseError.copy(alpha = 0.20f)
                            else -> Color.White.copy(alpha = 0.08f)
                        }
                        val fg = when {
                            isEq -> Color(0xFF042212)
                            isOp -> CyanSecondary
                            isClear -> RoseError
                            else -> Color.White
                        }
                        Box(
                            modifier = Modifier
                                .weight(if (key == "0") 2f else 1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg)
                                .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                                .clickable { press(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = fg
                            )
                        }
                    }
                }
            }
        }
    }
}
