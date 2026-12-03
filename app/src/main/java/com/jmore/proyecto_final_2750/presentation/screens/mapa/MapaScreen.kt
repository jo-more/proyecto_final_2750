package com.jmore.proyecto_final_2750.presentation.screens.mapa

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.jmore.proyecto_final_2750.data.local.UbicacionActual
import com.jmore.proyecto_final_2750.domain.model.Tienda
import com.jmore.proyecto_final_2750.ui.theme.AmarilloAlerta
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import com.jmore.proyecto_final_2750.ui.theme.VerdeFondoSuave
import kotlinx.coroutines.launch

private const val DARK_MAP_STYLE_JSON = """
[
  {"elementType":"geometry","stylers":[{"color":"#1d2c4d"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#8ec3b9"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#1a3646"}]},
  {"featureType":"road","elementType":"geometry","stylers":[{"color":"#304a7d"}]},
  {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#255763"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0e1626"}]}
]
"""

@Composable
fun MapaScreen(
    tiendas: List<Tienda>,
    ubicacionUsuario: UbicacionActual?,
    isDarkMode: Boolean,
    onSolicitarGps: () -> Unit,
    onToggleTheme: () -> Unit,
    onAbrirIa: () -> Unit,
    onDetalleTienda: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val categorias = listOf("Todos", "Farmacia", "Minimarket", "Comida", "Grifo")
    var categoriaSeleccionada by remember { mutableStateOf("Todos") }
    var query by remember { mutableStateOf("") }

    val tienePermisoUbicacion = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(Unit) {
        if (ubicacionUsuario == null) {
            onSolicitarGps()
        }
    }

    val tiendasFiltradas = remember(tiendas, categoriaSeleccionada, query) {
        tiendas.filter { tienda ->
            val coincideCat = categoriaSeleccionada == "Todos" ||
                    tienda.categoriaNormalizada == categoriaSeleccionada
            val q = query.trim().lowercase()
            val productosTexto = tienda.productos.joinToString(" ") { "${it.nombre} ${it.detalle}" }.lowercase()
            val coincideTexto = q.isEmpty() ||
                    tienda.nombre.lowercase().contains(q) ||
                    tienda.categoria.lowercase().contains(q) ||
                    tienda.descripcion.lowercase().contains(q) ||
                    productosTexto.contains(q)
            coincideCat && coincideTexto
        }
    }

    var tiendaSeleccionadaId by remember { mutableStateOf(tiendas.firstOrNull()?.id) }
    val tiendaDestacada = tiendasFiltradas.find { it.id == tiendaSeleccionadaId }
        ?: tiendasFiltradas.firstOrNull()

    val coordInicial = remember(ubicacionUsuario, tiendaDestacada) {
        when {
            tiendaDestacada != null -> LatLng(tiendaDestacada.latitud, tiendaDestacada.longitud)
            ubicacionUsuario != null -> LatLng(ubicacionUsuario.latitud, ubicacionUsuario.longitud)
            else -> LatLng(-12.1191, -77.0305)
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(coordInicial, 15.2f)
    }

    LaunchedEffect(coordInicial) {
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(coordInicial, 15.5f),
            durationMs = 600
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabecera
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = AmarilloAlerta.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AmarilloAlerta.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable { onToggleTheme() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Tema",
                            tint = AmarilloAlerta,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDarkMode) "Noche" else "Claro",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(VerdeAbierto, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = ubicacionUsuario?.distritoTexto ?: "GPS Activo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeAbierto
                    )
                }
            }
        }

        // Buscador
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar producto, farmacia o tienda...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    } else {
                        IconButton(onClick = onAbrirIa) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Nocturna IA",
                                tint = AmarilloAlerta
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Filtros de categoría
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categorias) { cat ->
                    val selected = cat == categoriaSeleccionada
                    FilterChip(
                        selected = selected,
                        onClick = { categoriaSeleccionada = cat },
                        label = {
                            Text(
                                text = cat,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoralPrimario,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // GOOGLE MAPS NATIVO EN COMPOSE
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(
                            isMyLocationEnabled = tienePermisoUbicacion,
                            mapStyleOptions = if (isDarkMode) {
                                MapStyleOptions(DARK_MAP_STYLE_JSON)
                            } else {
                                null
                            }
                        ),
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            myLocationButtonEnabled = false
                        )
                    ) {
                        tiendasFiltradas.forEach { tienda ->
                            val esSeleccionada = tienda.id == tiendaDestacada?.id
                            val markerState = remember(tienda.id, tienda.latitud, tienda.longitud) {
                                MarkerState(position = LatLng(tienda.latitud, tienda.longitud))
                            }
                            val hue = when {
                                esSeleccionada -> BitmapDescriptorFactory.HUE_RED
                                tienda.esAbierto -> BitmapDescriptorFactory.HUE_GREEN
                                else -> BitmapDescriptorFactory.HUE_ORANGE
                            }

                            Marker(
                                state = markerState,
                                title = tienda.nombre,
                                snippet = "${tienda.estadoLabel} • ${tienda.distancia}",
                                icon = BitmapDescriptorFactory.defaultMarker(hue),
                                onClick = {
                                    tiendaSeleccionadaId = tienda.id
                                    false
                                }
                            )
                        }
                    }

                    // Contador superior
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(VerdeAbierto, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${tiendasFiltradas.size} locales en mapa",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Botón recentrar en tu GPS
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .size(40.dp)
                    ) {
                        IconButton(onClick = {
                            onSolicitarGps()
                            if (ubicacionUsuario != null) {
                                scope.launch {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(
                                            LatLng(ubicacionUsuario.latitud, ubicacionUsuario.longitud),
                                            16f
                                        )
                                    )
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Mi ubicación",
                                tint = CoralPrimario,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Tarjeta inferior del local seleccionado
        if (tiendaDestacada != null) {
            item {
                Text(
                    text = "LOCAL SELECCIONADO (TOCA PARA VER STOCK Y RUTA)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDetalleTienda(tiendaDestacada.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, CoralPrimario.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoralPrimario.copy(alpha = 0.14f),
                            modifier = Modifier.size(54.dp)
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (tiendaDestacada.esAbierto) VerdeFondoSuave else AmarilloAlerta.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "• ${tiendaDestacada.estadoLabel}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tiendaDestacada.esAbierto) Color(0xFF00695C) else Color(0xFF7A4F01),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.NearMe,
                                        contentDescription = null,
                                        tint = CoralPrimario,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = tiendaDestacada.distancia,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = tiendaDestacada.nombre,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = tiendaDestacada.direccion,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}