package com.enleam.moni.data.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.util.Base64
import androidx.room.withTransaction
import androidx.sqlite.db.SimpleSQLiteQuery
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.util.BackupCrypto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

class BackupRepository(
    private val database: MoniDatabase
) {

    companion object {

        private const val VERSION_FORMATO = 1

        private const val MAXIMO_REGISTROS = 50_000

        private val TABLAS = listOf(

            "categorias",

            "movimientos",

            "presupuestos",

            "metas_ahorro"
        )
    }

    // ==========================================
    // GENERAR COPIA CIFRADA
    // ==========================================

    suspend fun generarCopia(
        usuarioId: Long,
        contrasena: CharArray
    ): ByteArray = withContext(Dispatchers.IO) {

        require(usuarioId > 0L) {
            "Usuario no válido"
        }

        val contenido = obtenerContenido(
            usuarioId
        )

        val bytes = contenido.toString()
            .toByteArray(Charsets.UTF_8)

        try {

            BackupCrypto.cifrar(
                contenido = bytes,
                contrasena = contrasena
            )

        } finally {

            bytes.fill(0)
        }
    }

    // ==========================================
    // EXPORTAR INFORMACION DE ROOM
    // ==========================================

    private suspend fun obtenerContenido(
        usuarioId: Long
    ): JSONObject = database.withTransaction {

        val tablas = JSONObject()

        var totalRegistros = 0

        TABLAS.forEach { tabla ->

            val consulta = SimpleSQLiteQuery(

                "SELECT * FROM $tabla WHERE usuarioId = ?",

                arrayOf(usuarioId)
            )

            database.query(consulta).use { cursor ->

                val columnas = JSONArray()

                val registros = JSONArray()

                cursor.columnNames.forEach {

                    columnas.put(it)
                }

                while (cursor.moveToNext()) {

                    totalRegistros++

                    require(
                        totalRegistros <= MAXIMO_REGISTROS
                    ) {
                        "La copia supera el límite de registros"
                    }

                    val fila = JSONArray()

                    for (
                    indice in 0 until cursor.columnCount
                    ) {

                        fila.put(

                            obtenerValor(
                                cursor,
                                indice
                            )
                        )
                    }

                    registros.put(fila)
                }

                tablas.put(

                    tabla,

                    JSONObject()

                        .put("columnas", columnas)

                        .put("registros", registros)
                )
            }
        }

        val versionRoom = database.query(

            SimpleSQLiteQuery("PRAGMA user_version")

        ).use { cursor ->

            check(cursor.moveToFirst())

            cursor.getInt(0)
        }

        JSONObject()

            .put("aplicacion", "Moni")

            .put("versionFormato", VERSION_FORMATO)

            .put("versionRoom", versionRoom)

            .put("fechaExportacion", Instant.now().toString())

            .put("usuarioOrigen", usuarioId)

            .put("totalRegistros", totalRegistros)

            .put("tablas", tablas)
    }

    // ==========================================
    // CONSERVAR TIPOS DE DATOS SQLITE
    // ==========================================

    private fun obtenerValor(
        cursor: Cursor,
        indice: Int
    ): Any {

        return when (
            cursor.getType(indice)
        ) {

            Cursor.FIELD_TYPE_NULL ->

                JSONObject.NULL

            Cursor.FIELD_TYPE_INTEGER ->

                cursor.getLong(indice)

            Cursor.FIELD_TYPE_FLOAT ->

                cursor.getDouble(indice)

            Cursor.FIELD_TYPE_STRING ->

                cursor.getString(indice)

            Cursor.FIELD_TYPE_BLOB ->

                JSONObject().put(

                    "blobBase64",

                    Base64.encodeToString(

                        cursor.getBlob(indice),

                        Base64.NO_WRAP
                    )
                )

            else ->

                error("Tipo de dato no compatible")
        }
    }

    // ==========================================
    // GUARDAR ARCHIVO CIFRADO
    // ==========================================

    suspend fun guardarArchivo(

        context: Context,

        uri: Uri,

        contenido: ByteArray

    ) = withContext(Dispatchers.IO) {

        val salida = context.contentResolver
            .openOutputStream(uri, "w")

            ?: error("No se pudo abrir el archivo")

        salida.use {

            it.write(contenido)

            it.flush()
        }
    }
}