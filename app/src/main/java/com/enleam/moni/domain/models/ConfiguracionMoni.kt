package com.enleam.moni.domain.models

enum class TemaMoni(val etiqueta: String) {

    SISTEMA("Predeterminado del sistema"),

    CLARO("Modo claro"),

    OSCURO("Modo oscuro");

    fun resolverTemaOscuro(
        sistemaOscuro: Boolean
    ): Boolean {

        return when (this) {

            SISTEMA -> sistemaOscuro

            CLARO -> false

            OSCURO -> true
        }
    }

    companion object {

        fun desdeValor(valor: String?): TemaMoni {

            return entries.firstOrNull {

                it.name == valor

            } ?: SISTEMA
        }
    }
}

data class ConfiguracionMoni(

    val tema: TemaMoni = TemaMoni.SISTEMA,

    val ocultarImportes: Boolean = false
)