package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.preferences.AiProviderMode
import com.example.ui.components.CoreActivityState
import com.example.ui.components.RaphaelCoreCanvas
import com.example.ui.components.SacredActionButton
import com.example.ui.components.StatusDot
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CosmicGreenGlass
import com.example.ui.theme.CrimsonWard
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedMoss

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    coreState: CoreActivityState,
    statusLine: String,
    providerMode: AiProviderMode,
    reduceAnimations: Boolean,
    onQuickCommand: (String) -> Unit,
    onOpenSkills: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stateColor = when (coreState) {
        CoreActivityState.IDLE -> SovereignGold
        CoreActivityState.LISTENING, CoreActivityState.SPEAKING -> ArcaneEmerald
        CoreActivityState.THINKING, CoreActivityState.EXECUTING -> RadiantGold
        CoreActivityState.ERROR -> CrimsonWard
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        // Massive Central Golden Geometric Magic Circle
        RaphaelCoreCanvas(
            state = coreState,
            reduceAnimations = reduceAnimations,
            ambientAlpha = 1f,
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
        )

        // Top sacred identity header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                HorizontalDivider(
                    modifier = Modifier.width(34.dp),
                    thickness = 0.8.dp,
                    color = HairlineGold,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "RAPHAEL",
                    style = MaterialTheme.typography.displayMedium,
                    color = RadiantGold,
                )
                Spacer(Modifier.width(10.dp))
                HorizontalDivider(
                    modifier = Modifier.width(34.dp),
                    thickness = 0.8.dp,
                    color = HairlineGold,
                )
            }
            Text(
                text = "LORD OF WISDOM",
                style = MaterialTheme.typography.labelLarge,
                color = SovereignGold.copy(alpha = 0.88f),
            )
        }

        // Bottom Greeting Banner + Quick Directives
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Core Activity Telemetry Strip
            Row(
                modifier = Modifier
                    .background(CosmicGreenGlass, RoundedCornerShape(2.dp))
                    .border(0.7.dp, stateColor.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .animateContentSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatusDot(color = stateColor, label = coreState.name)
                Text(
                    text = "|",
                    style = MaterialTheme.typography.labelSmall,
                    color = HairlineGold,
                )
                Text(
                    text = statusLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextIvory.copy(alpha = 0.9f),
                )
            }

            Text(
                text = "\"Yes, Master. How may I assist you?\"",
                style = MaterialTheme.typography.headlineSmall,
                color = TextIvory,
                textAlign = TextAlign.Center,
            )

            if (providerMode == AiProviderMode.BUILT_IN_FIREBASE) {
                Text(
                    text = "Firebase setup declined — built-in Gemini returns labeled sample responses.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SignalAmber,
                    textAlign = TextAlign.Center,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SacredActionButton(
                    label = "System Status",
                    icon = Icons.Rounded.Radar,
                    onClick = { onQuickCommand("status") },
                    modifier = Modifier.testTag("quick_status_button"),
                )
                SacredActionButton(
                    label = "Recall Memory",
                    icon = Icons.Rounded.Memory,
                    onClick = { onQuickCommand("recall memory") },
                    modifier = Modifier.testTag("quick_memory_button"),
                )
                SacredActionButton(
                    label = "Task Planner",
                    icon = Icons.Rounded.TaskAlt,
                    onClick = onOpenSkills,
                    modifier = Modifier.testTag("quick_skills_button"),
                )
                SacredActionButton(
                    label = "Command Index",
                    icon = Icons.Rounded.Code,
                    onClick = { onQuickCommand("help") },
                    modifier = Modifier.testTag("quick_help_button"),
                )
            }

            Text(
                text = "ENGINE: ${providerMode.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedMoss,
            )
        }
    }
}
