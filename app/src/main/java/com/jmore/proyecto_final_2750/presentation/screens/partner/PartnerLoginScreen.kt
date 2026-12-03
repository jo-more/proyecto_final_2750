package com.jmore.proyecto_final_2750.presentation.screens.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.ui.theme.AmarilloAlerta
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.FondoNoche
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import com.jmore.proyecto_final_2750.ui.theme.VerdeFondoSuave

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerLoginScreen(
    isLoading: Boolean,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
    onIniciarSesion: (String) -> Unit,
    onRegistrarNegocio: (Tienda, () -> Unit) -> Unit,
    onIrAlPanel: () -> Unit
) {
    var esIniciarSesion by remember { mutableStateOf(true) }
    var negocioRegistrado by remember { mutableStateOf<Tienda?>(null) }

    // Campos Login
    var rucLogin by remember { mutableStateOf("20609876543") }
    var claveLogin by remember { mutableStateOf("12345678") }
    var mostrarClave by remember { mutableStateOf(false) }

    // Campos Registro Negocio
    var duenoNombre by remember { mutableStateOf("") }
    var dniTitular by remember { mutableStateOf("") }
    var rucNegocio by remember { mutableStateOf("") }
    var nombreTienda by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Minimarket") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var distrito by remember { mutableStateOf("Los Olivos") }
    var modalidadVentanilla by remember { mutableStateOf("Ventanilla nocturna reforzada con timbre") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val categorias = listOf("Minimarket", "Farmacia", "Comida", "Grifo")

    // Pantalla de éxito tras registrar negocio (según Figma)
    if (negocioRegistrado != null) {
        val tienda = negocioRegistrado!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = VerdeFondoSuave,
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = VerdeAbierto,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = CircleShape,
                color = VerdeFondoSuave
            ) {
                Text(
                    text = "✓ ¡REGISTRO CON ÉXITO!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00695C),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "¡Bienvenido a Turno 24,\n${tienda.duenoNombre.substringBefore(" ")}!",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Tu negocio ${tienda.nombre} ya está validado y guardado en la nube listo para recibir clientes.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tienda.nombre,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ResumenRegistroItem("IDENTIFICACIÓN FISCAL", "RUC ${tienda.ruc} — Habido SUNAT")
                    ResumenRegistroItem("UBICACIÓN DE DESPACHO", "${tienda.direccion}, ${tienda.distrito}")
                    ResumenRegistroItem("DESPACHO NOCTURNO", tienda.modalidadVentanilla)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = FondoNoche)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Consejo Nocturno",
                        color = AmarilloAlerta,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Mantén tu interruptor en \"Abierto\" durante tus horas de atención para aparecer en los primeros lugares del mapa.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onIrAlPanel,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Ir a mi Panel de Control", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // Cabecera
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Portal Partner 24/7",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Gestión oficial de comercios verificados",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = AmarilloAlerta.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Tema",
                        tint = AmarilloAlerta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selector pestañas: Iniciar Sesión / Registrar Negocio
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                PartnerTabButton(
                    texto = "Iniciar Sesión",
                    seleccionado = esIniciarSesion,
                    modifier = Modifier.weight(1f),
                    onClick = { esIniciarSesion = true; errorMsg = null }
                )
                PartnerTabButton(
                    texto = "Registrar Negocio",
                    seleccionado = !esIniciarSesion,
                    modifier = Modifier.weight(1f),
                    onClick = { esIniciarSesion = false; errorMsg = null }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Banner de verificación SUNAT
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VerdeFondoSuave.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, VerdeAbierto.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = VerdeAbierto,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (esIniciarSesion)
                        "Acceso exclusivo para comercios con RUC activo en SUNAT."
                    else
                        "Verificación SUNAT / RENIEC oficial para seguridad nocturna.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF004D40)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (esIniciarSesion) {
            // FORMULARIO LOGIN PARTNER
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = rucLogin,
                        onValueChange = { rucLogin = it; errorMsg = null },
                        label = { Text("RUC o Nombre del Comercio") },
                        leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = claveLogin,
                        onValueChange = { claveLogin = it; errorMsg = null },
                        label = { Text("Contraseña de acceso") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { mostrarClave = !mostrarClave }) {
                                Icon(
                                    imageVector = if (mostrarClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (rucLogin.isBlank() || claveLogin.isBlank()) {
                                errorMsg = "Ingresa tu RUC y contraseña."
                            } else {
                                onIniciarSesion(rucLogin)
                                onIrAlPanel()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Ingresar a mi Panel", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "¿Nuevo negocio? Registra y verifica tu tienda aquí",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralPrimario,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { esIniciarSesion = false }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Resumen de beneficios Partner (sin controles del dashboard mezclados)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = FondoNoche)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "QUÉ PUEDES CONTROLAR EN TU PORTAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmarilloAlerta
                    )
                    Text(
                        text = "• Switch en vivo: Abierto, Cierra en 30m o Cerrado.\n• Stock rápido de madrugada visible para clientes.\n• Chat directo con clientes cercanos en camino.",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        } else {
            // FORMULARIO REGISTRO NEGOCIO (POST /tiendas en AWS)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Datos del Titular y Negocio",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = duenoNombre,
                        onValueChange = { duenoNombre = it; errorMsg = null },
                        label = { Text("Nombre del Dueño / Titular *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = dniTitular,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) dniTitular = it; errorMsg = null },
                        label = { Text("DNI del Titular (8 dígitos) *") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        trailingIcon = {
                            if (dniTitular.length == 8) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerdeAbierto)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = rucNegocio,
                        onValueChange = { if (it.length <= 11 && it.all(Char::isDigit)) rucNegocio = it; errorMsg = null },
                        label = { Text("RUC del Negocio (11 dígitos) *") },
                        trailingIcon = {
                            if (rucNegocio.length == 11) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = VerdeAbierto,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = "Habido ✓",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nombreTienda,
                        onValueChange = { nombreTienda = it; errorMsg = null },
                        label = { Text("Nombre Comercial de la Tienda *") },
                        leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Categoría Principal Nocturna",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categorias.forEach { cat ->
                            val selected = categoria == cat
                            FilterChip(
                                selected = selected,
                                onClick = { categoria = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoralPrimario,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono / WhatsApp de Pedidos *") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it; errorMsg = null },
                        label = { Text("Dirección exacta del local *") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = distrito,
                        onValueChange = { distrito = it },
                        label = { Text("Distrito") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = modalidadVentanilla,
                        onValueChange = { modalidadVentanilla = it },
                        label = { Text("Modalidad de atención nocturna") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Button(
                        enabled = !isLoading,
                        onClick = {
                            when {
                                duenoNombre.isBlank() || nombreTienda.isBlank() || direccion.isBlank() ->
                                    errorMsg = "Completa nombre del titular, nombre comercial y dirección."
                                dniTitular.length != 8 ->
                                    errorMsg = "El DNI debe tener exactamente 8 dígitos."
                                rucNegocio.length != 11 ->
                                    errorMsg = "El RUC debe tener exactamente 11 dígitos."
                                else -> {
                                    val nueva = Tienda(
                                        id = "",
                                        nombre = nombreTienda.trim(),
                                        categoria = categoria,
                                        ruc = rucNegocio,
                                        dniTitular = dniTitular,
                                        duenoNombre = duenoNombre.trim(),
                                        rucVerificado = true,
                                        direccion = direccion.trim(),
                                        distrito = distrito.trim().ifBlank { "Lima" },
                                        distancia = "250 m",
                                        telefono = telefono.trim(),
                                        horario = "24 Horas",
                                        atencionVentanilla = true,
                                        modalidadVentanilla = modalidadVentanilla.trim(),
                                        estado = "ABIERTO",
                                        metodosPago = listOf("Yape / Plin", "Efectivo"),
                                        ultimaConfirmacion = "Verificado recién"
                                    )
                                    onRegistrarNegocio(nueva) {
                                        negocioRegistrado = nueva
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text("Validar y Registrar Negocio", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PartnerTabButton(
    texto: String,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (seleccionado) CoralPrimario.copy(alpha = 0.14f) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            fontSize = 13.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
            color = if (seleccionado) CoralPrimario else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ResumenRegistroItem(titulo: String, valor: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = titulo,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}