package com.jmore.proyecto_final_2750.presentation.screens.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.jmore.proyecto_final_2750.data.local.GoogleAuthHelper
import com.jmore.proyecto_final_2750.data.local.LocationHelper
import com.jmore.proyecto_final_2750.data.local.UbicacionActual
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.presentation.screens.login.BannerEstado
import com.jmore.proyecto_final_2750.presentation.screens.login.CampoTextoDark
import com.jmore.proyecto_final_2750.presentation.screens.login.TabChip
import com.jmore.proyecto_final_2750.presentation.viewmodel.TiendaViewModel
import com.jmore.proyecto_final_2750.ui.theme.AmarilloAlerta
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerLoginScreen(
    isLoading: Boolean = false,
    errorMensaje: String? = null,
    ubicacionActual: UbicacionActual? = null,
    isDarkMode: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onBack: () -> Unit = {},
    onLimpiarError: () -> Unit = {},
    onObtenerUbicacionGps: () -> Unit = {},
    onIniciarSesion: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onRegistrarNegocio: (Tienda, Boolean) -> Unit = { _, _ -> },
    tiendaViewModel: TiendaViewModel = hiltViewModel(),
    onGooglePartnerSuccess: (Tienda) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vmLoading by tiendaViewModel.isLoading.collectAsState()
    val vmError by tiendaViewModel.errorPartner.collectAsState()
    val mensajeExito by tiendaViewModel.mensajeExito.collectAsState()

    val cargando = isLoading || vmLoading
    val errorActual = errorMensaje ?: vmError

    var esRegistro by remember { mutableStateOf(false) }

    var identificadorLogin by remember { mutableStateOf("") }
    var passwordLogin by remember { mutableStateOf("") }
    var mostrarPasswordLogin by remember { mutableStateOf(false) }
    var googleCargando by remember { mutableStateOf(false) }

    var nombreLocal by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Minimarket") }
    var categoriaPersonalizada by remember { mutableStateOf("") }

    // Coordenadas elegidas específicamente para el negocio (independientes del GPS actual)
    var latitudSeleccionada by remember { mutableStateOf<Double?>(null) }
    var longitudSeleccionada by remember { mutableStateOf<Double?>(null) }
    var direccion by remember { mutableStateOf("") }
    var distrito by remember { mutableStateOf("") }
    var mostrarSelectorMapa by remember { mutableStateOf(false) }

    var modalidadSeleccionada by remember { mutableStateOf("Ventanilla 24h") }
    var rucODni by remember { mutableStateOf("") }
    var duenoNombre by remember { mutableStateOf("") }
    var correoPersonal by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var passwordRegistro by remember { mutableStateOf("") }
    var vinculadoConGoogle by remember { mutableStateOf(false) }

    var mostrarModalRecuperar by remember { mutableStateOf(false) }
    var correoRecuperar by remember { mutableStateOf("") }
    var codigoOtp by remember { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }
    var pasoOtpEnviado by remember { mutableStateOf(false) }

    val categorias = listOf("Minimarket", "Farmacia", "Comida", "Grifo", "Otro")
    val modalidades = listOf("Ventanilla 24h", "Puerta abierta", "Delivery nocturno")

    // Solo inicializa con GPS la primera vez si aún no hay dirección ni punto elegido
    LaunchedEffect(ubicacionActual) {
        if (ubicacionActual != null && latitudSeleccionada == null && direccion.isBlank()) {
            latitudSeleccionada = ubicacionActual.latitud
            longitudSeleccionada = ubicacionActual.longitud
            direccion = ubicacionActual.direccionCompleta
            distrito = ubicacionActual.distritoTexto
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    color = VerdeAbierto.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VerdeAbierto.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "PORTAL PARTNER • NEGOCIOS 24H",
                        color = VerdeAbierto,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = AmarilloAlerta.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp)
            ) {
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Tema",
                        tint = AmarilloAlerta,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (esRegistro) "Afilia tu local a Turno 24" else "Panel de Comerciante",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = if (esRegistro)
                "Registra tu correo personal y marca el punto exacto de tu local en el mapa"
            else
                "Ingresa con tu correo personal, RUC o cuenta de Google",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            TabChip(
                texto = "Ingresar a mi Local",
                seleccionado = !esRegistro,
                acentoColor = VerdeAbierto,
                modifier = Modifier.weight(1f)
            ) {
                esRegistro = false
                onLimpiarError()
                tiendaViewModel.limpiarMensajes()
            }
            TabChip(
                texto = "Registrar Negocio",
                seleccionado = esRegistro,
                acentoColor = VerdeAbierto,
                modifier = Modifier.weight(1f)
            ) {
                esRegistro = true
                onLimpiarError()
                tiendaViewModel.limpiarMensajes()
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!esRegistro) {
                    CampoTextoDark(
                        valor = identificadorLogin,
                        onValorCambio = { identificadorLogin = it },
                        etiqueta = "Correo personal, RUC o DNI",
                        acentoColor = VerdeAbierto,
                        keyboardType = KeyboardType.Email,
                        icono = { Icon(Icons.Default.Email, contentDescription = null, tint = VerdeAbierto) }
                    )

                    CampoTextoDark(
                        valor = passwordLogin,
                        onValorCambio = { passwordLogin = it },
                        etiqueta = "Contraseña",
                        acentoColor = VerdeAbierto,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = if (mostrarPasswordLogin) VisualTransformation.None else PasswordVisualTransformation(),
                        icono = { Icon(Icons.Default.Lock, contentDescription = null, tint = VerdeAbierto) },
                        trailing = {
                            TextButton(onClick = { mostrarPasswordLogin = !mostrarPasswordLogin }) {
                                Text(
                                    text = if (mostrarPasswordLogin) "Ocultar" else "Ver",
                                    color = VerdeAbierto,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    )

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            color = VerdeAbierto,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                onLimpiarError()
                                tiendaViewModel.limpiarMensajes()
                                correoRecuperar = if (identificadorLogin.contains("@")) identificadorLogin else ""
                                codigoOtp = ""
                                nuevaPassword = ""
                                pasoOtpEnviado = false
                                mostrarModalRecuperar = true
                            }
                        )
                    }

                    errorActual?.let { BannerEstado(texto = it, esError = true) }
                    mensajeExito?.let { BannerEstado(texto = it, esError = false) }

                    Button(
                        onClick = {
                            if (identificadorLogin.isBlank() || passwordLogin.isBlank()) {
                                tiendaViewModel.setErrorPartner("Ingresa tu correo (o RUC/DNI) y contraseña")
                            } else {
                                onIniciarSesion(identificadorLogin, passwordLogin, true)
                            }
                        },
                        enabled = !cargando && !googleCargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeAbierto,
                            contentColor = Color.White
                        )
                    ) {
                        if (cargando && !googleCargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text("Acceder al Panel", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )
                        Text(
                            "  o acceso rápido  ",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onLimpiarError()
                            tiendaViewModel.limpiarMensajes()
                            scope.launch {
                                googleCargando = true
                                val res = GoogleAuthHelper.iniciarConGoogle(context)
                                googleCargando = false
                                res.onSuccess { perfil ->
                                    tiendaViewModel.loginPartnerConGoogle(
                                        correo = perfil.correo,
                                        nombre = perfil.nombre,
                                        onRegistrado = { tiendaExistente ->
                                            onGooglePartnerSuccess(tiendaExistente)
                                        },
                                        onNoRegistrado = {
                                            correoPersonal = perfil.correo
                                            duenoNombre = perfil.nombre
                                            vinculadoConGoogle = true
                                            esRegistro = true
                                        }
                                    )
                                }.onFailure { err ->
                                    tiendaViewModel.setErrorPartner(err.message)
                                }
                            }
                        },
                        enabled = !cargando && !googleCargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        if (googleCargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = VerdeAbierto,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("G", color = CoralPrimario, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Continuar con Google", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                } else {
                    if (vinculadoConGoogle) {
                        BannerEstado(
                            texto = "Cuenta Google vinculada ($correoPersonal). Completa los datos de tu local para finalizar.",
                            esError = false
                        )
                    }

                    CampoTextoDark(
                        valor = nombreLocal,
                        onValorCambio = { nombreLocal = it },
                        etiqueta = "Nombre comercial del local",
                        acentoColor = VerdeAbierto,
                        icono = { Icon(Icons.Default.Home, contentDescription = null, tint = VerdeAbierto) }
                    )

                    Text("Rubro del negocio", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categorias.forEach { cat ->
                            FilterChip(
                                selected = categoriaSeleccionada == cat,
                                onClick = { categoriaSeleccionada = cat },
                                label = {
                                    Text(
                                        text = if (cat == "Otro") "+ Otro rubro" else cat,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VerdeAbierto,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    if (categoriaSeleccionada == "Otro") {
                        CampoTextoDark(
                            valor = categoriaPersonalizada,
                            onValorCambio = { categoriaPersonalizada = it },
                            etiqueta = "Especifica el rubro (ej. Institución Educativa)",
                            acentoColor = VerdeAbierto,
                            icono = { Icon(Icons.Default.Category, contentDescription = null, tint = VerdeAbierto) }
                        )
                    }

                    CampoTextoDark(
                        valor = direccion,
                        onValorCambio = { direccion = it },
                        etiqueta = "Dirección exacta (Ej. Av. Larco 450)",
                        acentoColor = VerdeAbierto,
                        icono = { Icon(Icons.Default.Place, contentDescription = null, tint = VerdeAbierto) },
                        trailing = {
                            IconButton(onClick = { mostrarSelectorMapa = true }) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "Ubicar en mapa",
                                    tint = VerdeAbierto
                                )
                            }
                        }
                    )

                    OutlinedButton(
                        onClick = { mostrarSelectorMapa = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VerdeAbierto.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = VerdeAbierto, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (latitudSeleccionada != null)
                                "Ubicación fijada en mapa (${String.format("%.4f", latitudSeleccionada)}, ${String.format("%.4f", longitudSeleccionada)})"
                            else
                                "Fijar punto exacto en el mapa",
                            color = VerdeAbierto,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    CampoTextoDark(
                        valor = distrito,
                        onValorCambio = { distrito = it },
                        etiqueta = "Distrito",
                        acentoColor = VerdeAbierto
                    )

                    Text("Modalidad nocturna", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        modalidades.forEach { mod ->
                            FilterChip(
                                selected = modalidadSeleccionada == mod,
                                onClick = { modalidadSeleccionada = mod },
                                label = { Text(mod, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VerdeAbierto,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    CampoTextoDark(
                        valor = duenoNombre,
                        onValorCambio = { duenoNombre = it },
                        etiqueta = "Nombre del titular / responsable",
                        acentoColor = VerdeAbierto,
                        icono = { Icon(Icons.Default.Person, contentDescription = null, tint = VerdeAbierto) }
                    )

                    CampoTextoDark(
                        valor = rucODni,
                        onValorCambio = { if (it.length <= 11) rucODni = it },
                        etiqueta = "RUC (11 dígitos) o DNI (8 dígitos)",
                        acentoColor = VerdeAbierto,
                        keyboardType = KeyboardType.Number
                    )

                    CampoTextoDark(
                        valor = correoPersonal,
                        onValorCambio = { correoPersonal = it },
                        etiqueta = "Correo personal del dueño",
                        acentoColor = VerdeAbierto,
                        habilitado = !vinculadoConGoogle,
                        keyboardType = KeyboardType.Email,
                        icono = { Icon(Icons.Default.Email, contentDescription = null, tint = VerdeAbierto) }
                    )

                    CampoTextoDark(
                        valor = telefono,
                        onValorCambio = { telefono = it },
                        etiqueta = "Teléfono / WhatsApp del local",
                        acentoColor = VerdeAbierto,
                        keyboardType = KeyboardType.Phone,
                        icono = { Icon(Icons.Default.Phone, contentDescription = null, tint = VerdeAbierto) }
                    )

                    CampoTextoDark(
                        valor = passwordRegistro,
                        onValorCambio = { passwordRegistro = it },
                        etiqueta = if (vinculadoConGoogle) "Contraseña de respaldo (opcional)" else "Contraseña de acceso",
                        acentoColor = VerdeAbierto,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = PasswordVisualTransformation(),
                        icono = { Icon(Icons.Default.Lock, contentDescription = null, tint = VerdeAbierto) }
                    )

                    errorActual?.let { BannerEstado(texto = it, esError = true) }

                    Button(
                        onClick = {
                            val rubroFinal = if (categoriaSeleccionada == "Otro") {
                                categoriaPersonalizada.trim()
                            } else {
                                categoriaSeleccionada
                            }

                            when {
                                nombreLocal.isBlank() || direccion.isBlank() ->
                                    tiendaViewModel.setErrorPartner("Completa el nombre y dirección del local")
                                rubroFinal.isBlank() ->
                                    tiendaViewModel.setErrorPartner("Escribe el rubro de tu negocio o institución")
                                rucODni.length !in listOf(8, 11) ->
                                    tiendaViewModel.setErrorPartner("Ingresa un DNI (8 dígitos) o RUC (11 dígitos) válido")
                                !correoPersonal.contains("@") ->
                                    tiendaViewModel.setErrorPartner("Ingresa un correo personal válido para recuperar tu cuenta")
                                !vinculadoConGoogle && passwordRegistro.length < 4 ->
                                    tiendaViewModel.setErrorPartner("Crea una contraseña de al menos 4 caracteres")
                                else -> {
                                    scope.launch {
                                        // Si el usuario escribió la dirección manualmente sin abrir el mapa, geocodifica ese texto
                                        val coordsResueltas = if (latitudSeleccionada != null && longitudSeleccionada != null) {
                                            Pair(latitudSeleccionada!!, longitudSeleccionada!!)
                                        } else {
                                            val buscada = tiendaViewModel.locationHelper.buscarCoordenadasPorDireccion(
                                                "${direccion.trim()}, ${distrito.trim()}"
                                            )
                                            Pair(
                                                buscada?.latitud ?: ubicacionActual?.latitud ?: -12.1191,
                                                buscada?.longitud ?: ubicacionActual?.longitud ?: -77.0305
                                            )
                                        }

                                        val esRuc = rucODni.length == 11
                                        val nuevaTienda = Tienda(
                                            id = "",
                                            nombre = nombreLocal.trim(),
                                            categoria = rubroFinal,
                                            direccion = direccion.trim(),
                                            distrito = distrito.trim(),
                                            modalidad = modalidadSeleccionada,
                                            modalidadVentanilla = modalidadSeleccionada,
                                            telefono = telefono.trim().ifBlank { "987654321" },
                                            ruc = if (esRuc) rucODni.trim() else "",
                                            dniTitular = if (!esRuc) rucODni.trim() else "",
                                            duenoNombre = duenoNombre.trim(),
                                            correo = correoPersonal.trim().lowercase(),
                                            authProvider = if (vinculadoConGoogle) "GOOGLE" else "LOCAL",
                                            password = passwordRegistro.trim(),
                                            rucVerificado = true,
                                            estado = "ABIERTO",
                                            latitud = coordsResueltas.first,
                                            longitud = coordsResueltas.second
                                        )
                                        onRegistrarNegocio(nuevaTienda, true)
                                    }
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeAbierto,
                            contentColor = Color.White
                        )
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text("Registrar y abrir mi panel", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }

    // ==================== SELECTOR INTERACTIVO DE MAPA ====================
    if (mostrarSelectorMapa) {
        SelectorUbicacionMapaDialog(
            direccionInicial = direccion,
            latInicial = latitudSeleccionada ?: ubicacionActual?.latitud ?: -12.1191,
            lngInicial = longitudSeleccionada ?: ubicacionActual?.longitud ?: -77.0305,
            locationHelper = tiendaViewModel.locationHelper,
            onObtenerGps = onObtenerUbicacionGps,
            ubicacionGpsActual = ubicacionActual,
            onDismiss = { mostrarSelectorMapa = false },
            onConfirmar = { ubicacionElegida ->
                latitudSeleccionada = ubicacionElegida.latitud
                longitudSeleccionada = ubicacionElegida.longitud
                direccion = ubicacionElegida.direccionCompleta
                distrito = ubicacionElegida.distritoTexto
                mostrarSelectorMapa = false
            }
        )
    }

    if (mostrarModalRecuperar) {
        AlertDialog(
            onDismissRequest = { if (!cargando) mostrarModalRecuperar = false },
            title = {
                Text(
                    text = if (pasoOtpEnviado) "Código de verificación" else "Recuperar acceso Partner",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (pasoOtpEnviado)
                            "Ingresa el código de 6 dígitos enviado a tu correo personal y define tu nueva contraseña."
                        else
                            "Ingresa el correo personal asociado a tu negocio para enviarte un código.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    CampoTextoDark(
                        valor = correoRecuperar,
                        onValorCambio = { correoRecuperar = it },
                        etiqueta = "Correo personal del negocio",
                        acentoColor = VerdeAbierto,
                        habilitado = !pasoOtpEnviado,
                        keyboardType = KeyboardType.Email
                    )

                    if (pasoOtpEnviado) {
                        CampoTextoDark(
                            valor = codigoOtp,
                            onValorCambio = { if (it.length <= 6) codigoOtp = it },
                            etiqueta = "Código de 6 dígitos",
                            acentoColor = VerdeAbierto,
                            keyboardType = KeyboardType.Number
                        )
                        CampoTextoDark(
                            valor = nuevaPassword,
                            onValorCambio = { nuevaPassword = it },
                            etiqueta = "Nueva contraseña",
                            acentoColor = VerdeAbierto,
                            keyboardType = KeyboardType.Password,
                            visualTransformation = PasswordVisualTransformation()
                        )
                    }

                    errorActual?.let { BannerEstado(texto = it, esError = true) }
                    mensajeExito?.let { BannerEstado(texto = it, esError = false) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!pasoOtpEnviado) {
                            if (correoRecuperar.isBlank()) {
                                tiendaViewModel.setErrorPartner("Ingresa tu correo personal")
                            } else {
                                tiendaViewModel.solicitarRecuperacionPartner(correoRecuperar) {
                                    pasoOtpEnviado = true
                                }
                            }
                        } else {
                            if (codigoOtp.length < 6 || nuevaPassword.length < 4) {
                                tiendaViewModel.setErrorPartner("Ingresa el código de 6 dígitos y una nueva clave")
                            } else {
                                tiendaViewModel.restablecerPasswordPartner(correoRecuperar, codigoOtp, nuevaPassword) {
                                    mostrarModalRecuperar = false
                                    identificadorLogin = correoRecuperar
                                    passwordLogin = ""
                                }
                            }
                        }
                    },
                    enabled = !cargando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeAbierto,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (cargando) "Procesando..." else if (pasoOtpEnviado) "Guardar clave" else "Enviar código",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onLimpiarError()
                        tiendaViewModel.limpiarMensajes()
                        mostrarModalRecuperar = false
                    },
                    enabled = !cargando
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SelectorUbicacionMapaDialog(
    direccionInicial: String,
    latInicial: Double,
    lngInicial: Double,
    locationHelper: LocationHelper,
    onObtenerGps: () -> Unit,
    ubicacionGpsActual: UbicacionActual?,
    onDismiss: () -> Unit,
    onConfirmar: (UbicacionActual) -> Unit
) {
    val scope = rememberCoroutineScope()
    var busqueda by remember { mutableStateOf(direccionInicial) }
    var puntoSeleccionado by remember { mutableStateOf(LatLng(latInicial, lngInicial)) }
    var direccionDetectada by remember { mutableStateOf(direccionInicial) }
    var distritoDetectado by remember { mutableStateOf("") }
    var buscando by remember { mutableStateOf(false) }
    var mensajeBusqueda by remember { mutableStateOf<String?>(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(puntoSeleccionado, 16.5f)
    }
    val markerState = remember { MarkerState(position = puntoSeleccionado) }

    LaunchedEffect(puntoSeleccionado) {
        markerState.position = puntoSeleccionado
        val detalles = locationHelper.obtenerDetallesPorCoordenadas(
            puntoSeleccionado.latitude,
            puntoSeleccionado.longitude
        )
        if (direccionDetectada.isBlank()) {
            direccionDetectada = detalles.direccionCompleta
        }
        distritoDetectado = detalles.distritoTexto
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.86f),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ubica tu local en el mapa",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Busca la dirección o toca el punto exacto donde está la puerta",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                // Buscador de dirección dentro del mapa
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    singleLine = true,
                    placeholder = { Text("Ej. Av. Cascanueces 2221, Santa Anita", fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(
                            enabled = !buscando && busqueda.isNotBlank(),
                            onClick = {
                                scope.launch {
                                    buscando = true
                                    mensajeBusqueda = null
                                    val encontrada = locationHelper.buscarCoordenadasPorDireccion(busqueda)
                                    buscando = false
                                    if (encontrada != null) {
                                        val nuevoLatLng = LatLng(encontrada.latitud, encontrada.longitud)
                                        puntoSeleccionado = nuevoLatLng
                                        direccionDetectada = encontrada.direccionCompleta
                                        distritoDetectado = encontrada.distritoTexto
                                        cameraPositionState.animate(
                                            CameraUpdateFactory.newLatLngZoom(nuevoLatLng, 17f)
                                        )
                                    } else {
                                        mensajeBusqueda = "No se encontró esa dirección; toca el punto directamente en el mapa."
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar dirección", tint = VerdeAbierto)
                        }
                    }
                )

                mensajeBusqueda?.let {
                    Text(it, fontSize = 11.sp, color = CoralPrimario)
                }

                // Mapa interactivo donde tocar mueve el pin
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        uiSettings = MapUiSettings(zoomControlsEnabled = true),
                        onMapClick = { latLng ->
                            puntoSeleccionado = latLng
                            scope.launch {
                                val det = locationHelper.obtenerDetallesPorCoordenadas(latLng.latitude, latLng.longitude)
                                direccionDetectada = det.direccionCompleta
                                distritoDetectado = det.distritoTexto
                            }
                        }
                    ) {
                        Marker(
                            state = markerState,
                            title = "Ubicación del local",
                            snippet = direccionDetectada,
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                        )
                    }

                    // Botón flotante para ir a mi ubicación GPS actual
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(40.dp)
                    ) {
                        IconButton(onClick = {
                            onObtenerGps()
                            ubicacionGpsActual?.let { gps ->
                                val gpsLatLng = LatLng(gps.latitud, gps.longitud)
                                puntoSeleccionado = gpsLatLng
                                direccionDetectada = gps.direccionCompleta
                                distritoDetectado = gps.distritoTexto
                                scope.launch {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(gpsLatLng, 17f)
                                    )
                                }
                            }
                        }) {
                            Icon(Icons.Default.MyLocation, contentDescription = "Mi GPS", tint = VerdeAbierto)
                        }
                    }
                }

                // Campo editable final de la dirección seleccionada
                OutlinedTextField(
                    value = direccionDetectada,
                    onValueChange = { direccionDetectada = it },
                    label = { Text("Dirección a guardar", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onConfirmar(
                            UbicacionActual(
                                latitud = puntoSeleccionado.latitude,
                                longitud = puntoSeleccionado.longitude,
                                distritoTexto = distritoDetectado.ifBlank { "Lima" },
                                direccionCompleta = direccionDetectada.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeAbierto, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Confirmar esta ubicación", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}