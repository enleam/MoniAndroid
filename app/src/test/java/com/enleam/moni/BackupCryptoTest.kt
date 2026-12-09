package com.enleam.moni

import com.enleam.moni.util.BackupCrypto
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Test
import java.security.GeneralSecurityException

class BackupCryptoTest {

    private val contenido = """
        {
            "aplicacion": "Moni",
            "ingresosCentimos": 150000,
            "gastosCentimos": 16500,
            "reservadoCentimos": 25000
        }
    """.trimIndent()
        .toByteArray(Charsets.UTF_8)

    private val contrasena =
        "ContrasenaDePrueba2026".toCharArray()

    // ==========================================
    // CIFRADO Y DESCIFRADO
    // ==========================================

    @Test
    fun cifrarYDescifrarCorrectamente() {

        val cifrado = BackupCrypto.cifrar(

            contenido = contenido,

            contrasena = contrasena
        )

        val recuperado = BackupCrypto.descifrar(

            archivo = cifrado,

            contrasena = contrasena
        )

        assertArrayEquals(
            contenido,
            recuperado
        )
    }

    @Test
    fun contenidoOriginalNoEsIgualAlCifrado() {

        val cifrado = BackupCrypto.cifrar(

            contenido,

            contrasena
        )

        assertFalse(

            contenido.contentEquals(cifrado)
        )
    }

    @Test
    fun dosCopiasGeneranCifradosDiferentes() {

        val primera = BackupCrypto.cifrar(

            contenido,

            contrasena
        )

        val segunda = BackupCrypto.cifrar(

            contenido,

            contrasena
        )

        assertFalse(

            primera.contentEquals(segunda)
        )
    }

    // ==========================================
    // VALIDACIONES DE SEGURIDAD
    // ==========================================

    @Test
    fun contrasenaIncorrectaNoPermiteDescifrar() {

        val cifrado = BackupCrypto.cifrar(

            contenido,

            contrasena
        )

        try {

            BackupCrypto.descifrar(

                cifrado,

                "OtraContrasenaIncorrecta".toCharArray()
            )

            fail("No debería permitir descifrar")

        } catch (e: GeneralSecurityException) {

            // Resultado esperado
        }
    }

    @Test
    fun archivoModificadoNoPermiteDescifrar() {

        val cifrado = BackupCrypto.cifrar(

            contenido,

            contrasena
        )

        cifrado[cifrado.lastIndex] = (

                cifrado.last().toInt() xor 1

                ).toByte()

        try {

            BackupCrypto.descifrar(

                cifrado,

                contrasena
            )

            fail("No debería aceptar un archivo modificado")

        } catch (e: GeneralSecurityException) {

            // Resultado esperado
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun contrasenaCortaEsRechazada() {

        BackupCrypto.cifrar(

            contenido,

            "123".toCharArray()
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun archivoInvalidoEsRechazado() {

        BackupCrypto.descifrar(

            "Archivo incorrecto".toByteArray(),

            contrasena
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun contenidoVacioEsRechazado() {

        BackupCrypto.cifrar(

            ByteArray(0),

            contrasena
        )
    }
}