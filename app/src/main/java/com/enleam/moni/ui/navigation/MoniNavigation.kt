package com.enleam.moni.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.enleam.moni.ui.components.MoniBottomBar
import com.enleam.moni.ui.components.ModuloPendienteScreen
import com.enleam.moni.ui.screens.auth.LoginScreen
import com.enleam.moni.ui.screens.auth.RegistroScreen
import com.enleam.moni.ui.screens.dashboard.DashboardScreen
import com.enleam.moni.ui.screens.mas.MasScreen
import com.enleam.moni.ui.screens.perfil.CambiarPasswordScreen
import com.enleam.moni.ui.screens.perfil.PerfilScreen
import com.enleam.moni.viewmodel.AuthUiState
import com.enleam.moni.viewmodel.AuthViewModel

import com.enleam.moni.ui.screens.movimientos.MovimientosScreen

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.enleam.moni.ui.screens.movimientos.MovimientoFormularioScreen

import com.enleam.moni.ui.screens.categorias.CategoriasScreen

import com.enleam.moni.ui.screens.presupuestos.PresupuestosScreen

import com.enleam.moni.ui.screens.metas.MetasAhorroScreen

import com.enleam.moni.ui.screens.reportes.ReportesScreen

import com.enleam.moni.ui.screens.historial.HistorialScreen

import com.enleam.moni.ui.screens.configuracion.ConfiguracionScreen

@Composable
fun MoniNavigation(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel()
) {

    val estado by authViewModel.uiState
        .collectAsStateWithLifecycle()

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        when {

            estado.cargandoSesion -> {

                PantallaCarga()
            }

            estado.usuario != null -> {

                key(estado.usuario?.usuarioId) {

                    NavegacionPrivada(
                        estado = estado,
                        authViewModel = authViewModel
                    )
                }
            }

            else -> {

                NavegacionAuth(
                    estado = estado,
                    authViewModel = authViewModel
                )
            }
        }
    }
}

// Pantalla de carga inicial
@Composable
private fun PantallaCarga() {

    Column(
        modifier = Modifier.fillMaxSize(),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            text = "Moni",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        CircularProgressIndicator()

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text("Cargando sesión...")
    }
}

// Navegacion para usuarios no autenticados
@Composable
private fun NavegacionAuth(
    estado: AuthUiState,
    authViewModel: AuthViewModel
) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,

        startDestination = MoniRoutes.LOGIN
    ) {

        // Inicio de sesion
        composable(MoniRoutes.LOGIN) {

            LoginScreen(
                estado = estado,

                onLogin = { nombre, password ->

                    authViewModel.iniciarSesion(
                        nombre,
                        password
                    )
                },

                onRegistro = {

                    authViewModel.limpiarMensajes()

                    navController.navigate(
                        MoniRoutes.REGISTRO
                    ) {

                        launchSingleTop = true
                    }
                }
            )
        }

        // Registro de usuario
        composable(MoniRoutes.REGISTRO) {

            RegistroScreen(
                estado = estado,

                onRegistro = {
                        nombre, password, confirmar ->

                    authViewModel.registrar(
                        nombre,
                        password,
                        confirmar
                    )
                },

                onRegistroExitoso = {

                    navController.popBackStack()
                },

                onVolver = {

                    authViewModel.limpiarMensajes()

                    navController.popBackStack()
                }
            )
        }
    }
}

// Navegacion principal de Moni
@Composable
private fun NavegacionPrivada(
    estado: AuthUiState,
    authViewModel: AuthViewModel
) {

    val navController = rememberNavController()

    val backStackEntry by navController
        .currentBackStackEntryAsState()

    val rutaActual = backStackEntry
        ?.destination
        ?.route

    val mostrarBottomBar =
        rutaActual != MoniRoutes.CAMBIAR_PASSWORD &&
                rutaActual != MoniRoutes.FORMULARIO_MOVIMIENTO

    Scaffold(

        containerColor =
            MaterialTheme.colorScheme.background,

        contentWindowInsets =
            WindowInsets(0, 0, 0, 0),

        bottomBar = {

            if (mostrarBottomBar) {

                MoniBottomBar(
                    rutaActual = rutaActual,

                    onNavigate = { ruta ->

                        if (
                            rutaActual != ruta &&
                            !estado.procesando
                        ) {

                            authViewModel.limpiarMensajes()

                            navController.navigate(ruta) {

                                popUpTo(
                                    MoniRoutes.DASHBOARD
                                ) {
                                    inclusive = false
                                }

                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }

    ) { innerPadding ->

        NavHost(
            navController = navController,

            startDestination = MoniRoutes.DASHBOARD,

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            // Inicio
            composable(MoniRoutes.DASHBOARD) {

                val usuario = estado.usuario

                if (usuario != null) {

                    DashboardScreen(
                        usuario = usuario,

                        onMovimientos = {

                            authViewModel.limpiarMensajes()

                            navController.navigate(
                                MoniRoutes.MOVIMIENTOS
                            ) {
                                popUpTo(MoniRoutes.DASHBOARD) {
                                    inclusive = false
                                }

                                launchSingleTop = true
                            }
                        },

                        onPerfil = {

                            authViewModel.limpiarMensajes()

                            navController.navigate(
                                MoniRoutes.PERFIL
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onNuevoMovimiento = {

                            navController.navigate(
                                MoniRoutes.formularioMovimiento()
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onEditarMovimiento = { movimientoId ->

                            navController.navigate(
                                MoniRoutes.formularioMovimiento(
                                    movimientoId
                                )
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onMetas = {

                            navController.navigate(
                                MoniRoutes.METAS
                            ) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            // Movimientos
            composable(MoniRoutes.MOVIMIENTOS) {

                val usuario = estado.usuario

                if (usuario != null) {

                    MovimientosScreen(
                        usuario = usuario,

                        onNuevoMovimiento = {

                            navController.navigate(
                                MoniRoutes.formularioMovimiento()
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onEditarMovimiento = { movimientoId ->

                            navController.navigate(
                                MoniRoutes.formularioMovimiento(
                                    movimientoId
                                )
                            ) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            // Registro y edicion de movimientos
            composable(
                route = MoniRoutes.FORMULARIO_MOVIMIENTO,

                arguments = listOf(

                    navArgument("movimientoId") {

                        type = NavType.LongType
                    }
                )

            ) { backStackEntry ->

                val usuario = estado.usuario

                val movimientoId = backStackEntry.arguments
                    ?.getLong("movimientoId")
                    ?.takeIf { it > 0L }

                if (usuario != null) {

                    MovimientoFormularioScreen(
                        usuario = usuario,

                        movimientoId = movimientoId,

                        onVolver = {

                            navController.popBackStack()
                        }
                    )
                }
            }

            // Reportes
            composable(MoniRoutes.REPORTES) {

                val usuario = estado.usuario

                if (usuario != null) {

                    ReportesScreen(
                        usuario = usuario
                    )
                }
            }

            // Menu de opciones
            composable(MoniRoutes.MAS) {

                MasScreen(
                    onNavigate = { ruta ->

                        authViewModel.limpiarMensajes()

                        navController.navigate(ruta) {

                            launchSingleTop = true
                        }
                    }
                )
            }

            // Categorias
            composable(MoniRoutes.CATEGORIAS) {

                val usuario = estado.usuario

                if (usuario != null) {

                    CategoriasScreen(
                        usuario = usuario,

                        onVolver = {

                            navController.popBackStack()
                        }
                    )
                }
            }

            // Presupuestos
            composable(MoniRoutes.PRESUPUESTOS) {

                val usuario = estado.usuario

                if (usuario != null) {

                    PresupuestosScreen(
                        usuario = usuario,

                        onVolver = {

                            navController.popBackStack()
                        }
                    )
                }
            }

            // Metas de ahorro
            composable(MoniRoutes.METAS) {

                val usuario = estado.usuario

                if (usuario != null) {

                    MetasAhorroScreen(
                        usuario = usuario,

                        onVolver = {

                            navController.popBackStack()
                        }
                    )
                }
            }

            // Historial de movimientos
            composable(MoniRoutes.HISTORIAL) {

                val usuario = estado.usuario

                if (usuario != null) {

                    HistorialScreen(

                        usuario = usuario,

                        onVolver = {

                            navController.popBackStack()
                        },

                        onEditarMovimiento = { movimientoId ->

                            navController.navigate(

                                MoniRoutes.formularioMovimiento(
                                    movimientoId
                                )
                            ) {

                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            // Perfil
            composable(MoniRoutes.PERFIL) {

                PerfilScreen(
                    estado = estado,

                    onCambiarPassword = {

                        authViewModel.limpiarMensajes()

                        navController.navigate(
                            MoniRoutes.CAMBIAR_PASSWORD
                        ) {

                            launchSingleTop = true
                        }
                    },

                    onCerrarSesion = {

                        authViewModel.cerrarSesion()
                    },

                    onVolver = {

                        authViewModel.limpiarMensajes()

                        navController.popBackStack()
                    }
                )
            }

            // Configuracion
            composable(MoniRoutes.CONFIGURACION) {

                val usuario = estado.usuario

                if (usuario != null) {

                    ConfiguracionScreen(

                        usuarioId = usuario.usuarioId,

                        onVolver = {

                            navController.popBackStack()
                        }
                    )
                }
            }

            // Cambio de contraseña
            composable(MoniRoutes.CAMBIAR_PASSWORD) {

                CambiarPasswordScreen(
                    estado = estado,

                    onCambiarPassword = {
                            actual, nueva, confirmar ->

                        authViewModel.cambiarPassword(
                            actual,
                            nueva,
                            confirmar
                        )
                    },

                    onVolver = {

                        authViewModel.limpiarMensajes()

                        navController.popBackStack()
                    }
                )
            }
        }
    }
}