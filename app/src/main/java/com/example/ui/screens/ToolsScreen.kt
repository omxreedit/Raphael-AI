package com.example.ui.screens

import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ai.OfflineAssistantEngine
import com.example.data.ai.SafeMathEvaluator
import com.example.ui.components.SacredActionButton
import com.example.ui.components.SacredPanel
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CrimsonWard
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss

@Composable
fun ToolsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var tab by remember { mutableIntStateOf(0) }
    val engine = remember { OfflineAssistantEngine() }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SacredActionButton(label = "Math", icon = Icons.Rounded.Calculate, selected = tab == 0, onClick = { tab = 0 }, modifier = Modifier.weight(1f))
            SacredActionButton(label = "JSON Lab", icon = Icons.Rounded.DataObject, selected = tab == 1, onClick = { tab = 1 }, modifier = Modifier.weight(1f))
            SacredActionButton(label = "Crypto", icon = Icons.Rounded.Lock, selected = tab == 2, onClick = { tab = 2 }, modifier = Modifier.weight(1f))
            SacredActionButton(label = "Units", icon = Icons.Rounded.SwapHoriz, selected = tab == 3, onClick = { tab = 3 }, modifier = Modifier.weight(1f))
        }

        when (tab) {
            0 -> MathToolPanel()
            1 -> JsonToolPanel(engine)
            2 -> CryptoToolPanel(engine)
            else -> UnitConverterPanel()
        }
    }
}

@Composable
private fun MathToolPanel() {
    var expr by remember { mutableStateOf("sqrt(144) + 2^10 - sin(30)*20") }
    var output by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    SacredPanel(title = "Safe Expression Evaluator", modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = expr,
                onValueChange = { expr = it },
                label = { Text("Expression (+ - * / ^ % sqrt sin cos tan ln log pi e)") },
                colors = raphaelFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("math_expr_input"),
            )
            SacredActionButton(
                label = "Evaluate",
                icon = Icons.Rounded.Calculate,
                onClick = {
                    SafeMathEvaluator.evaluate(expr).fold(
                        onSuccess = {
                            isError = false
                            output = SafeMathEvaluator.formatResult(it)
                        },
                        onFailure = {
                            isError = true
                            output = it.message ?: "Invalid expression"
                        },
                    )
                },
                modifier = Modifier.testTag("math_eval_button"),
            )
            if (output.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, if (isError) CrimsonWard else ArcaneEmerald, RoundedCornerShape(2.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        text = if (isError) "SYNTAX FAULT" else "RESULT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isError) CrimsonWard else ArcaneEmerald,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = output,
                        style = MaterialTheme.typography.displayMedium,
                        color = if (isError) CrimsonWard else RadiantGold,
                    )
                }
            }
        }
    }
}

@Composable
private fun JsonToolPanel(engine: OfflineAssistantEngine) {
    var raw by remember { mutableStateOf("{\"system\":\"Raphael\",\"tier\":\"Ultimate\",\"rings\":6}") }
    var formatted by remember { mutableStateOf("") }
    var isErr by remember { mutableStateOf(false) }

    SacredPanel(title = "JSON Validator & Formatter", modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = raw,
                onValueChange = { raw = it },
                label = { Text("Raw JSON Payload") },
                minLines = 3,
                maxLines = 6,
                textStyle = MaterialTheme.typography.bodySmall,
                colors = raphaelFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            SacredActionButton(
                label = "Validate & Format",
                icon = Icons.Rounded.DataObject,
                onClick = {
                    engine.prettyPrintJson(raw).fold(
                        onSuccess = {
                            isErr = false
                            formatted = it
                        },
                        onFailure = {
                            isErr = true
                            formatted = it.message ?: "Invalid JSON"
                        },
                    )
                },
            )
            if (formatted.isNotEmpty()) {
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isErr) CrimsonWard else TextIvory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.7.dp, if (isErr) CrimsonWard else SubtleGoldBorder, RoundedCornerShape(2.dp))
                        .padding(10.dp),
                )
            }
        }
    }
}

@Composable
private fun CryptoToolPanel(engine: OfflineAssistantEngine) {
    var input by remember { mutableStateOf("Raphael - Lord of Wisdom") }
    var output by remember { mutableStateOf("") }

    SacredPanel(title = "Hashing & Base64 Utility", modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Input Text / Base64") },
                minLines = 2,
                colors = raphaelFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SacredActionButton(
                    label = "SHA-256",
                    onClick = { output = "SHA-256:\n${engine.shaHex(input, "SHA-256")}" },
                    modifier = Modifier.weight(1f),
                )
                SacredActionButton(
                    label = "SHA-1",
                    onClick = { output = "SHA-1:\n${engine.shaHex(input, "SHA-1")}" },
                    modifier = Modifier.weight(1f),
                )
                SacredActionButton(
                    label = "B64 Enc",
                    onClick = {
                        output = Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                    },
                    modifier = Modifier.weight(1f),
                )
                SacredActionButton(
                    label = "B64 Dec",
                    onClick = {
                        output = runCatching {
                            String(Base64.decode(input.trim(), Base64.DEFAULT), Charsets.UTF_8)
                        }.getOrElse { "Invalid Base64: ${it.message}" }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            if (output.isNotEmpty()) {
                Text(
                    text = output,
                    style = MaterialTheme.typography.bodySmall,
                    color = RadiantGold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.7.dp, SubtleGoldBorder, RoundedCornerShape(2.dp))
                        .padding(10.dp),
                )
            }
        }
    }
}

@Composable
private fun UnitConverterPanel() {
    var valueText by remember { mutableStateOf("100") }
    var category by remember { mutableIntStateOf(0) }
    val num = valueText.toDoubleOrNull()

    SacredPanel(title = "Instant Unit Matrix", modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SacredActionButton("Temp", selected = category == 0, onClick = { category = 0 }, modifier = Modifier.weight(1f))
                SacredActionButton("Length", selected = category == 1, onClick = { category = 1 }, modifier = Modifier.weight(1f))
                SacredActionButton("Data", selected = category == 2, onClick = { category = 2 }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(
                value = valueText,
                onValueChange = { valueText = it },
                label = { Text("Numeric Value") },
                singleLine = true,
                colors = raphaelFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            if (num == null) {
                Text("Enter a valid number.", style = MaterialTheme.typography.bodySmall, color = TextMutedMoss)
            } else {
                val lines = when (category) {
                    0 -> listOf(
                        "${"%.2f".format(num)} °C  →  ${"%.2f".format(num * 9 / 5 + 32)} °F  |  ${"%.2f".format(num + 273.15)} K",
                        "${"%.2f".format(num)} °F  →  ${"%.2f".format((num - 32) * 5 / 9)} °C",
                    )
                    1 -> listOf(
                        "${"%.3f".format(num)} km  →  ${"%.3f".format(num * 0.621371)} mi  |  ${"%.1f".format(num * 1000)} m",
                        "${"%.3f".format(num)} m   →  ${"%.3f".format(num * 3.28084)} ft",
                    )
                    else -> listOf(
                        "${"%.2f".format(num)} GB  →  ${"%.2f".format(num * 1024)} MB  |  ${"%.3f".format(num / 1024)} TB",
                        "${"%.2f".format(num)} MB  →  ${"%.2f".format(num * 1024)} KB",
                    )
                }
                lines.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = RadiantGold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.6.dp, SubtleGoldBorder, RoundedCornerShape(2.dp))
                            .padding(10.dp),
                    )
                }
            }
        }
    }
}
