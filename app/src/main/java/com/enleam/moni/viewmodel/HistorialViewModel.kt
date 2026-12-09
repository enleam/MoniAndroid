package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.MovimientoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialViewModel(

    private val repository: MovimientoRepository,

    private val usuarioId: Long

) : ViewModel() {

    private data class ConsultaHistorial(

        val fecha: LocalDate = LocalDate.now(),

        val periodo: YearMonth =
            YearMonth.from(fecha).minusMonths(1),

        val reintento: Int = 0
    )

    private val consulta = MutableStateFlow(
        ConsultaHistorial()
    )

    private val filtro = MutableStateFlow(
        FiltroHistorial.TODOS
    )

    private val busqueda = MutableStateFlow("")

    // ==========================================
    // CONSULTAR MOVIMIENTOS HISTORICOS
    // ==========================================

    private val estadoHistorial = consulta

        .flatMapLatest { consultaActual ->

            repository.observarMovimientosPorMes(

                usuarioId = usuarioId,

                anio = consultaActual.periodo.year,

                mes = consultaActual.periodo.monthValue

            ).map { movimientos ->

                HistorialUiState(

                    cargando = false,

                    fechaActual = consultaActual.fecha,

                    periodo = consultaActual.periodo,

                    movimientos = movimientos
                )

            }.onStart {

                emit(

                    HistorialUiState(

                        cargando = true,

                        fechaActual = consultaActual.fecha,

                        periodo = consultaActual.periodo
                    )
                )

            }.catch {

                emit(

                    HistorialUiState(

                        cargando = false,

                        fechaActual = consultaActual.fecha,

                        periodo = consultaActual.periodo,

                        error = "No se pudo cargar el historial"
                    )
                )
            }
        }

    val uiState: StateFlow<HistorialUiState> = combine(

        estadoHistorial,

        filtro,

        busqueda

    ) { estado, filtroActual, busquedaActual ->

        estado.copy(

            filtro = filtroActual,

            busqueda = busquedaActual
        )

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(

            stopTimeoutMillis = 5_000,

            replayExpirationMillis = 0
        ),

        initialValue = HistorialUiState()
    )

    init {

        viewModelScope.launch {

            while (isActive) {

                delay(30_000L)

                actualizarFecha()
            }
        }
    }

    // ==========================================
    // CONTROL DEL PERIODO
    // ==========================================

    fun mesAnterior() {

        actualizarFecha()

        consulta.update { actual ->

            val anterior =
                actual.periodo.minusMonths(1)

            if (anterior >= YearMonth.of(1900, 1)) {

                actual.copy(periodo = anterior)

            } else {

                actual
            }
        }
    }

    fun mesSiguiente() {

        actualizarFecha()

        consulta.update { actual ->

            val siguiente =
                actual.periodo.plusMonths(1)

            val ultimo =
                YearMonth.from(actual.fecha)
                    .minusMonths(1)

            if (siguiente <= ultimo) {

                actual.copy(periodo = siguiente)

            } else {

                actual
            }
        }
    }

    fun irUltimoPeriodo() {

        val hoy = LocalDate.now()

        consulta.update {

            it.copy(

                fecha = hoy,

                periodo = YearMonth.from(hoy)
                    .minusMonths(1)
            )
        }
    }

    // Seleccionar directamente un mes y anio
    fun seleccionarPeriodo(periodo: YearMonth) {

        actualizarFecha()

        consulta.update { actual ->

            val ultimo =
                YearMonth.from(actual.fecha)
                    .minusMonths(1)

            if (
                periodo >= YearMonth.of(1900, 1) &&
                periodo <= ultimo
            ) {

                actual.copy(periodo = periodo)

            } else {

                actual
            }
        }
    }

    // Mantener el periodo historico seleccionado
    fun actualizarFecha() {

        val hoy = LocalDate.now()

        val ultimo = YearMonth.from(hoy)
            .minusMonths(1)

        consulta.update { actual ->

            actual.copy(

                fecha = hoy,

                periodo = minOf(
                    actual.periodo,
                    ultimo
                )
            )
        }
    }

    // ==========================================
    // FILTROS Y BUSQUEDA
    // ==========================================

    fun seleccionarFiltro(
        nuevoFiltro: FiltroHistorial
    ) {

        filtro.value = nuevoFiltro
    }

    fun cambiarBusqueda(texto: String) {

        if (texto.length <= 100) {

            busqueda.value = texto
        }
    }

    fun limpiarFiltros() {

        filtro.value = FiltroHistorial.TODOS

        busqueda.value = ""
    }

    fun reintentar() {

        actualizarFecha()

        consulta.update {

            it.copy(
                reintento = it.reintento + 1
            )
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

                    val database = MoniDatabase.getInstance(
                        appContext
                    )

                    HistorialViewModel(

                        repository = MovimientoRepository(
                            database
                        ),

                        usuarioId = usuarioId
                    )
                }
            }
        }
    }
}