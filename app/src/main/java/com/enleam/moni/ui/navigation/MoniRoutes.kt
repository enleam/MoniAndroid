package com.enleam.moni.ui.navigation

object MoniRoutes {

    // Autenticacion
    const val LOGIN = "login"
    const val REGISTRO = "registro"

    // Navegacion principal
    const val DASHBOARD = "dashboard"
    const val MOVIMIENTOS = "movimientos"
    const val REPORTES = "reportes"
    const val MAS = "mas"

    // Modulos secundarios
    const val CATEGORIAS = "categorias"
    const val PRESUPUESTOS = "presupuestos"
    const val METAS = "metas"
    const val HISTORIAL = "historial"
    const val PERFIL = "perfil"
    const val CONFIGURACION = "configuracion"

    // Seguridad
    const val CAMBIAR_PASSWORD = "cambiar_password"

    // Registro y edicion de movimientos
    const val FORMULARIO_MOVIMIENTO =
        "movimiento_formulario/{movimientoId}"

    fun formularioMovimiento(
        movimientoId: Long = 0L
    ): String {

        return "movimiento_formulario/$movimientoId"
    }
}