package com.lingualeap.feature.inicio

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lingualeap.data.model.Lesson
import com.lingualeap.feature.iaconsultas.*
import com.lingualeap.feature.autenticacion.AuthViewModel
import com.lingualeap.feature.autenticacion.RankingViewModel
import com.lingualeap.feature.lecciones.LessonsViewModel
import com.lingualeap.feature.perfil.ProfileScreen
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight

import com.lingualeap.R
import com.lingualeap.ui.theme.*

data class MenuTab(val titulo: String, val icon: ImageVector, val id: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AuthViewModel,
    rankingViewModel: RankingViewModel,
    lessonsViewModel: LessonsViewModel,
    aiViewModel: AIViewModel,
    onStartLesson: (Lesson) -> Unit,
    onStartRepaso: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToViajes: () -> Unit,
    onNavigateToComida: () -> Unit,
    onNavigateToCultura: () -> Unit,
    onNavigateToNegocios: () -> Unit,
    onNavigateToHogar: () -> Unit,
    onNavigateToTransporte: () -> Unit,
    onNavigateToRopa: () -> Unit,
    onNavigateToFrases: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val usuarioActual by viewModel.usuarioActual.collectAsStateWithLifecycle()
    val lecciones by lessonsViewModel.lecciones.collectAsStateWithLifecycle()
    val leccionesCargando by lessonsViewModel.cargando.collectAsStateWithLifecycle()
    var seccionActiva by remember { mutableIntStateOf(0) }
    var mostrarConsultasIA by remember { mutableStateOf(false) }

    val notificacionesPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            notificacionesPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        containerColor = SurfaceBg, // Fondo oscuro Galaxy
        floatingActionButton = {
            if (seccionActiva == 0) {
                FloatingActionButton(
                    onClick = { mostrarConsultasIA = true },
                    containerColor = NeonCyan,
                    contentColor = SurfaceBg,
                    shape = CircleShape
                ) { Icon(Icons.Rounded.AutoAwesome, stringResource(R.string.home_fab_ia_content_desc)) }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardBg,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                val menuTabs = listOf(
                    MenuTab(stringResource(R.string.home_tab_inicio), Icons.Rounded.Home, 0),
                    MenuTab(stringResource(R.string.home_tab_repaso), Icons.Rounded.AutoStories, 1),
                    MenuTab(stringResource(R.string.home_tab_ranking), Icons.Rounded.EmojiEvents, 2),
                    MenuTab(stringResource(R.string.home_tab_perfil), Icons.Rounded.Person, 3)
                )
                menuTabs.forEach { tab ->
                    val selected = seccionActiva == tab.id
                    NavigationBarItem(
                        selected = selected,
                        onClick = { seccionActiva = tab.id },
                        icon = { Icon(tab.icon, contentDescription = tab.titulo) },
                        label = {
                            Text(
                                text = tab.titulo,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NeonCyan.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (seccionActiva) {
                0 -> {
                    if (leccionesCargando && lecciones.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = NeonCyan)
                                Spacer(Modifier.height(12.dp))
                                Text(stringResource(R.string.home_loading), color = TextSecondary, fontSize = 14.sp)
                            }
                        }
                    } else {
                        VistaInicio(usuarioActual, lecciones, onNavigateToSettings, onStartLesson)
                    }
                }
                1 -> VistaRepaso(
                    usuario = usuarioActual,
                    onStart = onStartRepaso,
                    onFavorites = onNavigateToFavorites,
                    onViajes = onNavigateToViajes,
                    onComida = onNavigateToComida,
                    onCultura = onNavigateToCultura,
                    onNegocios = onNavigateToNegocios,
                    onHogar = onNavigateToHogar,
                    onTransporte = onNavigateToTransporte,
                    onRopa = onNavigateToRopa,
                    onFrases = onNavigateToFrases
                )
                2 -> RankingTab(rankingViewModel, usuarioActual)
                3 -> ProfileScreen(usuarioActual, onNavigateToSettings, onLogout)
            }
        }

        if (mostrarConsultasIA) {
            ModalBottomSheet(
                onDismissRequest = { mostrarConsultasIA = false },
                sheetState = rememberModalBottomSheetState(),
                containerColor = CardBg,
                contentColor = Color.White
            ) { PanelConsultasBrevesIA(aiViewModel) }
        }
    }
}
