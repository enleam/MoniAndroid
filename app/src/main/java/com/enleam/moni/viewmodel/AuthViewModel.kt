package com.enleam.moni.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.UsuarioRepository
import com.enleam.moni.preferences.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = MoniDatabase.getInstance(
        application
    )

    private val usuarioRepository = UsuarioRepository(
        database
    )

    private val sessionManager = SessionManager(
        application
    )

    private val _uiState = MutableStateFlow(
        AuthUiState()
    )

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    init {

        verificarSesionGuardada()
    }

    // Comprobar si existe una sesion anterior
    private fun verificarSesionGuardada() {

        viewModelScope.launch {

            try {

                val usuarioId =
                    sessionManager.obtenerUsuarioId()

                val usuario = usuarioId?.let {

                    usuarioRepository.obtenerUsuarioActivo(it)
                }

                // Eliminar sesiones que ya no sean validas
                if (usuarioId != null && usuario == null) {

                    sessionManager.cerrarSesion()
                }

                _uiState.update {

                    it.copy(
                        usuario = usuario
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        usuario = null,
                        error = "No se pudo recuperar la sesión"
                    )
                }

            } finally {

                _uiState.update {

                    it.copy(
                        cargandoSesion = false
                    )
                }
            }
        }
    }

    // Registrar usuario nuevo
    fun registrar(
        nombre: String,
        password: String,
        confirmarPassword: String
    ) {

        ejecutarOperacion {

            require(password == confirmarPassword) {
                "Las contraseñas no coinciden"
            }

            usuarioRepository.registrar(
                nombre = nombre,
                password = password
            )

            _uiState.update {

                it.copy(
                    registroExitoso = true,
                    mensaje = "Usuario registrado correctamente"
                )
            }
        }
    }

    // Iniciar sesion
    fun iniciarSesion(
        nombre: String,
        password: String
    ) {

        ejecutarOperacion {

            val usuario = usuarioRepository.iniciarSesion(
                nombre = nombre,
                password = password
            )

            sessionManager.iniciarSesion(
                usuario.usuarioId
            )

            _uiState.update {

                it.copy(
                    usuario = usuario,
                    mensaje = "Bienvenido, ${usuario.nombre}"
                )
            }
        }
    }

    // Cerrar sesion
    fun cerrarSesion() {

        ejecutarOperacion {

            sessionManager.cerrarSesion()

            _uiState.update {

                it.copy(
                    usuario = null,
                    mensaje = "Sesión cerrada correctamente"
                )
            }
        }
    }

    // Cambiar contraseña
    fun cambiarPassword(
        passwordActual: String,
        passwordNueva: String,
        confirmarPassword: String
    ) {

        ejecutarOperacion {

            val usuario = _uiState.value.usuario
                ?: throw IllegalArgumentException(
                    "Debes iniciar sesión"
                )

            require(
                passwordNueva == confirmarPassword
            ) {
                "Las contraseñas nuevas no coinciden"
            }

            usuarioRepository.cambiarPassword(
                usuarioId = usuario.usuarioId,
                passwordActual = passwordActual,
                passwordNueva = passwordNueva
            )

            _uiState.update {

                it.copy(
                    mensaje = "Contraseña actualizada correctamente"
                )
            }
        }
    }

    // Limpiar mensajes de la interfaz
    fun limpiarMensajes() {

        _uiState.update {

            it.copy(
                error = null,
                mensaje = null,
                registroExitoso = false
            )
        }
    }

    // Ejecutar operaciones evitando solicitudes duplicadas
    private fun ejecutarOperacion(
        operacion: suspend () -> Unit
    ) {

        if (
            _uiState.value.procesando ||
            _uiState.value.cargandoSesion
        ) {
            return
        }

        _uiState.update {

            it.copy(
                procesando = true,
                error = null,
                mensaje = null,
                registroExitoso = false
            )
        }

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IllegalArgumentException) {

                _uiState.update {

                    it.copy(
                        error = e.message
                            ?: "Datos no válidos"
                    )
                }

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        error = "Ocurrió un error. Inténtalo nuevamente"
                    )
                }

            } finally {

                _uiState.update {

                    it.copy(
                        procesando = false
                    )
                }
            }
        }
    }
}