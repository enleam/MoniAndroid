package com.enleam.moni.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.util.Base64
import androidx.room.withTransaction
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteDatabase
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.domain.models.EstadoMeta
import com.enleam.moni.util.BackupCrypto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.util.Locale

class CopiaRestaurable internal constructor(

    val fechaExportacion: String,

    val cantidades: Map<String, Int>,

    internal val usuarioDestino: Long,

    internal val contenido: JSONObject

) {

    val totalRegistros: Int
        get() = cantidades.values.sum()
}

class BackupRestauracionRepository(
    private val database: MoniDatabase
) {

    companion object {

        private const val VERSION_FORMATO = 1

        private const val MAXIMO_REGISTROS = 50_000

        private const val MAXIMO_ARCHIVO =
            BackupCrypto.MAXIMO_BYTES + 50

        private val TABLAS = listOf(

            "categorias",

            "movimientos",

            "presupuestos",

            "metas_ahorro"
        )

        private val CLAVES_PRIMARIAS = mapOf(

            "categorias" to "categoriaId",

            "movimientos" to "movimientoId",

            "presupuestos" to "presupuestoId",

            "metas_ahorro" to "metaId"
        )
    }

    private data class Columna(

        val nombre: String,

        val tipo: String,

        val obligatoria: Boolean,

        val primaria: Boolean
    )

    // ==========================================
    // LEER Y VALIDAR COPIA
    // ==========================================

    suspend fun prepararRestauracion(

        context: Context,

        uri: Uri,

        contrasena: CharArray,

        usuarioId: Long

    ): CopiaRestaurable = withContext(Dispatchers.IO) {

        require(usuarioId > 0L) {
            "Usuario no válido"
        }

        val archivo = leerArchivo(
            context,
            uri
        )

        val contenidoDescifrado = try {

            BackupCrypto.descifrar(
                archivo,
                contrasena
            )

        } finally {

            archivo.fill(0)
        }

        val contenido = try {

            JSONObject(
                String(
                    contenidoDescifrado,
                    Charsets.UTF_8
                )
            )

        } finally {

            contenidoDescifrado.fill(0)
        }

        val cantidades = database.withTransaction {

            validarContenido(

                db = database.openHelper.writableDatabase,

                contenido = contenido,

                usuarioId = usuarioId
            )
        }

        CopiaRestaurable(

            fechaExportacion =
                contenido.getString("fechaExportacion"),

            cantidades = cantidades,

            usuarioDestino = usuarioId,

            contenido = contenido
        )
    }

    // ==========================================
    // LEER ARCHIVO CON LIMITE DE TAMANO
    // ==========================================

    private fun leerArchivo(
        context: Context,
        uri: Uri
    ): ByteArray {

        val entrada = context.contentResolver
            .openInputStream(uri)
            ?: error("No se pudo abrir el archivo")

        return entrada.use { stream ->

            val salida = ByteArrayOutputStream()

            val buffer = ByteArray(8192)

            var total = 0

            while (true) {

                val cantidad = stream.read(buffer)

                if (cantidad == -1) break

                total += cantidad

                require(total <= MAXIMO_ARCHIVO) {
                    "El archivo supera el tamaño permitido"
                }

                salida.write(
                    buffer,
                    0,
                    cantidad
                )
            }

            salida.toByteArray()
        }
    }

    // ==========================================
    // CONSULTAR ESTRUCTURA REAL DE ROOM
    // ==========================================

    private fun obtenerColumnas(

        db: SupportSQLiteDatabase,

        tabla: String

    ): List<Columna> {

        require(tabla in TABLAS)

        return db.query(
            "PRAGMA table_info($tabla)"
        ).use { cursor ->

            val columnas = mutableListOf<Columna>()

            while (cursor.moveToNext()) {

                columnas.add(

                    Columna(

                        nombre = cursor.getString(
                            cursor.getColumnIndexOrThrow("name")
                        ),

                        tipo = cursor.getString(
                            cursor.getColumnIndexOrThrow("type")
                        ).uppercase(Locale.ROOT),

                        obligatoria = cursor.getInt(
                            cursor.getColumnIndexOrThrow("notnull")
                        ) == 1,

                        primaria = cursor.getInt(
                            cursor.getColumnIndexOrThrow("pk")
                        ) > 0
                    )
                )
            }

            require(columnas.isNotEmpty()) {
                "No se encontró la tabla $tabla"
            }

            columnas
        }
    }

    // ==========================================
    // VALIDAR FORMATO Y CONTENIDO
    // ==========================================

    private fun validarContenido(

        db: SupportSQLiteDatabase,

        contenido: JSONObject,

        usuarioId: Long

    ): Map<String, Int> {

        require(
            contenido.getString("aplicacion") == "Moni"
        ) {
            "El archivo no pertenece a Moni"
        }

        require(
            contenido.getInt("versionFormato") ==
                    VERSION_FORMATO
        ) {
            "Formato de copia no compatible"
        }

        require(
            contenido.getInt("versionRoom") == db.version
        ) {
            "La versión de la base de datos no es compatible"
        }

        // Validar fecha de exportacion
        Instant.parse(
            contenido.getString("fechaExportacion")
        )

        val usuarioOrigen =
            entero(contenido.get("usuarioOrigen"))

        require(usuarioOrigen > 0L)

        // Comprobar que existe el usuario de destino
        val existeUsuario = db.query(

            SimpleSQLiteQuery(

                "SELECT 1 FROM usuarios WHERE usuarioId = ? LIMIT 1",

                arrayOf(usuarioId)
            )

        ).use {

            it.moveToFirst()
        }

        require(existeUsuario) {
            "El usuario de destino no existe"
        }

        val tablas =
            contenido.getJSONObject("tablas")

        require(
            tablas.keys().asSequence().toSet() ==
                    TABLAS.toSet()
        ) {
            "La copia contiene tablas incompatibles"
        }

        val cantidades =
            linkedMapOf<String, Int>()

        val idsCategorias =
            mutableSetOf<Long>()

        val tiposCategorias =
            mutableMapOf<Long, String>()

        var totalRegistros = 0

        TABLAS.forEach { tabla ->

            val datosTabla =
                tablas.getJSONObject(tabla)

            val columnasJson =
                datosTabla.getJSONArray("columnas")

            val registros =
                datosTabla.getJSONArray("registros")

            val esquema =
                obtenerColumnas(db, tabla)

            val columnas = (0 until columnasJson.length())
                .map {

                    columnasJson.getString(it)
                }

            require(

                columnas.size == esquema.size &&

                        columnas.toSet() ==
                        esquema.map { it.nombre }.toSet()

            ) {
                "La estructura de $tabla no es compatible"
            }

            val clavePrimaria =
                CLAVES_PRIMARIAS.getValue(tabla)

            val columnasPrimarias =
                esquema.filter { it.primaria }

            require(

                columnasPrimarias.size == 1 &&

                        columnasPrimarias.first().nombre ==
                        clavePrimaria &&

                        columnasPrimarias.first().tipo ==
                        "INTEGER"

            ) {
                "Identificador incompatible en $tabla"
            }

            require(
                registros.length() <=
                        MAXIMO_REGISTROS - totalRegistros
            ) {
                "La copia supera el límite de registros"
            }

            totalRegistros += registros.length()

            cantidades[tabla] = registros.length()

            val idsTabla = mutableSetOf<Long>()

            for (indice in 0 until registros.length()) {

                val filaJson =
                    registros.getJSONArray(indice)

                require(
                    filaJson.length() == columnas.size
                ) {
                    "Registro incompleto en $tabla"
                }

                val fila = columnas.mapIndexed {
                        posicion, nombre ->

                    nombre to filaJson.get(posicion)

                }.toMap()

                // Validar los tipos de todas las columnas
                esquema.forEach { columna ->

                    validarValor(

                        valor = fila.getValue(
                            columna.nombre
                        ),

                        columna = columna
                    )
                }

                require(
                    entero(fila.getValue("usuarioId")) ==
                            usuarioOrigen
                ) {
                    "La copia contiene registros de otro usuario"
                }

                val id = entero(
                    fila.getValue(clavePrimaria)
                )

                require(
                    id > 0L && idsTabla.add(id)
                ) {
                    "Identificador duplicado o inválido"
                }

                validarDatosFinancieros(
                    tabla,
                    fila
                )

                when (tabla) {

                    "categorias" -> {

                        idsCategorias.add(id)

                        fila["tipo"]?.let {

                            tiposCategorias[id] =
                                it.toString()
                        }
                    }

                    "movimientos", "presupuestos" -> {

                        val categoriaId = entero(
                            fila.getValue("categoriaId")
                        )

                        require(
                            categoriaId in idsCategorias
                        ) {
                            "Se encontró una categoría inexistente"
                        }

                        val tipoCategoria =
                            tiposCategorias[categoriaId]

                        if (tipoCategoria != null) {

                            if (tabla == "movimientos") {

                                require(
                                    fila.getValue("tipo") ==
                                            tipoCategoria
                                ) {
                                    "Tipo de movimiento incompatible"
                                }

                            } else {

                                require(
                                    tipoCategoria == "GASTO"
                                ) {
                                    "Categoría de presupuesto incompatible"
                                }
                            }
                        }
                    }
                }
            }
        }

        require(
            totalRegistros ==
                    contenido.getInt("totalRegistros")
        ) {
            "La cantidad de registros no coincide"
        }

        return cantidades
    }

    // ==========================================
    // VALIDACIONES FINANCIERAS
    // ==========================================

    private fun validarDatosFinancieros(

        tabla: String,

        fila: Map<String, Any>

    ) {

        fila["activo"]?.let {

            require(
                entero(it) in 0L..1L
            ) {
                "Estado de registro inválido"
            }
        }

        when (tabla) {

            "categorias" -> {

                fila["nombre"]?.let {

                    require(
                        it is String && it.isNotBlank()
                    )
                }

                fila["tipo"]?.let {

                    require(
                        it in listOf("INGRESO", "GASTO")
                    )
                }
            }

            "movimientos" -> {

                require(
                    entero(
                        fila.getValue("montoCentimos")
                    ) > 0L
                ) {
                    "Importe de movimiento inválido"
                }

                require(
                    fila.getValue("tipo") in
                            listOf("INGRESO", "GASTO")
                )
            }

            "presupuestos" -> {

                require(
                    entero(
                        fila.getValue(
                            "montoPresupuestadoCentimos"
                        )
                    ) > 0L
                )

                require(
                    entero(
                        fila.getValue("mes")
                    ) in 1L..12L
                )

                require(
                    entero(
                        fila.getValue("anio")
                    ) in 1900L..9999L
                )
            }

            "metas_ahorro" -> {

                require(
                    entero(
                        fila.getValue(
                            "montoObjetivoCentimos"
                        )
                    ) > 0L
                )

                require(
                    entero(
                        fila.getValue(
                            "montoActualCentimos"
                        )
                    ) >= 0L
                )

                val nombre =
                    fila.getValue("nombre")

                require(
                    nombre is String &&
                            nombre.isNotBlank()
                )

                require(
                    fila.getValue("estado") in
                            EstadoMeta.entries.map { it.name }
                )
            }
        }
    }

    private fun entero(valor: Any): Long {

        return when (valor) {

            is Int -> valor.toLong()

            is Long -> valor

            else -> throw IllegalArgumentException(
                "Se esperaba un número entero"
            )
        }
    }

    private fun validarValor(

        valor: Any,

        columna: Columna

    ) {

        if (valor === JSONObject.NULL) {

            require(
                !columna.obligatoria &&
                        !columna.primaria
            ) {
                "Valor obligatorio ausente: ${columna.nombre}"
            }

            return
        }

        when (columna.tipo) {

            "INTEGER" -> {

                entero(valor)
            }

            "TEXT" -> {

                require(valor is String)
            }

            "REAL" -> {

                require(
                    valor is Number &&
                            valor.toDouble().isFinite()
                )
            }

            "BLOB" -> {

                require(valor is JSONObject)

                Base64.decode(

                    valor.getString("blobBase64"),

                    Base64.NO_WRAP
                )
            }

            else -> error(
                "Tipo de columna no compatible"
            )
        }
    }

    // ==========================================
    // RESTAURAR COPIA
    // ==========================================

    suspend fun restaurar(

        usuarioId: Long,

        copia: CopiaRestaurable

    ): Int = withContext(Dispatchers.IO) {

        require(
            usuarioId == copia.usuarioDestino
        ) {
            "La copia fue preparada para otro usuario"
        }

        database.withTransaction {

            val db =
                database.openHelper.writableDatabase

            // Volver a validar antes de modificar datos
            val cantidades = validarContenido(

                db = db,

                contenido = copia.contenido,

                usuarioId = usuarioId
            )

            // Verificar que SQLite aplica las claves foraneas
            val clavesActivas = db.query(

                "PRAGMA foreign_keys"

            ).use {

                it.moveToFirst() && it.getInt(0) == 1
            }

            check(clavesActivas) {
                "Las claves foráneas no están habilitadas"
            }

            // Eliminar registros actuales respetando dependencias
            listOf(

                "movimientos",

                "presupuestos",

                "metas_ahorro",

                "categorias"

            ).forEach { tabla ->

                currentCoroutineContext().ensureActive()

                db.execSQL(

                    "DELETE FROM $tabla WHERE usuarioId = ?",

                    arrayOf<Any>(usuarioId)
                )
            }

            val categoriasNuevas =
                mutableMapOf<Long, Long>()

            val tablas =
                copia.contenido.getJSONObject("tablas")

            var totalInsertados = 0

            // Restaurar categorias antes de los movimientos
            TABLAS.forEach { tabla ->

                val datosTabla =
                    tablas.getJSONObject(tabla)

                val columnasJson =
                    datosTabla.getJSONArray("columnas")

                val registros =
                    datosTabla.getJSONArray("registros")

                val columnas = (
                        0 until columnasJson.length()
                        ).map {

                        columnasJson.getString(it)
                    }

                val clavePrimaria =
                    CLAVES_PRIMARIAS.getValue(tabla)

                for (indice in 0 until registros.length()) {

                    currentCoroutineContext().ensureActive()

                    val filaJson =
                        registros.getJSONArray(indice)

                    val valores = ContentValues()

                    val idAnterior = entero(

                        filaJson.get(
                            columnas.indexOf(clavePrimaria)
                        )
                    )

                    columnas.forEachIndexed {
                            posicion, columna ->

                        val valor =
                            filaJson.get(posicion)

                        when {

                            // Permitir que SQLite genere otro ID
                            columna == clavePrimaria -> Unit

                            // Asociar al usuario actual
                            columna == "usuarioId" -> {

                                valores.put(
                                    columna,
                                    usuarioId
                                )
                            }

                            // Reconstruir referencias a categorias
                            columna == "categoriaId" &&
                                    tabla != "categorias" -> {

                                val anterior =
                                    entero(valor)

                                val nuevo =
                                    categoriasNuevas.getValue(
                                        anterior
                                    )

                                valores.put(
                                    columna,
                                    nuevo
                                )
                            }

                            else -> {

                                agregarValor(
                                    valores,
                                    columna,
                                    valor
                                )
                            }
                        }
                    }

                    val nuevoId = db.insert(

                        tabla,

                        SQLiteDatabase.CONFLICT_ABORT,

                        valores
                    )

                    check(nuevoId > 0L) {
                        "No se pudo restaurar un registro"
                    }

                    if (tabla == "categorias") {

                        categoriasNuevas[idAnterior] =
                            nuevoId
                    }

                    totalInsertados++
                }
            }

            // Comprobar integridad de las relaciones
            db.query(
                "PRAGMA foreign_key_check"
            ).use {

                check(!it.moveToFirst()) {
                    "Se encontraron relaciones inválidas"
                }
            }

            check(
                totalInsertados == cantidades.values.sum()
            ) {
                "La restauración no está completa"
            }

            totalInsertados
        }
    }

    // ==========================================
    // RECUPERAR TIPOS DE DATOS
    // ==========================================

    private fun agregarValor(

        valores: ContentValues,

        columna: String,

        valor: Any

    ) {

        when {

            valor === JSONObject.NULL ->

                valores.putNull(columna)

            valor is Int ->

                valores.put(
                    columna,
                    valor.toLong()
                )

            valor is Long ->

                valores.put(
                    columna,
                    valor
                )

            valor is Double ->

                valores.put(
                    columna,
                    valor
                )

            valor is String ->

                valores.put(
                    columna,
                    valor
                )

            valor is JSONObject ->

                valores.put(

                    columna,

                    Base64.decode(

                        valor.getString("blobBase64"),

                        Base64.NO_WRAP
                    )
                )

            else -> error(
                "Valor no compatible"
            )
        }
    }
}