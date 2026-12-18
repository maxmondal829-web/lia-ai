package com.Lia.assistant.ui.navigation

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.Lia.assistant.ui.theme.LocalNovaColors
import com.Lia.assistant.ui.theme.depthSurface
import com.Lia.assistant.voice.NovaOrbState
import com.Lia.assistant.voice.VoiceSessionManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiaBottomNavigation(
    navController: NavController,
    currentRoute: String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalNovaColors.current
    val navShape = RoundedCornerShape(28.dp)
    val orbState by VoiceSessionManager.state.collectAsState()
    val amplitude by VoiceSessionManager.amplitude.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "nav_orb_live")
    val orbRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nav_orb_angle"
    )
    val hueShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nav_hue_shift"
    )

    val isActive = orbState == NovaOrbState.LISTENING ||
        orbState == NovaOrbState.SPEAKING ||
        orbState == NovaOrbState.THINKING

    val swirlColors = if (isActive) {
        val speedFactor = if (orbState == NovaOrbState.SPEAKING) 1.5f else 1.0f
        listOf(
            Color.hsv((hueShift * speedFactor) % 360f, 0.85f, 1f),
            Color.hsv(((hueShift * speedFactor) + 72f) % 360f, 0.85f, 1f),
            Color.hsv(((hueShift * speedFactor) + 144f) % 360f, 0.85f, 1f),
            Color.hsv(((hueShift * speedFactor) + 216f) % 360f, 0.85f, 1f),
            Color.hsv(((hueShift * speedFactor) + 288f) % 360f, 0.85f, 1f),
            Color.hsv((hueShift * speedFactor) % 360f, 0.85f, 1f)
        )
    } else {
        listOf(
            Color(0xFF38BDF8),
            Color(0xFFC084FC),
            Color(0xFF2DD4BF),
            Color(0xFFF472B6),
            Color(0xFF38BDF8)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .depthSurface(shape = navShape, elevation = 6.dp)
                .clip(navShape)
                .background(colors.surfaceGlass)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = currentRoute == "home",
                onClick = { navController.navigate("home") { launchSingleTop = true } }
            )

            NavItem(
                icon = Icons.Default.Chat,
                label = "Chat",
                isSelected = currentRoute == "chat",
                onClick = { navController.navigate("chat") { launchSingleTop = true } }
            )

            Box(modifier = Modifier.size(54.dp))

            NavItem(
                icon = Icons.Default.History,
                label = "History",
                isSelected = currentRoute == "history",
                onClick = { navController.navigate("history") { launchSingleTop = true } }
            )

            NavItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = currentRoute == "settings",
                onClick = { navController.navigate("settings") { launchSingleTop = true } }
            )
        }

        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(62.dp)
                .clip(CircleShape)
                .clickable { navController.navigate("voice") },
            contentAlignment = Alignment.Center
        ) {
            val scale = when (orbState) {
                NovaOrbState.SPEAKING -> 1.05f + amplitude * 0.25f
                NovaOrbState.LISTENING -> 1.04f + amplitude * 0.18f
                else -> 1f
            }
            val spinSpeed = if (isActive) orbRotation * 1.8f else orbRotation
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawMiniPlasmaSwirlOrb(
                    rotation = spinSpeed,
                    scale = scale,
                    swirlColors = swirlColors
                )
            }
        }
    }
}

private fun DrawScope.drawMiniPlasmaSwirlOrb(
    rotation: Float,
    scale: Float,
    swirlColors: List<Color>
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = (size.minDimension / 2f) * 0.82f * scale

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                swirlColors[0].copy(alpha = 0.58f),
                swirlColors[1].copy(alpha = 0.28f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 1.24f
        ),
        radius = baseRadius * 1.24f,
        center = center
    )

    rotate(degrees = rotation, pivot = center) {
        drawCircle(
            brush = Brush.sweepGradient(
                colors = swirlColors.map { it.copy(alpha = 0.86f) },
                center = center
            ),
            radius = baseRadius * 0.88f,
            center = center
        )
    }

    rotate(degrees = rotation * 1.35f, pivot = center) {
        for (i in 0 until 6) {
            val armAngle = (i * 60f) * (PI / 180f)
            val armColor = swirlColors[i % swirlColors.size]
            val path = Path().apply {
                moveTo(center.x, center.y)
                val cp1x = center.x + cos(armAngle + 0.55).toFloat() * (baseRadius * 0.48f)
                val cp1y = center.y + sin(armAngle + 0.55).toFloat() * (baseRadius * 0.48f)
                val endX = center.x + cos(armAngle + 1.35).toFloat() * (baseRadius * 0.84f)
                val endY = center.y + sin(armAngle + 1.35).toFloat() * (baseRadius * 0.84f)
                quadraticTo(cp1x, cp1y, endX, endY)
            }
            drawPath(
                path = path,
                color = armColor.copy(alpha = 0.90f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.65f),
                style = Stroke(width = 1.6f, cap = StrokeCap.Round)
            )
        }
    }

    rotate(degrees = -rotation * 1.8f, pivot = center) {
        for (i in 0 until 4) {
            drawArc(
                color = Color.White.copy(alpha = 0.55f),
                startAngle = i * 90f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius * 0.56f, center.y - baseRadius * 0.56f),
                size = Size(baseRadius * 1.12f, baseRadius * 1.12f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                swirlColors[0].copy(alpha = 0.72f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 0.44f
        ),
        radius = baseRadius * 0.44f,
        center = center
    )

    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.75f),
                swirlColors[0].copy(alpha = 0.35f),
                swirlColors[1].copy(alpha = 0.65f)
            )
        ),
        radius = baseRadius * 0.88f,
        center = center,
        style = Stroke(width = 1.8f)
    )
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalNovaColors.current
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
                        imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) colors.accent else colors.textSecondary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (isSelected) colors.accent else colors.textSecondary
        )
    }
}
