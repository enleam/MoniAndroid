package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.MovimientoRepository
import com.enleam.moni.data.repository.MetaAhorroRepository
import com.enleam.moni.domain.models.MetaAhorroResumen
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(

    private val repository: MovimientoRepository,

    private val metaRepository: MetaAhorroRepository,

    private val usuarioId: Long

) : ViewModel() {

    private data class ConsultaDashboard(

        val fecha: LocalDate = LocalDate.now(),

        val reintento: Int = 0
    )

    private val consulta = MutableStateFlow(
        ConsultaDashboard()
    )

    val uiState: StateFlow<DashboardUiState> = consulta

        .flatMapLatest { consultaActual ->

            // Informacion financiera del dashboard
            val datosFinancieros =
                repository.observarDashboard(

                    usuarioId = usuarioId,

                    fechaActual = consultaActual.fecha
                )

            // Metas activas y completadas
            val metasAhorro =
                metaRepository.observarMetasVigentes(
                    usuarioId = usuarioId
                )

            // Combinar ambas fuentes de informacion
            combine(

                datosFinancieros,

                metasAhorro

            ) { datos, metas ->

                val resumenMetas = MetaAhorroResumen(

                    metas = metas,

                    saldoAcumuladoCentimos =
                        datos.saldoAcumuladoCentimos
                )

                DashboardUiState(

                    cargando = false,

                    fechaActual = consultaActual.fecha,

                    datos = datos,

                    resumenMetas = resumenMetas
                )
            }

                .onStart {

                    emit(
                        DashboardUiState(

                            cargando = true,

                            fechaActual = consultaActual.fecha
                        )
                    )
                }

                .catch {

                    emit(
                        DashboardUiState(

                            cargando = false,

                            fechaActual = consultaActual.fecha,

                            error = "No se pudo cargar la información financiera"
                        )
                    )
                }
        }

        .stateIn(

            scope = viewModelScope,

            started = SharingStarted.WhileSubscribed(

                stopTimeoutMillis = 5_000,

                replayExpirationMillis = 0
            ),

            initialValue = DashboardUiState()
        )

    init {

        // Comprobar periodicamente si cambio la fecha
        viewModelScope.launch {

            while (isActive) {

                delay(30_000L)

                actualizarFecha()
            }
        }
    }

    // Actualizar el periodo cuando cambia la fecha
    fun actualizarFecha() {

        consulta.update {

            it.copy(
                fecha = LocalDate.now()
            )
        }
    }

    // Reintentar si ocurre un error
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

            val appContext = context.applicationContext

            return viewModelFactory {

                initializer {

                    val database = MoniDatabase.getInstance(
                        appContext
                    )

                    DashboardViewModel(

                        repository = MovimientoRepository(
                            database
                        ),

                        metaRepository = MetaAhorroRepository(
                            database
                        ),

                        usuarioId = usuarioId
                    )
                }
            }
        }
    }
}