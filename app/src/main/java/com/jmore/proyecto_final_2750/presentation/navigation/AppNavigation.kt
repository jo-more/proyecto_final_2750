package com.jmore.proyecto_final_2750.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jmore.proyecto_final_2750.presentation.screens.bienvenida.BienvenidaScreen
import com.jmore.proyecto_final_2750.presentation.screens.chat.ChatTiendaScreen
import com.jmore.proyecto_final_2750.presentation.screens.chat.MisChatsScreen
import com.jmore.proyecto_final_2750.presentation.screens.detalle.DetalleScreen
import com.jmore.proyecto_final_2750.presentation.screens.ia.NocturnaIaScreen
import com.jmore.proyecto_final_2750.presentation.screens.inicio.InicioScreen
import com.jmore.proyecto_final_2750.presentation.screens.login.LoginScreen
import com.jmore.proyecto_final_2750.presentation.screens.mapa.MapaScreen
import com.jmore.proyecto_final_2750.presentation.screens.partner.PartnerChatDetalleScreen
import com.jmore.proyecto_final_2750.presentation.screens.partner.PartnerChatsScreen
import com.jmore.proyecto_final_2750.presentation.screens.partner.PartnerDashboardScreen
import com.jmore.proyecto_final_2750.presentation.screens.partner.PartnerLoginScreen
import com.jmore.proyecto_final_2750.presentation.screens.partner.PartnerMiTiendaScreen
import com.jmore.proyecto_final_2750.presentation.screens.partner.PartnerPerfilScreen
import com.jmore.proyecto_final_2750.presentation.screens.perfil.PerfilScreen
import com.jmore.proyecto_final_2750.presentation.viewmodel.AuthViewModel
import com.jmore.proyecto_final_2750.presentation.viewmodel.ChatViewModel
import com.jmore.proyecto_final_2750.presentation.viewmodel.TiendaViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = RutasNav.BIENVENIDA,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    tiendaViewModel: TiendaViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    chatViewModel: ChatViewModel = hiltViewModel()
) {
    val tiendas by tiendaViewModel.tiendas.collectAsState()
    val isLoadingTiendas by tiendaViewModel.isLoading.collectAsState()
    val errorPartner by tiendaViewModel.errorPartner.collectAsState()
    val tiendaPartnerId by tiendaViewModel.tiendaPartnerId.collectAsState()
    val ubicacionUsuario by tiendaViewModel.ubicacionUsuario.collectAsState()
    val radioKm by tiendaViewModel.radioKm.collectAsState()

    val usuarioActual by authViewModel.usuarioActual.collectAsState()
    val isLoadingAuth by authViewModel.isLoading.collectAsState()
    val errorAuth by authViewModel.errorAuth.collectAsState()

    val conversaciones by chatViewModel.conversaciones.collectAsState()
    val enviandoChat by chatViewModel.enviando.collectAsState()

    val distritoTexto = ubicacionUsuario?.distritoTexto ?: "Detectando distrito..."
    val idPartnerEfectivo = usuarioActual?.tiendaId?.takeIf { it.isNotBlank() } ?: tiendaPartnerId
    val tiendaPartner = tiendas.find { it.id == idPartnerEfectivo } ?: tiendas.firstOrNull()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier
    ) {
        // ==================== FLUJO COMÚN ====================
        composable(RutasNav.BIENVENIDA) {
            BienvenidaScreen(
                onClienteClick = { navController.navigate(RutasNav.LOGIN) },
                onPartnerClick = { navController.navigate(RutasNav.PARTNER_LOGIN) }
            )
        }

        // ==================== ENTORNO CLIENTE ====================
        composable(RutasNav.LOGIN) {
            LoginScreen(
                isLoading = isLoadingAuth,
                errorMensaje = errorAuth,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() },
                onLimpiarError = { authViewModel.limpiarError() },
                onLogin = { correo, clave ->
                    authViewModel.iniciarSesion(correo, clave) { usuario ->
                        val destino = if (usuario.rol == "PARTNER") RutasNav.PARTNER_INICIO else RutasNav.INICIO
                        navController.navigate(destino) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onRegistro = { nombre, correo, clave ->
                    authViewModel.registrarCliente(nombre, correo, clave) {
                        navController.navigate(RutasNav.INICIO) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onInvitado = {
                    authViewModel.continuarComoInvitado {
                        navController.navigate(RutasNav.INICIO) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                authViewModel = authViewModel,
                onGoogleLoginSuccess = { usuario ->
                    val destino = if (usuario.rol == "PARTNER") RutasNav.PARTNER_INICIO else RutasNav.INICIO
                    navController.navigate(destino) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(BottomNavItem.Inicio.ruta) {
            InicioScreen(
                nombreUsuario = usuarioActual?.nombre ?: "Invitado",
                distritoActual = distritoTexto,
                tiendas = tiendas,
                isLoading = isLoadingTiendas,
                isDarkMode = isDarkMode,
                onSolicitarGps = { tiendaViewModel.actualizarUbicacionGps() },
                onToggleTheme = onToggleTheme,
                onRecargar = { tiendaViewModel.cargarTiendas() },
                onAbrirMapa = { navController.navigate(BottomNavItem.Mapa.ruta) },
                onAbrirIa = { navController.navigate(BottomNavItem.IA.ruta) },
                onDetalleTienda = { id ->
                    navController.navigate(BottomNavItem.Detalle.passId(id))
                }
            )
        }

        composable(
            route = "${BottomNavItem.Mapa.ruta}?destinoId={destinoId}",
            arguments = listOf(
                navArgument("destinoId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val destinoId = backStackEntry.arguments?.getString("destinoId")
            MapaScreen(
                tiendas = tiendas,
                ubicacionUsuario = ubicacionUsuario,
                tiendaDestinoInicialId = destinoId,
                routeHelper = tiendaViewModel.routeHelper,
                isDarkMode = isDarkMode,
                onSolicitarGps = { tiendaViewModel.actualizarUbicacionGps() },
                onToggleTheme = onToggleTheme,
                onDetalleTienda = { id ->
                    navController.navigate(BottomNavItem.Detalle.passId(id))
                }
            )
        }

        composable(BottomNavItem.IA.ruta) {
            NocturnaIaScreen(
                tiendas = tiendas,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() },
                onDetalleTienda = { id ->
                    navController.navigate(BottomNavItem.Detalle.passId(id))
                }
            )
        }

        composable(BottomNavItem.MisChats.ruta) {
            val idCliente = usuarioActual?.id?.takeIf { it.isNotBlank() && it != "guest" } ?: "user-cliente-01"
            LaunchedEffect(Unit) {
                chatViewModel.cargarChats("CLIENTE")
            }
            MisChatsScreen(
                tiendas = tiendas,
                conversaciones = conversaciones.filter { it.clienteId == idCliente },
                onRecargar = { chatViewModel.cargarChats("CLIENTE") },
                onAbrirChat = { tiendaId ->
                    navController.navigate(RutasNav.chatTienda(tiendaId))
                },
                onOcultarChat = { chatId ->
                    chatViewModel.ocultarChat(chatId, "CLIENTE")
                }
            )
        }

        composable(RutasNav.CHAT_TIENDA) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id").orEmpty()
            val tienda = tiendas.find { it.id == id }
            val idCliente = usuarioActual?.id?.takeIf { it.isNotBlank() && it != "guest" } ?: "user-cliente-01"
            val nombreCliente = usuarioActual?.nombre?.takeIf { it.isNotBlank() } ?: "Josué More"
            val conv = conversaciones.find { it.tiendaId == id && it.clienteId == idCliente }

            ChatTiendaScreen(
                tienda = tienda,
                conversacion = conv,
                enviando = enviandoChat,
                onRecargar = { chatViewModel.cargarChats("CLIENTE") },
                onEnviarMensaje = { texto ->
                    if (tienda != null) {
                        chatViewModel.enviarMensajeCliente(tienda, idCliente, nombreCliente, texto)
                    }
                },
                onBack = { navController.popBackStack() },
                onMarcarLeido = {
                    conv?.let { chatViewModel.marcarLeido(it.chatId, "CLIENTE") }
                },
                onOcultarChat = conv?.let { c ->
                    {
                        chatViewModel.ocultarChat(c.chatId, "CLIENTE") {
                            navController.popBackStack()
                        }
                    }
                }
            )
        }

        composable(route = BottomNavItem.Detalle.ruta) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            val tienda = tiendas.find { it.id == id }

            DetalleScreen(
                tienda = tienda,
                onChatear = { tiendaId ->
                    navController.navigate(RutasNav.chatTienda(tiendaId))
                },
                onComoLlegar = { tiendaId ->
                    navController.navigate(RutasNav.mapaConDestino(tiendaId))
                }
            )
        }

        composable(BottomNavItem.Perfil.ruta) {
            val idCliente = usuarioActual?.id?.takeIf { it.isNotBlank() && it != "guest" } ?: "user-cliente-01"
            val chatsCliente = conversaciones.filter { it.clienteId == idCliente }

            PerfilScreen(
                usuario = usuarioActual,
                distritoActual = distritoTexto,
                totalChatsActivos = chatsCliente.size,
                localesAbiertosCerca = tiendas.count { it.esAbierto },
                radioKm = radioKm,
                isDarkMode = isDarkMode,
                onCambiarRadio = { tiendaViewModel.cambiarRadioKm(it) },
                onToggleTheme = onToggleTheme,
                onVerLocalesCerca = {
                    navController.navigate(BottomNavItem.Inicio.ruta) { launchSingleTop = true }
                },
                onVerMisConsultas = {
                    navController.navigate(BottomNavItem.MisChats.ruta) { launchSingleTop = true }
                },
                onIrLogin = { navController.navigate(RutasNav.LOGIN) },
                onCerrarSesion = {
                    authViewModel.cerrarSesion {
                        navController.navigate(RutasNav.BIENVENIDA) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // ==================== ENTORNO PARTNER ====================
        composable(RutasNav.PARTNER_LOGIN) {
            PartnerLoginScreen(
                isLoading = isLoadingTiendas,
                errorMensaje = errorPartner,
                ubicacionActual = ubicacionUsuario,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() },
                onLimpiarError = { tiendaViewModel.limpiarErrorPartner() },
                onObtenerUbicacionGps = { tiendaViewModel.actualizarUbicacionGps() },
                onIniciarSesion = { ruc, password, _ ->
                    tiendaViewModel.iniciarSesionPartner(ruc, password) { tiendaVerificada ->
                        authViewModel.guardarSesionPartnerLocal(tiendaVerificada)
                        navController.navigate(RutasNav.PARTNER_INICIO) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onRegistrarNegocio = { nuevaTienda, _ ->
                    tiendaViewModel.registrarNegocioPartner(nuevaTienda) { guardada ->
                        authViewModel.guardarSesionPartnerLocal(guardada)
                        navController.navigate(RutasNav.PARTNER_INICIO) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                tiendaViewModel = tiendaViewModel,
                onGooglePartnerSuccess = { tiendaVerificada ->
                    authViewModel.guardarSesionPartnerLocal(tiendaVerificada)
                    navController.navigate(RutasNav.PARTNER_INICIO) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(RutasNav.PARTNER_INICIO) {
            val sinLeerPartner = conversaciones
                .filter { tiendaPartner == null || it.tiendaId == tiendaPartner.id }
                .sumOf { it.noLeidosPartner }

            PartnerDashboardScreen(
                tienda = tiendaPartner,
                isLoading = isLoadingTiendas,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onCambiarEstado = { nuevoEstado ->
                    tiendaPartner?.let { tiendaViewModel.cambiarEstadoRapido(it.id, nuevoEstado) }
                },
                onIrMiTienda = {
                    navController.navigate(RutasNav.PARTNER_MI_TIENDA) { launchSingleTop = true }
                },
                onIrChats = {
                    navController.navigate(RutasNav.PARTNER_CHATS) { launchSingleTop = true }
                },
                mensajesSinLeer = sinLeerPartner
            )
        }

        composable(RutasNav.PARTNER_MI_TIENDA) {
            PartnerMiTiendaScreen(
                tienda = tiendaPartner,
                isLoading = isLoadingTiendas,
                onActualizarTienda = { tiendaViewModel.actualizarTienda(it) },
                onGuardarProducto = { producto ->
                    tiendaPartner?.let { tiendaViewModel.guardarProducto(it.id, producto) }
                },
                onEliminarProducto = { productoId ->
                    tiendaPartner?.let { tiendaViewModel.eliminarProducto(it.id, productoId) }
                }
            )
        }

        composable(RutasNav.PARTNER_CHATS) {
            LaunchedEffect(Unit) {
                chatViewModel.cargarChats("PARTNER")
            }
            val chatsTienda = conversaciones.filter {
                tiendaPartner == null || it.tiendaId == tiendaPartner.id
            }
            PartnerChatsScreen(
                conversaciones = chatsTienda,
                onRecargar = { chatViewModel.cargarChats("PARTNER") },
                onRespuestaRapida = { chatId, texto ->
                    chatViewModel.enviarMensajePartner(chatId, texto)
                },
                onAbrirConversacion = { chatId ->
                    navController.navigate(RutasNav.partnerChatDetalle(chatId))
                }
            )
        }

        composable(RutasNav.PARTNER_CHAT_DETALLE) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId").orEmpty()
            val conv = conversaciones.find { it.chatId == chatId }
            PartnerChatDetalleScreen(
                conversacion = conv,
                enviando = enviandoChat,
                onRecargar = { chatViewModel.cargarChats("PARTNER") },
                onEnviarRespuesta = { texto ->
                    chatViewModel.enviarMensajePartner(chatId, texto)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(RutasNav.PARTNER_PERFIL) {
            PartnerPerfilScreen(
                tienda = tiendaPartner,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onEliminarNegocio = {
                    tiendaPartner?.let {
                        tiendaViewModel.eliminarTienda(it.id) {
                            authViewModel.cerrarSesion {
                                navController.navigate(RutasNav.BIENVENIDA) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    }
                },
                onCerrarSesion = {
                    authViewModel.cerrarSesion {
                        navController.navigate(RutasNav.BIENVENIDA) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}