package com.enleam.moni

import com.enleam.moni.data.local.entities.MetaAhorroEntity
import com.enleam.moni.domain.models.EstadoMeta
import com.enleam.moni.domain.models.MetaAhorroBorrador
import com.enleam.moni.domain.models.MetaAhorroDetalle
import com.enleam.moni.domain.models.MetaAhorroResumen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate

class MetaAhorroResumenTest {

    private val hoy = LocalDate.of(
        2026, 12, 8
    )

    private fun meta(
        id: Long,
        objetivo: Long,
        ahorrado: Long,
        activo: Boolean = true
    ): MetaAhorroDetalle {

        return MetaAhorroDetalle(

            meta = MetaAhorroEntity(

                metaId = id,

                usuarioId = 1L,

                nombre = "Meta $id",

                montoObjetivoCentimos = objetivo,

                montoActualCentimos = ahorrado,

                estado = if (ahorrado == objetivo) {

                    EstadoMeta.COMPLETADA

                } else {

                    EstadoMeta.ACTIVA
                },

                activo = activo
            )
        )
    }

    private val resumen = MetaAhorroResumen(

        saldoAcumuladoCentimos = 200000L,

        metas = listOf(

            // Laptop: en progreso
            meta(
                id = 1L,
                objetivo = 350000L,
                ahorrado = 60000L
            ),

            // Fondo de emergencia: completada
            meta(
                id = 2L,
                objetivo = 50000L,
                ahorrado = 50000L
            ),

            // Viaje: cancelada
            meta(
                id = 3L,
                objetivo = 100000L,
                ahorrado = 20000L,
                activo = false
            )
        )
    )

    // ==========================================
    // ESTADOS DE LAS METAS
    // ==========================================

    @Test
    fun clasificacionDeMetasCorrecta() {

        assertEquals(
            1,
            resumen.cantidadActivas
        )

        assertEquals(
            1,
            resumen.cantidadCompletadas
        )

        assertEquals(
            1,
            resumen.cantidadCanceladas
        )
    }

    @Test
    fun metaCompletadaConservaReserva() {

        val completada =
            resumen.metasCompletadas.single()

        assertEquals(
            50000L,
            completada.reservadoCentimos
        )

        assertTrue(
            completada.estaCompletada
        )
    }

    @Test
    fun cancelacionTienePrioridadSobreEstado() {

        val cancelada = meta(
            id = 4L,
            objetivo = 50000L,
            ahorrado = 50000L,
            activo = false
        )

        assertTrue(
            cancelada.estaCancelada
        )

        assertFalse(
            cancelada.estaCompletada
        )

        assertEquals(
            0L,
            cancelada.reservadoCentimos
        )

        assertEquals(
            "Cancelada",
            cancelada.estadoVisible
        )
    }

    // ==========================================
    // CALCULOS FINANCIEROS
    // ==========================================

    @Test
    fun totalReservadoExcluyeCanceladas() {

        assertEquals(
            110000L,
            resumen.saldo.reservadoCentimos
        )
    }

    @Test
    fun saldoDisponibleCorrecto() {

        assertEquals(
            90000L,
            resumen.saldo.saldoDisponibleCentimos
        )
    }

    @Test
    fun objetivosYPendientesCorrectos() {

        assertEquals(
            400000L,
            resumen.totalObjetivoCentimos
        )

        assertEquals(
            290000L,
            resumen.totalPendienteCentimos
        )
    }

    @Test
    fun cancelarMetaLiberaLaReserva() {

        val resumenFinal = resumen.copy(

            metas = resumen.metas.map { detalle ->

                if (detalle.meta.metaId == 1L) {

                    detalle.copy(

                        meta = detalle.meta.copy(
                            activo = false
                        )
                    )

                } else {

                    detalle
                }
            }
        )

        assertEquals(
            200000L,
            resumenFinal.saldo.saldoAcumuladoCentimos
        )

        assertEquals(
            50000L,
            resumenFinal.saldo.reservadoCentimos
        )

        assertEquals(
            150000L,
            resumenFinal.saldo.saldoDisponibleCentimos
        )

        assertEquals(
            2,
            resumenFinal.cantidadCanceladas
        )

        // Conservar el monto historico de la meta
        assertEquals(
            60000L,
            resumenFinal.metas.first {
                it.meta.metaId == 1L
            }.meta.montoActualCentimos
        )
    }

    @Test
    fun resumenSinMetas() {

        val vacio = MetaAhorroResumen(
            saldoAcumuladoCentimos = 100000L
        )

        assertEquals(
            0L,
            vacio.saldo.reservadoCentimos
        )

        assertEquals(
            100000L,
            vacio.saldo.saldoDisponibleCentimos
        )

        assertEquals(
            0,
            vacio.cantidadActivas
        )
    }

    // ==========================================
    // VALIDACION DE DESCRIPCION
    // ==========================================

    @Test
    fun descripcionLimpiaCorrectamente() {

        val borrador = MetaAhorroBorrador(
            nombre = "Laptop",
            objetivoCentimos = 350000L,
            descripcion = "  Laptop para estudiar  "
        )

        borrador.validarCreacion(hoy)

        assertEquals(
            "Laptop para estudiar",
            borrador.descripcionLimpia
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun descripcionDemasiadoLargaRechazada() {

        MetaAhorroBorrador(

            nombre = "Laptop",

            objetivoCentimos = 350000L,

            descripcion = "A".repeat(201)

        ).validar()
    }
}