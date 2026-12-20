package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.preferences.AiProviderMode
import com.example.core.preferences.RaphaelSettings
import com.example.data.ai.ConnectionStatus
import com.example.ui.components.SacredActionButton
import com.example.ui.components.SacredPanel
import com.example.ui.components.StatusDot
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
fun SettingsScreen(
    settings: RaphaelSettings,
    hasCustomApiKey: Boolean,
    maskedApiKey: String,
    connectionStatus: ConnectionStatus,
    onSelectProviderMode: (AiProviderMode) -> Unit,
    onUpdateSettings: ((RaphaelSettings) -> RaphaelSettings) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onTestConnection: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var endpointDraft by remember(settings.customEndpointUrl) { mutableStateOf(settings.customEndpointUrl) }
    var modelDraft by remember(settings.customModelName) { mutableStateOf(settings.customModelName) }
    var apiKeyDraft by remember { mutableStateOf("") }
    var personaDraft by remember(settings.systemPersonaPrompt) { mutableStateOf(settings.systemPersonaPrompt) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 1. AI Engine Selection
        SacredPanel(title = "AI Provider Routing") {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AiProviderMode.entries.forEach { mode ->
                        SacredActionButton(
                            label = mode.shortCode,
                            selected = settings.providerMode == mode,
                            onClick = { onSelectProviderMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("provider_${mode.name.lowercase()}"),
                        )
                    }
                }
                Text(
                    text = when (settings.providerMode) {
                        AiProviderMode.OFFLINE_LOCAL ->
                            "Offline Local Engine: Deterministic on-device math, JSON, SHA-256, Base64, code inspection, memory recall, and task synthesis."
                        AiProviderMode.CUSTOM_ENDPOINT ->
                            "Custom OpenAI-Compatible Endpoint: Connect your own server (Ollama, LM Studio, OpenRouter, vLLM, or cloud gateway). API key is AES-256-GCM encrypted in Android Keystore."
                        AiProviderMode.BUILT_IN_FIREBASE ->
                            "Built-in Gemini (Firebase AI Logic): Unavailable because Firebase setup was declined. Returns clearly labeled sample responses."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (settings.providerMode == AiProviderMode.BUILT_IN_FIREBASE) SignalAmber else TextWarmSilver,
                )
            }
        }

        // 2. Custom Endpoint & Encrypted Key Vault
        SacredPanel(title = "Custom API Configuration (Keystore Encrypted)") {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = endpointDraft,
                        onValueChange = { endpointDraft = it },
                        label = { Text("Endpoint URL (e.g. https://.../v1)") },
                        singleLine = true,
                        colors = raphaelFieldColors(),
                        modifier = Modifier.weight(1.3f).testTag("custom_endpoint_input"),
                    )
                    OutlinedTextField(
                        value = modelDraft,
                        onValueChange = { modelDraft = it },
                        label = { Text("Model ID") },
                        singleLine = true,
                        colors = raphaelFieldColors(),
                        modifier = Modifier.weight(0.9f).testTag("custom_model_input"),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = { Text("API Key (Current: $maskedApiKey)") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(18.dp))
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = raphaelFieldColors(),
                        modifier = Modifier.weight(1f).testTag("custom_apikey_input"),
                    )
                    SacredActionButton(
                        label = "Save Key",
                        onClick = {
                            onSaveApiKey(apiKeyDraft)
                            apiKeyDraft = ""
                        },
                        modifier = Modifier.testTag("save_apikey_button"),
                    )
                    if (hasCustomApiKey) {
                        SacredActionButton(
                            label = "Clear",
                            accent = CrimsonWard,
                            onClick = { onSaveApiKey("") },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SacredActionButton(
                        label = "Save Endpoint",
                        icon = Icons.Rounded.Save,
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    customEndpointUrl = endpointDraft.trim(),
                                    customModelName = modelDraft.trim(),
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("save_endpoint_button"),
                    )
                    SacredActionButton(
                        label = "Test Connection",
                        icon = Icons.Rounded.NetworkCheck,
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    customEndpointUrl = endpointDraft.trim(),
                                    customModelName = modelDraft.trim(),
                                )
                            }
                            onTestConnection()
                        },
                        modifier = Modifier.weight(1f).testTag("test_connection_button"),
                    )
                }

                when (connectionStatus) {
                    ConnectionStatus.Idle -> Unit
                    ConnectionStatus.Testing -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = RadiantGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Probing endpoint…", style = MaterialTheme.typography.bodySmall, color = SovereignGold)
                    }
                    is ConnectionStatus.Connected -> StatusDot(ArcaneEmerald, connectionStatus.detail)
                    is ConnectionStatus.Error -> StatusDot(CrimsonWard, connectionStatus.detail)
                }
            }
        }

        // 3. System Behavior, Voice & Performance
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SacredPanel(title = "Interface & Voice", modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ToggleRow(
                        label = "Reduce Animations (Battery / 60fps)",
                        checked = settings.reduceAnimations,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(reduceAnimations = v) } },
                    )
                    ToggleRow(
                        label = "Strict Offline Mode (Block Network)",
                        checked = settings.offlineStrictMode,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(offlineStrictMode = v) } },
                    )
                    ToggleRow(
                        label = "Auto-Speak Raphael Replies (TTS)",
                        checked = settings.autoSpeakReplies,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoSpeakReplies = v) } },
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Speech Rate: ${"%.2f".format(settings.speechRate)}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGold,
                    )
                    Slider(
                        value = settings.speechRate,
                        onValueChange = { v -> onUpdateSettings { it.copy(speechRate = v) } },
                        valueRange = 0.6f..1.6f,
                        colors = SliderDefaults.colors(thumbColor = RadiantGold, activeTrackColor = SovereignGold),
                    )
                }
            }

            SacredPanel(title = "System Persona & Engine", modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = personaDraft,
                        onValueChange = { personaDraft = it },
                        label = { Text("System Instruction") },
                        minLines = 3,
                        maxLines = 4,
                        textStyle = MaterialTheme.typography.bodySmall,
                        colors = raphaelFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Temperature: ${"%.2f".format(settings.temperature)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGold,
                    )
                    Slider(
                        value = settings.temperature,
                        onValueChange = { v -> onUpdateSettings { it.copy(temperature = v) } },
                        valueRange = 0f..1.2f,
                        colors = SliderDefaults.colors(thumbColor = RadiantGold, activeTrackColor = SovereignGold),
                    )
                    SacredActionButton(
                        label = "Apply Persona",
                        onClick = { onUpdateSettings { it.copy(systemPersonaPrompt = personaDraft) } },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Note: Rust/JNI toolchain is unavailable in this build container; backend core executes in memory-safe Kotlin/JVM.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedMoss,
                        modifier = Modifier
                            .border(0.5.dp, SubtleGoldBorder, RoundedCornerShape(2.dp))
                            .padding(6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextIvory,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = RadiantGold,
                checkedTrackColor = SovereignGold.copy(alpha = 0.35f),
            ),
        )
    }
}
