package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.data.repository.CategoriaRepository
import com.enleam.moni.domain.models.CategoriaBorrador
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CategoriasViewModel(
    private val repository: CategoriaRepository,
    private val usuarioId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CategoriasUiState()
    )

    val uiState: StateFlow<CategoriasUiState> =
        _uiState.asStateFlow()

    private var consultaJob: Job? = null

    init {
        cargarCategorias()
    }

    // ==========================================
    // CONSULTAR CATEGORIAS
    // ==========================================

    private fun cargarCategorias() {

        consultaJob?.cancel()

        _uiState.update {
            it.copy(
                cargando = true,
                errorCarga = null
            )
        }

        consultaJob = viewModelScope.launch {

            try {

                repository.observarTodas(usuarioId)
                    .collect { categorias ->

                        _uiState.update {

                            it.copy(
                                cargando = false,
                                categorias = categorias,
                                errorCarga = null
                            )
                        }
                    }

            } catch (e: CancellationException) {

                throw e

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        cargando = false,
                        errorCarga =
                            "No se pudieron cargar las categorías"
                    )
                }
            }
        }
    }

    fun reintentar() {
        cargarCategorias()
    }

    // ==========================================
    // FILTROS
    // ==========================================

    fun seleccionarTipo(tipo: TipoMovimiento) {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                tipoSeleccionado = tipo,
                error = null,
                mensaje = null
            )
        }
    }

    fun mostrarInactivas(mostrar: Boolean) {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                mostrarInactivas = mostrar,
                error = null,
                mensaje = null
            )
        }
    }

    // ==========================================
    // FORMULARIO
    // ==========================================

    fun nuevaCategoria() {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                formulario = CategoriaFormularioEstado(
                    tipo = it.tipoSeleccionado
                ),
                error = null,
                mensaje = null
            )
        }
    }

    fun editarCategoria(categoria: CategoriaEntity) {

        if (_uiState.value.procesando) return

        if (!categoria.activo) return

        _uiState.update {

            it.copy(
                formulario = CategoriaFormularioEstado(
                    categoriaId = categoria.categoriaId,
                    nombre = categoria.nombre,
                    tipo = categoria.tipo,
                    color = categoria.color ?: "#64748B"
                ),
                error = null,
                mensaje = null
            )
        }
    }

    fun cerrarFormulario() {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                formulario = null,
                error = null
            )
        }
    }

    fun cambiarNombre(nombre: String) {

        if (nombre.length > 50) return

        modificarFormulario {
            it.copy(nombre = nombre)
        }
    }

    fun cambiarTipoFormulario(tipo: TipoMovimiento) {

        modificarFormulario {

            if (it.esEdicion) {

                it

            } else {

                it.copy(tipo = tipo)
            }
        }
    }

    fun cambiarColor(color: String) {

        modificarFormulario {
            it.copy(color = color)
        }
    }

    private fun modificarFormulario(
        transformacion: (
            CategoriaFormularioEstado
        ) -> CategoriaFormularioEstado
    ) {

        _uiState.update { estado ->

            val formulario = estado.formulario

            if (
                estado.procesando ||
                formulario == null
            ) {

                estado

            } else {

                estado.copy(
                    formulario =
                        transformacion(formulario),
                    error = null
                )
            }
        }
    }

    // ==========================================
    // GUARDAR CATEGORIA
    // ==========================================

    fun guardarCategoria() {

        val formulario = _uiState.value.formulario
            ?: return

        ejecutarOperacion {

            val borrador = CategoriaBorrador(
                nombre = formulario.nombre,
                tipo = formulario.tipo,
                color = formulario.color
            )

            borrador.validar()

            val categoriaId = formulario.categoriaId

            if (categoriaId == null) {

                repository.registrar(
                    usuarioId = usuarioId,
                    borrador = borrador
                )

            } else {

                repository.actualizar(
                    usuarioId = usuarioId,
                    categoriaId = categoriaId,
                    nombre = borrador.nombreLimpio,
                    color = borrador.colorNormalizado
                )
            }

            _uiState.update {

                it.copy(
                    formulario = null,
                    tipoSeleccionado = formulario.tipo,
                    mostrarInactivas = false,
                    mensaje = if (categoriaId == null) {
                        "Categoría creada correctamente"
                    } else {
                        "Categoría actualizada correctamente"
                    }
                )
            }
        }
    }

    // ==========================================
    // DESACTIVAR Y REACTIVAR
    // ==========================================

    fun cambiarEstadoCategoria(
        categoria: CategoriaEntity
    ) {

        ejecutarOperacion {

            if (categoria.activo) {

                repository.desactivar(
                    usuarioId,
                    categoria.categoriaId
                )

            } else {

                repository.reactivar(
                    usuarioId,
                    categoria.categoriaId
                )
            }

            _uiState.update {

                it.copy(
                    mensaje = if (categoria.activo) {
                        "Categoría desactivada correctamente"
                    } else {
                        "Categoría reactivada correctamente"
                    }
                )
            }
        }
    }

    fun limpiarMensajes() {

        _uiState.update {

            it.copy(
                error = null,
                mensaje = null
            )
        }
    }

    // ==========================================
    // CONTROL DE OPERACIONES
    // ==========================================

    private fun ejecutarOperacion(
        operacion: suspend () -> Unit
    ) {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                procesando = true,
                error = null,
                mensaje = null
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
                        error = e.message ?: "Datos no válidos"
                    )
                }

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        error =
                            "No se pudo completar la operación"
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(procesando = false)
                }
            }
        }
    }

    companion object {

        fun factory(
            context: Context,
            usuarioId: Long
        ): ViewModelProvider.Factory {

            val appContext =
                context.applicationContext

            return viewModelFactory {

                initializer {

                    val database =
                        MoniDatabase.getInstance(appContext)

                    CategoriasViewModel(
                        repository = CategoriaRepository(
                            database
                        ),
                        usuarioId = usuarioId
                    )
                }
            }
        }
    }
}