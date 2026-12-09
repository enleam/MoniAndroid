package com.enleam.moni

import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.data.local.entities.PresupuestoEntity
import com.enleam.moni.domain.models.PresupuestoDetalle
import com.enleam.moni.domain.models.PresupuestoResumen
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.viewmodel.PresupuestoFormularioEstado
import com.enleam.moni.viewmodel.PresupuestosUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PresupuestosUiStateTest {

    private val fecha = LocalDate.of(
        2026, 12, 8
    )

    private val categorias = listOf(

        CategoriaEntity(
            categoriaId = 1L,
            usuarioId = 1L,
            nombre = "Alimentación",
            tipo = TipoMovimiento.GASTO,
            activo = true
        ),

        CategoriaEntity(
            categoriaId = 2L,
            usuarioId = 1L,
            nombre = "Transporte",
            tipo = TipoMovimiento.GASTO,
            activo = true
        ),

        CategoriaEntity(
            categoriaId = 3L,
            usuarioId = 1L,
            nombre = "Compras",
            tipo = TipoMovimiento.GASTO,
            activo = false
        )
    )

    private val presupuesto = PresupuestoDetalle(

        presupuesto = PresupuestoEntity(
            presupuestoId = 1L,
            usuarioId = 1L,
            categoriaId = 1L,
            anio = 2026,
            mes = 12,
            montoPresupuestadoCentimos = 50000L
        ),

        nombreCategoria = "Alimentación",

        gastadoCentimos = 3000L
    )

    private val estado = PresupuestosUiState(

        cargando = false,

        fechaActual = fecha,

        periodo = YearMonth.from(fecha),

        resumen = PresupuestoResumen(
            presupuestos = listOf(presupuesto)
        ),

        categorias = categorias,

        gastosPorCategoria = mapOf(
            1L to 3000L,
            2L to 350L
        )
    )

    @Test
    fun categoriasOcupadasEInactivasExcluidas() {

        assertEquals(
            listOf(2L),
            estado.categoriasDisponibles.map {
                it.categoriaId
            }
        )
    }

    @Test
    fun categoriasDisponiblesEnOtroMes() {

        val nuevoMes = estado.copy(

            periodo = YearMonth.of(2027, 1),

            resumen = PresupuestoResumen(),

            gastosPorCategoria = emptyMap()
        )

        assertEquals(
            listOf(1L, 2L),
            nuevoMes.categoriasDisponibles.map {
                it.categoriaId
            }
        )
    }

    @Test
    fun gastoDelFormularioCorrecto() {

        val formulario = estado.copy(

            formulario = PresupuestoFormularioEstado(
                categoriaId = 2L
            )
        )

        assertEquals(
            350L,
            formulario.gastadoFormularioCentimos
        )
    }

    @Test
    fun gastoSinCategoriaEsCero() {

        assertEquals(
            0L,
            estado.gastadoFormularioCentimos
        )
    }

    @Test
    fun montoDecimalValido() {

        val formulario = PresupuestoFormularioEstado(
            monto = "500.50"
        )

        assertEquals(
            50050L,
            formulario.obtenerMontoCentimos() ?: -1L
        )
    }

    @Test
    fun montoConComaValido() {

        val formulario = PresupuestoFormularioEstado(
            monto = "250,75"
        )

        assertEquals(
            25075L,
            formulario.obtenerMontoCentimos() ?: -1L
        )
    }

    @Test
    fun montosInvalidosRechazados() {

        val montos = listOf(
            "",
            "0",
            "-50",
            "25.999",
            "10.2.5",
            "abc",
            "999999999999999999999999"
        )

        montos.forEach { monto ->

            assertNull(
                PresupuestoFormularioEstado(
                    monto = monto
                ).obtenerMontoCentimos()
            )
        }
    }

    @Test
    fun periodoActualIdentificadoCorrectamente() {

        assertTrue(estado.esMesActual)

        assertFalse(

            estado.copy(
                periodo = YearMonth.of(2026, 11)
            ).esMesActual
        )
    }
}