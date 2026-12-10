package com.jmore.proyecto_final_2750.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.jmore.proyecto_final_2750.domain.model.Producto
import com.jmore.proyecto_final_2750.domain.model.Tienda

data class TiendasListResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: TiendasItemsWrapperDto? = null
)

data class TiendasItemsWrapperDto(
    @SerializedName("items") val items: List<TiendaDto> = emptyList()
)

data class SingleTiendaResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: TiendaDto? = null
)

data class PartnerGoogleResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("registrado") val registrado: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: TiendaDto? = null
)

data class PartnerLoginRequestDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("ruc") val ruc: String = correo,
    @SerializedName("password") val password: String
)

data class ProductoDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("detalle") val detalle: String = "",
    @SerializedName("precio") val precio: Double = 0.0,
    @SerializedName("stock") val stock: Int? = null,
    @SerializedName("disponible") val disponible: Boolean = true,
    @SerializedName("fotoUrl") val fotoUrl: String? = null
)

data class TiendaDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("categoria") val categoria: String = "",
    @SerializedName("direccion") val direccion: String = "",
    @SerializedName("distrito") val distrito: String? = "",
    @SerializedName("modalidad") val modalidad: String? = "",
    @SerializedName("modalidadVentanilla") val modalidadVentanilla: String? = null,
    @SerializedName("telefono") val telefono: String? = "987654321",
    @SerializedName("ruc") val ruc: String? = "",
    @SerializedName("dniTitular") val dniTitular: String? = "",
    @SerializedName("duenoNombre") val duenoNombre: String? = "",
    @SerializedName("correo") val correo: String? = "",
    @SerializedName("authProvider") val authProvider: String? = "LOCAL",
    @SerializedName("password") val password: String? = null,
    @SerializedName("rucVerificado") val rucVerificado: Boolean? = true,
    @SerializedName("estado") val estado: String? = "ABIERTO",
    @SerializedName("horario") val horario: String? = "24 horas",
    @SerializedName("distancia") val distancia: String? = "350 m",
    @SerializedName("ultimaConfirmacion") val ultimaConfirmacion: String? = "Verificado",
    @SerializedName("descripcion") val descripcion: String? = "",
    @SerializedName("fotoUrl") val fotoUrl: String? = null,
    @SerializedName("metodosPago") val metodosPago: List<String>? = null,
    @SerializedName("visitasHoy") val visitasHoy: Int? = 0,
    @SerializedName("latitud") val latitud: Double? = -12.1191,
    @SerializedName("longitud") val longitud: Double? = -77.0305,
    @SerializedName("productos") val productos: List<ProductoDto>? = emptyList()
)

fun TiendaDto.toDomain(): Tienda = Tienda(
    id = id,
    nombre = nombre,
    categoria = categoria,
    direccion = direccion,
    distrito = distrito.orEmpty(),
    modalidad = modalidad.orEmpty(),
    modalidadVentanilla = modalidadVentanilla ?: modalidad.orEmpty(),
    telefono = telefono.orEmpty().ifBlank { "987654321" },
    ruc = ruc.orEmpty(),
    dniTitular = dniTitular.orEmpty(),
    duenoNombre = duenoNombre.orEmpty(),
    correo = correo.orEmpty(),
    authProvider = authProvider.orEmpty().ifBlank { "LOCAL" },
    rucVerificado = rucVerificado ?: true,
    estado = estado.orEmpty().ifBlank { "ABIERTO" },
    horario = horario.orEmpty().ifBlank { "24 horas" },
    distancia = distancia.orEmpty().ifBlank { "350 m" },
    ultimaConfirmacion = ultimaConfirmacion.orEmpty().ifBlank { "Verificado" },
    descripcion = descripcion.orEmpty(),
    fotoUrl = fotoUrl.orEmpty(),
    metodosPago = metodosPago ?: listOf("Efectivo", "Yape", "Plin"),
    visitasHoy = visitasHoy ?: 0,
    latitud = latitud ?: -12.1191,
    longitud = longitud ?: -77.0305,
    productos = productos.orEmpty().map {
        Producto(
            id = it.id,
            nombre = it.nombre,
            detalle = it.detalle,
            precio = it.precio,
            stock = it.stock ?: if (it.disponible) 10 else 0,
            disponible = it.disponible,
            fotoUrl = it.fotoUrl.orEmpty()
        )
    }
)

fun Tienda.toDto(): TiendaDto = TiendaDto(
    id = id,
    nombre = nombre,
    categoria = categoria,
    direccion = direccion,
    distrito = distrito,
    modalidad = modalidad,
    modalidadVentanilla = modalidadVentanilla.ifBlank { modalidad },
    telefono = telefono,
    ruc = ruc,
    dniTitular = dniTitular,
    duenoNombre = duenoNombre,
    correo = correo,
    authProvider = authProvider,
    password = password.ifBlank { null },
    rucVerificado = rucVerificado,
    estado = estado,
    horario = horario,
    distancia = distancia,
    ultimaConfirmacion = ultimaConfirmacion,
    descripcion = descripcion,
    fotoUrl = fotoUrl,
    metodosPago = metodosPago,
    visitasHoy = visitasHoy,
    latitud = latitud,
    longitud = longitud,
    productos = productos.map {
        ProductoDto(
            id = it.id,
            nombre = it.nombre,
            detalle = it.detalle,
            precio = it.precio,
            stock = it.stock,
            disponible = it.disponible,
            fotoUrl = it.fotoUrl
        )
    }
)

data class UploadImagenRequestDto(
    @SerializedName("imagenBase64") val imagenBase64: String,
    @SerializedName("carpeta") val carpeta: String = "general"
)

data class UploadImagenResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("url") val url: String? = null,
    @SerializedName("message") val message: String? = null
)