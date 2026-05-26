package com.lingualeap.feature.inicio

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualeap.ui.components.LinguaButton
import kotlinx.coroutines.delay

private val DeepNavy  = Color(0xFF0D1B3E)
private val NeonCyan  = Color(0xFF00D4FF)
private val SunYellow = Color(0xFFFBBF24)
private val SurfaceBg = Color(0xFF0A1628)

@Composable
fun ChestScreen(
    chestId: Int,
    onClaimReward: (Int) -> Unit,
    onClose: () -> Unit
) {
    var isOpened by remember { mutableStateOf(false) }
    var showReward by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isOpened) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chest_scale"
    )

    LaunchedEffect(isOpened) {
        if (isOpened) {
            delay(500)
            showReward = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg),
        contentAlignment = Alignment.Center
    ) {
        // Botón cerrar (arriba izquierda)
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Icon(Icons.Rounded.Close, "Cerrar", tint = Color.White)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!showReward) {
                Text(
                    text = "¡HAS ENCONTRADO UN COFRE!",
                    color = NeonCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // El Cofre (Usando Icono o Emoji con animación)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(200.dp)
                        .scale(scale)
                ) {
                    if (!isOpened) {
                        Text(
                            text = "🎁",
                            fontSize = 120.sp,
                            modifier = Modifier.scale(scale)
                        )
                    } else {
                        Text(
                            text = "✨",
                            fontSize = 150.sp
                        )
                    }
                }

                Spacer(Modifier.height(40.dp))

                if (!isOpened) {
                    LinguaButton(
                        text = "ABRIR COFRE",
                        onClick = { isOpened = true },
                        containerColor = NeonCyan,
                        modifier = Modifier.width(200.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = showReward,
                enter = fadeIn() + expandVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(150.dp).background(
                                Brush.radialGradient(listOf(SunYellow.copy(0.3f), Color.Transparent)),
                                CircleShape
                            )
                        )
                        Icon(
                            Icons.Rounded.Star,
                            null,
                            tint = SunYellow,
                            modifier = Modifier.size(80.dp)
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "¡RECOMPENSA GALÁCTICA!",
                        color = SunYellow,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Has ganado +100 XP",
                        color = Color.White,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(40.dp))

                    LinguaButton(
                        text = "RECLAMAR XP",
                        onClick = { onClaimReward(100) },
                        containerColor = SunYellow,
                        contentColor = DeepNavy,
                        modifier = Modifier.fillMaxWidth(0.7f).height(56.dp)
                    )
                }
            }
        }
    }
}
