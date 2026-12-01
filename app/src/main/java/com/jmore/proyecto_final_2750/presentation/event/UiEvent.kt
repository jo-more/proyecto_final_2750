package com.jmore.proyecto_final_2750.presentation.event

sealed interface UiEvent {
    data class MostrarMensaje(val mensaje: String) : UiEvent
}