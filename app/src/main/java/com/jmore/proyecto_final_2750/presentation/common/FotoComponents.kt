package com.jmore.proyecto_final_2750.presentation.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.jmore.proyecto_final_2750.data.local.ImageUploadHelper
import com.jmore.proyecto_final_2750.presentation.viewmodel.TiendaViewModel
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import kotlinx.coroutines.launch

@Composable
fun ImagenONull(
    fotoUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    esquinas: Dp = 12.dp,
    fallback: @Composable () -> Unit
) {
    if (fotoUrl.isNotBlank()) {
        AsyncImage(
            model = fotoUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(esquinas))
        )
    } else {
        fallback()
    }
}

@Composable
fun SelectorFotoBox(
    fotoUrlActual: String,
    carpetaS3: String, // "tiendas" o "productos"
    etiqueta: String = "Tocar para subir foto",
    alto: Dp = 140.dp,
    tiendaViewModel: TiendaViewModel,
    onUrlLista: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var subiendo by remember { mutableStateOf(false) }
    var errorSubida by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                subiendo = true
                errorSubida = null
                val base64 = ImageUploadHelper.uriABase64Comprimido(context, uri)
                if (base64 == null) {
                    subiendo = false
                    errorSubida = "No se pudo leer la imagen"
                } else {
                    tiendaViewModel.subirImagen(
                        imagenBase64 = base64,
                        carpeta = carpetaS3,
                        onExito = { url ->
                            subiendo = false
                            onUrlLista(url)
                        },
                        onError = { msg ->
                            subiendo = false
                            errorSubida = msg
                        }
                    )
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(alto)
                .clickable(enabled = !subiendo) {
                    launcher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, VerdeAbierto.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (fotoUrlActual.isNotBlank()) {
                    AsyncImage(
                        model = fotoUrlActual,
                        contentDescription = etiqueta,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Etiqueta flotante para cambiarla
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cambiar", color = Color.White, fontSize = 11.sp)
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = VerdeAbierto,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = etiqueta,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerdeAbierto
                        )
                    }
                }

                if (subiendo) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                    }
                }
            }
        }

        errorSubida?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
        }
    }
}
const val PREFIJO_IMG_CHAT = "[IMG]"

fun String.esMensajeImagen(): Boolean = startsWith(PREFIJO_IMG_CHAT)

fun String.extraerUrlImagenChat(): String = removePrefix(PREFIJO_IMG_CHAT).trim()

fun String.resumenUltimoMensaje(): String =
    if (esMensajeImagen()) "📷 Foto" else this