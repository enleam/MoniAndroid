package com.enleam.moni.viewmodel

import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.PresupuestoResumen
import com.enleam.moni.util.MonedaUtils
import java.time.LocalDate
import java.time.YearMonth

// Estado del formulario
data class PresupuestoFormularioEstado(

    val presupuestoId: Long? = null,
    val categoriaId: Long? = null,
    val nombreCategoria: String = "",
    val periodo: YearMonth = YearMonth.now(),
    val monto: String = ""

) {

    val esEdicion: Boolean
        get() = presupuestoId != null

    fun obtenerMontoCentimos(): Long? {

        val texto = monto.trim().replace(',', '.')

        if (!texto.matches(Regex("[0-9]+(\\.[0-9]{1,2})?"))) {
            return null
        }

        return runCatching {

            MonedaUtils.solesACentimos(
                texto.toBigDecimal()
            )

        }.getOrNull()?.takeIf { it > 0L }
    }
}

// Estado principal de presupuestos
data class PresupuestosUiState(

    val cargando: Boolean = true,
    val procesando: Boolean = false,

    val fechaActual: LocalDate = LocalDate.now(),

    val periodo: YearMonth = YearMonth.from(fechaActual),

    val resumen: PresupuestoResumen = PresupuestoResumen(),

    val categorias: List<CategoriaEntity> = emptyList(),

    val gastosPorCategoria: Map<Long, Long> = emptyMap(),

    val formulario: PresupuestoFormularioEstado? = null,

    val errorCarga: String? = null,
    val error: String? = null,
    val mensaje: String? = null

) {

    // Categorias que todavia no tienen presupuesto
    val categoriasDisponibles: List<CategoriaEntity>
        get() {

            val categoriasOcupadas = resumen.presupuestos
                .map {
                    it.presupuesto.categoriaId
                }
                .toSet()

            return categorias.filter {

                it.activo &&
                        it.categoriaId !in categoriasOcupadas
            }
        }

    val gastadoFormularioCentimos: Long
        get() = formulario?.categoriaId?.let {
            gastosPorCategoria[it]
        } ?: 0L

    val esMesActual: Boolean
        get() = periodo == YearMonth.from(fechaActual)
}