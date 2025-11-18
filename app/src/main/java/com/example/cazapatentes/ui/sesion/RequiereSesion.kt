package com.example.cazapatentes.ui.sesion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

@Composable
fun RequiereSesion(
    onHaySesion: @Composable () -> Unit,
    onNoSesion: () -> Unit
) {
    val ctx = LocalContext.current
    val gestor = GestorSesion(ctx)

    if (gestor.sesionIniciada()) {
        onHaySesion()
    } else {
        LaunchedEffect(Unit) {
            onNoSesion()
        }
    }
}
