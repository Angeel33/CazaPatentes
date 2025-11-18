package com.example.cazapatentes.ui.pantallas

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.cazapatentes.datos.Local.BaseDatosLocal
import com.example.cazapatentes.datos.Local.ReporteLocal
import com.example.cazapatentes.datos.remoto.RepositorioUsuarioRemoto
import com.example.cazapatentes.ui.sesion.GestorSesion
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PantallaReportePatente(
    patenteInicial: String = "",
    fotoUriInicial: String? = null,
    alVolver: () -> Unit,
    alReportadoOk: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val gestor = remember { GestorSesion(ctx) }
    var codigoPatente by remember { mutableStateOf(patenteInicial) }
    var fotoUri by remember { mutableStateOf(fotoUriInicial) }
    var notas by remember { mutableStateOf("") }
    val opcionesTipo = listOf("auto", "moto", "camion")
    var tipo by remember { mutableStateOf(opcionesTipo.first()) }
    var tipoExpandido by remember { mutableStateOf(false) }
    val permisoFine = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    var lat by rememberSaveable { mutableStateOf<Double?>(null) }
    var lon by rememberSaveable { mutableStateOf<Double?>(null) }
    var obteniendo by remember { mutableStateOf(false) }
    var errorUbic by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(permisoFine.status.isGranted) {
        if (permisoFine.status.isGranted && lat == null && lon == null) {
            val loc = obtenerUbicacionActual(ctx)
            lat = loc?.latitude
            lon = loc?.longitude
        }
    }

    val gpsOk = lat != null && lon != null
    val fotoOk = !fotoUri.isNullOrBlank()
    val patenteOk = codigoPatente.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportar patente") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = codigoPatente,
                onValueChange = {},
                label = { Text("Patente") },
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
            if (fotoOk) {
                Image(
                    painter = rememberAsyncImagePainter(model = Uri.parse(fotoUri)),
                    contentDescription = "Evidencia",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    "Evidencia fotográfica obligatoria. Vuelve atrás y toma una foto.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExposedDropdownMenuBox(
                expanded = tipoExpandido,
                onExpandedChange = { tipoExpandido = !tipoExpandido }
            ) {
                OutlinedTextField(
                    value = tipo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tipoExpandido) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = tipoExpandido,
                    onDismissRequest = { tipoExpandido = false }
                ) {
                    opcionesTipo.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                tipo = opcion
                                tipoExpandido = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val textoUbic = when {
                    gpsOk -> "Ubicación: $lat, $lon"
                    obteniendo -> "Obteniendo ubicación…"
                    errorUbic != null -> "Error: $errorUbic"
                    else -> "Ubicación no disponible"
                }
                Text(textoUbic, style = MaterialTheme.typography.bodySmall)

                if (!permisoFine.status.isGranted) {
                    TextButton(onClick = { permisoFine.launchPermissionRequest() }) {
                        Text("Permitir")
                    }
                } else {
                    TextButton(onClick = {
                        scope.launch {
                            obteniendo = true; errorUbic = null
                            val loc = obtenerUbicacionActual(ctx)
                            lat = loc?.latitude
                            lon = loc?.longitude
                            if (loc == null) errorUbic = "No se pudo obtener ubicación"
                            obteniendo = false
                        }
                    }) { Text("Actualizar") }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val reporte = ReporteLocal(
                        patente = codigoPatente,
                        tipo = tipo,
                        notas = notas.ifBlank { null },
                        latitud = lat,
                        longitud = lon,
                        fotoUri = fotoUri
                    )
                    val db = BaseDatosLocal.obtenerInstancia(ctx)
                    val dao = db.reporteDao()
                    val token = gestor.leerToken()

                    scope.launch {
                        try {
                            val patentesPrevias = dao.obtenerPatentesReportadas()
                            val patenteActualNormalizada =
                                codigoPatente.uppercase().replace("[^A-Z0-9]".toRegex(), "")
                            val yaReportada = patentesPrevias.any { p ->
                                p.uppercase().replace("[^A-Z0-9]".toRegex(), "") ==
                                        patenteActualNormalizada
                            }
                            if (yaReportada) {
                                Toast.makeText(
                                    ctx,
                                    "Ya reportaste esta patente.",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@launch
                            }
                            val esDenunciada = verificarPatenteDenunciada(
                                patenteActualNormalizada,
                                ctx
                            )
                            if (esDenunciada) {
                                Toast.makeText(
                                    ctx,
                                    "Patente coincide con la de un auto denunciado como robado",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            dao.insertar(reporte)

                            if (!token.isNullOrBlank() && lat != null && lon != null) {
                                RepositorioUsuarioRemoto.crearReportePatente(
                                    token = token,
                                    codigo = codigoPatente,
                                    tipo = tipo,
                                    notas = reporte.notas,
                                    lat = lat!!,
                                    lon = lon!!,
                                    fotoUrl = fotoUri
                                ).onFailure { e ->
                                    Log.e("PantallaReporte", "Fallo API: ${e.message}", e)
                                }
                            }

                            Toast.makeText(
                                ctx,
                                "Reporte enviado exitosamente.",
                                Toast.LENGTH_LONG
                            ).show()

                            alReportadoOk()
                        } catch (t: Throwable) {
                            Log.e("PantallaReporte", "Error guardando", t)
                        }
                    }
                },
                enabled = patenteOk && fotoOk && gpsOk,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Enviar reporte") }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun obtenerUbicacionActual(context: Context): Location? {
    return try {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
            ?: fused.lastLocation.await()
    } catch (t: Throwable) {
        Log.e("PantallaReporte", "Fallo al obtener ubicación", t)
        null
    }
}

private suspend fun verificarPatenteDenunciada(
    patenteNormalizada: String,
    ctx: Context
): Boolean {
    return try {
        val resultado = RepositorioUsuarioRemoto.obtenerPatentesDenunciadas()

        val listaRemota = resultado.getOrElse { e ->
            Log.e("PantallaReporte", "Error obteniendo patentes denunciadas: ${e.message}", e)
            emptyList()
        }

        Log.d("PantallaReporte", "Patentes denunciadas (remotas): $listaRemota")
        Log.d("PantallaReporte", "Patente actual normalizada: $patenteNormalizada")

        val coincide = listaRemota.any { remota ->
            val rNorm = remota.uppercase().replace("[^A-Z0-9]".toRegex(), "")
            Log.d("PantallaReporte", "Comparando remota=$rNorm con actual=$patenteNormalizada")
            rNorm == patenteNormalizada
        }

        Log.d("PantallaReporte", "Resultado coincide=$coincide")
        coincide
    } catch (t: Throwable) {
        Log.e("PantallaReporte", "Fallo verificarPatenteDenunciada", t)
        false
    }
}




