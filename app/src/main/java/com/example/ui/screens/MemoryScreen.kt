package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.db.MemoryEntity
import com.example.ui.components.SacredActionButton
import com.example.ui.components.SacredPanel
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss
import com.example.ui.theme.TextWarmSilver

@Composable
fun MemoryScreen(
    memories: List<MemoryEntity>,
    onAddMemory: (title: String, content: String, category: String) -> Unit,
    onTogglePin: (MemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("FACT") }
    var search by remember { mutableStateOf("") }
    var filterCat by remember { mutableStateOf("ALL") }

    val filtered = remember(memories, search, filterCat) {
        memories.filter { m ->
            val catOk = filterCat == "ALL" || m.category == filterCat
            val queryOk = search.isBlank() ||
                m.title.contains(search, true) ||
                m.content.contains(search, true)
            catOk && queryOk
        }
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SacredPanel(
            title = "Inscribe Memory",
            modifier = Modifier
                .weight(0.42f)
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
                    label = { Text("Memory Key / Title") },
                    singleLine = true,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("memory_title_input"),
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Knowledge Content") },
                    minLines = 3,
                    maxLines = 5,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("memory_content_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("FACT", "PREFERENCE", "CODE", "NOTE").forEach { c ->
                        SacredActionButton(
                            label = c.take(4),
                            selected = category == c,
                            onClick = { category = c },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                SacredActionButton(
                    label = "Seal Into Vault",
                    icon = Icons.Rounded.Add,
                    enabled = title.isNotBlank() && content.isNotBlank(),
                    onClick = {
                        onAddMemory(title, content, category)
                        title = ""
                        content = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_memory_button"),
                )
                Text(
                    text = "Memories stored locally in Room are automatically supplied as recall context when chatting with Raphael.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedMoss,
                )
            }
        }

        SacredPanel(
            title = "Memory Vault (${filtered.size})",
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search vault…") },
                    singleLine = true,
                    colors = raphaelFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL", "FACT", "PREFERENCE", "CODE", "NOTE").forEach { c ->
                        SacredActionButton(
                            label = c.take(4),
                            selected = filterCat == c,
                            onClick = { filterCat = c },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                if (filtered.isEmpty()) {
                    Text(
                        text = "No memories match this filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedMoss,
                        modifier = Modifier.padding(8.dp),
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered, key = { it.id }) { mem ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        0.7.dp,
                                        if (mem.pinned) RadiantGold else SubtleGoldBorder,
                                        RoundedCornerShape(2.dp),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mem.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (mem.pinned) RadiantGold else TextIvory,
                                        )
                                        Text(
                                            text = mem.category + if (mem.pinned) " • PINNED" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (mem.pinned) ArcaneEmerald else SovereignGold,
                                        )
                                    }
                                    IconButton(onClick = { onTogglePin(mem) }) {
                                        Icon(
                                            imageVector = if (mem.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = "Pin memory",
                                            tint = if (mem.pinned) RadiantGold else TextMutedMoss,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete memory",
                                            tint = TextMutedMoss,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = mem.content,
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
