package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.voice.VoiceState
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CosmicGreenElevated
import com.example.ui.theme.CosmicGreenGlass
import com.example.ui.theme.CrimsonWard
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss

@Composable
fun RaphaelCommandBar(
    draft: String,
    isProcessing: Boolean,
    voiceState: VoiceState,
    partialTranscript: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    onStopSpeaking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(2.dp)
    val voiceStatus = when (voiceState) {
        VoiceState.Idle -> null
        VoiceState.Listening -> "LISTENING…" to ArcaneEmerald
        VoiceState.Processing -> "TRANSCRIBING…" to SovereignGold
        VoiceState.Speaking -> "SPEAKING" to ArcaneEmerald
        is VoiceState.Error -> voiceState.message to CrimsonWard
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .background(CosmicGreenGlass, shape)
            .border(0.9.dp, HairlineGold, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        if (voiceStatus != null || partialTranscript.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (voiceStatus != null) {
                    StatusDot(color = voiceStatus.second, label = voiceStatus.first)
                }
                if (partialTranscript.isNotBlank()) {
                    Text(
                        text = "\"$partialTranscript\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = RadiantGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onMicClick,
                modifier = Modifier.testTag("mic_button"),
            ) {
                val isListening = voiceState is VoiceState.Listening
                Icon(
                    imageVector = when {
                        isListening -> Icons.Rounded.Stop
                        voiceState is VoiceState.Speaking -> Icons.Rounded.GraphicEq
                        else -> Icons.Rounded.Mic
                    },
                    contentDescription = "Voice input",
                    tint = if (isListening) ArcaneEmerald else SovereignGold,
                    modifier = Modifier.size(22.dp),
                )
            }

            if (voiceState is VoiceState.Speaking) {
                IconButton(
                    onClick = onStopSpeaking,
                    modifier = Modifier.testTag("stop_tts_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeOff,
                        contentDescription = "Stop speech output",
                        tint = RadiantGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .background(CosmicGreenElevated.copy(alpha = 0.45f), shape)
                    .border(0.6.dp, SovereignGold.copy(alpha = 0.35f), shape)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (draft.isEmpty()) {
                    Text(
                        text = "Transmit command to Raphael… (or type `help`)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedMoss,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextIvory),
                    cursorBrush = SolidColor(RadiantGold),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_input"),
                )
            }

            Spacer(Modifier.width(4.dp))

            IconButton(
                onClick = onSend,
                enabled = !isProcessing && draft.isNotBlank(),
                modifier = Modifier.testTag("send_command_button"),
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = RadiantGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send command",
                        tint = if (draft.isNotBlank()) RadiantGold else TextMutedMoss,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
