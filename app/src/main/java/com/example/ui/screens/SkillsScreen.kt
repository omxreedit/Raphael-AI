package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.db.TaskEntity
import com.example.ui.WebResearchState
import com.example.ui.components.SacredActionButton
import com.example.ui.components.SacredPanel
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CrimsonWard
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss
import com.example.ui.theme.TextWarmSilver

@Composable
fun SkillsScreen(
    tasks: List<TaskEntity>,
    webState: WebResearchState,
    onAddTask: (title: String, details: String, priority: String, autoSteps: Boolean) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onFetchWebPage: (String) -> Unit,
    onSendToChat: (String) -> Unit,
    onAnalyzeCodeLocally: (String) -> String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SacredActionButton(
                label = "Task Planner",
                icon = Icons.Rounded.AddTask,
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                modifier = Modifier.weight(1f).testTag("skill_tab_tasks"),
            )
            SacredActionButton(
                label = "Web Research",
                icon = Icons.Rounded.Public,
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                modifier = Modifier.weight(1f).testTag("skill_tab_web"),
            )
            SacredActionButton(
                label = "Code Assist",
                icon = Icons.Rounded.Code,
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                modifier = Modifier.weight(1f).testTag("skill_tab_code"),
            )
        }

        when (activeTab) {
            0 -> TaskPlannerTab(tasks, onAddTask, onToggleTask, onDeleteTask)
            1 -> WebResearchTab(webState, onFetchWebPage, onSendToChat)
            else -> CodeAssistTab(onAnalyzeCodeLocally, onSendToChat)
        }
    }
}

@Composable
private fun TaskPlannerTab(
    tasks: List<TaskEntity>,
    onAddTask: (String, String, String, Boolean) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("NORMAL") }
    var autoSteps by remember { mutableStateOf(true) }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SacredPanel(
            title = "New Directive",
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Objective") },
                    singleLine = true,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Notes / Constraints") },
                    minLines = 2,
                    maxLines = 3,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("HIGH", "NORMAL", "LOW").forEach { p ->
                        SacredActionButton(
                            label = p,
                            selected = priority == p,
                            accent = if (p == "HIGH") SignalAmber else SovereignGold,
                            onClick = { priority = p },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { autoSteps = !autoSteps },
                ) {
                    Checkbox(
                        checked = autoSteps,
                        onCheckedChange = { autoSteps = it },
                        colors = CheckboxDefaults.colors(checkedColor = SovereignGold),
                    )
                    Text(
                        text = "Auto-generate execution steps",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWarmSilver,
                    )
                }
                SacredActionButton(
                    label = "Register Task",
                    icon = Icons.Rounded.AddTask,
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddTask(title, details, priority, autoSteps)
                        title = ""
                        details = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("register_task_button"),
                )
            }
        }

        SacredPanel(
            title = "Planned Queue (${tasks.size})",
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
        ) {
            if (tasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "No directives registered yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedMoss,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(tasks, key = { it.id }) { task ->
                        val isDone = task.status == "DONE"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.7.dp, if (isDone) SubtleGoldBorder else SovereignGold.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                                .padding(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onToggleTask(task) }) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "Toggle completion",
                                        tint = if (isDone) ArcaneEmerald else if (task.priority == "HIGH") SignalAmber else SovereignGold,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isDone) TextMutedMoss else TextIvory,
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                    Text(
                                        text = "${task.priority} • ${task.status}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (task.priority == "HIGH") SignalAmber else TextMutedMoss,
                                    )
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete task",
                                        tint = TextMutedMoss,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            if (task.details.isNotBlank()) {
                                Text(
                                    text = task.details,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextWarmSilver,
                                    modifier = Modifier.padding(start = 12.dp, bottom = 4.dp),
                                )
                            }
                            if (task.stepsText.isNotBlank() && !isDone) {
                                HorizontalDivider(thickness = 0.5.dp, color = SubtleGoldBorder)
                                Column(modifier = Modifier.padding(start = 12.dp, top = 4.dp)) {
                                    task.stepsText.lines().take(6).forEachIndexed { i, step ->
                                        Text(
                                            text = "${i + 1}. $step",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextWarmSilver,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WebResearchTab(
    webState: WebResearchState,
    onFetchWebPage: (String) -> Unit,
    onSendToChat: (String) -> Unit,
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf("https://kotlinlang.org/docs/home.html") }
    var searchQuery by remember { mutableStateOf("") }

    SacredPanel(title = "Web Research Extraction", modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("HTTPS/HTTP URL to Extract") },
                    singleLine = true,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.weight(1f),
                )
                SacredActionButton(
                    label = "Extract",
                    icon = Icons.Rounded.Public,
                    onClick = { onFetchWebPage(urlInput) },
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("External Browser Search Query") },
                    singleLine = true,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.weight(1f),
                )
                SacredActionButton(
                    label = "Open Web",
                    icon = Icons.Rounded.OpenInBrowser,
                    enabled = searchQuery.isNotBlank(),
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://duckduckgo.com/?q=${Uri.encode(searchQuery.trim())}"),
                        )
                        runCatching { context.startActivity(intent) }
                    },
                )
            }

            HorizontalDivider(thickness = 0.6.dp, color = SubtleGoldBorder)

            when (webState) {
                WebResearchState.Idle -> Text(
                    text = "Enter a public webpage URL to extract readable text cleanly via OkHttp, then optionally forward it to Raphael Chat for synthesis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedMoss,
                )
                WebResearchState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = RadiantGold, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Extracting remote document…", style = MaterialTheme.typography.bodySmall, color = SovereignGold)
                }
                is WebResearchState.Error -> Text(
                    text = "Extraction failed: ${webState.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonWard,
                )
                is WebResearchState.Loaded -> {
                    Text(
                        text = webState.result.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = RadiantGold,
                    )
                    Text(
                        text = "${webState.result.url} • ${webState.result.byteCount} bytes read",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArcaneEmerald,
                    )
                    SacredActionButton(
                        label = "Analyze Extract in Chat",
                        icon = Icons.Rounded.Send,
                        onClick = {
                            onSendToChat(
                                "Summarize key insights from ${webState.result.title} (${webState.result.url}):\n\n${webState.result.textExcerpt.take(2600)}",
                            )
                        },
                    )
                    Text(
                        text = webState.result.textExcerpt,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextIvory,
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

@Composable
private fun CodeAssistTab(
    onAnalyzeLocally: (String) -> String,
    onSendToChat: (String) -> Unit,
) {
    var code by remember {
        mutableStateOf(
            "fun calculateEntropy(values: List<Double>): Double {\n    val total = values.sum()\n    return values.filter { it > 0 }.sumOf { val p = it / total; -p * kotlin.math.ln(p) }\n}",
        )
    }
    var report by remember { mutableStateOf("") }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SacredPanel(
            title = "Code Workbench",
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Kotlin / Rust / Python Snippet") },
                    textStyle = MaterialTheme.typography.bodySmall,
                    colors = raphaelFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SacredActionButton(
                        label = "Offline Inspect",
                        icon = Icons.Rounded.Code,
                        onClick = { report = onAnalyzeLocally(code) },
                        modifier = Modifier.weight(1f),
                    )
                    SacredActionButton(
                        label = "Send to AI",
                        icon = Icons.Rounded.Send,
                        onClick = {
                            onSendToChat("Review, optimize, and explain any edge cases in this code:\n\n```\n$code\n```")
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        SacredPanel(
            title = "Static Report",
            modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight(),
        ) {
            Text(
                text = report.ifBlank { "Run Offline Inspect to verify brace/paren balance, TODO markers, and common safety pitfalls without network access." },
                style = MaterialTheme.typography.bodySmall,
                color = if (report.isBlank()) TextMutedMoss else TextIvory,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
            )
        }
    }
}

@Composable
fun raphaelFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RadiantGold,
    unfocusedBorderColor = SubtleGoldBorder,
    focusedLabelColor = SovereignGold,
    unfocusedLabelColor = TextMutedMoss,
    focusedTextColor = TextIvory,
    unfocusedTextColor = TextIvory,
    cursorColor = RadiantGold,
)
