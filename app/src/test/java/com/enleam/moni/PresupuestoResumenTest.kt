package com.enleam.moni

import com.enleam.moni.data.local.entities.PresupuestoEntity
import com.enleam.moni.domain.models.PresupuestoDetalle
import com.enleam.moni.domain.models.PresupuestoResumen
import org.junit.Assert.assertEquals
import org.junit.Test

class PresupuestoResumenTest {

    private fun presupuesto(
        id: Long,
        limite: Long,
        gastado: Long
    ): PresupuestoDetalle {

        return PresupuestoDetalle(

            presupuesto = PresupuestoEntity(

                presupuestoId = id,

                usuarioId = 1L,

                categoriaId = id,

                anio = 2026,

                mes = 12,

                montoPresupuestadoCentimos = limite
            ),

            nombreCategoria = "Categoría $id",

            gastadoCentimos = gastado
        )
    }

    private val resumen = PresupuestoResumen(

        presupuestos = listOf(

            // Alimentacion: 64%
            presupuesto(
                id = 1L,
                limite = 50000L,
                gastado = 32000L
            ),

            // Transporte: 82.5%
            presupuesto(
                id = 2L,
                limite = 20000L,
                gastado = 16500L
            ),

            // Entretenimiento: 120%
            presupuesto(
                id = 3L,
                limite = 10000L,
                gastado = 12000L
            )
        )
    )

    @Test
    fun totalPresupuestadoCorrecto() {

        assertEquals(
            80000L,
            resumen.totalPresupuestadoCentimos
        )
    }

    @Test
    fun totalGastadoCorrecto() {

        assertEquals(
            60500L,
            resumen.totalGastadoCentimos
        )
    }

    @Test
    fun balanceGlobalCorrecto() {

        assertEquals(
            19500L,
            resumen.balanceCentimos
        )

        assertEquals(
            19500L,
            resumen.disponibleCentimos
        )

        assertEquals(
            0L,
            resumen.excedidoCentimos
        )
    }

    @Test
    fun porcentajeGlobalCorrecto() {

        assertEquals(
            75.625,
            resumen.porcentajeConsumido,
            0.001
        )

        assertEquals(
            0.75625f,
            resumen.progresoVisual,
            0.001f
        )
    }

    @Test
    fun cantidadesPorEstadoCorrectas() {

        assertEquals(
            3,
            resumen.cantidadPresupuestos
        )

        assertEquals(
            1,
            resumen.cantidadEnAdvertencia
        )

        assertEquals(
            0,
            resumen.cantidadAgotados
        )

        assertEquals(
            1,
            resumen.cantidadExcedidos
        )
    }

    @Test
    fun presupuestoGlobalExcedido() {

        val excedido = PresupuestoResumen(

            presupuestos = listOf(

                presupuesto(
                    id = 1L,
                    limite = 10000L,
                    gastado = 15000L
                )
            )
        )

        assertEquals(
            -5000L,
            excedido.balanceCentimos
        )

        assertEquals(
            0L,
            excedido.disponibleCentimos
        )

        assertEquals(
            5000L,
            excedido.excedidoCentimos
        )

        assertEquals(
            150.0,
            excedido.porcentajeConsumido,
            0.001
        )

        assertEquals(
            1f,
            excedido.progresoVisual,
            0.001f
        )
    }

    @Test
    fun presupuestoGlobalAgotado() {

        val agotado = PresupuestoResumen(

            presupuestos = listOf(

                presupuesto(
                    id = 1L,
                    limite = 10000L,
                    gastado = 10000L
                )
            )
        )

        assertEquals(
            1,
            agotado.cantidadAgotados
        )

        assertEquals(
            0L,
            agotado.disponibleCentimos
        )
    }

    @Test
    fun resumenSinPresupuestos() {

        val vacio = PresupuestoResumen()

        assertEquals(
            0,
            vacio.cantidadPresupuestos
        )

        assertEquals(
            0L,
            vacio.totalPresupuestadoCentimos
        )

        assertEquals(
            0L,
            vacio.totalGastadoCentimos
        )

        assertEquals(
            0.0,
            vacio.porcentajeConsumido,
            0.001
        )

        assertEquals(
            0f,
            vacio.progresoVisual,
            0.001f
        )
    }
}