package com.enleam.moni

import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.EstadoPresupuesto
import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.PresupuestoBorrador
import com.enleam.moni.domain.models.PresupuestoCalculadora
import com.enleam.moni.domain.models.PresupuestoProgreso
import com.enleam.moni.domain.models.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PresupuestoTest {

    private val hoy = LocalDate.of(2026, 12, 8)

    private val periodo = YearMonth.of(2026, 12)

    // ==========================================
    // VALIDACIONES
    // ==========================================

    private fun presupuestoValido() =
        PresupuestoBorrador(
            categoriaId = 1L,
            limiteCentimos = 50000L,
            anio = 2026,
            mes = 12
        )

    @Test
    fun presupuestoValidoAceptado() {

        presupuestoValido().validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun presupuestoCeroRechazado() {

        presupuestoValido()
            .copy(limiteCentimos = 0L)
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun presupuestoNegativoRechazado() {

        presupuestoValido()
            .copy(limiteCentimos = -1000L)
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun categoriaInvalidaRechazada() {

        presupuestoValido()
            .copy(categoriaId = 0L)
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun mesInvalidoRechazado() {

        presupuestoValido()
            .copy(mes = 13)
            .validar()
    }

    // ==========================================
    // CALCULOS DEL PRESUPUESTO
    // ==========================================

    @Test
    fun presupuestoNormal() {

        val progreso = PresupuestoProgreso(
            limiteCentimos = 50000L,
            gastadoCentimos = 25000L
        )

        assertEquals(
            EstadoPresupuesto.NORMAL,
            progreso.estado
        )

        assertEquals(
            25000L,
            progreso.disponibleCentimos
        )

        assertEquals(
            50.0,
            progreso.porcentajeConsumido,
            0.001
        )
    }

    @Test
    fun presupuestoEnAdvertencia() {

        val progreso = PresupuestoProgreso(
            limiteCentimos = 50000L,
            gastadoCentimos = 40000L
        )

        assertEquals(
            EstadoPresupuesto.ADVERTENCIA,
            progreso.estado
        )

        assertEquals(
            10000L,
            progreso.disponibleCentimos
        )
    }

    @Test
    fun presupuestoAgotado() {

        val progreso = PresupuestoProgreso(
            limiteCentimos = 50000L,
            gastadoCentimos = 50000L
        )

        assertEquals(
            EstadoPresupuesto.AGOTADO,
            progreso.estado
        )

        assertEquals(
            0L,
            progreso.disponibleCentimos
        )
    }

    @Test
    fun presupuestoExcedido() {

        val progreso = PresupuestoProgreso(
            limiteCentimos = 50000L,
            gastadoCentimos = 65000L
        )

        assertEquals(
            EstadoPresupuesto.EXCEDIDO,
            progreso.estado
        )

        assertEquals(
            15000L,
            progreso.excedidoCentimos
        )

        assertEquals(
            130.0,
            progreso.porcentajeConsumido,
            0.001
        )

        assertEquals(
            1f,
            progreso.progresoVisual,
            0.001f
        )
    }

    // ==========================================
    // FILTRADO DE MOVIMIENTOS
    // ==========================================

    private fun movimiento(
        categoriaId: Long,
        monto: Long,
        fecha: LocalDate = hoy,
        tipo: TipoMovimiento = TipoMovimiento.GASTO,
        activo: Boolean = true
    ): MovimientoConCategoria {

        return MovimientoConCategoria(
            movimiento = MovimientoEntity(
                usuarioId = 1L,
                categoriaId = categoriaId,
                tipo = tipo,
                montoCentimos = monto,
                fecha = fecha,
                activo = activo
            ),
            nombreCategoria = "Categoría de prueba"
        )
    }

    @Test
    fun gastosAgrupadosCorrectamente() {

        val movimientos = listOf(

            movimiento(
                categoriaId = 1L,
                monto = 2500L
            ),

            movimiento(
                categoriaId = 1L,
                monto = 3000L
            ),

            movimiento(
                categoriaId = 1L,
                monto = 1500L
            ),

            movimiento(
                categoriaId = 2L,
                monto = 350L
            ),

            // Gasto del mes anterior
            movimiento(
                categoriaId = 1L,
                monto = 2000L,
                fecha = LocalDate.of(2026, 11, 30)
            ),

            // Movimiento futuro
            movimiento(
                categoriaId = 1L,
                monto = 5000L,
                fecha = hoy.plusDays(1)
            ),

            // Ingreso
            movimiento(
                categoriaId = 3L,
                monto = 150000L,
                tipo = TipoMovimiento.INGRESO
            ),

            // Movimiento eliminado
            movimiento(
                categoriaId = 1L,
                monto = 5000L,
                activo = false
            )
        )

        val gastos =
            PresupuestoCalculadora.gastosPorCategoria(
                movimientos = movimientos,
                periodo = periodo,
                fechaActual = hoy
            )

        assertEquals(
            7000L,
            gastos[1L] ?: 0L
        )

        assertEquals(
            350L,
            gastos[2L] ?: 0L
        )

        assertEquals(
            2,
            gastos.size
        )
    }

    @Test
    fun presupuestoSinMovimientos() {

        val progreso =
            PresupuestoCalculadora.calcularProgreso(
                categoriaId = 1L,
                limiteCentimos = 50000L,
                gastosPorCategoria = emptyMap()
            )

        assertEquals(
            0L,
            progreso.gastadoCentimos
        )

        assertEquals(
            50000L,
            progreso.disponibleCentimos
        )

        assertEquals(
            EstadoPresupuesto.NORMAL,
            progreso.estado
        )
    }

    @Test
    fun cambioDeMesNoArrastraGastos() {

        val movimientos = listOf(

            movimiento(
                categoriaId = 1L,
                monto = 2500L,
                fecha = LocalDate.of(2026, 12, 31)
            ),

            movimiento(
                categoriaId = 1L,
                monto = 1000L,
                fecha = LocalDate.of(2027, 1, 1)
            )
        )

        val gastosEnero =
            PresupuestoCalculadora.gastosPorCategoria(
                movimientos = movimientos,
                periodo = YearMonth.of(2027, 1),
                fechaActual = LocalDate.of(2027, 1, 1)
            )

        assertEquals(
            1000L,
            gastosEnero[1L] ?: 0L
        )
    }
}