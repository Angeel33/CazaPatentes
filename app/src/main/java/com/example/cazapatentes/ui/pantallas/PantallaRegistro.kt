package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cazapatentes.datos.remoto.RepositorioUsuarioRemoto
import com.example.cazapatentes.datos.modelos.UsuarioMin
import kotlinx.coroutines.launch

@Composable
fun PantallaRegistro(
    onRegistradoOk: (usuario: UsuarioMin, token: String) -> Unit = { _, _ -> },
    onVolverLogin: () -> Unit = {}
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.padding(16.dp)) {
        Text("Crear cuenta", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        fun opt(s: String) = s.takeIf { it.isNotBlank() }

        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(pass, { pass = it }, label = { Text("Contraseña") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(direccion, { direccion = it }, label = { Text("Dirección (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        if (errorMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                errorMsg = null
                if (nombre.isBlank() || correo.isBlank() || pass.isBlank()) {
                    errorMsg = "Completa nombre, correo y contraseña"
                    return@Button
                }
                cargando = true
                scope.launch {
                    val r = RepositorioUsuarioRemoto.registrar(
                        nombre.trim(), correo.trim(), pass,
                        telefono = opt(telefono), direccion = opt(direccion)
                    )
                    cargando = false
                    r.onSuccess { resp ->
                        if (resp.ok) {
                            val u = resp.usuario ?: UsuarioMin(0, nombre.trim(), correo.trim())
                            onRegistradoOk(u, resp.token ?: "")
                        } else {
                            errorMsg = resp.mensaje ?: "No se pudo registrar"
                        }
                    }.onFailure { e ->
                        errorMsg = e.message ?: "Error de red"
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (cargando) "Creando..." else "Crear cuenta") }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onVolverLogin, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
