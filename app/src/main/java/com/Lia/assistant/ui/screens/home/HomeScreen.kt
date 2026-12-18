package com.Lia.assistant.ui.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.Lia.assistant.R
import com.Lia.assistant.data.NovaAppState
import com.Lia.assistant.ui.components.AccessKeyBanner
import com.Lia.assistant.ui.theme.SerifFontFamily
import com.Lia.assistant.voice.NovaOrbState
import com.Lia.assistant.voice.VoiceSessionManager
import kotlin.math.PI
import kotlin.math.sin

private data class LiaCharacterVariant(
    val name: String,
    val imageRes: Int,
    val wavePrimary: Color,
    val waveSecondary: Color,
    val orbCore: Color,
    val orbRing: Color
)

private val LIA_VARIANTS = listOf(
    LiaCharacterVariant(
        name = "Golden Blonde Lia",
        imageRes = R.drawable.lia_1,
        wavePrimary = Color(0xFF0EA5E9),
        waveSecondary = Color(0xFF6366F1),
        orbCore = Color(0xFF38BDF8),
        orbRing = Color(0xFFA855F7)
    ),
    LiaCharacterVariant(
        name = "Silver White Lia",
        imageRes = R.drawable.lia_2,
        wavePrimary = Color(0xFF06B6D4),
        waveSecondary = Color(0xFF3B82F6),
        orbCore = Color(0xFF22D3EE),
        orbRing = Color(0xFF818CF8)
    ),
    LiaCharacterVariant(
        name = "Emerald Blue Lia",
        imageRes = R.drawable.lia_3,
        wavePrimary = Color(0xFF0EA5E9),
        waveSecondary = Color(0xFF10B981),
        orbCore = Color(0xFF10B981),
        orbRing = Color(0xFF34D399)
    ),
    LiaCharacterVariant(
        name = "Crystal Blue Lia",
        imageRes = R.drawable.lia_4,
        wavePrimary = Color(0xFF3B82F6),
        waveSecondary = Color(0xFF8B5CF6),
        orbCore = Color(0xFF60A5FA),
        orbRing = Color(0xFFC084FC)
    ),
    LiaCharacterVariant(
        name = "Neon Pink Lia",
        imageRes = R.drawable.lia_5,
        wavePrimary = Color(0xFFEC4899),
        waveSecondary = Color(0xFF8B5CF6),
        orbCore = Color(0xFFF472B6),
        orbRing = Color(0xFF38BDF8)
    ),
    LiaCharacterVariant(
        name = "Rainbow Aura Lia",
        imageRes = R.drawable.lia_6,
        wavePrimary = Color(0xFFF59E0B),
        waveSecondary = Color(0xFFEC4899),
        orbCore = Color(0xFF34D399),
        orbRing = Color(0xFFF43F5E)
    )
)

@Composable
fun HomeScreen(
    navController: NavController,
    appState: NovaAppState,
    modifier: Modifier = Modifier
) {
    val orbState by VoiceSessionManager.state.collectAsState()
    val amplitude by VoiceSessionManager.amplitude.collectAsState()

    var variantIndex by remember { mutableIntStateOf(0) }
    val currentVariant = LIA_VARIANTS[variantIndex % LIA_VARIANTS.size]

    val infiniteTransition = rememberInfiniteTransition(label = "lia_home_anim")
    val orbRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_spin"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_flow"
    )
    val breatheOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050814))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header (Menu + LIA AI + Settings)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF10172A))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                    .clickable { navController.navigate("chat") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = appState.assistantName.uppercase() + " AI",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    color = Color.White
                )
                Text(
                    text = "YOUR AI ASSISTANT",
                    fontSize = 8.sp,
                    letterSpacing = 2.5.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF10172A))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                    .clickable { navController.navigate("profile") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AccessKeyBanner(
            onActivateClick = { navController.navigate("profile") },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
        )

        // Realistic Anime Lia Image + Aurora Waves + Rotating 3D Glowing Orb
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp),
            contentAlignment = Alignment.Center
        ) {
            // 1. Aurora Silk Waves & Ambient Glow behind Character
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            currentVariant.wavePrimary.copy(alpha = 0.25f),
                            currentVariant.waveSecondary.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = w * 0.55f
                    ),
                    radius = w * 0.55f,
                    center = Offset(w * 0.5f, h * 0.45f)
                )
                drawAuroraWaves(w, h * 0.65f, wavePhase, currentVariant)
            }

            // 2. Your Uploaded Realistic Anime Character Image (Tap to switch 1..6)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 26.dp)
                    .offset(y = breatheOffset.dp)
                    .size(width = 250.dp, height = 265.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable { variantIndex = (variantIndex + 1) % LIA_VARIANTS.size },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = currentVariant.imageRes),
                    contentDescription = currentVariant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Soft Bottom Vignette Blend into Dark Background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                                                        Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xFF050814).copy(alpha = 0.85f)
                                )
                            )
                        )
                )
            }

            // Left Handwritten Note: "Hi, I'm LIA ♡"
            Text(
                text = "Hi,\nI'm\n${appState.assistantName.uppercase()}\n♡",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                lineHeight = 17.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 22.dp, top = 42.dp)
            )

            // Right Handwritten Note: "Always Here For You ♡"
            Text(
                text = "Always\nHere\nFor You\n♡",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                lineHeight = 16.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 18.dp, top = 28.dp)
            )

            // Character Variant Switch Pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A).copy(alpha = 0.82f))
                    .border(1.dp, currentVariant.wavePrimary.copy(alpha = 0.6f), CircleShape)
                    .clickable { variantIndex = (variantIndex + 1) % LIA_VARIANTS.size }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "✨ ${currentVariant.name} • Tap to switch",
                    fontSize = 10.sp,
                    color = Color(0xFFE2E8F0)
                )
            }

            // 3. Rotating 3D Glowing Energy Orb at Bottom Center
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(134.dp)
                    .clip(CircleShape)
                    .clickable { navController.navigate("voice") },
                contentAlignment = Alignment.Center
            ) {
                val activeBoost = if (orbState == NovaOrbState.SPEAKING) 1f + amplitude * 0.25f else 1f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = (size.minDimension / 2f) * 0.86f * activeBoost
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                currentVariant.orbCore.copy(alpha = 0.58f),
                                currentVariant.orbRing.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = r * 1.18f
                        ),
                        radius = r * 1.18f,
                        center = center
                    )

                    rotate(degrees = orbRotation, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    currentVariant.orbCore,
                                    currentVariant.orbRing,
                                    Color.White,
                                    currentVariant.orbCore
                                )
                            ),
                            startAngle = 0f,
                            sweepAngle = 295f,
                            useCenter = false,
                            topLeft = Offset(center.x - r * 0.85f, center.y - r * 0.85f),
                            size = Size(r * 1.7f, r * 1.7f),
                            style = Stroke(width = 7f, cap = StrokeCap.Round)
                        )
                    }

                    rotate(degrees = -orbRotation * 1.45f, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color.White,
                                    currentVariant.orbCore,
                                    currentVariant.orbRing
                                )
                            ),
                            startAngle = 45f,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = Offset(center.x - r * 0.62f, center.y - r * 0.62f),
                            size = Size(r * 1.24f, r * 1.24f),
                            style = Stroke(width = 5f, cap = StrokeCap.Round)
                        )
                    }

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.92f),
                                currentVariant.orbCore.copy(alpha = 0.78f),
                                currentVariant.orbRing.copy(alpha = 0.45f)
                            ),
                            center = Offset(center.x - r * 0.15f, center.y - r * 0.15f),
                            radius = r * 0.65f
                        ),
                        radius = r * 0.58f,
                        center = center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // "Tap to Talk" + Mini Audio Waveform
        Column(
            modifier = Modifier.clickable { navController.navigate("voice") },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tap to Talk",
                fontFamily = SerifFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val bars = listOf(4, 7, 12, 6, 16, 8, 5, 14, 9, 5, 11, 6, 4)
                bars.forEach { hVal ->
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(hVal.dp)
                            .clip(CircleShape)
                            .background(currentVariant.orbCore.copy(alpha = 0.85f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // "Ask me anything..." Search Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0E1528))
                .border(1.dp, currentVariant.wavePrimary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .clickable { navController.navigate("chat") }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = currentVariant.orbCore,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Ask me anything...",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(currentVariant.wavePrimary, currentVariant.waveSecondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3 Action Cards: Chat, Create Image, Write
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickFeatureCard(
                title = "Chat",
                subtitle = "Get instant answers",
                icon = Icons.Default.ChatBubbleOutline,
                borderColor = currentVariant.wavePrimary.copy(alpha = 0.45f),
                iconTint = currentVariant.orbCore,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("chat") }
            )
            QuickFeatureCard(
                title = "Create Image",
                subtitle = "Photos into sketches",
                icon = Icons.Default.Image,
                borderColor = currentVariant.waveSecondary.copy(alpha = 0.45f),
                                iconTint = currentVariant.orbRing,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("chat") }
            )
            QuickFeatureCard(
                title = "Write",
                subtitle = "Notes, code, content",
                icon = Icons.Default.Description,
                borderColor = currentVariant.wavePrimary.copy(alpha = 0.45f),
                iconTint = currentVariant.orbCore,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("chat") }
            )
        }
    }
}

@Composable
private fun QuickFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    borderColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0D1426))
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = Color(0xFF94A3B8),
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

private fun DrawScope.drawAuroraWaves(
    width: Float,
    baseY: Float,
    phase: Float,
    variant: LiaCharacterVariant
) {
    for (layer in 0..4) {
        val wavePath = Path()
        val amplitude = 24f + layer * 6f
        val offsetPhase = phase + layer * 0.45f
        wavePath.moveTo(0f, baseY)
        var x = 0f
        while (x <= width) {
            val y = baseY + sin((x / width) * 2.5f * PI + offsetPhase).toFloat() * amplitude
            wavePath.lineTo(x, y)
            x += 16f
        }
        drawPath(
            path = wavePath,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    variant.wavePrimary.copy(alpha = 0.35f - layer * 0.05f),
                    variant.waveSecondary.copy(alpha = 0.35f - layer * 0.05f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 3.5f)
        )
    }
}
