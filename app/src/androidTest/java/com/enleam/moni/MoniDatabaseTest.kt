package com.enleam.moni

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.UsuarioEntity
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.FechaUtils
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
class MoniDatabaseTest {

    private lateinit var database: MoniDatabase

    @Before
    fun prepararBaseDeDatos() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            MoniDatabase::class.java
        ).build()
    }

    @After
    fun cerrarBaseDeDatos() {
        database.close()
    }

    @Test
    fun filtroMensualCorrecto() = runBlocking<Unit> {

        val usuarioDao = database.usuarioDao()
        val categoriaDao = database.categoriaDao()
        val movimientoDao = database.movimientoDao()

        // Crear usuario ficticio para la prueba
        val usuarioId = usuarioDao.insertar(
            UsuarioEntity(
                nombre = "Usuario Prueba",
                nombreNormalizado = "usuario prueba",
                passwordHash = "hash_ficticio",
                passwordSalt = "salt_ficticio",
                passwordIteraciones = 600000
            )
        )

        // Crear categorias
        val categoriaIngresoId = categoriaDao.insertar(
            CategoriaEntity(
                usuarioId = usuarioId,
                nombre = "Sueldo",
                tipo = TipoMovimiento.INGRESO
            )
        )

        val categoriaGastoId = categoriaDao.insertar(
            CategoriaEntity(
                usuarioId = usuarioId,
                nombre = "Alimentacion",
                tipo = TipoMovimiento.GASTO
            )
        )

        // Movimiento del mes anterior
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = categoriaIngresoId,
                tipo = TipoMovimiento.INGRESO,
                montoCentimos = 100000,
                fecha = LocalDate.of(2026, 11, 30)
            )
        )

        // Ingreso del primer dia de diciembre
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = categoriaIngresoId,
                tipo = TipoMovimiento.INGRESO,
                montoCentimos = 150000,
                fecha = LocalDate.of(2026, 12, 1)
            )
        )

        // Gasto del ultimo dia de diciembre
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = categoriaGastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 60000,
                fecha = LocalDate.of(2026, 12, 31)
            )
        )

        // Movimiento del mes siguiente
        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = categoriaGastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 5000,
                fecha = LocalDate.of(2027, 1, 1)
            )
        )

        // Movimiento eliminado logicamente
        val movimientoEliminadoId = movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = usuarioId,
                categoriaId = categoriaGastoId,
                tipo = TipoMovimiento.GASTO,
                montoCentimos = 10000,
                fecha = LocalDate.of(2026, 12, 15)
            )
        )

        movimientoDao.eliminar(
            usuarioId,
            movimientoEliminadoId
        )

        // Crear otro usuario para comprobar el aislamiento
        val otroUsuarioId = usuarioDao.insertar(
            UsuarioEntity(
                nombre = "Otro Usuario",
                nombreNormalizado = "otro usuario",
                passwordHash = "otro_hash_ficticio",
                passwordSalt = "otro_salt_ficticio",
                passwordIteraciones = 600000
            )
        )

        val otraCategoriaId = categoriaDao.insertar(
            CategoriaEntity(
                usuarioId = otroUsuarioId,
                nombre = "Sueldo",
                tipo = TipoMovimiento.INGRESO
            )
        )

        movimientoDao.insertar(
            MovimientoEntity(
                usuarioId = otroUsuarioId,
                categoriaId = otraCategoriaId,
                tipo = TipoMovimiento.INGRESO,
                montoCentimos = 900000,
                fecha = LocalDate.of(2026, 12, 10)
            )
        )

        // Definir periodo de diciembre
        val inicio = FechaUtils.inicioMes(2026, 12)

        val fin = FechaUtils.inicioMesSiguiente(2026, 12)

        // Consultar movimientos del periodo
        val movimientos = movimientoDao.obtenerPorPeriodo(
            usuarioId,
            inicio,
            fin
        ).first()

        // Validar cantidad de movimientos
        assertEquals(2, movimientos.size)

        // Validar que todos pertenezcan al periodo y usuario
        assertTrue(
            movimientos.all {
                it.usuarioId == usuarioId &&
                        !it.fecha.isBefore(inicio) &&
                        it.fecha.isBefore(fin) &&
                        it.activo
            }
        )

        // Consultar resumen financiero
        val resumen = movimientoDao.obtenerResumenMensual(
            usuarioId,
            inicio,
            fin
        ).first()

        assertEquals(150000L, resumen.ingresosCentimos)
        assertEquals(60000L, resumen.gastosCentimos)
        assertEquals(90000L, resumen.balanceCentimos)
        assertEquals(2L, resumen.cantidadMovimientos)

        // Comprobar saldo acumulado
        val saldo = movimientoDao.obtenerSaldoAcumulado(
            usuarioId,
            fin
        ).first()

        assertEquals(190000L, saldo)

        // Comprobar conservacion del historial
        val historial = movimientoDao.obtenerHistorial(
            usuarioId
        ).first()

        assertEquals(4, historial.size)
    }
}