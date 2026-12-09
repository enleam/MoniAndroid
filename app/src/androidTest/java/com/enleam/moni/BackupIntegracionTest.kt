package com.enleam.moni

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.room.Room
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.MetaAhorroEntity
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.data.local.entities.PresupuestoEntity
import com.enleam.moni.data.repository.BackupRepository
import com.enleam.moni.data.repository.BackupRestauracionRepository
import com.enleam.moni.data.repository.UsuarioRepository
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.BackupCrypto
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.GeneralSecurityException
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BackupIntegracionTest {

    private lateinit var context: Context

    private lateinit var database: MoniDatabase

    private lateinit var usuarioRepository: UsuarioRepository

    private lateinit var backupRepository: BackupRepository

    private lateinit var restauracionRepository:
            BackupRestauracionRepository

    private val archivosTemporales = mutableListOf<File>()

    private val claveBackup =
        "MoniBackupPrueba2026".toCharArray()

    private val claveUsuario =
        "UsuarioPrueba2026"

    // ==========================================
    // CONFIGURACION DE LAS PRUEBAS
    // ==========================================

    @Before
    fun preparar() {

        context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(

            context,

            MoniDatabase::class.java

        ).build()

        usuarioRepository =
            UsuarioRepository(database)

        backupRepository =
            BackupRepository(database)

        restauracionRepository =
            BackupRestauracionRepository(database)
    }

    @After
    fun finalizar() {

        database.close()

        archivosTemporales.forEach {

            it.delete()
        }

        claveBackup.fill('\u0000')
    }

    // ==========================================
    // FUNCIONES AUXILIARES
    // ==========================================

    private suspend fun crearUsuario(
        nombre: String
    ): Long {

        return usuarioRepository.registrar(

            nombre = nombre,

            password = claveUsuario
        )
    }

    private fun obtenerCategoria(

        usuarioId: Long,

        tipo: String

    ): Long {

        return database.query(

            SimpleSQLiteQuery(

                """
                SELECT categoriaId
                FROM categorias
                WHERE usuarioId = ?
                AND tipo = ?
                AND activo = 1
                LIMIT 1
                """.trimIndent(),

                arrayOf<Any>(
                    usuarioId,
                    tipo
                )
            )

        ).use { cursor ->

            check(cursor.moveToFirst()) {

                "No se encontró una categoría de prueba"
            }

            cursor.getLong(0)
        }
    }

    // Crear movimientos de dos meses, un presupuesto
    // y una meta de ahorro.

    private suspend fun crearDatos(

        usuarioId: Long,

        gastoCentimos: Long = 16500L

    ) {

        val categoriaIngreso = obtenerCategoria(

            usuarioId,

            "INGRESO"
        )

        val categoriaGasto = obtenerCategoria(

            usuarioId,

            "GASTO"
        )

        // Ingreso de noviembre: S/ 500

        database.movimientoDao().insertar(

            MovimientoEntity(

                usuarioId = usuarioId,

                categoriaId = categoriaIngreso,

                tipo = TipoMovimiento.INGRESO,

                montoCentimos = 50000L,

                fecha = LocalDate.of(2026, 11, 30)
            )
        )

        // Ingreso de diciembre: S/ 1,500

        database.movimientoDao().insertar(

            MovimientoEntity(

                usuarioId = usuarioId,

                categoriaId = categoriaIngreso,

                tipo = TipoMovimiento.INGRESO,

                montoCentimos = 150000L,

                fecha = LocalDate.of(2026, 12, 1)
            )
        )

        // Gasto de diciembre

        database.movimientoDao().insertar(

            MovimientoEntity(

                usuarioId = usuarioId,

                categoriaId = categoriaGasto,

                tipo = TipoMovimiento.GASTO,

                montoCentimos = gastoCentimos,

                fecha = LocalDate.of(2026, 12, 5)
            )
        )

        // Presupuesto: S/ 400

        database.presupuestoDao().insertar(

            PresupuestoEntity(

                usuarioId = usuarioId,

                categoriaId = categoriaGasto,

                anio = 2026,

                mes = 12,

                montoPresupuestadoCentimos = 40000L
            )
        )

        // Meta: S/ 500, con S/ 250 reservados

        database.metaAhorroDao().insertar(

            MetaAhorroEntity(

                usuarioId = usuarioId,

                nombre = "Fondo de emergencia",

                montoObjetivoCentimos = 50000L,

                montoActualCentimos = 25000L
            )
        )
    }

    private fun crearArchivo(): File {

        return File.createTempFile(

            "moni_test_",

            ".moni",

            context.cacheDir

        ).also {

            archivosTemporales.add(it)
        }
    }

    private suspend fun exportar(
        usuarioId: Long
    ): File {

        val archivo = crearArchivo()

        val contenido =
            backupRepository.generarCopia(

                usuarioId = usuarioId,

                contrasena = claveBackup
            )

        backupRepository.guardarArchivo(

            context = context,

            uri = Uri.fromFile(archivo),

            contenido = contenido
        )

        assertTrue(archivo.length() > 0L)

        return archivo
    }

    private fun consultarNumero(

        sql: String,

        usuarioId: Long

    ): Long {

        return database.query(

            SimpleSQLiteQuery(

                sql,

                arrayOf<Any>(usuarioId)
            )

        ).use { cursor ->

            check(cursor.moveToFirst())

            cursor.getLong(0)
        }
    }

    // Obtener los principales valores financieros

    private fun resumen(
        usuarioId: Long
    ): List<Long> {

        val ingresos = consultarNumero(

            """
            SELECT COALESCE(SUM(montoCentimos), 0)
            FROM movimientos
            WHERE usuarioId = ?
            AND tipo = 'INGRESO'
            AND activo = 1
            """.trimIndent(),

            usuarioId
        )

        val gastos = consultarNumero(

            """
            SELECT COALESCE(SUM(montoCentimos), 0)
            FROM movimientos
            WHERE usuarioId = ?
            AND tipo = 'GASTO'
            AND activo = 1
            """.trimIndent(),

            usuarioId
        )

        val reservado = consultarNumero(

            """
            SELECT COALESCE(SUM(montoActualCentimos), 0)
            FROM metas_ahorro
            WHERE usuarioId = ?
            AND activo = 1
            """.trimIndent(),

            usuarioId
        )

        val presupuesto = consultarNumero(

            """
            SELECT COALESCE(
                SUM(montoPresupuestadoCentimos), 0
            )
            FROM presupuestos
            WHERE usuarioId = ?
            AND activo = 1
            """.trimIndent(),

            usuarioId
        )

        val acumulado = ingresos - gastos

        val disponible = acumulado - reservado

        return listOf(

            ingresos,

            gastos,

            reservado,

            acumulado,

            disponible,

            presupuesto
        )
    }

    // Obtener una representación de todos los
    // registros para comprobar que no fueron modificados.

    private fun obtenerEstado(
        usuarioId: Long
    ): Map<String, List<List<String?>>> {

        val tablas = linkedMapOf(

            "categorias" to "categoriaId",

            "movimientos" to "movimientoId",

            "presupuestos" to "presupuestoId",

            "metas_ahorro" to "metaId"
        )

        return tablas.mapValues { (tabla, id) ->

            database.query(

                SimpleSQLiteQuery(

                    """
                    SELECT *
                    FROM $tabla
                    WHERE usuarioId = ?
                    ORDER BY $id
                    """.trimIndent(),

                    arrayOf<Any>(usuarioId)
                )

            ).use { cursor ->

                val filas =
                    mutableListOf<List<String?>>()

                while (cursor.moveToNext()) {

                    filas.add(

                        (0 until cursor.columnCount).map {

                            if (cursor.isNull(it)) {

                                null

                            } else {

                                cursor.getString(it)
                            }
                        }
                    )
                }

                filas
            }
        }
    }

    // ==========================================
    // PRUEBA 1: RESTAURAR EN OTRA CUENTA
    // ==========================================

    @Test
    fun restaurarEnOtraCuentaConservaDatos() = runBlocking {

        val origen = crearUsuario("UsuarioOrigen")

        val destino = crearUsuario("UsuarioDestino")

        crearDatos(origen)

        crearDatos(

            usuarioId = destino,

            gastoCentimos = 10000L
        )

        val estadoOrigen = obtenerEstado(origen)

        val archivo = exportar(origen)

        val copia =
            restauracionRepository.prepararRestauracion(

                context = context,

                uri = Uri.fromFile(archivo),

                contrasena = claveBackup,

                usuarioId = destino
            )

        val cantidad =
            restauracionRepository.restaurar(

                usuarioId = destino,

                copia = copia
            )

        assertEquals(

            copia.totalRegistros,

            cantidad
        )

        assertEquals(

            listOf(

                200000L, // Ingresos

                16500L,  // Gastos

                25000L,  // Reservado

                183500L, // Acumulado

                158500L, // Disponible

                40000L   // Presupuesto
            ),

            resumen(destino)
        )

        assertEquals(

            resumen(origen),

            resumen(destino)
        )

        // La cuenta original debe permanecer intacta

        assertEquals(

            estadoOrigen,

            obtenerEstado(origen)
        )

        // Los identificadores de categorías deben
        // ser independientes entre ambas cuentas.

        assertNotEquals(

            obtenerCategoria(origen, "GASTO"),

            obtenerCategoria(destino, "GASTO")
        )

        // Verificar la integridad de las relaciones

        database.query(

            SimpleSQLiteQuery(
                "PRAGMA foreign_key_check"
            )

        ).use { cursor ->

            assertEquals(0, cursor.count)
        }

        // Las credenciales del usuario destino
        // deben seguir funcionando.

        val sesion =
            usuarioRepository.iniciarSesion(

                nombre = "UsuarioDestino",

                password = claveUsuario
            )

        assertEquals(

            destino,

            sesion.usuarioId
        )
    }

    // ==========================================
    // PRUEBA 2: EVITAR DUPLICADOS
    // ==========================================

    @Test
    fun restaurarDosVecesNoDuplicaRegistros() = runBlocking {

        val usuario = crearUsuario("UsuarioPrueba")

        crearDatos(usuario)

        val archivo = exportar(usuario)

        val estadoOriginal = obtenerEstado(usuario)

        val resumenOriginal = resumen(usuario)

        repeat(2) {

            val copia =
                restauracionRepository.prepararRestauracion(

                    context = context,

                    uri = Uri.fromFile(archivo),

                    contrasena = claveBackup,

                    usuarioId = usuario
                )

            restauracionRepository.restaurar(

                usuarioId = usuario,

                copia = copia
            )
        }

        val estadoFinal = obtenerEstado(usuario)

        // Comparar las cantidades de registros,
        // no los IDs, porque se generan nuevamente.

        assertEquals(

            estadoOriginal.mapValues {

                it.value.size
            },

            estadoFinal.mapValues {

                it.value.size
            }
        )

        assertEquals(

            resumenOriginal,

            resumen(usuario)
        )
    }

    // ==========================================
    // PRUEBA 3: CONTRASENA INCORRECTA
    // ==========================================

    @Test
    fun contrasenaIncorrectaNoModificaDatos() = runBlocking {

        val usuario = crearUsuario("UsuarioSeguro")

        crearDatos(usuario)

        val archivo = exportar(usuario)

        val antes = obtenerEstado(usuario)

        try {

            restauracionRepository.prepararRestauracion(

                context = context,

                uri = Uri.fromFile(archivo),

                contrasena =
                    "ContrasenaIncorrecta2026".toCharArray(),

                usuarioId = usuario
            )

            fail(
                "La contraseña incorrecta fue aceptada"
            )

        } catch (_: GeneralSecurityException) {

            // Resultado esperado
        }

        assertEquals(

            antes,

            obtenerEstado(usuario)
        )
    }

    // ==========================================
    // PRUEBA 4: REVERSIÓN DE TRANSACCIONES
    // ==========================================

    @Test
    fun errorDeRestauracionRevierteTodosLosCambios() =
        runBlocking {

            val usuario =
                crearUsuario("UsuarioRollback")

            crearDatos(usuario)

            val antes = obtenerEstado(usuario)

            val resumenAntes = resumen(usuario)

            val contenido =
                backupRepository.generarCopia(

                    usuarioId = usuario,

                    contrasena = claveBackup
                )

            val descifrado = BackupCrypto.descifrar(

                contenido,

                claveBackup
            )

            val json = JSONObject(

                String(

                    descifrado,

                    Charsets.UTF_8
                )
            )

            descifrado.fill(0)

            // Crear intencionalmente un presupuesto
            // duplicado para provocar un conflicto SQL.

            val presupuestos = json
                .getJSONObject("tablas")
                .getJSONObject("presupuestos")

            val columnas =
                presupuestos.getJSONArray("columnas")

            val registros =
                presupuestos.getJSONArray("registros")

            val original = registros.getJSONArray(0)

            val duplicado = JSONArray(
                original.toString()
            )

            val indiceId =
                (0 until columnas.length()).first {

                    columnas.getString(it) ==
                            "presupuestoId"
                }

            // Cambiar el ID para superar la validación
            // inicial, manteniendo categoría, año y mes.

            duplicado.put(

                indiceId,

                original.getLong(indiceId) + 1L
            )

            registros.put(duplicado)

            json.put(

                "totalRegistros",

                json.getInt("totalRegistros") + 1
            )

            val archivo = crearArchivo()

            archivo.writeBytes(

                BackupCrypto.cifrar(

                    json.toString()
                        .toByteArray(Charsets.UTF_8),

                    claveBackup
                )
            )

            val copia =
                restauracionRepository.prepararRestauracion(

                    context = context,

                    uri = Uri.fromFile(archivo),

                    contrasena = claveBackup,

                    usuarioId = usuario
                )

            try {

                restauracionRepository.restaurar(

                    usuarioId = usuario,

                    copia = copia
                )

                fail(
                    "Se esperaba un conflicto de presupuestos"
                )

            } catch (_: SQLiteConstraintException) {

                // El conflicto debe provocar rollback.
            }

            assertEquals(

                antes,

                obtenerEstado(usuario)
            )

            assertEquals(

                resumenAntes,

                resumen(usuario)
            )
        }
}