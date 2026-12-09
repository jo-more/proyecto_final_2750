package com.jmore.proyecto_final_2750.presentation.navigation

object RutasNav {
    // Flujo común y Cliente
    const val BIENVENIDA = "bienvenida"
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val MAPA = "mapa"
    const val IA = "ia"
    const val MIS_CHATS = "mis_chats"
    const val CHAT_TIENDA = "chat/{id}"
    const val PERFIL = "perfil"
    const val FORMULARIO = "form?id={id}"
    const val DETALLE = "detalle/{id}"

    // Flujo Entorno Partner (Dueño de Tienda)
    const val PARTNER_LOGIN = "partner_login"
    const val PARTNER_INICIO = "partner_inicio"
    const val PARTNER_CHATS = "partner_chats"
    const val PARTNER_CHAT_DETALLE = "partner_chat/{chatId}"
    const val PARTNER_MI_TIENDA = "partner_mi_tienda"
    const val PARTNER_PERFIL = "partner_perfil"

    fun chatTienda(id: String): String = "chat/$id"
    fun partnerChatDetalle(chatId: String): String = "partner_chat/$chatId"

    fun mapaConDestino(tiendaId: String): String = "${BottomNavItem.Mapa.ruta}?destinoId=$tiendaId"
    fun getTitulo(ruta: String?): String {
        return when {
            ruta == INICIO -> "Turno 24"
            ruta == MAPA -> "Mapa 24/7"
            ruta == MIS_CHATS -> "Mis Chats"
            ruta == PERFIL -> "Mi Perfil"
            ruta == PARTNER_INICIO -> "Panel Partner"
            ruta == PARTNER_CHATS -> "Mensajes"
            ruta == PARTNER_MI_TIENDA -> "Mi Tienda"
            ruta == PARTNER_PERFIL -> "Perfil Socio"
            ruta?.startsWith("form") == true -> "Panel Partner"
            ruta?.startsWith("detalle") == true -> "Detalle del Local"
            else -> "Turno 24"
        }
    }
}