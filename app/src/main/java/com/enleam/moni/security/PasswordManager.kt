package com.enleam.moni.security

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordManager {

    private const val ALGORITMO = "PBKDF2WithHmacSHA256"

    private const val ITERACIONES = 600_000

    private const val MAX_ITERACIONES = 2_000_000

    private const val SALT_BYTES = 32

    private const val LONGITUD_CLAVE = 256

    private val secureRandom = SecureRandom()

    // Resultado de la proteccion de una contraseña
    data class PasswordData(
        val hash: String,
        val salt: String,
        val iteraciones: Int
    )

    // Generar hash y salt de una nueva contraseña
    suspend fun generarPassword(
        password: String
    ): PasswordData = withContext(Dispatchers.Default) {

        val salt = ByteArray(SALT_BYTES)

        secureRandom.nextBytes(salt)

        val hash = generarHash(
            password = password,
            salt = salt,
            iteraciones = ITERACIONES
        )

        PasswordData(
            hash = codificarBase64(hash),
            salt = codificarBase64(salt),
            iteraciones = ITERACIONES
        )
    }

    // Verificar si una contraseña coincide con la almacenada
    suspend fun verificarPassword(
        password: String,
        hashAlmacenado: String,
        saltAlmacenado: String,
        iteraciones: Int
    ): Boolean = withContext(Dispatchers.Default) {

        if (iteraciones !in ITERACIONES..MAX_ITERACIONES) {
            return@withContext false
        }

        try {

            val salt = decodificarBase64(saltAlmacenado)

            val hashOriginal = decodificarBase64(
                hashAlmacenado
            )

            if (
                salt.size != SALT_BYTES ||
                hashOriginal.size != LONGITUD_CLAVE / 8
            ) {
                return@withContext false
            }

            val hashCalculado = generarHash(
                password = password,
                salt = salt,
                iteraciones = iteraciones
            )

            MessageDigest.isEqual(
                hashOriginal,
                hashCalculado
            )

        } catch (_: IllegalArgumentException) {

            false
        }
    }

    // Generar clave derivada mediante PBKDF2
    private fun generarHash(
        password: String,
        salt: ByteArray,
        iteraciones: Int
    ): ByteArray {

        val caracteres = password.toCharArray()

        val especificacion = PBEKeySpec(
            caracteres,
            salt,
            iteraciones,
            LONGITUD_CLAVE
        )

        return try {

            val factory = SecretKeyFactory.getInstance(
                ALGORITMO
            )

            factory.generateSecret(
                especificacion
            ).encoded

        } finally {

            especificacion.clearPassword()

            caracteres.fill('\u0000')
        }
    }

    // Convertir bytes a texto Base64
    private fun codificarBase64(
        datos: ByteArray
    ): String {

        return Base64.getEncoder()
            .encodeToString(datos)
    }

    // Convertir texto Base64 a bytes
    private fun decodificarBase64(
        datos: String
    ): ByteArray {

        return Base64.getDecoder()
            .decode(datos)
    }
}