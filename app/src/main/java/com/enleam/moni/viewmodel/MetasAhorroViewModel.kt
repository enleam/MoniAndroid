package com.enleam.moni.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.MetaAhorroRepository
import com.enleam.moni.domain.models.MetaAhorroBorrador
import com.enleam.moni.domain.models.MetaAhorroDetalle
import com.enleam.moni.util.MonedaUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

class MetasAhorroViewModel(

    private val repository: MetaAhorroRepository,

    private val usuarioId: Long

) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MetasAhorroUiState()
    )

    val uiState: StateFlow<MetasAhorroUiState> =
        _uiState.asStateFlow()

    private var consultaJob: Job? = null

    init {

        cargarMetas()

        viewModelScope.launch {

            while (isActive) {

                delay(30_000L)

                actualizarFecha()
            }
        }
    }

    // ==========================================
    // CONSULTAR METAS
    // ==========================================

    private fun cargarMetas() {

        consultaJob?.cancel()

        val fecha = _uiState.value.fechaActual

        _uiState.update {
            it.copy(
                cargando = true,
                errorCarga = null
            )
        }

        consultaJob = viewModelScope.launch {

            try {

                repository.observarResumen(
                    usuarioId = usuarioId,
                    fechaActual = fecha
                ).collect { resumen ->

                    _uiState.update {

                        it.copy(
                            cargando = false,
                            resumen = resumen,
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
                            "No se pudieron cargar las metas"
                    )
                }
            }
        }
    }

    fun reintentar() {

        cargarMetas()
    }

    fun actualizarFecha() {

        val hoy = LocalDate.now()

        if (hoy == _uiState.value.fechaActual) return

        _uiState.update {
            it.copy(fechaActual = hoy)
        }

        cargarMetas()
    }

    fun seleccionarFiltro(filtro: FiltroMeta) {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                filtro = filtro,
                error = null,
                mensaje = null
            )
        }
    }

    // ==========================================
    // CREAR Y EDITAR METAS
    // ==========================================

    fun nuevaMeta() {

        if (_uiState.value.procesando) return

        _uiState.update {

            it.copy(
                formulario = MetaFormularioEstado(),
                error = null,
                mensaje = null
            )
        }
    }

    fun editarMeta(detalle: MetaAhorroDetalle) {

        if (
            _uiState.value.procesando ||
            detalle.estaCancelada
        ) return

        val meta = detalle.meta

        _uiState.update {

            it.copy(
                formulario = MetaFormularioEstado(

                    metaId = meta.metaId,

                    nombre = meta.nombre,

                    descripcion = meta.descripcion ?: "",

                    objetivo = MonedaUtils.centimosASoles(
                        meta.montoObjetivoCentimos
                    ).toPlainString(),

                    fechaLimite = meta.fechaObjetivo,

                    ahorradoCentimos = meta.montoActualCentimos
                ),
                error = null,
                mensaje = null
            )
        }
    }

    fun cambiarNombre(nombre: String) {

        if (nombre.length <= 80) {

            modificarFormulario {
                it.copy(nombre = nombre)
            }
        }
    }

    fun cambiarDescripcion(descripcion: String) {

        if (descripcion.length <= 200) {

            modificarFormulario {
                it.copy(descripcion = descripcion)
            }
        }
    }

    fun cambiarObjetivo(objetivo: String) {

        if (montoEditable(objetivo)) {

            modificarFormulario {
                it.copy(objetivo = objetivo)
            }
        }
    }

    fun cambiarFecha(fecha: LocalDate?) {

        modificarFormulario {
            it.copy(fechaLimite = fecha)
        }
    }

    private fun modificarFormulario(
        transformacion: (MetaFormularioEstado) ->
        MetaFormularioEstado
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
                    formulario = transformacion(formulario),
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
    }

    fun guardarMeta() {

        val formulario = _uiState.value.formulario
            ?: return

        ejecutarOperacion {

            val objetivo =
                formulario.obtenerObjetivoCentimos()
                    ?: throw IllegalArgumentException(
                        "Ingresa un objetivo válido mayor a cero"
                    )

            val borrador = MetaAhorroBorrador(
                nombre = formulario.nombre,
                descripcion = formulario.descripcion,
                objetivoCentimos = objetivo,
                fechaLimite = formulario.fechaLimite
            )

            val metaId = formulario.metaId

            if (metaId == null) {

                repository.registrar(
                    usuarioId = usuarioId,
                    borrador = borrador
                )

            } else {

                repository.actualizar(
                    usuarioId = usuarioId,
                    metaId = metaId,
                    borrador = borrador
                )
            }

            _uiState.update {

                it.copy(
                    formulario = null,

                    filtro = if (
                        objetivo == formulario.ahorradoCentimos
                    ) {
                        FiltroMeta.COMPLETADAS
                    } else {
                        FiltroMeta.ACTIVAS
                    },

                    mensaje = if (metaId == null) {
                        "Meta creada correctamente"
                    } else {
                        "Meta actualizada correctamente"
                    }
                )
            }
        }
    }

    // ==========================================
    // APORTES Y RETIROS
    // ==========================================

    fun abrirOperacion(
        detalle: MetaAhorroDetalle,
        tipo: TipoOperacionAhorro
    ) {

        if (
            _uiState.value.procesando ||
            detalle.estaCancelada
        ) return

        if (
            tipo == TipoOperacionAhorro.APORTE &&
            detalle.estaCompletada
        ) return

        _uiState.update {

            it.copy(
                operacion = OperacionAhorroEstado(
                    metaId = detalle.meta.metaId,
                    tipo = tipo
                ),
                error = null,
                mensaje = null
            )
        }
    }

    fun cambiarMontoOperacion(monto: String) {

        if (!montoEditable(monto)) return

        _uiState.update {

            if (it.procesando) {

                it

            } else {

                it.copy(
                    operacion = it.operacion?.copy(
                        monto = monto
                    ),
                    error = null
                )
            }
        }
    }

    fun cerrarOperacion() {

        if (_uiState.value.procesando) return

        _uiState.update {
            it.copy(
                operacion = null,
                error = null
            )
        }
    }

    fun confirmarOperacion() {

        val operacion = _uiState.value.operacion ?: return

        ejecutarOperacion {

            val monto = operacion.obtenerMontoCentimos()
                ?: throw IllegalArgumentException(
                    "Ingresa un monto válido mayor a cero"
                )

            when (operacion.tipo) {

                TipoOperacionAhorro.APORTE -> {

                    repository.agregarAhorro(
                        usuarioId,
                        operacion.metaId,
                        monto
                    )
                }

                TipoOperacionAhorro.RETIRO -> {

                    repository.retirarAhorro(
                        usuarioId,
                        operacion.metaId,
                        monto
                    )
                }
            }

            val metaActualizada = repository.obtenerMeta(
                usuarioId,
                operacion.metaId
            )

            _uiState.update {

                it.copy(
                    operacion = null,

                    filtro = if (
                        metaActualizada?.estado ==
                        com.enleam.moni.domain.models
                            .EstadoMeta.COMPLETADA
                    ) {
                        FiltroMeta.COMPLETADAS
                    } else {
                        FiltroMeta.ACTIVAS
                    },

                    mensaje = when (operacion.tipo) {

                        TipoOperacionAhorro.APORTE ->
                            "Ahorro agregado correctamente"

                        TipoOperacionAhorro.RETIRO ->
                            "Retiro realizado correctamente"
                    }
                )
            }
        }
    }

    // ==========================================
// ELIMINAR META
// ==========================================

    fun eliminarMeta(metaId: Long) {

        ejecutarOperacion {

            repository.cancelar(
                usuarioId,
                metaId
            )

            _uiState.update {

                it.copy(
                    mensaje = "Meta eliminada correctamente. " +
                            "El dinero reservado ha sido liberado."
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

    private fun montoEditable(monto: String): Boolean {

        return monto.length <= 24 &&
                monto.all {
                    it in '0'..'9' || it == '.' || it == ','
                }
    }

    // ==========================================
    // CONTROL DE OPERACIONES
    // ==========================================

    private fun ejecutarOperacion(
        operacion: suspend () -> Unit
    ) {

        val estado = _uiState.value

        if (
            estado.procesando ||
            estado.cargando ||
            estado.errorCarga != null
        ) return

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

                    MetasAhorroViewModel(
                        repository = MetaAhorroRepository(
                            database
                        ),
                        usuarioId = usuarioId
                    )
                }
            }
        }
    }
}