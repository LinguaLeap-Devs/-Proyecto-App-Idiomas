package com.lingualeap.feature.inicio

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualeap.R
import com.lingualeap.ui.components.LinguaButton
import com.lingualeap.ui.theme.*
import kotlinx.coroutines.delay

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

    val xpReward = remember(chestId) {
        when (chestId) {
            0 -> 50
            1 -> 100
            2 -> 200
            3 -> 500
            else -> 100
        }
    }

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
            Icon(Icons.Rounded.Close, stringResource(R.string.chest_close_content_desc), tint = Color.White)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!showReward) {
                Text(
                    text = stringResource(R.string.chest_title),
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
                        text = stringResource(R.string.chest_open_button),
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
                        text = stringResource(R.string.chest_reward_title),
                        color = SunYellow,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = stringResource(R.string.chest_reward_text, xpReward),
                        color = Color.White,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(40.dp))

                    LinguaButton(
                        text = stringResource(R.string.chest_claim_button),
                        onClick = { onClaimReward(xpReward) },
                        containerColor = SunYellow,
                        contentColor = DeepNavy,
                        modifier = Modifier.fillMaxWidth(0.7f).height(56.dp)
                    )
                }
            }
        }
    }
}
