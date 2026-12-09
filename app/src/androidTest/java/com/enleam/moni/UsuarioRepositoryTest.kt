package com.enleam.moni

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.UsuarioRepository
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UsuarioRepositoryTest {

    private lateinit var database: MoniDatabase

    private lateinit var repository: UsuarioRepository

    @Before
    fun prepararBaseDeDatos() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            MoniDatabase::class.java
        ).build()

        repository = UsuarioRepository(database)
    }

    @After
    fun cerrarBaseDeDatos() {

        database.close()
    }

    @Test
    fun registroYCategoriasIniciales() = runBlocking<Unit> {

        val usuarioId = repository.registrar(
            nombre = "Flavio Prueba",
            password = "MoniPasswordPrueba2026"
        )

        assertTrue(usuarioId > 0)

        val categorias = database.categoriaDao()
            .obtenerCategorias(usuarioId)
            .first()

        assertEquals(15, categorias.size)

        assertEquals(
            5,
            categorias.count {
                it.tipo == TipoMovimiento.INGRESO
            }
        )

        assertEquals(
            10,
            categorias.count {
                it.tipo == TipoMovimiento.GASTO
            }
        )

        assertTrue(
            categorias.all {
                it.usuarioId == usuarioId
            }
        )
    }

    @Test
    fun registroDuplicadoRechazado() = runBlocking<Unit> {

        repository.registrar(
            nombre = "Flavio Prueba",
            password = "MoniPasswordPrueba2026"
        )

        val resultado = runCatching {

            repository.registrar(
                nombre = "  FLAVIO PRUEBA  ",
                password = "OtraPassword2026"
            )
        }

        assertTrue(
            resultado.exceptionOrNull()
                    is IllegalArgumentException
        )
    }

    @Test
    fun inicioSesionCorrecto() = runBlocking<Unit> {

        val usuarioId = repository.registrar(
            nombre = "Flavio Prueba",
            password = "MoniPasswordPrueba2026"
        )

        val usuario = repository.iniciarSesion(
            nombre = "FLAVIO PRUEBA",
            password = "MoniPasswordPrueba2026"
        )

        assertEquals(usuarioId, usuario.usuarioId)

        assertEquals("Flavio Prueba", usuario.nombre)
    }

    @Test
    fun passwordIncorrectoRechazado() = runBlocking<Unit> {

        repository.registrar(
            nombre = "Flavio Prueba",
            password = "MoniPasswordPrueba2026"
        )

        val resultado = runCatching {

            repository.iniciarSesion(
                nombre = "Flavio Prueba",
                password = "PasswordIncorrecto"
            )
        }

        assertTrue(
            resultado.exceptionOrNull()
                    is IllegalArgumentException
        )
    }

    @Test
    fun cambioPasswordCorrecto() = runBlocking<Unit> {

        val usuarioId = repository.registrar(
            nombre = "Flavio Prueba",
            password = "MoniPasswordPrueba2026"
        )

        val usuarioAnterior = requireNotNull(
            database.usuarioDao()
                .obtenerPorId(usuarioId)
        )

        // Intentar cambiar usando una contraseña incorrecta
        val cambioInvalido = runCatching {

            repository.cambiarPassword(
                usuarioId = usuarioId,
                passwordActual = "PasswordIncorrecto",
                passwordNueva = "NuevaPassword2026"
            )
        }

        assertTrue(
            cambioInvalido.exceptionOrNull()
                    is IllegalArgumentException
        )

        // Cambiar utilizando la contraseña correcta
        repository.cambiarPassword(
            usuarioId = usuarioId,
            passwordActual = "MoniPasswordPrueba2026",
            passwordNueva = "NuevaPassword2026"
        )

        val usuarioActualizado = requireNotNull(
            database.usuarioDao()
                .obtenerPorId(usuarioId)
        )

        assertNotEquals(
            usuarioAnterior.passwordHash,
            usuarioActualizado.passwordHash
        )

        assertNotEquals(
            usuarioAnterior.passwordSalt,
            usuarioActualizado.passwordSalt
        )

        // Iniciar sesion con la nueva contraseña
        val usuario = repository.iniciarSesion(
            nombre = "Flavio Prueba",
            password = "NuevaPassword2026"
        )

        assertEquals(usuarioId, usuario.usuarioId)

        // Comprobar que la contraseña anterior ya no funciona
        val resultado = runCatching {

            repository.iniciarSesion(
                nombre = "Flavio Prueba",
                password = "MoniPasswordPrueba2026"
            )
        }

        assertTrue(
            resultado.exceptionOrNull()
                    is IllegalArgumentException
        )
    }
}