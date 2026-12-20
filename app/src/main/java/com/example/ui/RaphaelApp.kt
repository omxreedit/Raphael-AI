package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.voice.VoiceState
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.RaphaelCommandBar
import com.example.ui.components.RaphaelCoreCanvas
import com.example.ui.components.RaphaelLeftSidebar
import com.example.ui.components.RaphaelRightPanel
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextMutedMoss

@Composable
fun RaphaelApp(
    viewModel: RaphaelViewModel = viewModel(),
) {
    val context = LocalContext.current

    val dest by viewModel.currentDestination.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val activeConvId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val files by viewModel.files.collectAsStateWithLifecycle()
    val draft by viewModel.commandDraft.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()
    val coreState by viewModel.coreState.collectAsStateWithLifecycle()
    val statusLine by viewModel.statusLine.collectAsStateWithLifecycle()
    val connectionStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val hasApiKey by viewModel.hasCustomApiKey.collectAsStateWithLifecycle()
    val maskedApiKey by viewModel.maskedApiKey.collectAsStateWithLifecycle()
    val webState by viewModel.webState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceController.state.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.voiceController.partialText.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        viewModel.consumeToast()
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.voiceController.startListening()
        } else {
            Toast.makeText(context, "Microphone permission denied. Use text input.", Toast.LENGTH_SHORT).show()
        }
    }

    val onMicClick: () -> Unit = {
        viewModel.voiceController.clearError()
        if (voiceState is VoiceState.Listening) {
            viewModel.voiceController.stopListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.voiceController.startListening()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    CosmicBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            val availableWidth = maxWidth
            val isWideLandscape = availableWidth >= 820.dp
            val isMedium = availableWidth >= 600.dp && availableWidth < 820.dp
            var showRightPanel by remember(isWideLandscape) { mutableStateOf(isWideLandscape) }
            var compactSidebar by remember(isMedium) { mutableStateOf(!isWideLandscape) }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Main 3-Column Landscape Sacred Console
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // LEFT SIDEBAR
                    if (availableWidth >= 480.dp) {
                        RaphaelLeftSidebar(
                            current = dest,
                            compact = compactSidebar,
                            onSelect = viewModel::navigateTo,
                        )
                    }

                    // CENTER STAGE
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        // Subtle dimmed geometric aura behind secondary modules
                        if (dest != RaphaelDestination.HOME) {
                            RaphaelCoreCanvas(
                                state = coreState,
                                reduceAnimations = settings.reduceAnimations,
                                ambientAlpha = 0.14f,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Compact utility header bar for toggling sidebar / right telemetry panel
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (availableWidth >= 480.dp) {
                                        IconButton(onClick = { compactSidebar = !compactSidebar }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Menu,
                                                contentDescription = "Toggle navigation sidebar",
                                                tint = SovereignGold,
                                            )
                                        }
                                    }
                                    Text(
                                        text = dest.label.uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RadiantGold,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "RAM ${telemetry.availableRamMb}MB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedMoss,
                                    )
                                    IconButton(onClick = { showRightPanel = !showRightPanel }) {
                                        Icon(
                                            imageVector = if (showRightPanel) Icons.Rounded.Close else Icons.Rounded.Tune,
                                            contentDescription = "Toggle telemetry panel",
                                            tint = if (showRightPanel) RadiantGold else SovereignGold,
                                        )
                                    }
                                }
                            }
                            if (availableWidth < 480.dp) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    RaphaelDestination.entries.forEach { d ->
                                        com.example.ui.components.SacredActionButton(
                                            label = d.label.take(3),
                                            selected = d == dest,
                                            onClick = { viewModel.navigateTo(d) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = dest,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(if (settings.reduceAnimations) 80 else 220)) togetherWith
                                        fadeOut(animationSpec = tween(if (settings.reduceAnimations) 60 else 160))
                                },
                                label = "raphael_dest_transition",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) { screen ->
                                when (screen) {
                                    RaphaelDestination.HOME -> HomeScreen(
                                        coreState = coreState,
                                        statusLine = statusLine,
                                        providerMode = settings.providerMode,
                                        reduceAnimations = settings.reduceAnimations,
                                        onQuickCommand = { cmd -> viewModel.sendCommand(cmd, navigateToChat = true) },
                                        onOpenSkills = { viewModel.navigateTo(RaphaelDestination.SKILLS) },
                                    )
                                    RaphaelDestination.CHAT -> ChatScreen(
                                        conversations = conversations,
                                        activeConversationId = activeConvId,
                                        messages = messages,
                                        providerMode = settings.providerMode,
                                        onNewConversation = viewModel::startNewConversation,
                                        onSelectConversation = viewModel::selectConversation,
                                        onDeleteConversation = viewModel::deleteConversation,
                                        onClearMessages = viewModel::clearActiveConversation,
                                        onSpeak = viewModel.voiceController::speak,
                                        onOpenSettings = { viewModel.navigateTo(RaphaelDestination.SETTINGS) },
                                        onBack = { viewModel.navigateTo(RaphaelDestination.HOME) },
                                    )
                                    RaphaelDestination.SKILLS -> SkillsScreen(
                                        tasks = tasks,
                                        webState = webState,
                                        onAddTask = viewModel::addTask,
                                        onToggleTask = viewModel::toggleTaskStatus,
                                        onDeleteTask = viewModel::deleteTask,
                                        onFetchWebPage = viewModel::fetchWebPage,
                                        onSendToChat = { cmd -> viewModel.sendCommand(cmd, navigateToChat = true) },
                                        onAnalyzeCodeLocally = viewModel::runCodeAnalysis,
                                        onBack = { viewModel.navigateTo(RaphaelDestination.HOME) },
                                    )
                                    RaphaelDestination.MEMORY -> MemoryScreen(
                                        memories = memories,
                                        onAddMemory = viewModel::addMemory,
                                        onTogglePin = viewModel::toggleMemoryPin,
                                        onDeleteMemory = viewModel::deleteMemory,
                                        onBack = { viewModel.navigateTo(RaphaelDestination.HOME) },
                                    )
                                    RaphaelDestination.TOOLS -> ToolsScreen(
                                        onBack = { viewModel.navigateTo(RaphaelDestination.HOME) },
                                    )
                                    RaphaelDestination.FILES -> FilesScreen(
                                        files = files,
                                        onImportFile = viewModel::importFileUri,
                                        onDeleteFile = viewModel::deleteFile,
                                        onAnalyzeFile = viewModel::sendFileForAnalysis,
                                        onBack = { viewModel.navigateTo(RaphaelDestination.HOME) },
                                    )
                                    RaphaelDestination.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        hasCustomApiKey = hasApiKey,
                                        maskedApiKey = maskedApiKey,
                                        connectionStatus = connectionStatus,
                                        onSelectProviderMode = viewModel::setProviderMode,
                                        onUpdateSettings = viewModel::updateSettings,
                                        onSaveApiKey = viewModel::saveCustomApiKey,
                                        onTestConnection = viewModel::testCustomApiConnection,
                                        onBack = { viewModel.navigateTo(RaphaelDestination.HOME) },
                                    )
                                }
                            }
                        }
                    }

                    // RIGHT PANEL
                    if (showRightPanel && availableWidth >= 600.dp) {
                        RaphaelRightPanel(
                            settings = settings,
                            telemetry = telemetry,
                            tasks = tasks,
                            connectionStatus = connectionStatus,
                            memoryCount = memories.size,
                            fileCount = files.size,
                            onToggleTask = viewModel::toggleTaskStatus,
                            onOpenSettings = { viewModel.navigateTo(RaphaelDestination.SETTINGS) },
                            onOpenSkills = { viewModel.navigateTo(RaphaelDestination.SKILLS) },
                        )
                    }
                }

                // BOTTOM COMMAND BAR (Always accessible)
                RaphaelCommandBar(
                    draft = draft,
                    isProcessing = isProcessing,
                    voiceState = voiceState,
                    partialTranscript = partialTranscript,
                    onDraftChange = viewModel::updateCommandDraft,
                    onSend = { viewModel.sendCommand() },
                    onMicClick = onMicClick,
                    onStopSpeaking = viewModel.voiceController::stopSpeaking,
                )
            }
        }
    }
}
