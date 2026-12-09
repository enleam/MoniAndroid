package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.MovimientoRepository
import com.enleam.moni.data.repository.PresupuestoRepository
import com.enleam.moni.domain.models.PresupuestoBorrador
import com.enleam.moni.domain.models.PresupuestoDetalle
import com.enleam.moni.util.MonedaUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class PresupuestosViewModel(

    private val repository: PresupuestoRepository,

    private val movimientoRepository: MovimientoRepository,

    private val usuarioId: Long

) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PresupuestosUiState()
    )

    val uiState: StateFlow<PresupuestosUiState> =
        _uiState.asStateFlow()

    private var consultaJob: Job? = null

    init {

        cargarPresupuestos()

        // Detectar automaticamente cambios de fecha
        viewModelScope.launch {

            while (isActive) {

                delay(30_000L)

                actualizarFecha()
            }
        }
    }

    // ==========================================
    // CONSULTAR PRESUPUESTOS
    // ==========================================

    private fun cargarPresupuestos() {

        consultaJob?.cancel()

        val periodo = _uiState.value.periodo
        val fecha = _uiState.value.fechaActual

        _uiState.update {

            it.copy(
                cargando = true,
                errorCarga = null,
                resumen = com.enleam.moni.domain.models
                    .PresupuestoResumen(),
                categorias = emptyList(),
                gastosPorCategoria = emptyMap()
            )
        }

        consultaJob = viewModelScope.launch {

            try {

                combine(

                    repository.observarPresupuestos(
                        usuarioId = usuarioId,
                        anio = periodo.year,
                        mes = periodo.monthValue,
                        fechaActual = fecha
                    ),

                    repository.observarCategoriasGasto(
                        usuarioId
                    ),

                    movimientoRepository.observarGastosPresupuesto(
                        usuarioId = usuarioId,
                        anio = periodo.year,
                        mes = periodo.monthValue,
                        fechaActual = fecha
                    )

                ) { resumen, categorias, gastos ->

                    Triple(
                        resumen,
                        categorias,
                        gastos
                    )

                }.collect { (resumen, categorias, gastos) ->

                    _uiState.update {

                        it.copy(
                            cargando = false,
                            resumen = resumen,
                            categorias = categorias,
                            gastosPorCategoria = gastos,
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
                            "No se pudieron cargar los presupuestos"
                    )
                }
            }
        }
    }

    fun reintentar() {

        cargarPresupuestos()
    }

    // ==========================================
    // CONTROL DEL PERIODO
    // ==========================================

    fun mesAnterior() {

        seleccionarPeriodo(
            _uiState.value.periodo.minusMonths(1)
        )
    }

    fun mesSiguiente() {

        seleccionarPeriodo(
            _uiState.value.periodo.plusMonths(1)
        )
    }

    fun irMesActual() {

        seleccionarPeriodo(
            YearMonth.now()
        )
    }

    private fun seleccionarPeriodo(
        periodo: YearMonth
    ) {

        val estado = _uiState.value

        if (
            estado.procesando ||
            estado.formulario != null ||
            periodo == estado.periodo ||
            periodo.year !in 1900..9999
        ) return

        _uiState.update {

            it.copy(
                periodo = periodo,
                error = null,
                mensaje = null
            )
        }

        cargarPresupuestos()
    }

    fun actualizarFecha() {

        val estado = _uiState.value

        // No cambiar el periodo durante una operacion
        if (
            estado.procesando ||
            estado.formulario != null
        ) return

        val hoy = LocalDate.now()

        if (hoy == estado.fechaActual) return

        val estabaEnMesActual =
            estado.periodo ==
                    YearMonth.from(estado.fechaActual)

        _uiState.update {

            it.copy(
                fechaActual = hoy,
                periodo = if (estabaEnMesActual) {
                    YearMonth.from(hoy)
                } else {
                    it.periodo
                }
            )
        }

        cargarPresupuestos()
    }

    // ==========================================
    // FORMULARIO
    // ==========================================

    fun nuevoPresupuesto() {

        val estado = _uiState.value

        if (
            estado.procesando ||
            estado.cargando ||
            estado.errorCarga != null
        ) return

        if (estado.categoriasDisponibles.isEmpty()) {

            _uiState.update {

                it.copy(
                    error = "No tienes categorías de gasto " +
                            "disponibles para este periodo.",
                    mensaje = null
                )
            }

            return
        }

        _uiState.update {

            it.copy(
                formulario = PresupuestoFormularioEstado(
                    periodo = it.periodo
                ),
                error = null,
                mensaje = null
            )
        }
    }

    fun editarPresupuesto(
        detalle: PresupuestoDetalle
    ) {

        if (_uiState.value.procesando) return

        val presupuesto = detalle.presupuesto

        _uiState.update {

            it.copy(

                formulario = PresupuestoFormularioEstado(

                    presupuestoId =
                        presupuesto.presupuestoId,

                    categoriaId =
                        presupuesto.categoriaId,

                    nombreCategoria =
                        detalle.nombreCategoria,

                    periodo = YearMonth.of(
                        presupuesto.anio,
                        presupuesto.mes
                    ),

                    monto = MonedaUtils.centimosASoles(
                        presupuesto.montoPresupuestadoCentimos
                    ).toPlainString()
                ),

                error = null,
                mensaje = null
            )
        }
    }

    fun cambiarCategoria(
        categoriaId: Long
    ) {

        _uiState.update { estado ->

            val formulario = estado.formulario
            val categoria = estado.categoriasDisponibles
                .firstOrNull {
                    it.categoriaId == categoriaId
                }

            if (
                estado.procesando ||
                formulario == null ||
                formulario.esEdicion ||
                categoria == null
            ) {

                estado

            } else {

                estado.copy(
                    formulario = formulario.copy(
                        categoriaId = categoriaId,
                        nombreCategoria = categoria.nombre
                    ),
                    error = null
                )
            }
        }
    }

    fun cambiarMonto(
        monto: String
    ) {

        if (
            monto.length > 24 ||
            monto.any {
                it !in '0'..'9' &&
                        it != '.' &&
                        it != ','
            }
        ) return

        _uiState.update { estado ->

            if (estado.procesando) {

                estado

            } else {

                estado.copy(
                    formulario = estado.formulario?.copy(
                        monto = monto
                    ),
                    error = null
                )
            }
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

        actualizarFecha()
    }

    // ==========================================
    // GUARDAR PRESUPUESTO
    // ==========================================

    fun guardarPresupuesto() {

        val formulario = _uiState.value.formulario
            ?: return

        ejecutarOperacion {

            val categoriaId = formulario.categoriaId
                ?: throw IllegalArgumentException(
                    "Selecciona una categoría"
                )

            val montoCentimos =
                formulario.obtenerMontoCentimos()
                    ?: throw IllegalArgumentException(
                        "Ingresa un monto mayor a cero " +
                                "con máximo dos decimales"
                    )

            val presupuestoId = formulario.presupuestoId

            if (presupuestoId == null) {

                repository.registrar(

                    usuarioId = usuarioId,

                    borrador = PresupuestoBorrador(
                        categoriaId = categoriaId,
                        limiteCentimos = montoCentimos,
                        anio = formulario.periodo.year,
                        mes = formulario.periodo.monthValue
                    )
                )

            } else {

                repository.actualizar(
                    usuarioId = usuarioId,
                    presupuestoId = presupuestoId,
                    limiteCentimos = montoCentimos
                )
            }

            _uiState.update {

                it.copy(
                    formulario = null,
                    mensaje = if (presupuestoId == null) {
                        "Presupuesto guardado correctamente"
                    } else {
                        "Presupuesto actualizado correctamente"
                    }
                )
            }
        }
    }

    // ==========================================
    // ELIMINAR PRESUPUESTO
    // ==========================================

    fun eliminarPresupuesto(
        presupuestoId: Long
    ) {

        ejecutarOperacion {

            repository.eliminar(
                usuarioId = usuarioId,
                presupuestoId = presupuestoId
            )

            _uiState.update {

                it.copy(
                    mensaje =
                        "Presupuesto eliminado correctamente"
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

            actualizarFecha()
        }
    }

    companion object {

        fun factory(
            context: Context,
            usuarioId: Long
        ): ViewModelProvider.Factory {

            val appContext = context.applicationContext

            return viewModelFactory {

                initializer {

                    val database =
                        MoniDatabase.getInstance(appContext)

                    PresupuestosViewModel(
                        repository =
                            PresupuestoRepository(database),

                        movimientoRepository =
                            MovimientoRepository(database),

                        usuarioId = usuarioId
                    )
                }
            }
        }
    }
}