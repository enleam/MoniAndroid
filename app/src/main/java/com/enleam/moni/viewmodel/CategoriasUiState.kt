package com.enleam.moni.viewmodel

import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.TipoMovimiento

// Datos temporales del formulario
data class CategoriaFormularioEstado(
    val categoriaId: Long? = null,
    val nombre: String = "",
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val color: String = "#64748B"
) {

    val esEdicion: Boolean
        get() = categoriaId != null
}

// Estado principal del modulo de categorias
data class CategoriasUiState(
    val cargando: Boolean = true,
    val procesando: Boolean = false,

    val categorias: List<CategoriaEntity> = emptyList(),

    val tipoSeleccionado: TipoMovimiento =
        TipoMovimiento.GASTO,

    val mostrarInactivas: Boolean = false,

    val formulario: CategoriaFormularioEstado? = null,

    val errorCarga: String? = null,
    val error: String? = null,
    val mensaje: String? = null
) {

    val categoriasFiltradas: List<CategoriaEntity>
        get() = categorias.filter {

            it.tipo == tipoSeleccionado &&
                    it.activo != mostrarInactivas
        }

    val cantidadActivas: Int
        get() = categorias.count {
            it.tipo == tipoSeleccionado && it.activo
        }

    val cantidadInactivas: Int
        get() = categorias.count {
            it.tipo == tipoSeleccionado && !it.activo
        }
}