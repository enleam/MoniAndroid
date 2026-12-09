package com.enleam.moni

import com.enleam.moni.domain.models.ConfiguracionMoni
import com.enleam.moni.domain.models.TemaMoni
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfiguracionTest {

    @Test
    fun configuracionInicialCorrecta() {

        val configuracion = ConfiguracionMoni()

        assertEquals(

            TemaMoni.SISTEMA,

            configuracion.tema
        )

        assertFalse(
            configuracion.ocultarImportes
        )
    }

    @Test
    fun temaSistemaRespetaAndroid() {

        assertTrue(

            TemaMoni.SISTEMA.resolverTemaOscuro(
                true
            )
        )

        assertFalse(

            TemaMoni.SISTEMA.resolverTemaOscuro(
                false
            )
        )
    }

    @Test
    fun temaClaroSiempreEsClaro() {

        assertFalse(

            TemaMoni.CLARO.resolverTemaOscuro(
                true
            )
        )

        assertFalse(

            TemaMoni.CLARO.resolverTemaOscuro(
                false
            )
        )
    }

    @Test
    fun temaOscuroSiempreEsOscuro() {

        assertTrue(

            TemaMoni.OSCURO.resolverTemaOscuro(
                false
            )
        )

        assertTrue(

            TemaMoni.OSCURO.resolverTemaOscuro(
                true
            )
        )
    }

    @Test
    fun recuperarTemaGuardadoCorrectamente() {

        TemaMoni.entries.forEach { tema ->

            assertEquals(

                tema,

                TemaMoni.desdeValor(
                    tema.name
                )
            )
        }
    }

    @Test
    fun temaInvalidoUtilizaSistema() {

        assertEquals(

            TemaMoni.SISTEMA,

            TemaMoni.desdeValor("INVALIDO")
        )

        assertEquals(

            TemaMoni.SISTEMA,

            TemaMoni.desdeValor(null)
        )
    }

    @Test
    fun cambiarPrivacidadNoModificaTema() {

        val original = ConfiguracionMoni(

            tema = TemaMoni.OSCURO
        )

        val modificada = original.copy(

            ocultarImportes = true
        )

        assertTrue(
            modificada.ocultarImportes
        )

        assertEquals(

            TemaMoni.OSCURO,

            modificada.tema
        )

        assertFalse(
            original.ocultarImportes
        )
    }
}