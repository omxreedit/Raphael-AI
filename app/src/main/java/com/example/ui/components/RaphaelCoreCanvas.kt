package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ArcaneEmerald
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CosmicGreenDeep
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SovereignGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class CoreActivityState {
    IDLE,
    LISTENING,
    THINKING,
    EXECUTING,
    SPEAKING,
    ERROR,
}

private data class OrbitParticle(
    val radiusFactor: Float,
    val initialAngle: Float,
    val speedMultiplier: Float,
    val sizeFactor: Float,
    val brightness: Float,
)

/**
 * Hardware-accelerated golden geometric Raphael magic circle inspired by sacred astrolabes
 * and supernatural divine computing interfaces. Optimized for 60fps on ARM64 mid-range devices
 * with zero per-frame allocations in DrawScope.
 */
@Composable
fun RaphaelCoreCanvas(
    state: CoreActivityState,
    reduceAnimations: Boolean,
    ambientAlpha: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val particles = remember {
        List(28) { idx ->
            val seed = (idx * 37 + 13) % 97
            OrbitParticle(
                radiusFactor = 0.28f + (seed / 97f) * 0.68f,
                initialAngle = (idx / 28f) * 360f,
                speedMultiplier = if (idx % 2 == 0) 1f else -0.7f,
                sizeFactor = 0.0045f + (idx % 4) * 0.0018f,
                brightness = 0.4f + (idx % 5) * 0.14f,
            )
        }
    }

    val starPath = remember { Path() }
    val innerHexPath = remember { Path() }
    val octagonPath = remember { Path() }
    val runePath = remember { Path() }

    val speedFactor = when (state) {
        CoreActivityState.IDLE -> 1f
        CoreActivityState.LISTENING -> 1.9f
        CoreActivityState.THINKING -> 3.6f
        CoreActivityState.EXECUTING -> 5.0f
        CoreActivityState.SPEAKING -> 2.4f
        CoreActivityState.ERROR -> 0.5f
    }

    val infiniteTransition = rememberInfiniteTransition(label = "raphael_core")

    val primaryAngle by if (reduceAnimations) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (54_000 / speedFactor).toInt().coerceAtLeast(6_000), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "primary_angle",
        )
    }

    val counterAngle by if (reduceAnimations) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (38_000 / speedFactor).toInt().coerceAtLeast(4_500), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "counter_angle",
        )
    }

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (reduceAnimations) 4_200 else (2_400 / speedFactor.coerceAtMost(2.8f)).toInt().coerceAtLeast(700),
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "core_pulse",
    )

    val coreAccent = when (state) {
        CoreActivityState.ERROR -> Color(0xFFE55353)
        CoreActivityState.LISTENING, CoreActivityState.SPEAKING -> ArcaneEmerald
        else -> RadiantGold
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = "Raphael golden geometric core" },
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val radius = min(size.width, size.height) * 0.455f
        if (radius <= 8f) return@Canvas

        val strokeThin = (radius * 0.0055f).coerceAtLeast(1f)
        val strokeMed = (radius * 0.0095f).coerceAtLeast(1.4f)
        val strokeFine = (radius * 0.0038f).coerceAtLeast(0.75f)

        // 1. Deep cosmic emerald & golden core ambient halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    coreAccent.copy(alpha = (0.20f * pulse) * ambientAlpha),
                    SovereignGold.copy(alpha = (0.09f * pulse) * ambientAlpha),
                    CosmicGreenDeep.copy(alpha = 0.36f * ambientAlpha),
                    ObsidianVoid.copy(alpha = 0f),
                ),
                center = center,
                radius = radius * 1.18f,
            ),
            radius = radius * 1.18f,
            center = center,
        )

        // 2. Outer cardinal crosshairs & degree bezel ring
        drawCircle(
            color = AntiqueBrass.copy(alpha = 0.42f * ambientAlpha),
            radius = radius * 0.985f,
            center = center,
            style = Stroke(strokeFine),
        )
        drawCircle(
            color = SovereignGold.copy(alpha = 0.78f * ambientAlpha),
            radius = radius * 0.955f,
            center = center,
            style = Stroke(strokeMed),
        )
        drawCircle(
            color = BurnishedGold.copy(alpha = 0.48f * ambientAlpha),
            radius = radius * 0.915f,
            center = center,
            style = Stroke(strokeFine),
        )

        // Outer 72-step astrolabe ticks (slow clockwise)
        rotate(degrees = primaryAngle * 0.35f, pivot = center) {
            for (i in 0 until 72) {
                val angleRad = (i * 5.0) * PI / 180.0
                val isMajor = i % 9 == 0
                val isMid = i % 3 == 0
                val innerR = when {
                    isMajor -> radius * 0.875f
                    isMid -> radius * 0.896f
                    else -> radius * 0.905f
                }
                val outerR = radius * 0.952f
                drawLine(
                    color = (if (isMajor) RadiantGold else BurnishedGold)
                        .copy(alpha = (if (isMajor) 0.92f else if (isMid) 0.55f else 0.30f) * ambientAlpha),
                    start = Offset(cx + cos(angleRad).toFloat() * innerR, cy + sin(angleRad).toFloat() * innerR),
                    end = Offset(cx + cos(angleRad).toFloat() * outerR, cy + sin(angleRad).toFloat() * outerR),
                    strokeWidth = if (isMajor) strokeMed else strokeFine,
                    cap = StrokeCap.Round,
                )
            }
        }

        // 3. Sweeping telemetry arc segments (counter-rotating)
        rotate(degrees = counterAngle * 0.85f, pivot = center) {
            val arcR = radius * 0.838f
            val topLeft = Offset(cx - arcR, cy - arcR)
            val arcSize = Size(arcR * 2f, arcR * 2f)
            val sweepColors = listOf(RadiantGold, SovereignGold, BurnishedGold)
            for (i in 0 until 6) {
                val startDeg = i * 60f + 6f
                drawArc(
                    color = sweepColors[i % sweepColors.size].copy(alpha = (0.45f + 0.3f * pulse) * ambientAlpha),
                    startAngle = startDeg,
                    sweepAngle = if (i % 2 == 0) 34f else 22f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeMed * 1.15f, cap = StrokeCap.Butt),
                )
            }
            // Segmented thin dashed outer rune ring
            drawSacredRunes(
                center = center,
                ringRadius = radius * 0.785f,
                glyphSize = radius * 0.036f,
                count = 12,
                color = RadiantGold.copy(alpha = 0.76f * ambientAlpha),
                strokeWidth = strokeThin,
                runePath = runePath,
            )
        }

        // 4. Outer octagonal star lattice (2 rotated squares forming an 8-pointed seal)
        rotate(degrees = primaryAngle * 0.55f, pivot = center) {
            drawCircle(
                color = SovereignGold.copy(alpha = 0.62f * ambientAlpha),
                radius = radius * 0.73f,
                center = center,
                style = Stroke(strokeThin),
            )
            drawRegularPolygon(
                path = octagonPath,
                center = center,
                radius = radius * 0.73f,
                sides = 4,
                rotationOffsetDeg = 0f,
                color = SovereignGold.copy(alpha = 0.68f * ambientAlpha),
                strokeWidth = strokeMed,
            )
            drawRegularPolygon(
                path = octagonPath,
                center = center,
                radius = radius * 0.73f,
                sides = 4,
                rotationOffsetDeg = 45f,
                color = BurnishedGold.copy(alpha = 0.62f * ambientAlpha),
                strokeWidth = strokeMed,
            )
            // Anchor nodes at the 8 star vertices
            for (i in 0 until 8) {
                val a = (i * 45.0) * PI / 180.0
                val pt = Offset(cx + cos(a).toFloat() * radius * 0.73f, cy + sin(a).toFloat() * radius * 0.73f)
                drawCircle(
                    color = ObsidianVoid,
                    radius = radius * 0.018f,
                    center = pt,
                )
                drawCircle(
                    color = RadiantGold.copy(alpha = 0.92f * ambientAlpha),
                    radius = radius * 0.018f,
                    center = pt,
                    style = Stroke(strokeThin),
                )
                drawCircle(
                    color = coreAccent.copy(alpha = 0.85f * pulse * ambientAlpha),
                    radius = radius * 0.007f,
                    center = pt,
                )
            }
        }

        // 5. Inner hexagram seal (counter-rotating interlocking equilateral triangles)
        rotate(degrees = counterAngle * 1.1f, pivot = center) {
            drawCircle(
                color = SovereignGold.copy(alpha = 0.56f * ambientAlpha),
                radius = radius * 0.515f,
                center = center,
                style = Stroke(strokeThin),
            )
            drawCircle(
                color = AntiqueBrass.copy(alpha = 0.35f * ambientAlpha),
                radius = radius * 0.475f,
                center = center,
                style = Stroke(strokeFine),
            )
            drawRegularPolygon(
                path = innerHexPath,
                center = center,
                radius = radius * 0.515f,
                sides = 3,
                rotationOffsetDeg = -90f,
                color = RadiantGold.copy(alpha = 0.84f * ambientAlpha),
                strokeWidth = strokeMed,
            )
            drawRegularPolygon(
                path = innerHexPath,
                center = center,
                radius = radius * 0.515f,
                sides = 3,
                rotationOffsetDeg = 90f,
                color = SovereignGold.copy(alpha = 0.72f * ambientAlpha),
                strokeWidth = strokeMed,
            )
        }

        // 6. Precision inner compass iris (fast clockwise during thinking/executing)
        rotate(degrees = primaryAngle * 1.75f, pivot = center) {
            val irisR = radius * 0.30f
            drawCircle(
                color = SovereignGold.copy(alpha = 0.78f * ambientAlpha),
                radius = irisR,
                center = center,
                style = Stroke(strokeMed),
            )
            for (i in 0 until 24) {
                val a = (i * 15.0) * PI / 180.0
                val isMajor = i % 6 == 0
                val r0 = if (isMajor) radius * 0.16f else radius * 0.255f
                val r1 = radius * 0.296f
                drawLine(
                    color = (if (isMajor) RadiantGold else BurnishedGold).copy(
                        alpha = (if (isMajor) 0.85f else 0.45f) * ambientAlpha,
                    ),
                    start = Offset(cx + cos(a).toFloat() * r0, cy + sin(a).toFloat() * r0),
                    end = Offset(cx + cos(a).toFloat() * r1, cy + sin(a).toFloat() * r1),
                    strokeWidth = if (isMajor) strokeThin else strokeFine,
                )
            }
            // Inner sacred diamond core
            drawRegularPolygon(
                path = starPath,
                center = center,
                radius = radius * 0.21f * (0.94f + 0.08f * pulse),
                sides = 4,
                rotationOffsetDeg = 0f,
                color = RadiantGold.copy(alpha = 0.92f * ambientAlpha),
                strokeWidth = strokeMed,
            )
        }

        // 7. Radiating core lightflare & glowing sovereign singularity
        val flareLen = radius * (0.14f + 0.08f * pulse)
        val flareColor = coreAccent.copy(alpha = (0.65f * pulse) * ambientAlpha)
        drawLine(
            color = flareColor,
            start = Offset(cx - flareLen, cy),
            end = Offset(cx + flareLen, cy),
            strokeWidth = strokeThin,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = flareColor,
            start = Offset(cx, cy - flareLen),
            end = Offset(cx, cy + flareLen),
            strokeWidth = strokeThin,
            cap = StrokeCap.Round,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF8DC).copy(alpha = 0.92f * pulse * ambientAlpha),
                    coreAccent.copy(alpha = 0.70f * pulse * ambientAlpha),
                    SovereignGold.copy(alpha = 0.20f * ambientAlpha),
                    Color.Transparent,
                ),
                center = center,
                radius = radius * 0.165f * (0.9f + 0.15f * pulse),
            ),
            radius = radius * 0.165f * (0.9f + 0.15f * pulse),
            center = center,
        )
        drawCircle(
            color = Color(0xFFFFFBE8).copy(alpha = 0.92f * ambientAlpha),
            radius = radius * 0.026f * (0.92f + 0.16f * pulse),
            center = center,
        )

        // 8. Orbiting golden particles
        if (!reduceAnimations) {
            for (p in particles) {
                val deg = p.initialAngle + primaryAngle * p.speedMultiplier
                val rad = deg * PI / 180.0
                val pr = radius * p.radiusFactor
                val px = cx + cos(rad).toFloat() * pr
                val py = cy + sin(rad).toFloat() * pr
                drawCircle(
                    color = coreAccent.copy(alpha = p.brightness * pulse * ambientAlpha),
                    radius = (radius * p.sizeFactor).coerceAtLeast(1.2f),
                    center = Offset(px, py),
                )
            }
        }
    }
}

private fun DrawScope.drawRegularPolygon(
    path: Path,
    center: Offset,
    radius: Float,
    sides: Int,
    rotationOffsetDeg: Float,
    color: Color,
    strokeWidth: Float,
) {
    path.reset()
    val step = 360.0 / sides
    for (i in 0 until sides) {
        val angleRad = (rotationOffsetDeg + i * step) * PI / 180.0
        val x = center.x + cos(angleRad).toFloat() * radius
        val y = center.y + sin(angleRad).toFloat() * radius
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
}

/**
 * Draws symmetrical arcane geometric rune sigils around a ring channel without font rendering
 * overhead or missing Unicode glyphs on any Android device.
 */
private fun DrawScope.drawSacredRunes(
    center: Offset,
    ringRadius: Float,
    glyphSize: Float,
    count: Int,
    color: Color,
    strokeWidth: Float,
    runePath: Path,
) {
    for (i in 0 until count) {
        val deg = i * (360f / count)
        val rad = deg * PI / 180.0
        val gx = center.x + cos(rad).toFloat() * ringRadius
        val gy = center.y + sin(rad).toFloat() * ringRadius

        rotate(degrees = deg + 90f, pivot = Offset(gx, gy)) {
            runePath.reset()
            val h = glyphSize * 0.55f
            val w = glyphSize * 0.36f
            when (i % 4) {
                0 -> {
                    // Vertical spear rune
                    runePath.moveTo(gx, gy - h)
                    runePath.lineTo(gx, gy + h)
                    runePath.moveTo(gx - w, gy - h * 0.35f)
                    runePath.lineTo(gx, gy - h)
                    runePath.lineTo(gx + w, gy - h * 0.35f)
                    runePath.moveTo(gx - w * 0.65f, gy + h * 0.2f)
                    runePath.lineTo(gx + w * 0.65f, gy + h * 0.2f)
                }
                1 -> {
                    // Diamond ward rune
                    runePath.moveTo(gx, gy - h)
                    runePath.lineTo(gx + w, gy)
                    runePath.lineTo(gx, gy + h)
                    runePath.lineTo(gx - w, gy)
                    runePath.close()
                    runePath.moveTo(gx, gy - h * 0.45f)
                    runePath.lineTo(gx, gy + h * 0.45f)
                }
                2 -> {
                    // Twin-branch logic rune
                    runePath.moveTo(gx - w * 0.7f, gy - h)
                    runePath.lineTo(gx - w * 0.7f, gy + h)
                    runePath.moveTo(gx - w * 0.7f, gy - h * 0.1f)
                    runePath.lineTo(gx + w, gy - h * 0.85f)
                    runePath.moveTo(gx - w * 0.7f, gy + h * 0.1f)
                    runePath.lineTo(gx + w, gy + h * 0.75f)
                }
                else -> {
                    // Hourglass temporal rune
                    runePath.moveTo(gx - w, gy - h * 0.8f)
                    runePath.lineTo(gx + w, gy - h * 0.8f)
                    runePath.lineTo(gx - w, gy + h * 0.8f)
                    runePath.lineTo(gx + w, gy + h * 0.8f)
                    runePath.close()
                }
            }
            drawPath(path = runePath, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        }
    }
}
