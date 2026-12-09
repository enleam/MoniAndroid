package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.MovimientoRepository
import com.enleam.moni.domain.models.FiltroMovimiento
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MovimientosViewModel(

    private val repository: MovimientoRepository,

    private val usuarioId: Long

) : ViewModel() {

    private data class ConsultaMovimientos(

        val fecha: LocalDate = LocalDate.now(),

        val reintento: Int = 0
    )

    private val consulta = MutableStateFlow(
        ConsultaMovimientos()
    )

    private val filtroSeleccionado = MutableStateFlow(
        FiltroMovimiento.TODOS
    )

    // Consultar los movimientos del mes actual
    private val estadoMovimientos = consulta

        .flatMapLatest { consultaActual ->

            repository.observarMovimientosMes(

                usuarioId = usuarioId,

                fechaActual = consultaActual.fecha
            )

                .map { movimientos ->

                    MovimientosUiState(

                        cargando = false,

                        fechaActual = consultaActual.fecha,

                        movimientos = movimientos
                    )
                }

                .onStart {

                    emit(
                        MovimientosUiState(

                            cargando = true,

                            fechaActual = consultaActual.fecha
                        )
                    )
                }

                .catch {

                    emit(
                        MovimientosUiState(

                            cargando = false,

                            fechaActual = consultaActual.fecha,

                            error = "No se pudieron cargar los movimientos"
                        )
                    )
                }
        }

    // Combinar los movimientos con el filtro seleccionado
    val uiState: StateFlow<MovimientosUiState> = combine(

        estadoMovimientos,

        filtroSeleccionado

    ) { estado, filtro ->

        estado.copy(
            filtro = filtro
        )

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(
            stopTimeoutMillis = 5_000,
            replayExpirationMillis = 0
        ),

        initialValue = MovimientosUiState()
    )

    init {

        // Detectar automaticamente el cambio de fecha
        viewModelScope.launch {

            while (isActive) {

                delay(30_000L)

                actualizarFecha()
            }
        }
    }

    // Cambiar filtro sin volver a consultar Room
    fun seleccionarFiltro(
        filtro: FiltroMovimiento
    ) {

        filtroSeleccionado.value = filtro
    }

    // Actualizar la fecha y el periodo consultado
    fun actualizarFecha() {

        consulta.update {

            it.copy(
                fecha = LocalDate.now()
            )
        }
    }

    // Reintentar la consulta
    fun reintentar() {

        consulta.update {

            it.copy(

                fecha = LocalDate.now(),

                reintento = it.reintento + 1
            )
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
                        MoniDatabase.getInstance(
                            appContext
                        )

                    MovimientosViewModel(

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