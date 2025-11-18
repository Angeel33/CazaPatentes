package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.cazapatentes.datos.modelos.UsuarioMin
import com.example.cazapatentes.ui.sesion.GestorSesion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    alVolver: () -> Unit,
    alEditarPerfil: () -> Unit,
    alCerrarSesion: () -> Unit,
    alHacerDenuncia: () -> Unit,
) {
    val ctx = LocalContext.current
    val gestor = remember { GestorSesion(ctx) }
    var usuario by remember { mutableStateOf<UsuarioMin?>(gestor.leerUsuario()) }

    LaunchedEffect(Unit) {
        if (!gestor.sesionIniciada() || usuario == null) {
            alCerrarSesion()
        }
    }
    if (!gestor.sesionIniciada() || usuario == null) return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil del Usuario") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Hola, ${usuario?.nombre.orEmpty()}", style = MaterialTheme.typography.titleMedium)
            Text(usuario?.correo.orEmpty(), style = MaterialTheme.typography.bodyMedium)
            Text(usuario?.telefono?.let { "Teléfono: $it" } ?: "Sin teléfono")
            Text(usuario?.direccion?.let { "Dirección: $it" } ?: "Sin dirección")

            Button(
                onClick = alEditarPerfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp)); Text("Editar perfil")
            }
            Button(
                onClick = alHacerDenuncia,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Hacer denuncia de robo") }

            Button(
                onClick = {
                    gestor.limpiarSesion()
                    alCerrarSesion()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp)); Text("Cerrar sesión")
            }
        }
    }
}
