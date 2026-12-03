package com.jmore.proyecto_final_2750.presentation.screens.partner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.ui.theme.AmarilloAlerta
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import com.jmore.proyecto_final_2750.ui.theme.VerdeFondoSuave

@Composable
fun PartnerPerfilScreen(
    tienda: Tienda?,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onEliminarNegocio: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var sonidoChats by remember { mutableStateOf(true) }
    var avisoProximidad by remember { mutableStateOf(true) }
    var confirmarEliminacion by remember { mutableStateOf(false) }

    val colorRojo = Color(0xFFB3261E)
    val nombreDueno = tienda?.duenoNombre?.ifBlank { "Carlos Mendoza Paredes" } ?: "Carlos Mendoza Paredes"
    val nombreTienda = tienda?.nombre ?: "Minimarket El Sol"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tarjeta titular
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = CoralPrimario.copy(alpha = 0.16f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = CoralPrimario,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nombreDueno,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Dueño y Administrador — $nombreTienda",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(shape = CircleShape, color = VerdeFondoSuave) {
                                Text(
                                    text = "SOCIO VERIFICADO 24/7",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF00695C),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = CoralPrimario, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tienda?.telefono?.ifBlank { "+51 987 654 321" } ?: "+51 987 654 321",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Cuenta y seguridad
        item {
            Text(
                text = "CUENTA Y SEGURIDAD",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoFilaPartner(
                        icono = Icons.Default.Badge,
                        titulo = "Datos del Titular y Negocio",
                        subtitulo = "RUC ${tienda?.ruc?.ifBlank { "20609876543" }} • DNI ${tienda?.dniTitular?.ifBlank { "10482910" }}"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    InfoFilaPartner(
                        icono = Icons.Default.LocationOn,
                        titulo = "Dirección registrada",
                        subtitulo = "${tienda?.direccion ?: "Av. Las Palmeras 482"}, ${tienda?.distrito ?: "Lima"}"
                    )
                }
            }
        }

        // Preferencias del turno nocturno
        item {
            Text(
                text = "PREFERENCIAS DEL TURNO NOCTURNO",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SwitchPreferenciaItem(
                        icono = Icons.Default.DarkMode,
                        colorIcono = AmarilloAlerta,
                        titulo = "Modo Día / Modo Noche",
                        subtitulo = "Interfaz de alto contraste sin fatiga visual",
                        checked = isDarkMode,
                        onCheckedChange = { onToggleTheme() }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    SwitchPreferenciaItem(
                        icono = Icons.Default.NotificationsActive,
                        colorIcono = CoralPrimario,
                        titulo = "Sonido para chats nocturnos",
                        subtitulo = "Alerta audible ante nuevas consultas de stock",
                        checked = sonidoChats,
                        onCheckedChange = { sonidoChats = it }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))
                    SwitchPreferenciaItem(
                        icono = Icons.Default.LocationOn,
                        colorIcono = VerdeAbierto,
                        titulo = "Aviso sonoro proximidad (<200m)",
                        subtitulo = "Campana al acercarse cliente por ventanilla",
                        checked = avisoProximidad,
                        onCheckedChange = { avisoProximidad = it }
                    )
                }
            }
        }

        // Acciones de salida y baja del negocio (CRUD Delete protegido)
        item {
            Button(
                onClick = onCerrarSesion,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFDCDC)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = colorRojo)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar Sesión del Portal", color = colorRojo, fontWeight = FontWeight.Bold)
            }
        }

        if (tienda != null) {
            item {
                OutlinedButton(
                    onClick = { confirmarEliminacion = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = colorRojo, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dar de baja mi negocio en AWS", color = colorRojo, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (confirmarEliminacion) {
        AlertDialog(
            onDismissRequest = { confirmarEliminacion = false },
            title = { Text("¿Dar de baja tu negocio?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Esta acción eliminará \"$nombreTienda\" del mapa 24/7 y de la base de datos en AWS. ¿Deseas continuar?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmarEliminacion = false
                        onEliminarNegocio()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colorRojo)
                ) {
                    Text("Sí, eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminacion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun InfoFilaPartner(icono: ImageVector, titulo: String, subtitulo: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = CoralPrimario, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitulo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SwitchPreferenciaItem(
    icono: ImageVector,
    colorIcono: Color,
    titulo: String,
    subtitulo: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitulo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = VerdeAbierto, checkedThumbColor = Color.White)
        )
    }
}