package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.cazapatentes.ui.sesion.GestorSesion
import com.example.cazapatentes.datos.remoto.RepositorioUsuarioRemoto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDenuncia(
    alVolver: () -> Unit,
    onGuardada: () -> Unit
) {
    val ctx = LocalContext.current
    val gestor = remember { GestorSesion(ctx) }
    val scope = rememberCoroutineScope()

    var patente by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var recompensa by remember { mutableStateOf("") }
    var pdiUrl by remember { mutableStateOf("") }

    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val todoOk = patente.isNotBlank() && marca.isNotBlank() && modelo.isNotBlank() &&
            anio.toIntOrNull() != null && color.isNotBlank() &&
            recompensa.toIntOrNull() != null && pdiUrl.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Denuncia de robo") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)

            OutlinedTextField(patente, { patente = it.uppercase() }, label = { Text("Patente") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(marca, { marca = it }, label = { Text("Marca") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(modelo, { modelo = it }, label = { Text("Modelo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(anio, { anio = it.filter(Char::isDigit).take(4) }, label = { Text("Año") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(color, { color = it }, label = { Text("Color") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(recompensa, { recompensa = it.filter(Char::isDigit) }, label = { Text("Recompensa (CLP)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(pdiUrl, { pdiUrl = it }, label = { Text("URL imagen denuncia PDI") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    scope.launch {
                        cargando = true; error = null
                        val tok = gestor.leerToken().orEmpty()
                        RepositorioUsuarioRemoto.crearDenuncia(
                            token = tok,
                            patente = patente.trim(),
                            marca = marca.trim(),
                            modelo = modelo.trim(),
                            anio = anio.toInt(),
                            color = color.trim(),
                            recompensa = recompensa.toInt(),
                            pdiUrl = pdiUrl.trim()
                        ).onSuccess {
                            onGuardada()
                        }.onFailure { e ->
                            error = e.message ?: "Error al guardar denuncia"
                        }
                        cargando = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = todoOk && !cargando
            ) {
                Text(if (cargando) "Guardando..." else "Guardar denuncia")
            }
        }
    }
}
