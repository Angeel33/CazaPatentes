@file:OptIn(androidx.camera.core.ExperimentalGetImage::class)

package com.example.cazapatentes.ui.pantallas

import android.Manifest
import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.view.Surface
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PantallaEscaneo(
    alVolver: () -> Unit = {},
    alConfirmar: (patente: String, fotoUri: String?) -> Unit = { _, _ -> }
) {
    val ctx = LocalContext.current
    val permisoCamara = rememberPermissionState(Manifest.permission.CAMERA)
    var tienePermiso by remember { mutableStateOf(permisoCamara.status.isGranted) }
    LaunchedEffect(permisoCamara.status) { tienePermiso = permisoCamara.status.isGranted }

    var patente by remember { mutableStateOf("") }
    var escaneando by remember { mutableStateOf(true) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setTargetRotation(Surface.ROTATION_0)
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    fun tomarFoto(onReady: (Uri?) -> Unit) {
        val name = "reporte_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.jpg"
        val cv = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        }
        val output = ImageCapture.OutputFileOptions.Builder(
            ctx.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            cv
        ).build()
        imageCapture.takePicture(
            output,
            ContextCompat.getMainExecutor(ctx),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("Escaneo", "Err foto: ${exc.message}", exc)
                    onReady(null)
                }
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    onReady(outputFileResults.savedUri)
                }
            }
        )
    }

    val patenteValida = remember(patente) { normalizarPatente(patente) != null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear patente") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (tienePermiso) {
                VistaPreviaCamaraConOCR(
                    activo = escaneando,
                    imageCapture = imageCapture,
                    onPatenteDetectada = { posible ->
                        if (posible.isNotEmpty() && posible != patente) patente = posible
                    }
                )
            } else {
                Text("Para usar el escáner, necesitamos acceso a la cámara.")
                Button(onClick = { permisoCamara.launchPermissionRequest() }) {
                    Text("Conceder permiso de cámara")
                }
            }

            OutlinedTextField(
                value = patente,
                onValueChange = { patente = it.uppercase() },
                label = { Text("Patente (AA-BB-11)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { escaneando = !escaneando },
                    modifier = Modifier.weight(1f),
                    enabled = tienePermiso
                ) { Text(if (escaneando) "Pausar escaneo" else "Reanudar escaneo") }

                OutlinedButton(
                    onClick = { patente = "" },
                    modifier = Modifier.weight(1f)
                ) { Text("Reintentar") }
            }

            Button(
                onClick = {
                    val normal = normalizarPatente(patente) ?: patente
                    tomarFoto { uri -> alConfirmar(normal, uri?.toString()) }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = patenteValida
            ) { Text("Confirmar patente") }
        }
    }
}

@Composable
private fun VistaPreviaCamaraConOCR(
    activo: Boolean,
    imageCapture: ImageCapture,
    onPatenteDetectada: (String) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val analisisExecutor = remember { Executors.newSingleThreadExecutor() }
    val reconocedor = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    DisposableEffect(Unit) {
        onDispose {
            analisisExecutor.shutdown()
            reconocedor.close()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(analisisExecutor) { imageProxy ->
                    if (!activo) { imageProxy.close(); return@setAnalyzer }
                    @Suppress("UnsafeOptInUsageError")
                    val mediaImage = imageProxy.image ?: run { imageProxy.close(); return@setAnalyzer }

                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    reconocedor.process(inputImage)
                        .addOnSuccessListener { result ->
                            val candidata = extraerPatente(result.text)
                            val normal = candidata?.let { normalizarPatente(it) }
                            if (normal != null) onPatenteDetectada(normal)
                        }
                        .addOnFailureListener { e ->
                            Log.e("Escaneo", "OCR error: ${e.localizedMessage}", e)
                        }
                        .addOnCompleteListener { imageProxy.close() }
                }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture,
                        analysis
                    )
                } catch (e: Exception) {
                    Log.e("Escaneo", "Error al iniciar cámara", e)
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
    )
}

/* -------- Utilidades de patentes -------- */
private fun extraerPatente(texto: String): String? {
    val up = texto.uppercase()

    // 1) Comportamiento: separar por espacios
    val limpio = up.replace("[^A-Z0-9]".toRegex(), " ")
    val m1 = Regex("\\b[A-Z]{4}[0-9]{2}\\b").find(limpio)
        ?: Regex("\\b[A-Z]{2}[0-9]{4}\\b").find(limpio)
    if (m1 != null) return m1.value

    // 2) Segundo intento
    // texto quitando los símbolos (escudo, puntos, etc.)
    val compacto = up.replace("[^A-Z0-9]".toRegex(), "")
    val m2 = Regex("[A-Z]{4}[0-9]{2}").find(compacto)
        ?: Regex("[A-Z]{2}[0-9]{4}").find(compacto)

    return m2?.value
}

private fun normalizarPatente(cadena: String): String? {
    val s = cadena.uppercase().replace("[^A-Z0-9]".toRegex(), "")
    val m = Regex("^[A-Z]{4}[0-9]{2}$").find(s) ?: Regex("^[A-Z]{2}[0-9]{4}$").find(s) ?: return null
    val a = m.value
    return "${a.substring(0, 2)}-${a.substring(2, 4)}-${a.substring(4, 6)}"
}
