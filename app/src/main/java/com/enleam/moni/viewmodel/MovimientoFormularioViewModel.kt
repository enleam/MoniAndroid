package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.MovimientoRepository
import com.enleam.moni.domain.models.MovimientoBorrador
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.MonedaUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class MovimientoFormularioViewModel(
    private val repository: MovimientoRepository,
    private val usuarioId: Long,
    private val movimientoId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MovimientoFormularioUiState(
            movimientoId = movimientoId
        )
    )

    val uiState: StateFlow<MovimientoFormularioUiState> =
        _uiState.asStateFlow()

    init {
        cargarFormulario()
    }

    // Cargar categorias y datos del movimiento
    private fun cargarFormulario() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    cargando = true,
                    errorCarga = false,
                    error = null
                )
            }

            try {

                var categorias = repository.observarCategorias(
                    usuarioId,
                    TipoMovimiento.INGRESO
                ).first() + repository.observarCategorias(
                    usuarioId,
                    TipoMovimiento.GASTO
                ).first()

                val movimiento = movimientoId?.let { id ->

                    repository.obtenerMovimiento(
                        usuarioId,
                        id
                    ) ?: throw IllegalArgumentException(
                        "No se encontró el movimiento"
                    )
                }

                // Conservar la categoria original si fue desactivada
                if (
                    movimiento != null &&
                    categorias.none {
                        it.categoriaId == movimiento.categoriaId
                    }
                ) {

                    val categoriaOriginal =
                        repository.obtenerCategoria(
                            usuarioId,
                            movimiento.categoriaId
                        )

                    if (categoriaOriginal != null) {
                        categorias = categorias + categoriaOriginal
                    }
                }

                _uiState.value = MovimientoFormularioUiState(
                    cargando = false,
                    movimientoId = movimientoId,
                    tipo = movimiento?.tipo
                        ?: TipoMovimiento.GASTO,
                    monto = movimiento?.let {
                        MonedaUtils.centimosASoles(
                            it.montoCentimos
                        ).toPlainString()
                    } ?: "",
                    categoriaId = movimiento?.categoriaId,
                    fecha = movimiento?.fecha
                        ?: LocalDate.now(),
                    descripcion = movimiento?.descripcion ?: "",
                    metodoPago = if (movimiento == null) {
                        "Efectivo"
                    } else {
                        movimiento.metodoPago ?: "Sin especificar"
                    },
                    categorias = categorias
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorCarga = true,
                        error = if (e is IllegalArgumentException) {
                            e.message
                        } else {
                            "No se pudo cargar el formulario"
                        }
                    )
                }
            }
        }
    }

    fun reintentar() {
        if (_uiState.value.errorCarga) {
            cargarFormulario()
        }
    }

    // ==========================================
    // ACTUALIZAR CAMPOS
    // ==========================================

    fun cambiarTipo(tipo: TipoMovimiento) {

        modificar { estado ->

            if (estado.tipo == tipo) {

                estado

            } else {

                estado.copy(
                    tipo = tipo,
                    categoriaId = null,
                    error = null
                )
            }
        }
    }

    fun cambiarMonto(monto: String) {

        if (
            monto.length <= 24 &&
            monto.all {
                it in '0'..'9' || it == '.' || it == ','
            }
        ) {

            modificar {
                it.copy(
                    monto = monto,
                    error = null
                )
            }
        }
    }

    fun cambiarCategoria(categoriaId: Long) {

        modificar { estado ->

            if (
                estado.categoriasDisponibles.any {
                    it.categoriaId == categoriaId
                }
            ) {

                estado.copy(
                    categoriaId = categoriaId,
                    error = null
                )

            } else {
                estado
            }
        }
    }

    fun cambiarFecha(fecha: LocalDate) {

        modificar {
            it.copy(
                fecha = fecha,
                error = null
            )
        }
    }

    fun cambiarDescripcion(descripcion: String) {

        if (descripcion.length <= 200) {

            modificar {
                it.copy(
                    descripcion = descripcion,
                    error = null
                )
            }
        }
    }

    fun cambiarMetodoPago(metodoPago: String) {

        modificar {
            it.copy(
                metodoPago = metodoPago,
                error = null
            )
        }
    }

    private fun modificar(
        transformacion: (
            MovimientoFormularioUiState
        ) -> MovimientoFormularioUiState
    ) {

        _uiState.update { estado ->

            if (estado.formularioHabilitado) {
                transformacion(estado)
            } else {
                estado
            }
        }
    }

    // ==========================================
    // GUARDAR MOVIMIENTO
    // ==========================================

    fun guardar() {

        val estado = _uiState.value

        if (!estado.formularioHabilitado) return

        ejecutarOperacion {

            val categoriaId = estado.categoriaId
                ?: throw IllegalArgumentException(
                    "Selecciona una categoría"
                )

            val montoTexto = estado.monto
                .trim()
                .replace(',', '.')

            require(
                montoTexto.matches(
                    Regex("[0-9]+(\\.[0-9]{1,2})?")
                )
            ) {
                "Ingresa un monto válido con máximo 2 decimales"
            }

            val montoCentimos = try {

                MonedaUtils.solesACentimos(
                    montoTexto.toBigDecimal()
                )

            } catch (_: ArithmeticException) {

                throw IllegalArgumentException(
                    "El monto ingresado es demasiado grande"
                )
            }

            val borrador = MovimientoBorrador(
                tipo = estado.tipo,
                categoriaId = categoriaId,
                montoCentimos = montoCentimos,
                fecha = estado.fecha,
                descripcion = estado.descripcion,
                metodoPago = estado.metodoPago.takeUnless {
                    it == "Sin especificar"
                }
            )

            if (movimientoId == null) {

                repository.registrar(
                    usuarioId,
                    borrador
                )

            } else {

                repository.actualizar(
                    usuarioId,
                    movimientoId,
                    borrador
                )
            }

            val mensaje = if (movimientoId == null) {
                "Movimiento registrado correctamente."
            } else {
                "Movimiento actualizado correctamente."
            }

            val esOtroMes =
                YearMonth.from(estado.fecha) != YearMonth.now()

            if (esOtroMes) {

                mensaje +
                        "\n\nEste movimiento pertenece a otro mes. " +
                        "Se ha guardado, pero no aparecerá " +
                        "en el listado del mes actual."

            } else {

                mensaje
            }
        }
    }

    // ==========================================
    // ELIMINAR MOVIMIENTO
    // ==========================================

    fun eliminar() {

        val id = movimientoId ?: return

        ejecutarOperacion {

            repository.eliminar(
                usuarioId,
                id
            )

            "Movimiento eliminado correctamente."
        }
    }

    // Ejecutar operaciones sin duplicar solicitudes
    private fun ejecutarOperacion(
        operacion: suspend () -> String
    ) {

        if (!_uiState.value.formularioHabilitado) return

        _uiState.update {
            it.copy(
                procesando = true,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                val mensaje = operacion()

                _uiState.update {
                    it.copy(
                        resultado = mensaje
                    )
                }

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
                        error = "No se pudo completar la operación"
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

    companion object {

        fun factory(
            context: Context,
            usuarioId: Long,
            movimientoId: Long? = null
        ): ViewModelProvider.Factory {

            val appContext = context.applicationContext

            return viewModelFactory {

                initializer {

                    val database = MoniDatabase.getInstance(
                        appContext
                    )

                    MovimientoFormularioViewModel(
                        repository = MovimientoRepository(database),
                        usuarioId = usuarioId,
                        movimientoId = movimientoId
                    )
                }
            }
        }
    }
}