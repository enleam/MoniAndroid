package com.enleam.moni

import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.viewmodel.CategoriasUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriasUiStateTest {

    private val categorias = listOf(

        CategoriaEntity(
            categoriaId = 1L,
            usuarioId = 1L,
            nombre = "Sueldo",
            tipo = TipoMovimiento.INGRESO,
            activo = true
        ),

        CategoriaEntity(
            categoriaId = 2L,
            usuarioId = 1L,
            nombre = "Alimentación",
            tipo = TipoMovimiento.GASTO,
            activo = true
        ),

        CategoriaEntity(
            categoriaId = 3L,
            usuarioId = 1L,
            nombre = "Transporte",
            tipo = TipoMovimiento.GASTO,
            activo = false
        )
    )

    private val estado = CategoriasUiState(
        cargando = false,
        categorias = categorias
    )

    @Test
    fun filtroGastosActivos() {

        assertEquals(
            1,
            estado.categoriasFiltradas.size
        )

        assertEquals(
            "Alimentación",
            estado.categoriasFiltradas.first().nombre
        )
    }

    @Test
    fun filtroIngresosActivos() {

        val filtrado = estado.copy(
            tipoSeleccionado = TipoMovimiento.INGRESO
        )

        assertEquals(
            "Sueldo",
            filtrado.categoriasFiltradas.single().nombre
        )
    }

    @Test
    fun filtroGastosDesactivados() {

        val filtrado = estado.copy(
            mostrarInactivas = true
        )

        assertEquals(
            "Transporte",
            filtrado.categoriasFiltradas.single().nombre
        )
    }

    @Test
    fun cantidadesCorrectas() {

        assertEquals(
            1,
            estado.cantidadActivas
        )

        assertEquals(
            1,
            estado.cantidadInactivas
        )
    }

    @Test
    fun filtroIngresosDesactivadosVacio() {

        val filtrado = estado.copy(
            tipoSeleccionado = TipoMovimiento.INGRESO,
            mostrarInactivas = true
        )

        assertEquals(
            0,
            filtrado.categoriasFiltradas.size
        )
    }
}