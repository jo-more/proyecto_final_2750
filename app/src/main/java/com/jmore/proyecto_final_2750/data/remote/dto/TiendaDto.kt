package com.jmore.proyecto_final_2750.data.remote.dto
import com.jmore.proyecto_final_2750.domain.model.Producto
import com.jmore.proyecto_final_2750.domain.model.Tienda

data class ProductoDto(
    val id: String?,
    val nombre: String?,
    val detalle: String?,
    val precio: Double?,
    val stock: Int?
) {
    fun toDomain() = Producto(
        id = id.orEmpty(),
        nombre = nombre.orEmpty(),
        detalle = detalle.orEmpty(),
        precio = precio ?: 0.0,
        stock = stock ?: 0
    )
}

data class TiendaDto(
    val distancia: String? = null,
    val descripcion: String? = null,
    val atencionVentanilla: Boolean? = null,
    val id: String?,
    val nombre: String?,
    val categoria: String?,
    val ruc: String?,
    val dniTitular: String?,
    val duenoNombre: String?,
    val rucVerificado: Boolean?,
    val direccion: String?,
    val distrito: String?,
    val referencia: String?,
    val latitud: Double?,
    val longitud: Double?,
    val telefono: String?,
    val horario: String?,
    val modalidadVentanilla: String?,
    val estado: String?,
    val metodosPago: List<String>?,
    val visitasHoy: Int?,
    val calificacion: Double?,
    val ultimaConfirmacion: String?,
    val productos: List<ProductoDto>?
) {
    fun toDomain() = Tienda(
        distancia = distancia ?: "350 m",
        descripcion = descripcion.orEmpty(),
        atencionVentanilla = atencionVentanilla ?: true,
        id = id.orEmpty(),
        nombre = nombre.orEmpty(),
        categoria = categoria.orEmpty(),
        ruc = ruc.orEmpty(),
        dniTitular = dniTitular.orEmpty(),
        duenoNombre = duenoNombre.orEmpty(),
        rucVerificado = rucVerificado ?: true,
        direccion = direccion.orEmpty(),
        distrito = distrito.orEmpty(),
        referencia = referencia.orEmpty(),
        latitud = latitud ?: -12.1191,
        longitud = longitud ?: -77.0305,
        telefono = telefono.orEmpty(),
        horario = horario ?: "24 Horas",
        modalidadVentanilla = modalidadVentanilla ?: "Ventanilla nocturna",
        estado = estado ?: "ABIERTO",
        metodosPago = metodosPago ?: emptyList(),
        visitasHoy = visitasHoy ?: 0,
        calificacion = calificacion ?: 4.8,
        ultimaConfirmacion = ultimaConfirmacion ?: "Confirmado recién",
        productos = productos?.map { it.toDomain() } ?: emptyList()
    )
}

fun Producto.toDto() = ProductoDto(
    id = id, nombre = nombre, detalle = detalle, precio = precio, stock = stock
)

fun Tienda.toDto() = TiendaDto(
    distancia = distancia,
    descripcion = descripcion,
    atencionVentanilla = atencionVentanilla,
    id = id,
    nombre = nombre,
    categoria = categoria,
    ruc = ruc,
    dniTitular = dniTitular,
    duenoNombre = duenoNombre,
    rucVerificado = rucVerificado,
    direccion = direccion,
    distrito = distrito,
    referencia = referencia,
    latitud = latitud,
    longitud = longitud,
    telefono = telefono,
    horario = horario,
    modalidadVentanilla = modalidadVentanilla,
    estado = estado,
    metodosPago = metodosPago,
    visitasHoy = visitasHoy,
    calificacion = calificacion,
    ultimaConfirmacion = ultimaConfirmacion,
    productos = productos.map { it.toDto() }
)