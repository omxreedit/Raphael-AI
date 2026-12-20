package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.preferences.AiProviderMode
import com.example.core.preferences.RaphaelSettings
import com.example.core.system.DeviceTelemetry
import com.example.data.ai.ConnectionStatus
import com.example.data.db.TaskEntity
import com.example.ui.RaphaelDestination
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CosmicGreenElevated
import com.example.ui.theme.CosmicGreenGlass
import com.example.ui.theme.CrimsonWard
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss
import com.example.ui.theme.TextWarmSilver

private data class NavEntry(
    val dest: RaphaelDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navEntries = listOf(
    NavEntry(RaphaelDestination.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavEntry(RaphaelDestination.CHAT, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    NavEntry(RaphaelDestination.SKILLS, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavEntry(RaphaelDestination.MEMORY, Icons.Rounded.Memory, Icons.Outlined.Memory),
    NavEntry(RaphaelDestination.TOOLS, Icons.Rounded.Build, Icons.Outlined.Build),
    NavEntry(RaphaelDestination.FILES, Icons.Rounded.FolderOpen, Icons.Outlined.FolderOpen),
    NavEntry(RaphaelDestination.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings),
)

@Composable
fun RaphaelLeftSidebar(
    current: RaphaelDestination,
    compact: Boolean,
    onSelect: (RaphaelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(if (compact) 68.dp else 156.dp)
            .background(CosmicGreenGlass)
            .border(0.75.dp, SubtleGoldBorder, RoundedCornerShape(2.dp))
            .padding(vertical = 8.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        // Header Sigil
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 6.dp else 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (compact) Arrangement.Center else Arrangement.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(RadiantGold, RoundedCornerShape(1.dp))
                    .border(1.dp, SovereignGold),
            )
            if (!compact) {
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "RAPHAEL",
                        style = MaterialTheme.typography.labelLarge,
                        color = RadiantGold,
                        maxLines = 1,
                    )
                    Text(
                        text = "SYSTEM 01",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedMoss,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(thickness = 0.6.dp, color = SubtleGoldBorder)
        Spacer(Modifier.height(6.dp))

        navEntries.forEach { entry ->
            val selected = entry.dest == current
            val shape = RoundedCornerShape(2.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .heightIn(min = 48.dp)
                    .background(
                        if (selected) SovereignGold.copy(alpha = 0.16f) else Color.Transparent,
                        shape,
                    )
                    .border(
                        width = if (selected) 0.9.dp else 0.dp,
                        color = if (selected) SovereignGold.copy(alpha = 0.8f) else Color.Transparent,
                        shape = shape,
                    )
                    .clickable { onSelect(entry.dest) }
                    .testTag("nav_${entry.dest.name.lowercase()}")
                    .padding(horizontal = if (compact) 8.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (compact) Arrangement.Center else Arrangement.Start,
            ) {
                Icon(
                    imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                    contentDescription = entry.dest.label,
                    tint = if (selected) RadiantGold else TextWarmSilver.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp),
                )
                if (!compact) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = entry.dest.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) RadiantGold else TextWarmSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun RaphaelRightPanel(
    settings: RaphaelSettings,
    telemetry: DeviceTelemetry,
    tasks: List<TaskEntity>,
    connectionStatus: ConnectionStatus,
    memoryCount: Int,
    fileCount: Int,
    onToggleTask: (TaskEntity) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSkills: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTasks = tasks.filter { it.status == "ACTIVE" }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(230.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 1. API Connection Status
        SacredPanel(title = "Connection", accentColor = apiAccent(settings, connectionStatus)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSettings)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val (statusLabel, statusColor, detail) = connectionSummary(settings, connectionStatus, telemetry)
                StatusDot(color = statusColor, label = statusLabel)
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextWarmSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "MODE: ${settings.providerMode.shortCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SovereignGold,
                )
            }
        }

        // 2. AI Capabilities
        SacredPanel(title = "Capabilities") {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                CapabilityRow("Local Compute & Tools", "ACTIVE", ArcaneEmerald)
                CapabilityRow("Memory Vault", "$memoryCount REC", SovereignGold)
                CapabilityRow("Document Index (SAF)", "$fileCount DOC", SovereignGold)
                CapabilityRow(
                    "Generative Chat",
                    when {
                        settings.offlineStrictMode -> "OFFLINE"
                        settings.providerMode == AiProviderMode.CUSTOM_ENDPOINT -> "CUSTOM API"
                        settings.providerMode == AiProviderMode.BUILT_IN_FIREBASE -> "NEEDS FB"
                        else -> "LOCAL ONLY"
                    },
                    when {
                        settings.offlineStrictMode -> SignalAmber
                        settings.providerMode == AiProviderMode.CUSTOM_ENDPOINT -> ArcaneEmerald
                        settings.providerMode == AiProviderMode.BUILT_IN_FIREBASE -> SignalAmber
                        else -> SovereignGold
                    },
                )
                CapabilityRow("Voice STT / TTS", "READY", ArcaneEmerald)
            }
        }

        // 3. Active Tasks
        SacredPanel(
            title = "Active Tasks (${activeTasks.size})",
            trailing = {
                Text(
                    text = "ALL",
                    style = MaterialTheme.typography.labelSmall,
                    color = SovereignGold,
                    modifier = Modifier
                        .clickable(onClick = onOpenSkills)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            },
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (activeTasks.isEmpty()) {
                    Text(
                        text = "No active directives.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedMoss,
                        modifier = Modifier.padding(4.dp),
                    )
                } else {
                    activeTasks.take(3).forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onToggleTask(task) }
                                .padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (task.status == "DONE") {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = "Toggle task",
                                tint = if (task.priority == "HIGH") SignalAmber else SovereignGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // 4. System Information (Real Android Telemetry)
        SacredPanel(title = "System Info") {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TelemetryRow("DEVICE", telemetry.deviceLabel)
                TelemetryRow("OS", telemetry.androidVersion)
                TelemetryRow("ARCH", telemetry.primaryAbi.uppercase())
                TelemetryRow("RAM", "${telemetry.availableRamMb} / ${telemetry.totalRamMb} MB")
                TelemetryRow("FREE", "%.1f GB".format(telemetry.freeStorageGb))
                TelemetryRow("CORE", telemetry.engineCore)
                TelemetryRow("NET", if (telemetry.isOnline) "ONLINE" else "OFFLINE")
            }
        }
    }
}

@Composable
private fun CapabilityRow(label: String, status: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextWarmSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
private fun TelemetryRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.labelSmall,
            color = TextMutedMoss,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = TextIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun apiAccent(settings: RaphaelSettings, status: ConnectionStatus): Color = when {
    settings.offlineStrictMode -> SignalAmber
    settings.providerMode == AiProviderMode.OFFLINE_LOCAL -> SovereignGold
    settings.providerMode == AiProviderMode.BUILT_IN_FIREBASE -> SignalAmber
    status is ConnectionStatus.Connected -> ArcaneEmerald
    status is ConnectionStatus.Error -> CrimsonWard
    else -> SovereignGold
}

private fun connectionSummary(
    settings: RaphaelSettings,
    status: ConnectionStatus,
    telemetry: DeviceTelemetry,
): Triple<String, Color, String> = when {
    settings.offlineStrictMode -> Triple(
        "STRICT OFFLINE",
        SignalAmber,
        "External network calls locked by user policy.",
    )
    settings.providerMode == AiProviderMode.OFFLINE_LOCAL -> Triple(
        "LOCAL READY",
        ArcaneEmerald,
        "On-device math, JSON, code check & recall active.",
    )
    settings.providerMode == AiProviderMode.BUILT_IN_FIREBASE -> Triple(
        "FIREBASE NEEDED",
        SignalAmber,
        "Placeholder active — Firebase AI Logic declined.",
    )
    status is ConnectionStatus.Connected -> Triple(
        "API CONNECTED",
        ArcaneEmerald,
        status.detail,
    )
    status is ConnectionStatus.Testing -> Triple(
        "PROBING...",
        SovereignGold,
        "Verifying custom provider endpoint…",
    )
    status is ConnectionStatus.Error -> Triple(
        "API FAULT",
        CrimsonWard,
        status.detail,
    )
    settings.customEndpointUrl.isBlank() -> Triple(
        "UNCONFIGURED",
        SignalAmber,
        "Tap to set endpoint & encrypted API key.",
    )
    !telemetry.isOnline -> Triple(
        "NO NETWORK",
        CrimsonWard,
        "Device offline — switch to Local Engine.",
    )
    else -> Triple(
        "READY TO TEST",
        SovereignGold,
        settings.customModelName.ifBlank { settings.customEndpointUrl },
    )
}
