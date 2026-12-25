package com.anishad.ai

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CameraEyes() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var eyesOpen by remember { mutableStateOf(false) }
    var frontCamera by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        eyesOpen = granted
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(eyesOpen, frontCamera, lifecycleOwner) {
        var provider: ProcessCameraProvider? = null

        if (eyesOpen && hasPermission) {
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                try {
                    provider = future.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val selector = if (frontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    provider?.unbindAll()
                    provider?.bindToLifecycle(
                        lifecycleOwner, selector, preview
                    )
                    cameraError = null
                } catch (e: Exception) {
                    cameraError = e.localizedMessage ?: "Camera unavailable"
                }
            }, ContextCompat.getMainExecutor(context))
        }

        onDispose {
            provider?.unbindAll()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF211B38)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("ALISHA EYES", color = androidx.compose.ui.graphics.Color(0xFFB18CFF))
            Text(
                if (eyesOpen) "Camera preview active" else "Camera is off",
                color = androidx.compose.ui.graphics.Color.White
            )

            if (eyesOpen && hasPermission) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
            }

            cameraError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (eyesOpen) {
                        eyesOpen = false
                    } else if (hasPermission) {
                        eyesOpen = true
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Text(if (eyesOpen) "Stop Eyes" else "Start Eyes")
                }

                OutlinedButton(
                    onClick = { frontCamera = !frontCamera },
                    enabled = eyesOpen
                ) {
                    Text(if (frontCamera) "Use Rear" else "Use Front")
                }
            }

            Text(
                "Camera works only after your permission and while Eyes is active.",
                color = androidx.compose.ui.graphics.Color.LightGray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
