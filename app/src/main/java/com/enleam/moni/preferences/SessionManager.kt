package com.enleam.moni.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore exclusivo para la sesion de Moni
private val Context.sessionDataStore by preferencesDataStore(
    name = "moni_session"
)

class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    private val dataStore = appContext.sessionDataStore

    companion object {

        private val USUARIO_ID = longPreferencesKey(
            "usuario_id"
        )
    }

    // Observar el usuario autenticado
    val usuarioId: Flow<Long?> = dataStore.data
        .map { preferencias ->

            preferencias[USUARIO_ID]

        }
        .distinctUntilChanged()

    // Observar si existe una sesion guardada
    val sesionActiva: Flow<Boolean> = usuarioId
        .map { id ->

            id != null && id > 0L

        }
        .distinctUntilChanged()

    // Guardar la sesion del usuario autenticado
    suspend fun iniciarSesion(usuarioId: Long) {

        require(usuarioId > 0L) {
            "El identificador del usuario no es valido"
        }

        dataStore.edit { preferencias ->

            preferencias[USUARIO_ID] = usuarioId
        }
    }

    // Obtener el identificador del usuario actual
    suspend fun obtenerUsuarioId(): Long? {

        return usuarioId.first()
    }

    // Comprobar si existe una sesion guardada
    suspend fun tieneSesionActiva(): Boolean {

        return sesionActiva.first()
    }

    // Cerrar la sesion actual
    suspend fun cerrarSesion() {

        dataStore.edit { preferencias ->

            preferencias.remove(USUARIO_ID)
        }
    }
}