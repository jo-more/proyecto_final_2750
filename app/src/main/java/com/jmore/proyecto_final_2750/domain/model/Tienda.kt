package com.jmore.proyecto_final_2750.domain.model

data class Producto(
    val id: String = "",
    val nombre: String,
    val detalle: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0
)
data class Tienda(
    val id: String = "",
    val nombre: String,
    val categoria: String,
    val ruc: String = "",
    val dniTitular: String = "",
    val duenoNombre: String = "",
    val rucVerificado: Boolean = true,
    val direccion: String,
    val distrito: String = "Lima",
    val referencia: String = "",
    val distancia: String = "350 m",
    val descripcion: String = "",
    val latitud: Double = -12.1191,
    val longitud: Double = -77.0305,
    val telefono: String = "",
    val horario: String = "24 Horas",
    val atencionVentanilla: Boolean = true,
    val modalidadVentanilla: String = "Ventanilla nocturna",
    val estado: String = "ABIERTO",
    val metodosPago: List<String> = listOf("Yape / Plin", "Efectivo"),
    val visitasHoy: Int = 0,
    val calificacion: Double = 4.8,
    val ultimaConfirmacion: String = "Confirmado recién",
    val productos: List<Producto> = emptyList()
)