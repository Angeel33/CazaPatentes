package com.example.cazapatentes.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TarjetaAutoRobado(
    codigo: String,
    marca: String,
    modelo: String,
    anio: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("Patente: $codigo", style = MaterialTheme.typography.titleMedium)
            Text("Marca: $marca", style = MaterialTheme.typography.bodyMedium)
            Text("Modelo: $modelo", style = MaterialTheme.typography.bodyMedium)
            Text("Año: $anio", style = MaterialTheme.typography.bodyMedium)
            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
