package com.Lia.assistant.ui.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.Lia.assistant.data.NovaAppState
import com.Lia.assistant.ui.components.AccessKeyBanner
import com.Lia.assistant.ui.theme.LocalNovaColors
import com.Lia.assistant.ui.theme.SerifFontFamily
import com.Lia.assistant.voice.NovaOrbState
import com.Lia.assistant.voice.VoiceSessionManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class LiaCharacterVariant(
    val name: String,
    val hairMain: Color,
    val hairHighlight: Color,
    val hairShadow: Color,
    val eyeColor: Color,
    val wavePrimary: Color,
    val waveSecondary: Color,
    val orbCore: Color,
    val orbRing: Color
)

private val LIA_VARIANTS = listOf(
    LiaCharacterVariant(
        name = "Golden Blonde Lia",
        hairMain = Color(0xFFF3D59B),
        hairHighlight = Color(0xFFFFF5DF),
        hairShadow = Color(0xFFC59B57),
        eyeColor = Color(0xFF38BDF8),
        wavePrimary = Color(0xFF0EA5E9),
        waveSecondary = Color(0xFF6366F1),
        orbCore = Color(0xFF38BDF8),
        orbRing = Color(0xFFA855F7)
    ),
    LiaCharacterVariant(
        name = "Silver White Lia",
        hairMain = Color(0xFFE2E8F0),
        hairHighlight = Color(0xFFFFFFFF),
        hairShadow = Color(0xFF94A3B8),
        eyeColor = Color(0xFF38BDF8),
        wavePrimary = Color(0xFF06B6D4),
        waveSecondary = Color(0xFF3B82F6),
        orbCore = Color(0xFF22D3EE),
        orbRing = Color(0xFF818CF8)
    ),
    LiaCharacterVariant(
        name = "Emerald Blue Lia",
        hairMain = Color(0xFF7DD3FC),
        hairHighlight = Color(0xFFE0F2FE),
        hairShadow = Color(0xFF0284C7),
        eyeColor = Color(0xFF2563EB),
        wavePrimary = Color(0xFF0EA5E9),
        waveSecondary = Color(0xFF10B981),
        orbCore = Color(0xFF10B981),
        orbRing = Color(0xFF34D399)
    ),
    LiaCharacterVariant(
        name = "Crystal Blue Lia",
        hairMain = Color(0xFF60A5FA),
        hairHighlight = Color(0xFFDBEAFE),
        hairShadow = Color(0xFF1D4ED8),
        eyeColor = Color(0xFF3B82F6),
        wavePrimary = Color(0xFF3B82F6),
        waveSecondary = Color(0xFF8B5CF6),
        orbCore = Color(0xFF60A5FA),
        orbRing = Color(0xFFC084FC)
    ),
    LiaCharacterVariant(
        name = "Neon Pink Lia",
        hairMain = Color(0xFF93C5FD),
        hairHighlight = Color(0xFFEFF6FF),
        hairShadow = Color(0xFF2563EB),
        eyeColor = Color(0xFF3B82F6),
        wavePrimary = Color(0xFFEC4899),
        waveSecondary = Color(0xFF8B5CF6),
        orbCore = Color(0xFFF472B6),
        orbRing = Color(0xFF38BDF8)
    ),
    LiaCharacterVariant(
        name = "Rainbow Aura Lia",
        hairMain = Color(0xFF7DD3FC),
        hairHighlight = Color(0xFFF0F9FF),
        hairShadow = Color(0xFF0369A1),
        eyeColor = Color(0xFF2563EB),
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
    val colors = LocalNovaColors.current
    val orbState by VoiceSessionManager.state.collectAsState()
    val amplitude by VoiceSessionManager.amplitude.collectAsState()

    var variantIndex by remember { mutableIntStateOf(0) }
    val currentVariant = LIA_VARIANTS[variantIndex % LIA_VARIANTS.size]

    val infiniteTransition = rememberInfiniteTransition(label = "lia_home_anim")
    val orbRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_spin"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_flow"
    )
    val breatheOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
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

        // Hero Anime Lia Character + Aurora Waves + Rotating 3D Glowing Orb
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp),
            contentAlignment = Alignment.Center
        ) {
            // Character Canvas (Tap character to switch between 6 looks)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { variantIndex = (variantIndex + 1) % LIA_VARIANTS.size }
            ) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val cy = h * 0.43f + breatheOffset

                // 1. Ambient Background Glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            currentVariant.wavePrimary.copy(alpha = 0.28f),
                            currentVariant.waveSecondary.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = w * 0.55f
                    ),
                    radius = w * 0.55f,
                    center = Offset(cx, cy)
                )

                // 2. Flowing Aurora Silk Waves (Left & Right)
                drawAuroraWaves(w, h * 0.62f, wavePhase, currentVariant)
                // 3. Gaming Chair Backrest behind Lia
                drawRoundRect(
                    color = Color(0xFF111827),
                    topLeft = Offset(cx + w * 0.08f, cy - 35f),
                    size = Size(w * 0.26f, h * 0.36f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(36f, 36f)
                )
                drawRoundRect(
                    color = currentVariant.wavePrimary.copy(alpha = 0.35f),
                    topLeft = Offset(cx + w * 0.08f, cy - 35f),
                    size = Size(w * 0.26f, h * 0.36f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(36f, 36f),
                    style = Stroke(width = 2.5f)
                )

                // 4. Back Long Flowing Anime Hair
                val backHairPath = Path().apply {
                    moveTo(cx - 110f, cy - 70f)
                    cubicTo(cx - 175f, cy + 20f, cx - 190f, cy + 120f, cx - 130f, cy + 165f)
                    lineTo(cx + 135f, cy + 165f)
                    cubicTo(cx + 175f, cy + 110f, cx + 165f, cy + 10f, cx + 105f, cy - 70f)
                    close()
                }
                drawPath(
                    path = backHairPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(currentVariant.hairMain, currentVariant.hairShadow)
                    )
                )

                // 5. Futuristic White-Silver Cyber Outfit
                val torsoPath = Path().apply {
                    moveTo(cx - 85f, cy + 55f)
                    quadraticTo(cx, cy + 38f, cx + 95f, cy + 58f)
                    lineTo(cx + 125f, cy + 165f)
                    lineTo(cx - 110f, cy + 165f)
                    close()
                }
                drawPath(
                    path = torsoPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))
                    )
                )
                drawLine(
                    color = currentVariant.wavePrimary,
                    start = Offset(cx - 55f, cy + 62f),
                    end = Offset(cx - 35f, cy + 145f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = currentVariant.wavePrimary,
                    start = Offset(cx + 68f, cy + 65f),
                    end = Offset(cx + 85f, cy + 145f),
                    strokeWidth = 3f
                )

                // 6. Anime Face & Neck
                drawRect(
                    color = Color(0xFFFAD7C8),
                    topLeft = Offset(cx - 18f, cy + 22f),
                    size = Size(36f, 34f)
                )
                val facePath = Path().apply {
                    moveTo(cx - 54f, cy - 45f)
                    cubicTo(cx - 56f, cy + 8f, cx - 28f, cy + 34f, cx, cy + 36f)
                    cubicTo(cx + 28f, cy + 34f, cx + 56f, cy + 8f, cx + 54f, cy - 45f)
                    close()
                }
                drawPath(path = facePath, color = Color(0xFFFFE4D6))

                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.25f),
                    radius = 14f,
                    center = Offset(cx - 30f, cy + 6f)
                )
                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.25f),
                    radius = 14f,
                    center = Offset(cx + 30f, cy + 6f)
                )

                // 7. Expressive Anime Eyes & Smile
                drawAnimeEye(Offset(cx - 24f, cy - 8f), currentVariant.eyeColor)
                drawAnimeEye(Offset(cx + 24f, cy - 8f), currentVariant.eyeColor)

                drawCircle(
                    color = Color(0xFFD99B84),
                    radius = 2.2f,
                    center = Offset(cx, cy + 6f)
                )
                val smilePath = Path().apply {
                    moveTo(cx - 11f, cy + 17f)
                    quadraticTo(cx, cy + 24f, cx + 11f, cy + 17f)
                }
                drawPath(
                    path = smilePath,
                    color = Color(0xFFE11D48),
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                )

                // 8. Front Hair Bangs & Blue Hair Clip
                val bangsPath = Path().apply {
                    moveTo(cx - 62f, cy - 30f)
                    cubicTo(cx - 55f, cy - 92f, cx + 55f, cy - 92f, cx + 62f, cy - 30f)
                    lineTo(cx + 42f, cy - 12f)
                    lineTo(cx + 22f, cy - 32f)
                    lineTo(cx + 4f, cy - 10f)
                    lineTo(cx - 16f, cy - 32f)
                    lineTo(cx - 38f, cy - 12f)
                    close()
                }
                drawPath(
                    path = bangsPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(currentVariant.hairHighlight, currentVariant.hairMain)
                    )
                )
                drawCircle(
                    color = Color(0xFF38BDF8),
                    radius = 9f,
                    center = Offset(cx + 48f, cy - 52f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 4f,
                    center = Offset(cx + 48f, cy - 52f)
                )

                // 9. Cute Resting Hand under Chin
                drawOval(
                    color = Color(0xFFFFE4D6),
                    topLeft = Offset(cx - 34f, cy + 32f),
                    size = Size(46f, 24f)
                )
            }

            // Left Handwritten Note: "Hi, I'm LIA ♡"
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 26.dp, top = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Hi,\nI'm\n${appState.assistantName.uppercase()}\n♡",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 17.sp
                )
            }

            // Right Handwritten Note: "Always Here For You ♡"
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 22.dp, top = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Always\nHere\nFor You\n♡",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 16.sp
                )
            }

            // Character Switch Pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A).copy(alpha = 0.72f))
                    .border(1.dp, currentVariant.wavePrimary.copy(alpha = 0.5f), CircleShape)
                    .clickable { variantIndex = (variantIndex + 1) % LIA_VARIANTS.size }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "✨ ${currentVariant.name} • Tap to switch",
                    fontSize = 10.sp,
                    color = Color(0xFFE2E8F0)
                )
            }

            // Rotating 3D Glowing Energy Orb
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
                                currentVariant.orbCore.copy(alpha = 0.55f),
                                currentVariant.orbRing.copy(alpha = 0.25f),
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
                            sweepAngle = 290f,
                            useCenter = false,
                            topLeft = Offset(center.x - r * 0.85f, center.y - r * 0.85f),
                            size = Size(r * 1.7f, r * 1.7f),
                            style = Stroke(width = 7f, cap = StrokeCap.Round)
                        )
                    }

                    rotate(degrees = -orbRotation * 1.4f, pivot = center) {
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
                                Color.White.copy(alpha = 0.9f),
                                currentVariant.orbCore.copy(alpha = 0.75f),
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

        // "Tap to Talk" + Mini Waveform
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

private fun DrawScope.drawAnimeEye(center: Offset, irisColor: Color) {
    drawOval(
        color = Color.White,
        topLeft = Offset(center.x - 13f, center.y - 9f),
        size = Size(26f, 18f)
    )
    drawCircle(
        brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), irisColor, Color(0xFFBAE6FD))),
        radius = 8f,
        center = center
    )
    drawCircle(
        color = Color(0xFF020617),
        radius = 4f,
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = 2.6f,
        center = Offset(center.x - 3f, center.y - 3f)
    )
    drawArc(
        color = Color(0xFF1E293B),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(center.x - 14f, center.y - 10f),
        size = Size(28f, 18f),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
}

                
