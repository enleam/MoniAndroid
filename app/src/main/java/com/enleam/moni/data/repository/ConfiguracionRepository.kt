package com.enleam.moni.data.repository

import android.content.Context
import com.enleam.moni.domain.models.ConfiguracionMoni
import com.enleam.moni.domain.models.TemaMoni
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConfiguracionRepository(
    context: Context
) {

    private val preferencias =
        context.applicationContext.getSharedPreferences(

            NOMBRE_PREFERENCIAS,

            Context.MODE_PRIVATE
        )

    private val _estado = MutableStateFlow(
        cargarConfiguracion()
    )

    val estado: StateFlow<ConfiguracionMoni> =
        _estado.asStateFlow()

    // ==========================================
    // RECUPERAR CONFIGURACION
    // ==========================================

    private fun cargarConfiguracion(): ConfiguracionMoni {

        val temaGuardado = preferencias.getString(

            CLAVE_TEMA,

            TemaMoni.SISTEMA.name
        )

        return ConfiguracionMoni(

            tema = TemaMoni.desdeValor(
                temaGuardado
            ),

            ocultarImportes = preferencias.getBoolean(

                CLAVE_OCULTAR_IMPORTES,

                false
            )
        )
    }

    // ==========================================
    // CAMBIAR TEMA
    // ==========================================

    fun cambiarTema(tema: TemaMoni) {

        guardarConfiguracion(

            _estado.value.copy(
                tema = tema
            )
        )
    }

    // ==========================================
    // CAMBIAR PRIVACIDAD
    // ==========================================

    fun cambiarOcultarImportes(ocultar: Boolean) {

        guardarConfiguracion(

            _estado.value.copy(

                ocultarImportes = ocultar
            )
        )
    }

    // ==========================================
    // RESTABLECER PREFERENCIAS
    // ==========================================

    fun restablecerConfiguracion() {

        guardarConfiguracion(
            ConfiguracionMoni()
        )
    }

    // ==========================================
    // GUARDAR CONFIGURACION
    // ==========================================

    private fun guardarConfiguracion(
        configuracion: ConfiguracionMoni
    ) {

        preferencias.edit()

            .putString(

                CLAVE_TEMA,

                configuracion.tema.name
            )

            .putBoolean(

                CLAVE_OCULTAR_IMPORTES,

                configuracion.ocultarImportes
            )

            .apply()

        _estado.value = configuracion
    }

    companion object {

        private const val NOMBRE_PREFERENCIAS =
            "moni_configuracion"

        private const val CLAVE_TEMA =
            "tema_aplicacion"

        private const val CLAVE_OCULTAR_IMPORTES =
            "ocultar_importes"
    }
}