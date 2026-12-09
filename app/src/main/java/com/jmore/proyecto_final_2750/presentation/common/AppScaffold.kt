package com.jmore.proyecto_final_2750.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.jmore.proyecto_final_2750.presentation.event.UiEvent
import com.jmore.proyecto_final_2750.presentation.event.UiEventBus
import com.jmore.proyecto_final_2750.presentation.navigation.RutasNav
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppScaffold(
    navController: NavHostController,
    eventBus: UiEventBus,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val ruta = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        eventBus.events.collectLatest { event ->
            when (event) {
                is UiEvent.MostrarMensaje -> {
                    snackbarHostState.showSnackbar(event.mensaje)
                }
            }
        }
    }

    val mostrarTopBar = ruta?.startsWith("detalle") == true || ruta?.startsWith("form") == true
    val mostrarBottomBar = ruta != RutasNav.BIENVENIDA &&
            ruta != RutasNav.LOGIN &&
            ruta != RutasNav.PARTNER_LOGIN &&
            ruta != RutasNav.IA &&
            ruta != RutasNav.CHAT_TIENDA &&
            ruta != RutasNav.PARTNER_CHAT_DETALLE

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (mostrarTopBar) {
                AppTopBar(
                    navController = navController,
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme
                )
            }
        },
        bottomBar = {
            if (mostrarBottomBar) {
                AppBottomBar(navController)
            }
        }
    ) { paddingValues ->
        content(paddingValues)
    }
}