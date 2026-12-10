package com.jmore.proyecto_final_2750.presentation.screens.partner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.jmore.proyecto_final_2750.data.local.ImageUploadHelper
import com.jmore.proyecto_final_2750.domain.model.Conversacion
import com.jmore.proyecto_final_2750.presentation.common.PREFIJO_IMG_CHAT
import com.jmore.proyecto_final_2750.presentation.common.esMensajeImagen
import com.jmore.proyecto_final_2750.presentation.common.extraerUrlImagenChat
import com.jmore.proyecto_final_2750.presentation.common.resumenUltimoMensaje
import com.jmore.proyecto_final_2750.presentation.viewmodel.TiendaViewModel
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeFondoSuave
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PartnerChatsScreen(
    conversaciones: List<Conversacion>,
    onRecargar: () -> Unit,
    onRespuestaRapida: (String, String) -> Unit,
    onAbrirConversacion: (String) -> Unit
) {
    val filtros = listOf("Todos", "Sin leer", "En camino")
    var filtroSeleccionado by remember { mutableStateOf("Todos") }

    LaunchedEffect(Unit) {
        while (true) {
            onRecargar()
            delay(6000L)
        }
    }

    val filtradas = conversaciones.filter {
        when (filtroSeleccionado) {
            "Sin leer" -> it.noLeidosPartner > 0
            "En camino" -> it.enCamino
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mensajes y Consultas",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Clientes consultando stock en vivo",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRecargar) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtros) { filtro ->
                    val selected = filtro == filtroSeleccionado
                    FilterChip(
                        selected = selected,
                        onClick = { filtroSeleccionado = filtro },
                        label = { Text(filtro, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoralPrimario,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (filtradas.isEmpty()) {
            item {
                Text(
                    text = "Aún no hay consultas de clientes para este filtro.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }

        items(filtradas, key = { it.chatId }) { item ->
            val iniciales = item.clienteNombre.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .take(2)
                .joinToString("")
                .ifBlank { "CL" }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAbrirConversacion(item.chatId) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = CoralPrimario.copy(alpha = 0.16f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = iniciales,
                                    color = CoralPrimario,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.clienteNombre,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.NearMe,
                                        contentDescription = null,
                                        tint = CoralPrimario,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = " ${item.distancia}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = item.hora,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralPrimario
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.ultimoMensaje.resumenUltimoMensaje(),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (item.enCamino) {
                                Surface(shape = CircleShape, color = VerdeFondoSuave) {
                                    Text(
                                        text = "En camino",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00695C),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (item.noLeidosPartner > 0) {
                                Surface(shape = CircleShape, color = CoralPrimario) {
                                    Text(
                                        text = "${item.noLeidosPartner} nuevo",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.clickable {
                                onRespuestaRapida(item.chatId, "¡Sí tenemos stock! Te esperamos en ventanilla.")
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = CoralPrimario,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Responder \"Sí hay\"",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerChatDetalleScreen(
    conversacion: Conversacion?,
    enviando: Boolean,
    onRecargar: () -> Unit,
    onEnviarRespuesta: (String) -> Unit,
    onBack: () -> Unit,
    tiendaViewModel: TiendaViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val nombreCliente = conversacion?.clienteNombre ?: "Cliente"
    val mensajes = conversacion?.mensajes ?: emptyList()

    var subiendoFoto by remember { mutableStateOf(false) }
    var fotoAmpliadaUrl by remember { mutableStateOf<String?>(null) }

    val selectorFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                subiendoFoto = true
                val base64 = ImageUploadHelper.uriABase64Comprimido(context, uri)
                if (base64 != null) {
                    tiendaViewModel.subirImagen(
                        imagenBase64 = base64,
                        carpeta = "chats",
                        onExito = { url ->
                            subiendoFoto = false
                            onEnviarRespuesta("$PREFIJO_IMG_CHAT$url")
                        },
                        onError = {
                            subiendoFoto = false
                        }
                    )
                } else {
                    subiendoFoto = false
                }
            }
        }
    }

    LaunchedEffect(conversacion?.chatId) {
        while (true) {
            onRecargar()
            delay(4500L)
        }
    }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) {
            listState.animateScrollToItem(mensajes.lastIndex)
        }
    }

    var input by remember { mutableStateOf("") }
    val respuestasRapidas = listOf("Sí, tenemos stock", "Aceptamos Yape / Plin", "Te lo separamos 20 min")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 14.dp, top = 34.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = nombreCliente,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(shape = CircleShape, color = VerdeFondoSuave) {
                            Text(
                                text = "CERCANO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00695C),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${conversacion?.distancia ?: "A 350m"} de tu local",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRecargar) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mensajes) { msg ->
                val esDueno = msg.emisor == "PARTNER"
                val esImagen = msg.texto.esMensajeImagen()

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (esDueno) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (esDueno) 18.dp else 4.dp,
                            bottomEnd = if (esDueno) 4.dp else 18.dp
                        ),
                        color = if (esDueno) CoralPrimario else MaterialTheme.colorScheme.surface,
                        border = if (esDueno) null else BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier.fillMaxWidth(0.84f)
                    ) {
                        Column(modifier = Modifier.padding(if (esImagen) 8.dp else 14.dp)) {
                            if (esImagen) {
                                val url = msg.texto.extraerUrlImagenChat()
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Foto enviada",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { fotoAmpliadaUrl = url }
                                )
                            } else {
                                Text(
                                    text = msg.texto,
                                    color = if (esDueno) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.hora,
                                fontSize = 10.sp,
                                color = if (esDueno) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(horizontal = if (esImagen) 4.dp else 0.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(respuestasRapidas) { chip ->
                AssistChip(
                    enabled = !enviando && !subiendoFoto,
                    onClick = { onEnviarRespuesta(chip) },
                    label = { Text(chip, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                enabled = !enviando && !subiendoFoto,
                onClick = {
                    selectorFotoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                if (subiendoFoto) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = CoralPrimario,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Enviar foto",
                        tint = CoralPrimario
                    )
                }
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Responder al cliente...", fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = CoralPrimario,
                modifier = Modifier.size(46.dp)
            ) {
                IconButton(
                    enabled = !enviando && !subiendoFoto && input.isNotBlank(),
                    onClick = {
                        onEnviarRespuesta(input)
                        input = ""
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (fotoAmpliadaUrl != null) {
        Dialog(
            onDismissRequest = { fotoAmpliadaUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { fotoAmpliadaUrl = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = fotoAmpliadaUrl,
                    contentDescription = "Foto ampliada",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                IconButton(
                    onClick = { fotoAmpliadaUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 36.dp, end = 16.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                }
            }
        }
    }
}