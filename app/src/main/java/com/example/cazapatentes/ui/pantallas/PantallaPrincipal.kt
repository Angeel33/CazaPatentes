package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cazapatentes.datos.remoto.DenunciaRemota
import com.example.cazapatentes.datos.remoto.RepositorioUsuarioRemoto
import kotlinx.coroutines.launch

@Composable
fun PantallaPrincipal(
    alVerHistorial: () -> Unit = {},
    alVerPerfil: () -> Unit = {},
    alEscanear: () -> Unit = {}
) {
    var denuncias by remember { mutableStateOf<List<DenunciaRemota>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        cargando = true; error = null
        scope.launch {
            RepositorioUsuarioRemoto.listarDenuncias()
                .onSuccess { denuncias = it }
                .onFailure { e -> error = e.message }
            cargando = false
        }
    }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Patentes Robadas Cercanas",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Button(
                    onClick = alEscanear,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) { Text("Escanear patente") }

                if (cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
                if (!cargando && denuncias.isEmpty() && error == null) {
                    Text("Sin denuncias por ahora.")
                }
            }

            items(denuncias) { d ->
                TarjetaAutoRobado(
                    codigo = d.patente,
                    marca = d.marca,
                    modelo = d.modelo,
                    anio = d.anio
                )
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}
