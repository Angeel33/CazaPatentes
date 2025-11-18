package com.example.cazapatentes.ui.navegacion

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cazapatentes.ui.pantallas.*
import com.example.cazapatentes.ui.sesion.GestorSesion
import com.example.cazapatentes.ui.sesion.RequiereSesion

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val INICIO = "inicio"
    const val HISTORIAL = "historial"
    const val ESCANEO = "escaneo"
    const val PERFIL = "perfil"
    const val EDITAR_PERFIL = "editar_perfil"
    const val DENUNCIA = "denuncia"
    const val REPORTE = "reporte"
}

private data class ItemBottom(
    val ruta: String,
    val label: String,
    val icon: ImageVector
)

private val itemsBottom = listOf(
    ItemBottom(Rutas.INICIO, "Inicio", Icons.Filled.Home),
    ItemBottom(Rutas.HISTORIAL, "Historial", Icons.AutoMirrored.Filled.List),
    ItemBottom(Rutas.PERFIL, "Perfil", Icons.Filled.Person),
)

@Composable
fun NavegacionPrincipal() {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val destinoActual = backStackEntry?.destination

    val ctx = LocalContext.current
    val gestor = GestorSesion(ctx)

    // barra inferior
    val rutasConBottom = listOf(Rutas.INICIO, Rutas.HISTORIAL, Rutas.PERFIL)
    val mostrarBottom = destinoActual.esAlgunaDe(rutasConBottom)

    Scaffold(
        bottomBar = {
            if (mostrarBottom) {
                NavigationBar {
                    val selectedRoute = destinoActual?.route
                    itemsBottom.forEach { item ->
                        NavigationBarItem(
                            selected = selectedRoute == item.ruta,
                            onClick = {
                                nav.navigate(item.ruta) {
                                    popUpTo(nav.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = if (gestor.sesionIniciada()) Rutas.INICIO else Rutas.LOGIN,
            modifier = Modifier.padding(padding)
        ) {
            // ========== LOGIN ==========
            composable(Rutas.LOGIN) {
                PantallaInicioSesion(
                    onLoginOk = { usuario, token ->
                        gestor.guardarSesionIniciada(true)
                        gestor.guardarToken(token)
                        gestor.guardarUsuario(usuario)

                        nav.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    alIrRegistro = { nav.navigate(Rutas.REGISTRO) }
                )
            }

            // ========== REGISTRO ==========
            composable(Rutas.REGISTRO) {
                PantallaRegistro(
                    onRegistradoOk = { usuario, token ->
                        gestor.guardarSesionIniciada(true)
                        gestor.guardarToken(token)
                        gestor.guardarUsuario(usuario)

                        nav.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.REGISTRO) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onVolverLogin = { nav.popBackStack() }
                )
            }

            // ========== INICIO ==========
            composable(Rutas.INICIO) {
                PantallaPrincipal(
                    alVerHistorial = { nav.navigate(Rutas.HISTORIAL) },
                    alVerPerfil = { nav.navigate(Rutas.PERFIL) },
                    alEscanear = { nav.navigate(Rutas.ESCANEO) }
                )
            }

            // ========== HISTORIAL ==========
            composable(Rutas.HISTORIAL) {
                PantallaHistorial(alVolver = { nav.popBackStack() })
            }

            // ========== ESCANEO ==========
            composable(Rutas.ESCANEO) {
                PantallaEscaneo(
                    alVolver = { nav.popBackStack() },
                    alConfirmar = { patente: String, fotoUri: String? ->
                        nav.currentBackStackEntry?.savedStateHandle?.apply {
                            set("patente", patente)
                            set("fotoUri", fotoUri)
                        }
                        nav.navigate(Rutas.REPORTE)
                    }
                )
            }

            // ========== PERFIL ==========
            composable(Rutas.PERFIL) {
                RequiereSesion(
                    onHaySesion = {
                        PantallaPerfil(
                            alVolver = { nav.popBackStack() },
                            alEditarPerfil = { nav.navigate(Rutas.EDITAR_PERFIL) },
                            alCerrarSesion = {
                                GestorSesion(ctx).limpiarSesion()
                                nav.navigate(Rutas.LOGIN) {
                                    popUpTo(nav.graph.findStartDestination().id) {
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            },
                            alHacerDenuncia = { nav.navigate(Rutas.DENUNCIA) }
                        )
                    },
                    onNoSesion = {
                        nav.navigate(Rutas.LOGIN) {
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ========== EDITAR PERFIL ==========
            composable(Rutas.EDITAR_PERFIL) {
                PantallaEditarPerfil(
                    alVolver = { nav.popBackStack() },
                    onGuardadoOk = { nav.popBackStack() }
                )
            }

            // ========== REPORTE ==========
            composable(Rutas.REPORTE) {
                val ss = nav.previousBackStackEntry?.savedStateHandle
                val patente = ss?.get<String>("patente").orEmpty()
                val fotoUri = ss?.get<String>("fotoUri")

                PantallaReportePatente(
                    patenteInicial = patente,
                    fotoUriInicial = fotoUri,
                    alVolver = { nav.popBackStack() },
                    alReportadoOk = {
                        nav.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.INICIO) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ========== DENUNCIA ==========
            composable(Rutas.DENUNCIA) {
                PantallaDenuncia(
                    alVolver = { nav.popBackStack() },
                    onGuardada = { nav.popBackStack() }
                )
            }
        }
    }
}

private fun NavDestination?.esAlgunaDe(rutas: List<String>): Boolean {
    val r = this?.route ?: return false
    return rutas.any { r.startsWith(it) }
}
