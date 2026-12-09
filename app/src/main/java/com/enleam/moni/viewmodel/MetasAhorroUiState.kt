package com.enleam.moni.viewmodel

import com.enleam.moni.domain.models.MetaAhorroDetalle
import com.enleam.moni.domain.models.MetaAhorroResumen
import com.enleam.moni.util.MonedaUtils
import java.time.LocalDate

enum class FiltroMeta(val etiqueta: String) {

    ACTIVAS("Activas"),
    COMPLETADAS("Completadas")
}

enum class TipoOperacionAhorro {

    APORTE,
    RETIRO
}

// Convertir el monto ingresado a centimos
internal fun convertirMontoMeta(texto: String): Long? {

    val normalizado = texto.trim().replace(',', '.')

    if (!normalizado.matches(
            Regex("[0-9]+(\\.[0-9]{1,2})?")
        )
    ) return null

    return runCatching {
        MonedaUtils.solesACentimos(
            normalizado.toBigDecimal()
        )
    }.getOrNull()?.takeIf { it > 0L }
}

// Formulario para crear y editar metas
data class MetaFormularioEstado(

    val metaId: Long? = null,
    val nombre: String = "",
    val descripcion: String = "",
    val objetivo: String = "",
    val fechaLimite: LocalDate? = null,
    val ahorradoCentimos: Long = 0L

) {

    val esEdicion: Boolean
        get() = metaId != null

    fun obtenerObjetivoCentimos(): Long? {

        return convertirMontoMeta(objetivo)
    }
}

// Formulario para agregar o retirar ahorro
data class OperacionAhorroEstado(

    val metaId: Long,
    val tipo: TipoOperacionAhorro,
    val monto: String = ""

) {

    fun obtenerMontoCentimos(): Long? {

        return convertirMontoMeta(monto)
    }
}

// Estado principal
data class MetasAhorroUiState(

    val cargando: Boolean = true,
    val procesando: Boolean = false,

    val fechaActual: LocalDate = LocalDate.now(),

    val resumen: MetaAhorroResumen =
        MetaAhorroResumen(),

    val filtro: FiltroMeta = FiltroMeta.ACTIVAS,

    val formulario: MetaFormularioEstado? = null,

    val operacion: OperacionAhorroEstado? = null,

    val errorCarga: String? = null,
    val error: String? = null,
    val mensaje: String? = null

) {

    val metasFiltradas: List<MetaAhorroDetalle>
        get() = when (filtro) {

            FiltroMeta.ACTIVAS ->
                resumen.metasActivas

            FiltroMeta.COMPLETADAS ->
                resumen.metasCompletadas
        }

    val metaOperacion: MetaAhorroDetalle?
        get() = resumen.metas.firstOrNull {

            it.meta.metaId == operacion?.metaId &&
                    !it.estaCancelada
        }

    // Monto maximo permitido en una operacion
    val montoMaximoOperacion: Long
        get() {

            val operacionActual = operacion ?: return 0L
            val detalle = metaOperacion ?: return 0L

            return when (operacionActual.tipo) {

                TipoOperacionAhorro.APORTE -> minOf(

                    detalle.progreso.faltanteCentimos,

                    resumen.saldo
                        .disponibleParaAhorrarCentimos
                )

                TipoOperacionAhorro.RETIRO ->
                    detalle.meta.montoActualCentimos
            }
        }
}