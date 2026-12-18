package com.Lia.assistant.ui.fx

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Lia.assistant.ui.theme.LocalNovaReducedMotion
import com.Lia.assistant.voice.NovaOrbState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiaOrb3D(
    state: NovaOrbState = NovaOrbState.IDLE,
    amplitude: Float = 0f,
    size: Dp = 200.dp,
        style: Any? = null,
    assistantName: String = "Lia",
    
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalNovaReducedMotion.current
    val infiniteTransition = rememberInfiniteTransition(label = "startup_plasma_orb")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (reducedMotion) 14000 else 5200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val isActive = state == NovaOrbState.LISTENING ||
        state == NovaOrbState.SPEAKING ||
        state == NovaOrbState.THINKING

    val swirlColors = if (isActive) {
        val speed = if (state == NovaOrbState.SPEAKING) 2.2f else 1.2f
        val shift = (rotation * speed) % 360f
        listOf(
            Color.hsv(shift, 0.88f, 1f),
            Color.hsv((shift + 72f) % 360f, 0.88f, 1f),
            Color.hsv((shift + 144f) % 360f, 0.88f, 1f),
            Color.hsv((shift + 216f) % 360f, 0.88f, 1f),
            Color.hsv((shift + 288f) % 360f, 0.88f, 1f),
            Color.hsv(shift, 0.88f, 1f)
        )
    } else {
        listOf(
            Color(0xFF38BDF8),
            Color(0xFFC084FC),
            Color(0xFF2DD4BF),
            Color(0xFFF472B6),
            Color(0xFF818CF8),
            Color(0xFF38BDF8)
        )
    }

    val activeScale = when (state) {
        NovaOrbState.SPEAKING -> 1.05f + amplitude * 0.26f
        NovaOrbState.LISTENING -> 1.03f + amplitude * 0.18f
        else -> pulse
    }
    val spinDegrees = if (isActive) rotation * 1.85f else rotation

    Canvas(modifier = modifier.size(size)) {
        drawStartupNebulaOrb(
            rotation = spinDegrees,
            scale = activeScale,
            swirlColors = swirlColors
        )
    }
}

private fun DrawScope.drawStartupNebulaOrb(
    rotation: Float,
    scale: Float,
    swirlColors: List<Color>
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = (size.minDimension / 2f) * 0.78f * scale

    // 1. Soft Outer Nebula Glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                swirlColors[0].copy(alpha = 0.55f),
                swirlColors[1].copy(alpha = 0.28f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 1.28f
        ),
        radius = baseRadius * 1.28f,
        center = center
    )

    // 2. Deep Dark Glass Sphere Base
    drawCircle(
        color = Color(0xFF070B19),
        radius = baseRadius * 0.90f,
        center = center
    )

    // 3. Soft Layered Nebula Clouds
    rotate(degrees = rotation, pivot = center) {
        for (i in 0 until 5) {
            val angleRad = (i * 72f) * (PI / 180f)
            val blobOffset = Offset(
                x = center.x + cos(angleRad).toFloat() * (baseRadius * 0.28f),
                y = center.y + sin(angleRad).toFloat() * (baseRadius * 0.28f)
            )
            val blobColor = swirlColors[i % swirlColors.size]
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        blobColor.copy(alpha = 0.68f),
                        blobColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = blobOffset,
                    radius = baseRadius * 0.65f
                ),
                radius = baseRadius * 0.65f,
                center = blobOffset
            )
        }
    }

    // 4. Delicate Silky Energy Filaments
    rotate(degrees = rotation * 1.4f, pivot = center) {
        for (i in 0 until 8) {
            val startAngle = (i * 45f) * (PI / 180f)
            val filamentColor = swirlColors[i % swirlColors.size]
            val path = Path().apply {
                moveTo(
                    center.x + cos(startAngle).toFloat() * (baseRadius * 0.12f),
                    center.y + sin(startAngle).toFloat() * (baseRadius * 0.12f)
                )
                val cp1x = center.x + cos(startAngle + 0.85).toFloat() * (baseRadius * 0.55f)
                val cp1y = center.y + sin(startAngle + 0.85).toFloat() * (baseRadius * 0.55f)
                val cp2x = center.x + cos(startAngle + 1.65).toFloat() * (baseRadius * 0.78f)
                val cp2y = center.y + sin(startAngle + 1.65).toFloat() * (baseRadius * 0.78f)
                val endX = center.x + cos(startAngle + 2.25).toFloat() * (baseRadius * 0.86f)
                val endY = center.y + sin(startAngle + 2.25).toFloat() * (baseRadius * 0.86f)
                cubicTo(cp1x, cp1y, cp2x, cp2y, endX, endY)
            }
            drawPath(
                path = path,
                color = filamentColor.copy(alpha = 0.55f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.82f),
                style = Stroke(width = 1.4f, cap = StrokeCap.Round)
            )
        }
    }

    // 5. Counter-Rotating Inner Silk Rings
    rotate(degrees = -rotation * 1.7f, pivot = center) {
        for (i in 0 until 5) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.75f),
                        swirlColors[i % swirlColors.size],
                        Color.Transparent
                    )
                ),
                startAngle = i * 72f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius * 0.64f, center.y - baseRadius * 0.64f),
                size = Size(baseRadius * 1.28f, baseRadius * 1.28f),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }
    }

    // 6. Luminous Soft White-Cyan Center Core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                swirlColors[0].copy(alpha = 0.55f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 0.36f
        ),
        radius = baseRadius * 0.36f,
        center = center
    )

    // 7. Glass Sphere Rim & Top Specular Reflection
    drawCircle(
        brush = Brush.sweepGradient(
            colors = swirlColors.map { it.copy(alpha = 0.85f) },
            center = center
        ),
        radius = baseRadius * 0.90f,
        center = center,
        style = Stroke(width = 2.4f)
    )
    drawArc(
        color = Color.White.copy(alpha = 0.65f),
        startAngle = 215f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(center.x - baseRadius * 0.82f, center.y - baseRadius * 0.82f),
        size = Size(baseRadius * 1.64f, baseRadius * 1.64f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round)
    )
}
