package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FileRecordEntity
import com.example.ui.components.SacredActionButton
import com.example.ui.components.SacredPanel
import com.example.ui.theme.CosmicGreenElevated
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss
import com.example.ui.theme.TextWarmSilver

@Composable
fun FilesScreen(
    files: List<FileRecordEntity>,
    onImportFile: (Uri) -> Unit,
    onDeleteFile: (Long) -> Unit,
    onAnalyzeFile: (FileRecordEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var selectedFileId by remember { mutableStateOf<Long?>(null) }
    val selected = files.firstOrNull { it.id == selectedFileId } ?: files.firstOrNull()

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImportFile(uri)
        }
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SacredPanel(
            title = "Artifacts (${files.size})",
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            trailing = {
                IconButton(
                    onClick = { openDocumentLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.testTag("import_file_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.UploadFile,
                        contentDescription = "Import document",
                        tint = RadiantGold,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SacredActionButton(
                    label = "Import via System Picker",
                    icon = Icons.Rounded.UploadFile,
                    onClick = { openDocumentLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (files.isEmpty()) {
                    Text(
                        text = "No documents indexed yet. Uses zero-permission Android Storage Access Framework.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedMoss,
                        modifier = Modifier.padding(8.dp),
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(files, key = { it.id }) { file ->
                            val isSel = selected?.id == file.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSel) SovereignGold.copy(alpha = 0.14f) else CosmicGreenElevated.copy(alpha = 0.35f),
                                        RoundedCornerShape(2.dp),
                                    )
                                    .border(0.7.dp, if (isSel) RadiantGold else SubtleGoldBorder, RoundedCornerShape(2.dp))
                                    .clickable { selectedFileId = file.id }
                                    .padding(start = 8.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = SovereignGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSel) RadiantGold else TextIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${formatBytes(file.sizeBytes)} • ${file.mimeType.substringAfterLast('/')}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedMoss,
                                        maxLines = 1,
                                    )
                                }
                                IconButton(onClick = { onDeleteFile(file.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove file record",
                                        tint = TextMutedMoss,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SacredPanel(
            title = "Artifact Preview",
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight(),
        ) {
            if (selected == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Select or import a document to inspect its contents locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedMoss,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selected.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${selected.mimeType} • ${formatBytes(selected.sizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextWarmSilver,
                            )
                        }
                        SacredActionButton(
                            label = "Analyze",
                            icon = Icons.Rounded.Send,
                            onClick = { onAnalyzeFile(selected) },
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = selected.excerptText,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextIvory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(0.6.dp, SubtleGoldBorder, RoundedCornerShape(2.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                    )
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_048_576L -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1_024L -> "%.1f KB".format(bytes / 1_024.0)
    else -> "$bytes B"
}
