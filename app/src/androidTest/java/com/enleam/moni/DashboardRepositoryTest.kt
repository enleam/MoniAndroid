package com.enleam.moni

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.UsuarioEntity
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.data.repository.MovimientoRepository
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DashboardRepositoryTest {

    private lateinit var database: MoniDatabase

    private lateinit var repository: MovimientoRepository

    @Before
    fun prepararBaseDeDatos() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            MoniDatabase::class.java
        ).build()

        repository = MovimientoRepository(database)
    }

    @After
    fun cerrarBaseDeDatos() {

        database.close()
    }

    @Test
    fun dashboardCalculaCorrectamente() = runBlocking<Unit> {

        val usuarioDao = database.usuarioDao()
        val categoriaDao = database.categoriaDao()
        val movimientoDao = database.movimientoDao()

        // Usuario ficticio
        val usuarioId = usuarioDao.insertar(
            UsuarioEntity(
                nombre = "Usuario Prueba",
                nombreNormalizado = "usuario prueba",
                passwordHash = "hash_ficticio",
                passwordSalt = "salt_ficticio",
                passwordIteraciones = 600000
            )
        )

        // Categoria de ingresos
        val ingresoId = categoriaDao.insertar(
            CategoriaEntity(
                usuarioId = usuarioId,
                nombre = "Sueldo",
                tipo = TipoMovimiento.INGRESO
            )
        )

        // Categoria de gastos
        val gastoId = categoriaDao.insertar(
            CategoriaEntity(
                usuarioId = usuarioId,
                nombre = "Alimentación",
                tipo = TipoMovimiento.GASTO
            )
        )

        // Saldo procedente de noviembre
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = ingresoId,
                tipo = TipoMovimiento.INGRESO,
                montoCentimos = 100000,
                fecha = LocalDate.of(2026, 11, 30)
            )
        )

        // Ingreso de diciembre
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = ingresoId,
                tipo = TipoMovimiento.INGRESO,
                montoCentimos = 150000,
                fecha = LocalDate.of(2026, 12, 1)
            )
        )

        // Gasto de diciembre
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = gastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 60000,
                fecha = LocalDate.of(2026, 12, 8)
            )
        )

        // Movimiento con fecha futura dentro del mismo mes
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = gastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 20000,
                fecha = LocalDate.of(2026, 12, 9)
            )
        )

        // Movimiento del mes siguiente
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = gastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 5000,
                fecha = LocalDate.of(2027, 1, 1)
            )
        )

        // Movimiento eliminado logicamente
        val eliminadoId = movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = gastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 10000,
                fecha = LocalDate.of(2026, 12, 8)
            )
        )

        movimientoDao.eliminar(
            usuarioId,
            eliminadoId
        )

        // Consultar dashboard al 8 de diciembre
        val dashboard = repository.observarDashboard(
            usuarioId = usuarioId,
            fechaActual = LocalDate.of(2026, 12, 8)
        ).first()

        // Validar calculos financieros
        assertEquals(
            190000L,
            dashboard.saldoAcumuladoCentimos
        )

        assertEquals(
            150000L,
            dashboard.resumenMensual.ingresosCentimos
        )

        assertEquals(
            60000L,
            dashboard.resumenMensual.gastosCentimos
        )

        assertEquals(
            90000L,
            dashboard.resumenMensual.balanceCentimos
        )

        assertEquals(
            2L,
            dashboard.resumenMensual.cantidadMovimientos
        )

        assertEquals(
            2,
            dashboard.movimientosRecientes.size
        )

        assertEquals(
            "Alimentación",
            dashboard.movimientosRecientes
                .first()
                .nombreCategoria
        )

        assertTrue(
            dashboard.movimientosRecientes.all {

                it.movimiento.fecha.monthValue == 12 &&
                        it.movimiento.fecha.year == 2026
            }
        )

        // Desactivar categoria sin perder el historial
        categoriaDao.desactivar(
            usuarioId,
            gastoId
        )

        val dashboardActualizado =
            repository.observarDashboard(
                usuarioId = usuarioId,
                fechaActual = LocalDate.of(2026, 12, 8)
            ).first()

        assertEquals(
            2,
            dashboardActualizado.movimientosRecientes.size
        )

        // Comprobar cambio de mes y año
        val dashboardEnero = repository.observarDashboard(
            usuarioId = usuarioId,
            fechaActual = LocalDate.of(2027, 1, 1)
        ).first()

        assertEquals(
            0L,
            dashboardEnero.resumenMensual.ingresosCentimos
        )

        assertEquals(
            5000L,
            dashboardEnero.resumenMensual.gastosCentimos
        )

        assertEquals(
            165000L,
            dashboardEnero.saldoAcumuladoCentimos
        )

        assertEquals(
            1,
            dashboardEnero.movimientosRecientes.size
        )
    }
}