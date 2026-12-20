package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.preferences.AiProviderMode
import com.example.data.db.ConversationEntity
import com.example.data.db.MessageEntity
import com.example.ui.components.SacredActionButton
import com.example.ui.components.SacredPanel
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CosmicGreenElevated
import com.example.ui.theme.CosmicGreenGlass
import com.example.ui.theme.CrimsonWard
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss
import com.example.ui.theme.TextWarmSilver
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    conversations: List<ConversationEntity>,
    activeConversationId: Long?,
    messages: List<MessageEntity>,
    providerMode: AiProviderMode,
    onNewConversation: () -> Unit,
    onSelectConversation: (Long) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onClearMessages: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showHistory by remember { mutableStateOf(true) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Collapsible Conversation History Rail
        if (showHistory) {
            SacredPanel(
                title = "History",
                modifier = Modifier
                    .width(196.dp)
                    .fillMaxHeight(),
                trailing = {
                    IconButton(
                        onClick = onNewConversation,
                        modifier = Modifier.testTag("new_chat_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "New conversation",
                            tint = RadiantGold,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
            ) {
                if (conversations.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No archived channels yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedMoss,
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(conversations, key = { it.id }) { conv ->
                            val selected = conv.id == activeConversationId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .background(if (selected) SovereignGold.copy(alpha = 0.14f) else CosmicGreenGlass)
                                    .clickable { onSelectConversation(conv.id) }
                                    .padding(start = 10.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = conv.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) RadiantGold else TextIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = formatShortTime(conv.updatedAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedMoss,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteConversation(conv.id) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete conversation",
                                        tint = TextMutedMoss,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = SubtleGoldBorder)
                        }
                    }
                }
            }
        }

        // Main Transcript Panel
        SacredPanel(
            title = "Resonance Channel • ${providerMode.shortCode}",
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showHistory = !showHistory }) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Toggle history",
                            tint = if (showHistory) RadiantGold else TextWarmSilver,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onClearMessages, enabled = messages.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear messages",
                            tint = if (messages.isNotEmpty()) TextWarmSilver else TextMutedMoss,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
        ) {
            // Firebase-declined transparent notice when Built-in Gemini mode is selected
            if (providerMode == AiProviderMode.BUILT_IN_FIREBASE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SignalAmber.copy(alpha = 0.12f))
                        .border(0.6.dp, SignalAmber.copy(alpha = 0.5f))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = SignalAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Built-in Gemini requires Firebase AI Logic (declined). Responses below are clearly labeled samples. Tap to configure a custom API or Local Engine.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SignalAmber,
                    )
                }
            }

            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "YES, MASTER. HOW MAY I ASSIST YOU?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RadiantGold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Transmit a command below, use the microphone, or type `help` for offline deterministic directives.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWarmSilver,
                    )
                    Spacer(Modifier.height(14.dp))
                    SacredActionButton(
                        label = "Configure AI Provider",
                        onClick = onOpenSettings,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        MessageBubble(
                            message = msg,
                            onSpeak = { onSpeak(msg.content) },
                            onCopy = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Raphael", msg.content))
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: MessageEntity,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
) {
    val isUser = message.role == "user"
    val borderColor = when {
        message.isError -> CrimsonWard.copy(alpha = 0.7f)
        message.isPlaceholder -> SignalAmber.copy(alpha = 0.7f)
        isUser -> SovereignGold.copy(alpha = 0.45f)
        else -> RadiantGold.copy(alpha = 0.6f)
    }
    val bgColor = when {
        message.isError -> CrimsonWard.copy(alpha = 0.10f)
        message.isPlaceholder -> SignalAmber.copy(alpha = 0.08f)
        isUser -> CosmicGreenElevated.copy(alpha = 0.72f)
        else -> CosmicGreenGlass
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .background(bgColor, RoundedCornerShape(2.dp))
                .border(0.8.dp, borderColor, RoundedCornerShape(2.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isUser) {
                        "MASTER"
                    } else {
                        "RAPHAEL" + if (message.sourceLabel.isNotBlank()) " • ${message.sourceLabel}" else ""
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        message.isError -> CrimsonWard
                        message.isPlaceholder -> SignalAmber
                        isUser -> SovereignGold
                        else -> ArcaneEmerald
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatShortTime(message.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedMoss,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = TextIvory,
            )
            if (!isUser) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(onClick = onSpeak) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Read aloud",
                            tint = SovereignGold,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy response",
                            tint = SovereignGold,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun formatShortTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
