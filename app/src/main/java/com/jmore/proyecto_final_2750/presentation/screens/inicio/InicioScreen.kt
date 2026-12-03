package com.jmore.proyecto_final_2750.presentation.screens.inicio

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.jmore.proyecto_final_2750.presentation.common.LoadingScreen
import com.jmore.proyecto_final_2750.presentation.common.TiendaItem
import com.jmore.proyecto_final_2750.ui.theme.AmarilloAlerta
import com.jmore.proyecto_final_2750.ui.theme.CoralPrimario
import com.jmore.proyecto_final_2750.ui.theme.FondoNoche
import com.jmore.proyecto_final_2750.ui.theme.VerdeAbierto
import com.jmore.proyecto_final_2750.ui.theme.VerdeFondoSuave

@Composable
fun InicioScreen(
    nombreUsuario: String,
    tiendas: List<Tienda>,
    isLoading: Boolean = false,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onRecargar: () -> Unit,
    onAbrirMapa: () -> Unit,
    onAbrirIa: () -> Unit,
    onDetalleTienda: (String) -> Unit
) {
    if (isLoading && tiendas.isEmpty()) {
        LoadingScreen()
        return
    }

    var categoriaActiva by remember { mutableStateOf<String?>(null) }

    val abiertasTotal = tiendas.count { it.esAbierto }
    val farmaciasAbiertas = tiendas.count { it.categoriaNormalizada == "Farmacia" && it.esAbierto }
    val minimarketsAbiertos = tiendas.count { it.categoriaNormalizada == "Minimarket" && it.esAbierto }
    val comidaAbierta = tiendas.count { it.categoriaNormalizada == "Comida" && it.esAbierto }
    val grifosAbiertos = tiendas.count { it.categoriaNormalizada == "Grifo" && it.esAbierto }

    val listaVisible = remember(tiendas, categoriaActiva) {
        if (categoriaActiva == null) tiendas
        else tiendas.filter { it.categoriaNormalizada == categoriaActiva }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Cabecera limpia
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "¡Hola, ${nombreUsuario.substringBefore(" ").ifBlank { "Usuario" }}!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = CoralPrimario,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Lima • Atención 24/7",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onRecargar) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
        }

        // 2. Tarjeta principal en tiempo real (Mapa + IA)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = FondoNoche)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = CoralPrimario.copy(alpha = 0.22f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(CoralPrimario, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TIEMPO REAL",
                                color = CoralPrimario,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "$abiertasTotal locales abiertos cerca de ti",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Consulta stock en vivo, chatea con el local o abre tu ruta segura.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onAbrirMapa,
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimario),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Abrir Mapa en Vivo",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = onAbrirIa,
                            colors = ButtonDefaults.buttonColors(containerColor = AmarilloAlerta),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Nocturna IA",
                                tint = FondoNoche,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "IA",
                                color = FondoNoche,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // 3. Título CATEGORÍAS (sin "Ver catálogo") + Cuadrícula 2x2 interactiva
        item {
            Text(
                text = "CATEGORÍAS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.6.sp
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoriaCard(
                        titulo = "Farmacias de Turno",
                        subtitulo = "Medicamentos, pañales y sueros",
                        badge = "$farmaciasAbiertas abiertas",
                        icono = Icons.Default.LocalPharmacy,
                        colorIcono = CoralPrimario,
                        seleccionada = categoriaActiva == "Farmacia",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            categoriaActiva = if (categoriaActiva == "Farmacia") null else "Farmacia"
                        }
                    )
                    CategoriaCard(
                        titulo = "Minimarkets y Bebidas",
                        subtitulo = "Abarrotes, hielo, snacks y ATM",
                        badge = "$minimarketsAbiertos abiertos",
                        icono = Icons.Default.ShoppingCart,
                        colorIcono = AmarilloAlerta,
                        seleccionada = categoriaActiva == "Minimarket",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            categoriaActiva = if (categoriaActiva == "Minimarket") null else "Minimarket"
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoriaCard(
                        titulo = "Comida Caliente 24H",
                        subtitulo = "Sánguches, hamburguesas y café",
                        badge = "$comidaAbierta abierto",
                        icono = Icons.Default.Restaurant,
                        colorIcono = CoralPrimario,
                        seleccionada = categoriaActiva == "Comida",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            categoriaActiva = if (categoriaActiva == "Comida") null else "Comida"
                        }
                    )
                    CategoriaCard(
                        titulo = "Auxilio & Grifos",
                        subtitulo = "Combustible, cables y guardia",
                        badge = if (grifosAbiertos > 0) "$grifosAbiertos activos" else "Guardia",
                        icono = Icons.Default.Build,
                        colorIcono = Color(0xFF38BDF8),
                        seleccionada = categoriaActiva == "Grifo",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            categoriaActiva = if (categoriaActiva == "Grifo") null else "Grifo"
                        }
                    )
                }
            }
        }

        // 4. Lista de locales (filtrada si el usuario tocó una categoría)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (categoriaActiva != null)
                        "LOCALES: ${categoriaActiva!!.uppercase()}"
                    else
                        "LOCALES VERIFICADOS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.6.sp
                )
                if (categoriaActiva != null) {
                    Text(
                        text = "Ver todos",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralPrimario,
                        modifier = Modifier.clickable { categoriaActiva = null }
                    )
                }
            }
        }

        if (listaVisible.isEmpty()) {
            item {
                Text(
                    text = "No hay locales disponibles en esta categoría por el momento.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(listaVisible, key = { it.id }) { tienda ->
                TiendaItem(
                    tienda = tienda,
                    onDetalleClick = { onDetalleTienda(tienda.id) }
                )
            }
        }
    }
}

@Composable
private fun CategoriaCard(
    titulo: String,
    subtitulo: String,
    badge: String,
    icono: ImageVector,
    colorIcono: Color,
    seleccionada: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (seleccionada) 1.8.dp else 1.dp,
            color = if (seleccionada) CoralPrimario else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (seleccionada) 4.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorIcono.copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = colorIcono,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (badge == "Guardia") MaterialTheme.colorScheme.background else VerdeFondoSuave
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (badge == "Guardia") MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF00695C),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = titulo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitulo,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 14.sp
            )
        }
    }
}