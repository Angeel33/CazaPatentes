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
fun PantallaInicioSesion(
    onLoginOk: (usuario: UsuarioMin, token: String) -> Unit = { _, _ -> },
    alIrRegistro: () -> Unit = {}
) {
    var correo by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.padding(16.dp)) {
        Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = correo, onValueChange = { correo = it },
            label = { Text("Correo") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = pass, onValueChange = { pass = it },
            label = { Text("Contraseña") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                errorMsg = null
                if (correo.isBlank() || pass.isBlank()) {
                    errorMsg = "Completa correo y contraseña"
                    return@Button
                }
                cargando = true
                scope.launch {
                    val res = RepositorioUsuarioRemoto.login(correo.trim(), pass)
                    cargando = false
                    res.onSuccess { r ->
                        if (r.ok) {
                            val u = r.usuario ?: UsuarioMin(id = 0, nombre = "", correo = correo.trim())
                            val token = r.token ?: ""
                            onLoginOk(u, token)
                        } else {
                            errorMsg = r.mensaje ?: "Credenciales inválidas"
                        }
                    }.onFailure { e ->
                        errorMsg = e.message ?: "Error de red"
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (cargando) "Ingresando..." else "Ingresar") }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = alIrRegistro,
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Crear cuenta") }
    }
}
