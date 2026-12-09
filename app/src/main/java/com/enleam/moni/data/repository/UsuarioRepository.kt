package com.enleam.moni.data.repository

import androidx.room.withTransaction
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.UsuarioEntity
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.security.PasswordManager
import java.util.Locale

class UsuarioRepository(
    private val database: MoniDatabase
) {

    private val usuarioDao = database.usuarioDao()

    private val categoriaRepository = CategoriaRepository(
        database
    )

    // Registrar un usuario nuevo
    suspend fun registrar(
        nombre: String,
        password: String
    ): Long {

        val nombreLimpio = nombre.trim()

        validarNombre(nombreLimpio)

        validarPassword(password)

        val nombreNormalizado = normalizarNombre(
            nombreLimpio
        )

        require(
            !usuarioDao.existeNombre(nombreNormalizado)
        ) {
            "El nombre de usuario ya está registrado"
        }

        val passwordData = PasswordManager.generarPassword(
            password
        )

        // Registrar usuario y categorias en una transaccion
        return database.withTransaction {

            require(
                !usuarioDao.existeNombre(nombreNormalizado)
            ) {
                "El nombre de usuario ya está registrado"
            }

            val usuarioId = usuarioDao.insertar(

                UsuarioEntity(
                    nombre = nombreLimpio,
                    nombreNormalizado = nombreNormalizado,
                    passwordHash = passwordData.hash,
                    passwordSalt = passwordData.salt,
                    passwordIteraciones = passwordData.iteraciones
                )
            )

            categoriaRepository.crearCategoriasIniciales(
                usuarioId
            )

            usuarioId
        }
    }

    // Autenticar un usuario
    suspend fun iniciarSesion(
        nombre: String,
        password: String
    ): UsuarioSesion {

        require(
            nombre.isNotBlank() &&
                    password.isNotBlank()
        ) {
            "Completa todos los campos"
        }

        require(
            nombre.trim().length <= 50 &&
                    password.length <= 128
        ) {
            "Usuario o contraseña incorrectos"
        }

        val nombreNormalizado = normalizarNombre(
            nombre
        )

        val usuario = usuarioDao.obtenerPorNombre(
            nombreNormalizado
        ) ?: throw IllegalArgumentException(
            "Usuario o contraseña incorrectos"
        )

        require(usuario.activo) {
            "Usuario o contraseña incorrectos"
        }

        val passwordCorrecto =
            PasswordManager.verificarPassword(
                password = password,
                hashAlmacenado = usuario.passwordHash,
                saltAlmacenado = usuario.passwordSalt,
                iteraciones = usuario.passwordIteraciones
            )

        require(passwordCorrecto) {
            "Usuario o contraseña incorrectos"
        }

        return UsuarioSesion(
            usuarioId = usuario.usuarioId,
            nombre = usuario.nombre
        )
    }

    // Obtener informacion de un usuario activo
    suspend fun obtenerUsuarioActivo(
        usuarioId: Long
    ): UsuarioSesion? {

        val usuario = usuarioDao.obtenerPorId(
            usuarioId
        ) ?: return null

        if (!usuario.activo) {

            return null
        }

        return UsuarioSesion(
            usuarioId = usuario.usuarioId,
            nombre = usuario.nombre
        )
    }

    // Cambiar la contraseña del usuario
    suspend fun cambiarPassword(
        usuarioId: Long,
        passwordActual: String,
        passwordNueva: String
    ) {

        require(
            passwordActual.isNotBlank() &&
                    passwordActual.length <= 128
        ) {
            "Ingresa una contraseña actual válida"
        }

        validarPassword(passwordNueva)

        require(passwordActual != passwordNueva) {
            "La nueva contraseña debe ser diferente"
        }

        val usuario = usuarioDao.obtenerPorId(
            usuarioId
        ) ?: throw IllegalArgumentException(
            "No se encontró el usuario"
        )

        require(usuario.activo) {
            "El usuario no está activo"
        }

        val passwordCorrecto =
            PasswordManager.verificarPassword(
                password = passwordActual,
                hashAlmacenado = usuario.passwordHash,
                saltAlmacenado = usuario.passwordSalt,
                iteraciones = usuario.passwordIteraciones
            )

        require(passwordCorrecto) {
            "La contraseña actual es incorrecta"
        }

        val nuevaPasswordData =
            PasswordManager.generarPassword(
                passwordNueva
            )

        database.withTransaction {

            val usuarioActual = usuarioDao.obtenerPorId(
                usuarioId
            ) ?: throw IllegalArgumentException(
                "El usuario ya no está disponible"
            )

            require(usuarioActual.activo) {
                "El usuario ya no está activo"
            }

            require(
                usuarioActual.passwordHash ==
                        usuario.passwordHash &&
                        usuarioActual.passwordSalt ==
                        usuario.passwordSalt &&
                        usuarioActual.passwordIteraciones ==
                        usuario.passwordIteraciones
            ) {
                "La contraseña cambió. Inténtalo nuevamente"
            }

            val filasActualizadas =
                usuarioDao.actualizarPassword(
                    usuarioId = usuarioId,
                    passwordHash = nuevaPasswordData.hash,
                    passwordSalt = nuevaPasswordData.salt,
                    passwordIteraciones =
                        nuevaPasswordData.iteraciones
                )

            check(filasActualizadas == 1) {
                "No se pudo actualizar la contraseña"
            }
        }
    }

    // Normalizar el nombre para iniciar sesion
    private fun normalizarNombre(
        nombre: String
    ): String {

        return nombre.trim()
            .lowercase(Locale.ROOT)
    }

    // Validar nombre del usuario
    private fun validarNombre(
        nombre: String
    ) {

        require(nombre.length >= 2) {
            "El nombre debe tener al menos 2 caracteres"
        }

        require(nombre.length <= 50) {
            "El nombre no puede superar los 50 caracteres"
        }

        require(nombre.none { it.isISOControl() }) {
            "El nombre contiene caracteres no válidos"
        }
    }

    // Validar contraseña
    private fun validarPassword(
        password: String
    ) {

        require(password.isNotBlank()) {
            "Ingresa una contraseña"
        }

        require(password.length >= 8) {
            "La contraseña debe tener al menos 8 caracteres"
        }

        require(password.length <= 128) {
            "La contraseña no puede superar los 128 caracteres"
        }
    }
}