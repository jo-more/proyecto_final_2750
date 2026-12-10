package com.jmore.proyecto_final_2750.presentation.screens.chat

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.jmore.proyecto_final_2750.data.local.ImageUploadHelper
import com.jmore.proyecto_final_2750.domain.model.Conversacion
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.presentation.common.ImagenONull
import com.jmore.proyecto_final_2750.presentation.common.PREFIJO_IMG_CHAT
import com.jmore.proyecto_final_2750.presentation.common.esMensajeImagen
import com.jmore.proyecto_final_2750.presentation.common.extraerUrlImagenChat
import com.jmore.proyecto_final_2750.presentation.viewmodel.TiendaViewModel
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatTiendaScreen(
    tienda: Tienda?,
    conversacion: Conversacion?,
    enviando: Boolean,
    onRecargar: () -> Unit,
    onEnviarMensaje: (String) -> Unit,
    onBack: () -> Unit,
    onMarcarLeido: () -> Unit = {},
    onOcultarChat: (() -> Unit)? = null,
    tiendaViewModel: TiendaViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val nombreTienda = tienda?.nombre ?: "Local 24/7"
    val telefonoTienda = tienda?.telefono ?: "987654321"
    val mensajes = conversacion?.mensajes ?: emptyList()

    var confirmarOcultar by remember { mutableStateOf(false) }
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
                            onEnviarMensaje("$PREFIJO_IMG_CHAT$url")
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

    LaunchedEffect(tienda?.id) {
        while (true) {
            onRecargar()
            delay(4500L)
        }
    }

    LaunchedEffect(conversacion?.chatId, conversacion?.noLeidosCliente) {
        if ((conversacion?.noLeidosCliente ?: 0) > 0) {
            onMarcarLeido()
        }
    }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) {
            listState.animateScrollToItem(mensajes.lastIndex)
        }
    }

    var input by remember { mutableStateOf("") }
    val distanciaActual = tienda?.distancia?.takeIf { it.isNotBlank() }
    val chipEnCamino = if (distanciaActual != null) {
        "Voy en camino (estoy a $distanciaActual)"
    } else {
        "Voy en camino (5 min)"
    }
    val respuestasRapidas = listOf("¿Tienen stock?", "¿Aceptan Yape?", chipEnCamino)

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
                    .padding(start = 6.dp, end = 12.dp, top = 34.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }

                ImagenONull(
                    fotoUrl = tienda?.fotoUrl.orEmpty(),
                    contentDescription = nombreTienda,
                    modifier = Modifier.size(40.dp),
                    esquinas = 20.dp
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CoralPrimario.copy(alpha = 0.14f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = CoralPrimario,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = nombreTienda,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = VerdeAbierto,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "${tienda?.estadoLabel ?: "Atendiendo ahora"}${if (distanciaActual != null) " • $distanciaActual" else ""}",
                        fontSize = 11.sp,
                        color = VerdeAbierto,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (conversacion != null && onOcultarChat != null) {
                    IconButton(onClick = { confirmarOcultar = true }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar chat")
                    }
                }

                IconButton(onClick = onRecargar) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                }

                Surface(
                    shape = CircleShape,
                    color = CoralPrimario.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CoralPrimario.copy(alpha = 0.35f)),
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefonoTienda")))
                    }) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Llamar",
                            tint = CoralPrimario,
                            modifier = Modifier.size(18.dp)
                        )
                    }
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
            if (mensajes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Escribe abajo o envía una foto para consultar stock directo con la tienda.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(mensajes) { msg ->
                val esCliente = msg.emisor == "CLIENTE"
                val esImagen = msg.texto.esMensajeImagen()

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (esCliente) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (esCliente) 18.dp else 4.dp,
                            bottomEnd = if (esCliente) 4.dp else 18.dp
                        ),
                        color = if (esCliente) CoralPrimario else MaterialTheme.colorScheme.surface,
                        border = if (esCliente) null else BorderStroke(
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
                                    color = if (esCliente) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.hora,
                                fontSize = 10.sp,
                                color = if (esCliente) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    onClick = { onEnviarMensaje(chip) },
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
                placeholder = { Text("Consulta stock o ventanilla...", fontSize = 13.sp) },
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
                        onEnviarMensaje(input)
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

    if (confirmarOcultar && onOcultarChat != null) {
        AlertDialog(
            onDismissRequest = { confirmarOcultar = false },
            title = { Text("¿Eliminar chat?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se ocultará de tu vista, pero quedará guardado en nuestros servidores por seguridad.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmarOcultar = false
                        onOcultarChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarOcultar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}