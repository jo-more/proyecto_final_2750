package com.jmore.proyecto_final_2750.domain.model

data class Tienda(
    val fotoUrl: String = "",
    val id: String,
    val nombre: String,
    val categoria: String,
    val direccion: String,
    val distrito: String = "",
    val modalidad: String = "",
    val modalidadVentanilla: String = "",
    val telefono: String = "987654321",
    val ruc: String = "",
    val dniTitular: String = "",
    val duenoNombre: String = "",
    val correo: String = "",
    val authProvider: String = "LOCAL",
    val password: String = "",
    val rucVerificado: Boolean = true,
    val estado: String = "ABIERTO",
    val horario: String = "24 horas",
    val distancia: String = "350 m",
    val ultimaConfirmacion: String = "Verificado",
    val descripcion: String = "",
    val metodosPago: List<String> = listOf("Efectivo", "Yape", "Plin"),
    val visitasHoy: Int = 0,
    val latitud: Double = -12.1191,
    val longitud: Double = -77.0305,
    val productos: List<Producto> = emptyList()
) {
    val esAbierto: Boolean
        get() = estado.equals("ABIERTO", ignoreCase = true) ||
                estado.contains("CIERRA", ignoreCase = true)

    val esCerrado: Boolean
        get() = !esAbierto

    val estadoLabel: String
        get() = when {
            estado.equals("ABIERTO", ignoreCase = true) -> "Abierto ahora"
            estado.contains("CIERRA", ignoreCase = true) -> "Cierra pronto"
            else -> "Cerrado"
        }

    val categoriaNormalizada: String
        get() = when {
            categoria.contains("farmacia", ignoreCase = true) ||
                    categoria.contains("botica", ignoreCase = true) -> "Farmacia"
            categoria.contains("comida", ignoreCase = true) ||
                    categoria.contains("restaur", ignoreCase = true) ||
                    categoria.contains("cafe", ignoreCase = true) ||
                    categoria.contains("sanguch", ignoreCase = true) -> "Comida"
            categoria.contains("grifo", ignoreCase = true) ||
                    categoria.contains("auxilio", ignoreCase = true) ||
                    categoria.contains("gasolin", ignoreCase = true) -> "Grifo"
            else -> "Minimarket"
        }
}

data class Producto(
    val fotoUrl: String = "",
    val id: String = "",
    val nombre: String = "",
    val detalle: String = "",
    val precio: Double = 0.0,
    val stock: Int = 10,
    val disponible: Boolean = true
)