package com.enleam.moni.util

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BackupCrypto {

    private val CABECERA =
        "MONI01".toByteArray(Charsets.US_ASCII)

    private const val ITERACIONES = 600_000

    private const val TAMANO_SALT = 16

    private const val TAMANO_IV = 12

    private const val TAMANO_CLAVE = 256

    private const val TAMANO_TAG = 128

    const val MAXIMO_BYTES = 8 * 1024 * 1024

    private val random = SecureRandom()

    // ==========================================
    // CIFRAR COPIA DE SEGURIDAD
    // ==========================================

    fun cifrar(
        contenido: ByteArray,
        contrasena: CharArray
    ): ByteArray {

        validarContrasena(contrasena)

        require(
            contenido.isNotEmpty() &&
                    contenido.size <= MAXIMO_BYTES
        ) {
            "El tamaño de la copia no es válido"
        }

        val salt = ByteArray(TAMANO_SALT).also {

            random.nextBytes(it)
        }

        val iv = ByteArray(TAMANO_IV).also {

            random.nextBytes(it)
        }

        val clave = derivarClave(
            contrasena,
            salt
        )

        val cipher = Cipher.getInstance(
            "AES/GCM/NoPadding"
        )

        cipher.init(

            Cipher.ENCRYPT_MODE,

            clave,

            GCMParameterSpec(
                TAMANO_TAG,
                iv
            )
        )

        cipher.updateAAD(CABECERA)

        val contenidoCifrado =
            cipher.doFinal(contenido)

        return CABECERA +
                salt +
                iv +
                contenidoCifrado
    }

    // ==========================================
    // DESCIFRAR COPIA DE SEGURIDAD
    // ==========================================

    fun descifrar(
        archivo: ByteArray,
        contrasena: CharArray
    ): ByteArray {

        validarContrasena(contrasena)

        val inicioContenido =
            CABECERA.size +
                    TAMANO_SALT +
                    TAMANO_IV

        val sobrecarga =
            inicioContenido + TAMANO_TAG / 8

        require(
            archivo.size > sobrecarga &&
                    archivo.size <= MAXIMO_BYTES + sobrecarga
        ) {
            "El tamaño del archivo no es válido"
        }

        val cabeceraArchivo =
            archivo.copyOfRange(
                0,
                CABECERA.size
            )

        require(
            cabeceraArchivo.contentEquals(CABECERA)
        ) {
            "El archivo no es una copia compatible de Moni"
        }

        val inicioSalt = CABECERA.size

        val inicioIv =
            inicioSalt + TAMANO_SALT

        val salt = archivo.copyOfRange(
            inicioSalt,
            inicioIv
        )

        val iv = archivo.copyOfRange(
            inicioIv,
            inicioContenido
        )

        val contenidoCifrado =
            archivo.copyOfRange(
                inicioContenido,
                archivo.size
            )

        val clave = derivarClave(
            contrasena,
            salt
        )

        val cipher = Cipher.getInstance(
            "AES/GCM/NoPadding"
        )

        cipher.init(

            Cipher.DECRYPT_MODE,

            clave,

            GCMParameterSpec(
                TAMANO_TAG,
                iv
            )
        )

        cipher.updateAAD(CABECERA)

        return cipher.doFinal(
            contenidoCifrado
        )
    }

    // ==========================================
    // DERIVAR CLAVE DESDE CONTRASENA
    // ==========================================

    private fun derivarClave(
        contrasena: CharArray,
        salt: ByteArray
    ): SecretKeySpec {

        val especificacion = PBEKeySpec(

            contrasena,

            salt,

            ITERACIONES,

            TAMANO_CLAVE
        )

        return try {

            val factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                )

            val bytesClave = factory.generateSecret(
                especificacion
            ).encoded

            try {

                SecretKeySpec(
                    bytesClave,
                    "AES"
                )

            } finally {

                bytesClave.fill(0)
            }

        } finally {

            especificacion.clearPassword()
        }
    }

    private fun validarContrasena(
        contrasena: CharArray
    ) {

        require(
            contrasena.size in 12..128 &&
                    contrasena.any { !it.isWhitespace() }
        ) {
            "La contraseña debe tener entre 12 y 128 caracteres"
        }
    }
}