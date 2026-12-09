package com.enleam.moni.viewmodel

import com.enleam.moni.domain.models.UsuarioSesion

data class AuthUiState(

    val cargandoSesion: Boolean = true,

    val procesando: Boolean = false,

    val usuario: UsuarioSesion? = null,

    val error: String? = null,

    val mensaje: String? = null,

    val registroExitoso: Boolean = false

) {

    val sesionActiva: Boolean
        get() = usuario != null
}