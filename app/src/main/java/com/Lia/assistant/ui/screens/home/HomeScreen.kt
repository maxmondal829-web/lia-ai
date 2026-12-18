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

                
