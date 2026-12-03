package com.jmore.proyecto_final_2750

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.jmore.proyecto_final_2750.data.local.SessionManager
import com.jmore.proyecto_final_2750.presentation.common.AppScaffold
import com.jmore.proyecto_final_2750.presentation.event.UiEventBus
import com.jmore.proyecto_final_2750.presentation.navigation.AppNavigation
import com.jmore.proyecto_final_2750.presentation.navigation.RutasNav
import com.jmore.proyecto_final_2750.ui.theme.Proyecto_final_2750Theme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var eventBus: UiEventBus

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sesionGuardada = sessionManager.obtenerSesion()
        val destinoInicial = when {
            sesionGuardada == null -> RutasNav.BIENVENIDA
            sesionGuardada.rol == "PARTNER" -> RutasNav.PARTNER_INICIO
            else -> RutasNav.INICIO
        }

        setContent {
            var isDarkMode by remember { mutableStateOf(sessionManager.isDarkMode()) }

            val toggleTheme = {
                isDarkMode = !isDarkMode
                sessionManager.guardarDarkMode(isDarkMode)
            }

            Proyecto_final_2750Theme(darkTheme = isDarkMode) {
                val navController = rememberNavController()

                AppScaffold(
                    navController = navController,
                    eventBus = eventBus,
                    isDarkMode = isDarkMode,
                    onToggleTheme = toggleTheme
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        AppNavigation(
                            navController = navController,
                            startDestination = destinoInicial,
                            isDarkMode = isDarkMode,
                            onToggleTheme = toggleTheme
                        )
                    }
                }
            }
        }
    }
}