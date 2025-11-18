package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.cazapatentes.datos.modelos.UsuarioMin
import com.example.cazapatentes.datos.remoto.RepositorioUsuarioRemoto
import com.example.cazapatentes.ui.sesion.GestorSesion
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEditarPerfil(
    alVolver: () -> Unit,
    onGuardadoOk: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val gestor = remember { GestorSesion(ctx) }
    val token = remember { gestor.leerToken() }
    val base = remember { gestor.leerUsuario() ?: UsuarioMin(0, "", "", null, null, null) }

    var nombre by remember { mutableStateOf(base.nombre) }
    var correo by remember { mutableStateOf(base.correo) }   // ⬅️ nuevo
    var telefono by remember { mutableStateOf(base.telefono ?: "") }
    var direccion by remember { mutableStateOf(base.direccion ?: "") }

    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = correo, onValueChange = { correo = it },
                label = { Text("Correo") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = telefono, onValueChange = { telefono = it },
                label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = direccion, onValueChange = { direccion = it },
                label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Button(
                onClick = {
                    if (token.isNullOrBlank()) { error = "No hay sesión activa."; return@Button }
                    cargando = true; error = null
                    scope.launch {
                        RepositorioUsuarioRemoto.actualizarPerfil(
                            token = token,
                            nombre = nombre.trim(),
                            correo = correo.trim(),
                            telefono = telefono.trim().ifBlank { null },
                            direccion = direccion.trim().ifBlank { null }
                        ).onSuccess { u ->
                            gestor.guardarUsuario(u)
                            cargando = false
                            onGuardadoOk()
                            alVolver()
                        }.onFailure { e ->
                            cargando = false
                            error = e.message ?: "Error de red"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = nombre.isNotBlank() && correo.isNotBlank() && !cargando
            ) { Text("Guardar cambios") }
        }
    }
}
