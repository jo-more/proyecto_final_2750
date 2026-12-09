package com.jmore.proyecto_final_2750.presentation.screens.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jmore.proyecto_final_2750.data.local.GoogleAuthHelper
import com.jmore.proyecto_final_2750.domain.model.Usuario
import com.jmore.proyecto_final_2750.presentation.viewmodel.AuthViewModel
import com.jmore.proyecto_final_2750.ui.theme.AmarilloAlerta
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    isLoading: Boolean = false,
    errorMensaje: String? = null,
    isDarkMode: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onBack: () -> Unit = {},
    onLimpiarError: () -> Unit = {},
    onLogin: (String, String) -> Unit = { _, _ -> },
    onRegistro: (String, String, String) -> Unit = { _, _, _ -> },
    onInvitado: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
    onGoogleLoginSuccess: (Usuario) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vmLoading by authViewModel.isLoading.collectAsState()
    val vmError by authViewModel.errorAuth.collectAsState()
    val mensajeExito by authViewModel.mensajeExito.collectAsState()

    val cargando = isLoading || vmLoading
    val errorActual = errorMensaje ?: vmError

    var esRegistro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mostrarPassword by remember { mutableStateOf(false) }
    var googleCargando by remember { mutableStateOf(false) }

    var mostrarModalRecuperar by remember { mutableStateOf(false) }
    var correoRecuperar by remember { mutableStateOf("") }
    var codigoOtp by remember { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }
    var pasoOtpEnviado by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = MaterialTheme.colorScheme.onBackground
                )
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

        Surface(
            color = CoralPrimario.copy(alpha = 0.12f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CoralPrimario.copy(alpha = 0.35f))
        ) {
            Text(
                text = "TURNO 24 • CLIENTE",
                color = CoralPrimario,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (esRegistro) "Crea tu cuenta" else "Bienvenido de vuelta",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Encuentra boticas, minimarkets y comida abierta toda la noche",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            TabChip(
                texto = "Iniciar Sesión",
                seleccionado = !esRegistro,
                acentoColor = CoralPrimario,
                modifier = Modifier.weight(1f)
            ) {
                esRegistro = false
                onLimpiarError()
                authViewModel.limpiarMensajes()
            }
            TabChip(
                texto = "Registrarme",
                seleccionado = esRegistro,
                acentoColor = CoralPrimario,
                modifier = Modifier.weight(1f)
            ) {
                esRegistro = true
                onLimpiarError()
                authViewModel.limpiarMensajes()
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
                if (esRegistro) {
                    CampoTextoDark(
                        valor = nombre,
                        onValorCambio = { nombre = it },
                        etiqueta = "Nombre completo",
                        acentoColor = CoralPrimario,
                        icono = { Icon(Icons.Default.Person, contentDescription = null, tint = CoralPrimario) }
                    )
                }

                CampoTextoDark(
                    valor = correo,
                    onValorCambio = { correo = it },
                    etiqueta = "Correo electrónico",
                    acentoColor = CoralPrimario,
                    keyboardType = KeyboardType.Email,
                    icono = { Icon(Icons.Default.Email, contentDescription = null, tint = CoralPrimario) }
                )

                CampoTextoDark(
                    valor = password,
                    onValorCambio = { password = it },
                    etiqueta = "Contraseña",
                    acentoColor = CoralPrimario,
                    keyboardType = KeyboardType.Password,
                    visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    icono = { Icon(Icons.Default.Lock, contentDescription = null, tint = CoralPrimario) },
                    trailing = {
                        TextButton(onClick = { mostrarPassword = !mostrarPassword }) {
                            Text(
                                text = if (mostrarPassword) "Ocultar" else "Ver",
                                color = CoralPrimario,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )

                if (!esRegistro) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            color = CoralPrimario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                onLimpiarError()
                                authViewModel.limpiarMensajes()
                                correoRecuperar = correo
                                codigoOtp = ""
                                nuevaPassword = ""
                                pasoOtpEnviado = false
                                mostrarModalRecuperar = true
                            }
                        )
                    }
                }

                errorActual?.let { BannerEstado(texto = it, esError = true) }
                mensajeExito?.let { BannerEstado(texto = it, esError = false) }

                Button(
                    onClick = {
                        if (esRegistro) {
                            if (nombre.isBlank() || correo.isBlank() || password.length < 4) {
                                authViewModel.setError("Completa nombre, correo y una clave de al menos 4 caracteres")
                            } else {
                                onRegistro(nombre, correo, password)
                            }
                        } else {
                            if (correo.isBlank() || password.isBlank()) {
                                authViewModel.setError("Ingresa tu correo y contraseña")
                            } else {
                                onLogin(correo, password)
                            }
                        }
                    },
                    enabled = !cargando && !googleCargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPrimario,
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
                        Text(
                            text = if (esRegistro) "Crear cuenta y entrar" else "Ingresar",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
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
                        text = "  o continúa con  ",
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
                        authViewModel.limpiarMensajes()
                        scope.launch {
                            googleCargando = true
                            val res = GoogleAuthHelper.iniciarConGoogle(context)
                            googleCargando = false
                            res.onSuccess { perfil ->
                                authViewModel.loginConGoogle(perfil.correo, perfil.nombre) { user ->
                                    onGoogleLoginSuccess(user)
                                }
                            }.onFailure { err ->
                                authViewModel.setError(err.message)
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
                            color = CoralPrimario,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("G", color = CoralPrimario, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continuar con Google", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(onClick = onInvitado) {
            Text(
                text = "Explorar locales como invitado →",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (mostrarModalRecuperar) {
        AlertDialog(
            onDismissRequest = { if (!cargando) mostrarModalRecuperar = false },
            title = {
                Text(
                    text = if (pasoOtpEnviado) "Ingresa el código recibido" else "Recuperar contraseña",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (pasoOtpEnviado)
                            "Revisa tu bandeja de correo e ingresa el código de 6 dígitos junto con tu nueva clave."
                        else
                            "Te enviaremos un código de 6 dígitos a tu correo registrado.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    CampoTextoDark(
                        valor = correoRecuperar,
                        onValorCambio = { correoRecuperar = it },
                        etiqueta = "Correo electrónico",
                        acentoColor = CoralPrimario,
                        habilitado = !pasoOtpEnviado,
                        keyboardType = KeyboardType.Email
                    )

                    if (pasoOtpEnviado) {
                        CampoTextoDark(
                            valor = codigoOtp,
                            onValorCambio = { if (it.length <= 6) codigoOtp = it },
                            etiqueta = "Código de 6 dígitos",
                            acentoColor = CoralPrimario,
                            keyboardType = KeyboardType.Number
                        )
                        CampoTextoDark(
                            valor = nuevaPassword,
                            onValorCambio = { nuevaPassword = it },
                            etiqueta = "Nueva contraseña",
                            acentoColor = CoralPrimario,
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
                                authViewModel.setError("Escribe tu correo")
                            } else {
                                authViewModel.solicitarRecuperacion(correoRecuperar) {
                                    pasoOtpEnviado = true
                                }
                            }
                        } else {
                            if (codigoOtp.length < 6 || nuevaPassword.length < 4) {
                                authViewModel.setError("Ingresa el código de 6 dígitos y una nueva clave")
                            } else {
                                authViewModel.restablecerPassword(correoRecuperar, codigoOtp, nuevaPassword) {
                                    mostrarModalRecuperar = false
                                    correo = correoRecuperar
                                    password = ""
                                }
                            }
                        }
                    },
                    enabled = !cargando,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario, contentColor = Color.White)
                ) {
                    Text(
                        text = if (cargando) "Procesando..." else if (pasoOtpEnviado) "Cambiar clave" else "Enviar código",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onLimpiarError()
                        authViewModel.limpiarMensajes()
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
internal fun TabChip(
    texto: String,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    acentoColor: Color = CoralPrimario,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (seleccionado) acentoColor else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = texto,
                color = if (seleccionado) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
internal fun CampoTextoDark(
    valor: String,
    onValorCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    acentoColor: Color = CoralPrimario,
    habilitado: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    icono: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorCambio,
        enabled = habilitado,
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        label = { Text(etiqueta, fontSize = 13.sp) },
        leadingIcon = icono,
        trailingIcon = trailing,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = acentoColor,
            focusedLabelColor = acentoColor,
            cursorColor = acentoColor
        )
    )
}

@Composable
internal fun BannerEstado(texto: String, esError: Boolean) {
    val color = if (esError) Color(0xFFB3261E) else VerdeAbierto
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = texto,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}