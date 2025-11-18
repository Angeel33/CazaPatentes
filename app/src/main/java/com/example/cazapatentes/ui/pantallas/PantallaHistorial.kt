package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cazapatentes.datos.Local.BaseDatosLocal
import com.example.cazapatentes.datos.Local.ReporteLocal
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHistorial(
    alVolver: () -> Unit
) {
    val ctx = LocalContext.current
    val dao = remember { BaseDatosLocal.obtenerInstancia(ctx).reporteDao() }
    var lista by remember { mutableStateOf(emptyList<ReporteLocal>()) }

    LaunchedEffect(Unit) {
        dao.observarTodos().collectLatest { lista = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de reportes") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { pad ->
        if (lista.isEmpty()) {
            Box(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
                Text("No hay reportes aún.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = lista, key = { it.id }) { r ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Patente: ${r.patente}", style = MaterialTheme.typography.titleMedium)
                            Text("Tipo: ${r.tipo}", style = MaterialTheme.typography.bodyMedium)
                            if (!r.notas.isNullOrBlank()) {
                                Text(r.notas!!, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Text("Ubicación: ${r.latitud ?: "-"}, ${r.longitud ?: "-"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
