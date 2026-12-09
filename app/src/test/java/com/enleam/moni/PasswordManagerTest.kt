package com.enleam.moni

import com.enleam.moni.security.PasswordManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordManagerTest {

    @Test
    fun passwordCorrecto() = runBlocking<Unit> {

        val password = "MoniPrueba2026Segura"

        val datos = PasswordManager.generarPassword(
            password
        )

        val resultado = PasswordManager.verificarPassword(
            password = password,
            hashAlmacenado = datos.hash,
            saltAlmacenado = datos.salt,
            iteraciones = datos.iteraciones
        )

        assertTrue(resultado)

        assertNotEquals(password, datos.hash)

        assertEquals(600_000, datos.iteraciones)
    }

    @Test
    fun passwordIncorrecto() = runBlocking<Unit> {

        val datos = PasswordManager.generarPassword(
            "MoniPrueba2026Segura"
        )

        val resultado = PasswordManager.verificarPassword(
            password = "PasswordIncorrecto",
            hashAlmacenado = datos.hash,
            saltAlmacenado = datos.salt,
            iteraciones = datos.iteraciones
        )

        assertFalse(resultado)
    }

    @Test
    fun mismaPasswordGeneraHashesDiferentes() =
        runBlocking<Unit> {

            val password = "MoniPrueba2026Segura"

            val primero = PasswordManager.generarPassword(
                password
            )

            val segundo = PasswordManager.generarPassword(
                password
            )

            assertNotEquals(
                primero.salt,
                segundo.salt
            )

            assertNotEquals(
                primero.hash,
                segundo.hash
            )
        }

    @Test
    fun datosInvalidosSonRechazados() = runBlocking<Unit> {

        val resultado = PasswordManager.verificarPassword(
            password = "MoniPrueba2026Segura",
            hashAlmacenado = "hash-invalido!",
            saltAlmacenado = "salt-invalido!",
            iteraciones = 600_000
        )

        assertFalse(resultado)
    }
}