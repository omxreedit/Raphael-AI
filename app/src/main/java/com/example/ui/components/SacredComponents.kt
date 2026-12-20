package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.CosmicGreenDeep
import com.example.ui.theme.CosmicGreenElevated
import com.example.ui.theme.CosmicGreenGlass
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TextMutedMoss

/**
 * Pure black + deep cosmic green radial atmosphere with delicate corner telemetry grid accents.
 */
@Composable
fun CosmicBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CosmicGreenDeep,
                        Color(0xFF030A07),
                        ObsidianVoid,
                    ),
                    radius = 1500f,
                ),
            )
            .drawBehind {
                // Ultra-subtle golden framing corner brackets
                val bracketLen = 28f
                val pad = 12f
                val lineColor = SovereignGold.copy(alpha = 0.25f)
                // Top-left
                drawLine(lineColor, Offset(pad, pad), Offset(pad + bracketLen, pad), 1.5f)
                drawLine(lineColor, Offset(pad, pad), Offset(pad, pad + bracketLen), 1.5f)
                // Top-right
                drawLine(lineColor, Offset(size.width - pad, pad), Offset(size.width - pad - bracketLen, pad), 1.5f)
                drawLine(lineColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + bracketLen), 1.5f)
                // Bottom-left
                drawLine(lineColor, Offset(pad, size.height - pad), Offset(pad + bracketLen, size.height - pad), 1.5f)
                drawLine(lineColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - bracketLen), 1.5f)
                // Bottom-right
                drawLine(lineColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - bracketLen, size.height - pad), 1.5f)
                drawLine(lineColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - bracketLen), 1.5f)
            },
        content = content,
    )
}

/**
 * Architectural sharp-edged golden hairline frame used across panels and dialogs.
 */
@Composable
fun SacredPanel(
    modifier: Modifier = Modifier,
    title: String? = null,
    accentColor: Color = SovereignGold,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(2.dp)
    Column(
        modifier = modifier
            .background(CosmicGreenGlass, shape)
            .border(width = 0.85.dp, color = accentColor.copy(alpha = 0.45f), shape = shape)
            .drawBehind {
                // Crisp golden top corner tick accents
                val tick = 10f
                val c = RadiantGold.copy(alpha = 0.72f)
                drawLine(c, Offset(0f, 0f), Offset(tick, 0f), 2f)
                drawLine(c, Offset(0f, 0f), Offset(0f, tick), 2f)
                drawLine(c, Offset(size.width - tick, 0f), Offset(size.width, 0f), 2f)
                drawLine(c, Offset(size.width, 0f), Offset(size.width, tick), 2f)
            },
    ) {
        if (title != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(accentColor, shape = CircleShape),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = RadiantGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                trailing?.invoke()
            }
            HorizontalDivider(thickness = 0.6.dp, color = SubtleGoldBorder)
        }
        content()
    }
}

/**
 * Minimal golden-bordered action button enforcing >= 48.dp touch target height.
 */
@Composable
fun SacredActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    accent: Color = SovereignGold,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(2.dp)
    val bg = when {
        !enabled -> Color.Transparent
        selected -> accent.copy(alpha = 0.18f)
        else -> CosmicGreenElevated.copy(alpha = 0.55f)
    }
    val border = when {
        !enabled -> SubtleGoldBorder
        selected -> RadiantGold
        else -> accent.copy(alpha = 0.58f)
    }
    val fg = when {
        !enabled -> TextMutedMoss
        selected -> RadiantGold
        else -> accent
    }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(bg, shape)
            .border(0.85.dp, border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StatusDot(
    color: Color = ArcaneEmerald,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
                .border(1.dp, color.copy(alpha = 0.35f), CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
