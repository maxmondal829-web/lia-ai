package com.Lia.assistant.ui.fx

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Lia.assistant.ui.theme.LocalNovaReducedMotion
import com.Lia.assistant.voice.NovaOrbState
import kotlin.math.sin

enum class LiaAvatarMode(val label: String, val hairMain: Color, val hairHighlight: Color, val eyeColor: Color) {
    ANIME_SAKURA("Sakura Girl", Color(0xFFFF6FAE), Color(0xFFFFB5D8), Color(0xFF8B5CF6)),
    ANIME_CYBER("Cyber Girl", Color(0xFF3FE0D0), Color(0xFFA5F3FC), Color(0xFF2563EB)),
    ANIME_GOLD("Golden Girl", Color(0xFFFFB547), Color(0xFFFDE68A), Color(0xFFDC2626)),
    ORB_ONLY("Classic 3D Orb", Color(0xFF8B5CF6), Color(0xFFFF6FAE), Color(0xFF3FE0D0))
}

@Composable
fun LiaOrb3D(
    state: NovaOrbState,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    amplitude: Float = 0f,
    style: NovaOrbStyle = NovaOrbStyle.NOVA,
    assistantName: String = "Lia"
) {
    // Mini icons (like top bar / bottom nav <= 64.dp) render pure Mini 3D Orb
    if (size <= 72.dp) {
        NovaOrb(
            state = state,
            modifier = modifier,
            size = size,
            amplitude = amplitude,
            style = style,
            assistantName = assistantName
        )
        return
    }

    var avatarMode by remember { mutableStateOf(LiaAvatarMode.ANIME_SAKURA) }
    val reducedMotion = LocalNovaReducedMotion.current

    val infinite = rememberInfiniteTransition(label = "animeAvatar")
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "breath"
    )
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "blink"
    )

    val floatY = if (reducedMotion) 0f else sin(breath) * 6f
    val isBlinking = blinkPhase > 0.94f

    Box(
        modifier = modifier
            .size(size)
            .clickable {
                // Tap avatar to cycle between 3D Anime Characters & Classic Orb
                val modes = LiaAvatarMode.entries
                avatarMode = modes[(avatarMode.ordinal + 1) % modes.size]
            },
        contentAlignment = Alignment.Center
    ) {
        if (avatarMode == LiaAvatarMode.ORB_ONLY) {
            NovaOrb(
                state = state,
                size = size,
                amplitude = amplitude,
                style = style,
                assistantName = assistantName
            )
        } else {
            // 3D Styled Anime Girl Character
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f + floatY
                val r = this.size.minDimension * 0.36f

                // Ambient Aura Glow
                val auraColor = when (state) {
                    NovaOrbState.SPEAKING -> Color(0xFFFF6FAE)
                    NovaOrbState.LISTENING -> Color(0xFF3FE0D0)
                    else -> avatarMode.hairMain
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(auraColor.copy(alpha = 0.35f + amplitude * 0.25f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r * 1.45f
                    ),
                    radius = r * 1.45f,
                    center = Offset(cx, cy)
                )

                // Back Hair (3D Shaded Gradient)
                drawCircle(
                    brush = Brush.verticalGradient(
                        listOf(avatarMode.hairHighlight, avatarMode.hairMain, Color(0xFF1E1B4B)),
                        startY = cy - r * 1.15f,
                        endY = cy + r * 1.25f
                    ),
                    radius = r * 1.05f,
                    center = Offset(cx, cy - r * 0.05f)
                )

                // 3D Soft Shaded Anime Face
                drawRoundRect(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFFF1E6), Color(0xFFFED7AA)),
                        center = Offset(cx - r * 0.15f, cy - r * 0.1f),
                        radius = r * 0.95f
                    ),
                    topLeft = Offset(cx - r * 0.68f, cy - r * 0.55f),
                    size = Size(r * 1.36f, r * 1.25f),
                    cornerRadius = CornerRadius(r * 0.65f, r * 0.65f)
                )

                // Front Hair Bangs
                val bangs = Path().apply {
                    moveTo(cx - r * 0.72f, cy - r * 0.15f)
                    quadraticBezierTo(cx - r * 0.35f, cy - r * 0.85f, cx, cy - r * 0.25f)
                    quadraticBezierTo(cx + r * 0.35f, cy - r * 0.85f, cx + r * 0.72f, cy - r * 0.15f)
                    quadraticBezierTo(cx, cy - r * 0.95f, cx - r * 0.72f, cy - r * 0.15f)
                    close()
                }
                drawPath(
                    path = bangs,
                    brush = Brush.linearGradient(listOf(avatarMode.hairHighlight, avatarMode.hairMain))
                )

                // Rosy Blush Cheeks
                drawCircle(Color(0x55FF6FAE), radius = r * 0.14f, center = Offset(cx - r * 0.38f, cy + r * 0.22f))
                drawCircle(Color(0x55FF6FAE), radius = r * 0.14f, center = Offset(cx + r * 0.38f, cy + r * 0.22f))

                // Expressive Anime Eyes
                val eyeOffsetX = r * 0.30f
                val eyeY = cy + r * 0.04f
                if (isBlinking) {
                    drawLine(Color(0xFF1E1B4B), Offset(cx - eyeOffsetX - r * 0.12f, eyeY), Offset(cx - eyeOffsetX + r * 0.12f, eyeY), strokeWidth = 4f)
                    drawLine(Color(0xFF1E1B4B), Offset(cx + eyeOffsetX - r * 0.12f, eyeY), Offset(cx + eyeOffsetX + r * 0.12f, eyeY), strokeWidth = 4f)
                } else {
                    for (side in listOf(-1f, 1f)) {
                        val ex = cx + side * eyeOffsetX
                        drawCircle(Color(0xFF1E1B4B), radius = r * 0.15f, center = Offset(ex, eyeY))
                        drawCircle(avatarMode.eyeColor, radius = r * 0.11f, center = Offset(ex, eyeY + r * 0.02f))
                        // Sparkle catchlight
                        drawCircle(Color.White, radius = r * 0.045f, center = Offset(ex - r * 0.04f, eyeY - r * 0.04f))
                    }
                }

                // Lip-sync Cute Mouth (moves with voice amplitude!)
                val mouthY = cy + r * 0.36f
                val mouthOpen = (amplitude * r * 0.28f).coerceIn(0f, r * 0.22f)
                if (state == NovaOrbState.SPEAKING && mouthOpen > 3f) {
                    drawRoundRect(
                        color = Color(0xFFE11D48),
                        topLeft = Offset(cx - r * 0.10f, mouthY - mouthOpen / 2f),
                        size = Size(r * 0.20f, mouthOpen + 4f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                } else {
                    drawArc(
                        color = Color(0xFFBE123C),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.12f, mouthY - r * 0.06f),
                        size = Size(r * 0.24f, r * 0.14f),
                        style = Stroke(width = 4f)
                    )
                }
            }

            // Mini 3D Orb floating at bottom-right corner
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                NovaOrb(
                    state = state,
                    size = (size * 0.28f).coerceAtLeast(42.dp),
                    amplitude = amplitude,
                    style = style,
                    assistantName = assistantName
                )
            }
        }
    }
}
