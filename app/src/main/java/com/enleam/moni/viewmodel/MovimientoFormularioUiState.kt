package com.enleam.moni.viewmodel

import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.TipoMovimiento
import java.time.LocalDate

data class MovimientoFormularioUiState(

    val cargando: Boolean = true,

    val procesando: Boolean = false,

    val errorCarga: Boolean = false,

    val movimientoId: Long? = null,

    val tipo: TipoMovimiento = TipoMovimiento.GASTO,

    val monto: String = "",

    val categoriaId: Long? = null,

    val fecha: LocalDate = LocalDate.now(),

    val descripcion: String = "",

    val metodoPago: String = "Efectivo",

    val categorias: List<CategoriaEntity> = emptyList(),

    val error: String? = null,

    val resultado: String? = null

) {

    val esEdicion: Boolean
        get() = movimientoId != null

    val categoriasDisponibles: List<CategoriaEntity>
        get() = categorias.filter {
            it.tipo == tipo
        }

    val categoriaSeleccionada: CategoriaEntity?
        get() = categoriasDisponibles.firstOrNull {
            it.categoriaId == categoriaId
        }

    val formularioHabilitado: Boolean
        get() = !cargando &&
                !procesando &&
                !errorCarga &&
                resultado == null
}