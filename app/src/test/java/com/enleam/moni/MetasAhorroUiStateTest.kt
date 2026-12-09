package com.enleam.moni

import com.enleam.moni.data.local.entities.MetaAhorroEntity
import com.enleam.moni.domain.models.EstadoMeta
import com.enleam.moni.domain.models.MetaAhorroDetalle
import com.enleam.moni.domain.models.MetaAhorroResumen
import com.enleam.moni.viewmodel.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MetasAhorroUiStateTest {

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

                estado = if (objetivo == ahorrado) {
                    EstadoMeta.COMPLETADA
                } else {
                    EstadoMeta.ACTIVA
                },

                activo = activo
            )
        )
    }

    private val estado = MetasAhorroUiState(

        cargando = false,

        resumen = MetaAhorroResumen(

            saldoAcumuladoCentimos = 200000L,

            metas = listOf(

                meta(
                    id = 1L,
                    objetivo = 150000L,
                    ahorrado = 60000L
                ),

                meta(
                    id = 2L,
                    objetivo = 50000L,
                    ahorrado = 50000L
                ),

                meta(
                    id = 3L,
                    objetivo = 100000L,
                    ahorrado = 20000L,
                    activo = false
                )
            )
        )
    )

    @Test
    fun filtroActivasCorrecto() {

        assertEquals(
            1L,
            estado.metasFiltradas.single().meta.metaId
        )
    }

    @Test
    fun filtroCompletadasCorrecto() {

        val filtrado = estado.copy(
            filtro = FiltroMeta.COMPLETADAS
        )

        assertEquals(
            2L,
            filtrado.metasFiltradas.single().meta.metaId
        )
    }

    @Test
    fun metasEliminadasNoSeVisualizan() {

        FiltroMeta.entries.forEach { filtro ->

            val filtrado = estado.copy(
                filtro = filtro
            )

            val metasEliminadas =
                filtrado.metasFiltradas.count {
                    it.estaCancelada
                }

            assertEquals(
                0,
                metasEliminadas
            )
        }
    }

    @Test
    fun aporteMaximoCorrecto() {

        val operacion = estado.copy(

            operacion = OperacionAhorroEstado(
                metaId = 1L,
                tipo = TipoOperacionAhorro.APORTE
            )
        )

        assertEquals(
            90000L,
            operacion.montoMaximoOperacion
        )
    }

    @Test
    fun aporteLimitadoPorSaldoDisponible() {

        val operacion = estado.copy(

            resumen = estado.resumen.copy(
                saldoAcumuladoCentimos = 130000L
            ),

            operacion = OperacionAhorroEstado(
                metaId = 1L,
                tipo = TipoOperacionAhorro.APORTE
            )
        )

        assertEquals(
            20000L,
            operacion.montoMaximoOperacion
        )
    }

    @Test
    fun retiroMaximoCorrecto() {

        val operacion = estado.copy(

            operacion = OperacionAhorroEstado(
                metaId = 1L,
                tipo = TipoOperacionAhorro.RETIRO
            )
        )

        assertEquals(
            60000L,
            operacion.montoMaximoOperacion
        )
    }

    @Test
    fun metaCanceladaNoPermiteOperaciones() {

        val operacion = estado.copy(

            operacion = OperacionAhorroEstado(
                metaId = 3L,
                tipo = TipoOperacionAhorro.APORTE
            )
        )

        assertNull(operacion.metaOperacion)

        assertEquals(
            0L,
            operacion.montoMaximoOperacion
        )
    }

    @Test
    fun metaCompletadaNoPermiteAportes() {

        val operacion = estado.copy(

            operacion = OperacionAhorroEstado(
                metaId = 2L,
                tipo = TipoOperacionAhorro.APORTE
            )
        )

        assertEquals(
            0L,
            operacion.montoMaximoOperacion
        )
    }

    @Test
    fun saldoNegativoImpideNuevosAportes() {

        val operacion = estado.copy(

            resumen = estado.resumen.copy(
                saldoAcumuladoCentimos = 100000L
            ),

            operacion = OperacionAhorroEstado(
                metaId = 1L,
                tipo = TipoOperacionAhorro.APORTE
            )
        )

        assertEquals(
            0L,
            operacion.montoMaximoOperacion
        )
    }

    @Test
    fun objetivoDecimalCorrecto() {

        val formulario = MetaFormularioEstado(
            objetivo = "1500.50"
        )

        assertEquals(
            150050L,
            formulario.obtenerObjetivoCentimos() ?: -1L
        )
    }

    @Test
    fun montoConComaCorrecto() {

        val operacion = OperacionAhorroEstado(
            metaId = 1L,
            tipo = TipoOperacionAhorro.APORTE,
            monto = "250,75"
        )

        assertEquals(
            25075L,
            operacion.obtenerMontoCentimos() ?: -1L
        )
    }

    @Test
    fun montosInvalidosRechazados() {

        val montos = listOf(
            "",
            "0",
            "-50",
            "25.555",
            "10.2.5",
            "abc",
            "999999999999999999999999"
        )

        montos.forEach { monto ->

            assertNull(

                MetaFormularioEstado(
                    objetivo = monto
                ).obtenerObjetivoCentimos()
            )
        }
    }
}