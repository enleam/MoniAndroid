package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.ReporteRepository
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class ReportesViewModel(

    private val repository: ReporteRepository,

    private val usuarioId: Long

) : ViewModel() {

    private data class ConsultaReporte(

        val fecha: LocalDate = LocalDate.now(),

        val periodo: YearMonth = YearMonth.from(fecha),

        val reintento: Int = 0
    )

    private val consulta = MutableStateFlow(
        ConsultaReporte()
    )

    private val tipoDistribucion = MutableStateFlow(
        TipoMovimiento.GASTO
    )

    // ==========================================
    // CONSULTAR REPORTES
    // ==========================================

    private val estadoReporte = consulta

        .flatMapLatest { consultaActual ->

            repository.observarReporte(

                usuarioId = usuarioId,

                periodo = consultaActual.periodo,

                fechaActual = consultaActual.fecha

            ).map { reporte ->

                ReportesUiState(

                    cargando = false,

                    fechaActual = consultaActual.fecha,

                    periodo = consultaActual.periodo,

                    reporte = reporte
                )

            }.onStart {

                emit(

                    ReportesUiState(

                        cargando = true,

                        fechaActual = consultaActual.fecha,

                        periodo = consultaActual.periodo
                    )
                )

            }.catch {

                emit(

                    ReportesUiState(

                        cargando = false,

                        fechaActual = consultaActual.fecha,

                        periodo = consultaActual.periodo,

                        error = "No se pudieron cargar los reportes"
                    )
                )
            }
        }

    val uiState: StateFlow<ReportesUiState> = combine(

        estadoReporte,

        tipoDistribucion

    ) { estado, tipo ->

        estado.copy(
            tipoDistribucion = tipo
        )

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(
            stopTimeoutMillis = 5_000,
            replayExpirationMillis = 0
        ),

        initialValue = ReportesUiState()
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

            if (anterior >= YearMonth.of(1900, 6)) {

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

            if (siguiente <= YearMonth.from(actual.fecha)) {

                actual.copy(periodo = siguiente)

            } else {

                actual
            }
        }
    }

    fun irMesActual() {

        val hoy = LocalDate.now()

        consulta.update {

            it.copy(
                fecha = hoy,
                periodo = YearMonth.from(hoy)
            )
        }
    }

    // Actualizar la fecha sin perder el mes seleccionado
    fun actualizarFecha() {

        val hoy = LocalDate.now()

        consulta.update { actual ->

            val periodoActual = YearMonth.from(hoy)

            val estabaEnMesActual =
                actual.periodo == YearMonth.from(actual.fecha)

            val nuevoPeriodo = if (
                estabaEnMesActual ||
                actual.periodo > periodoActual
            ) {

                periodoActual

            } else {

                actual.periodo
            }

            actual.copy(
                fecha = hoy,
                periodo = nuevoPeriodo
            )
        }
    }

    // ==========================================
    // FILTROS
    // ==========================================

    fun seleccionarDistribucion(
        tipo: TipoMovimiento
    ) {

        tipoDistribucion.value = tipo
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

                    ReportesViewModel(

                        repository = ReporteRepository(
                            database
                        ),

                        usuarioId = usuarioId
                    )
                }
            }
        }
    }
}