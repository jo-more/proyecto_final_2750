package com.jmore.proyecto_final_2750.presentation.screens.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jmore.proyecto_final_2750.domain.model.Producto
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.presentation.common.ImagenONull
import com.jmore.proyecto_final_2750.presentation.common.LoadingScreen
import com.jmore.proyecto_final_2750.presentation.common.SelectorFotoBox
import com.jmore.proyecto_final_2750.presentation.viewmodel.TiendaViewModel
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import com.jmore.proyecto_final_2750.ui.theme.VerdeFondoSuave
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerMiTiendaScreen(
    tienda: Tienda?,
    isLoading: Boolean,
    onActualizarTienda: (Tienda) -> Unit,
    onGuardarProducto: (Producto) -> Unit,
    onEliminarProducto: (String) -> Unit,
    tiendaViewModel: TiendaViewModel = hiltViewModel()
) {
    if (tienda == null) {
        LoadingScreen(mensaje = "Cargando información de tu negocio...")
        return
    }

    var nombre by remember(tienda.id) { mutableStateOf(tienda.nombre) }
    var direccion by remember(tienda.id) { mutableStateOf(tienda.direccion) }
    var horario by remember(tienda.id) { mutableStateOf(tienda.horario) }
    var telefono by remember(tienda.id) { mutableStateOf(tienda.telefono) }
    var modalidad by remember(tienda.id) { mutableStateOf(tienda.modalidadVentanilla) }
    var metodosPago by remember(tienda.id) { mutableStateOf(tienda.metodosPago) }
    var fotoTiendaUrl by remember(tienda.id, tienda.fotoUrl) { mutableStateOf(tienda.fotoUrl) }

    val opcionesPago = listOf("Yape / Plin", "Tarjetas (POS)", "Efectivo con vuelto", "Efectivo")

    var mostrarDialogoProducto by remember { mutableStateOf(false) }
    var productoEnEdicion by remember { mutableStateOf<Producto?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Mi Tienda",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Los cambios que guardes se reflejan en tiempo real para los clientes",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Bloque solo lectura (SUNAT / RENIEC)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = VerdeFondoSuave.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, VerdeAbierto.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = VerdeAbierto,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Datos fiscales verificados (Solo lectura)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF004D40)
                        )
                        Text(
                            text = "RUC: ${tienda.ruc.ifBlank { "20609876543" }} • DNI: ${tienda.dniTitular.ifBlank { "10482910" }}",
                            fontSize = 12.sp,
                            color = Color(0xFF00695C)
                        )
                    }
                }
            }
        }

        // Datos editables del local + Foto de fachada
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Configuración del Local",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    SelectorFotoBox(
                        fotoUrlActual = fotoTiendaUrl,
                        carpetaS3 = "tiendas",
                        etiqueta = "Subir foto de tu local",
                        alto = 150.dp,
                        tiendaViewModel = tiendaViewModel,
                        onUrlLista = { nuevaUrl ->
                            fotoTiendaUrl = nuevaUrl
                            onActualizarTienda(
                                tienda.copy(
                                    fotoUrl = nuevaUrl,
                                    ultimaConfirmacion = "Actualizado recién"
                                )
                            )
                        }
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre comercial") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it },
                        label = { Text("Dirección exacta") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = horario,
                            onValueChange = { horario = it },
                            label = { Text("Horario") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = telefono,
                            onValueChange = { telefono = it },
                            label = { Text("Teléfono") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = modalidad,
                        onValueChange = { modalidad = it },
                        label = { Text("Modalidad de ventanilla nocturna") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Métodos de pago habilitados",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        opcionesPago.forEach { opcion ->
                            val selected = metodosPago.contains(opcion)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    metodosPago = if (selected) {
                                        metodosPago - opcion
                                    } else {
                                        metodosPago + opcion
                                    }
                                },
                                label = { Text(opcion, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VerdeAbierto,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Button(
                        enabled = !isLoading,
                        onClick = {
                            onActualizarTienda(
                                tienda.copy(
                                    nombre = nombre.trim(),
                                    direccion = direccion.trim(),
                                    horario = horario.trim(),
                                    telefono = telefono.trim(),
                                    modalidadVentanilla = modalidad.trim(),
                                    metodosPago = metodosPago,
                                    fotoUrl = fotoTiendaUrl,
                                    ultimaConfirmacion = "Actualizado recién"
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (isLoading) "Guardando en AWS..." else "Guardar Cambios del Local",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Cabecera Catálogo rápido de madrugada
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Catálogo Rápido (Stock en Vivo)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${tienda.productos.size} productos publicados",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        productoEnEdicion = null
                        mostrarDialogoProducto = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeAbierto),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agregar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Lista de productos con foto + control rápido de stock + editar/eliminar
        items(tienda.productos, key = { it.id }) { prod ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (prod.fotoUrl.isNotBlank()) {
                            ImagenONull(
                                fotoUrl = prod.fotoUrl,
                                contentDescription = prod.nombre,
                                modifier = Modifier.size(48.dp),
                                esquinas = 10.dp
                            ) {}
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prod.nombre,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (prod.detalle.isNotBlank()) {
                                Text(
                                    text = prod.detalle,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "S/ ${String.format(Locale.US, "%.2f", prod.precio)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CoralPrimario
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        enabled = !isLoading && prod.stock > 0,
                                        onClick = { onGuardarProducto(prod.copy(stock = prod.stock - 1)) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Restar", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = if (prod.stock > 0) "Stock: ${prod.stock}" else "Agotado",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (prod.stock > 0) VerdeAbierto else Color(0xFFB3261E),
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    IconButton(
                                        enabled = !isLoading,
                                        onClick = { onGuardarProducto(prod.copy(stock = prod.stock + 1)) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Sumar", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Row {
                            IconButton(
                                onClick = {
                                    productoEnEdicion = prod
                                    mostrarDialogoProducto = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                enabled = !isLoading,
                                onClick = { onEliminarProducto(prod.id) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color(0xFFB3261E),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoProducto) {
        ProductoDialog(
            productoInicial = productoEnEdicion,
            tiendaViewModel = tiendaViewModel,
            onDismiss = { mostrarDialogoProducto = false },
            onConfirm = { productoGuardado ->
                onGuardarProducto(productoGuardado)
                mostrarDialogoProducto = false
            }
        )
    }
}

@Composable
private fun ProductoDialog(
    productoInicial: Producto?,
    tiendaViewModel: TiendaViewModel,
    onDismiss: () -> Unit,
    onConfirm: (Producto) -> Unit
) {
    var nombre by remember { mutableStateOf(productoInicial?.nombre ?: "") }
    var detalle by remember { mutableStateOf(productoInicial?.detalle ?: "") }
    var precioText by remember { mutableStateOf(productoInicial?.precio?.toString() ?: "") }
    var stockText by remember { mutableStateOf(productoInicial?.stock?.toString() ?: "10") }
    var fotoUrl by remember { mutableStateOf(productoInicial?.fotoUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (productoInicial == null) "Nuevo Producto Nocturno" else "Editar Producto",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectorFotoBox(
                    fotoUrlActual = fotoUrl,
                    carpetaS3 = "productos",
                    etiqueta = "Foto del producto (opcional)",
                    alto = 110.dp,
                    tiendaViewModel = tiendaViewModel,
                    onUrlLista = { fotoUrl = it }
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del producto *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = detalle,
                    onValueChange = { detalle = it },
                    label = { Text("Detalle breve (ej. Helado, 2L)") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precioText,
                        onValueChange = { precioText = it },
                        label = { Text("Precio S/") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter(Char::isDigit) },
                        label = { Text("Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        onConfirm(
                            Producto(
                                id = productoInicial?.id ?: "",
                                nombre = nombre.trim(),
                                detalle = detalle.trim(),
                                precio = precioText.toDoubleOrNull() ?: 0.0,
                                stock = stockText.toIntOrNull() ?: 0,
                                fotoUrl = fotoUrl
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario)
            ) {
                Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}