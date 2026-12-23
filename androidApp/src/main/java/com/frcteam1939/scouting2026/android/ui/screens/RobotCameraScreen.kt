package com.frcteam1939.scouting2026.android.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.frcteam1939.scouting2026.activeActivity
import com.frcteam1939.scouting2026.android.utils.cameraFile
import com.frcteam1939.scouting2026.android.utils.importCameraPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// True after a first denial
private fun canAskAgain(): Boolean = activeActivity?.let {
    ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
} ?: false

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

@Composable
fun RobotCameraScreen(team: String, onPhotoSaved: (String) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(hasCameraPermission(context)) }

    BackHandler { onClose() }

    // The permission can also be changed in the device's settings
    LifecycleResumeEffect(Unit) {
        hasPermission = hasCameraPermission(context)
        onPauseOrDispose { }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.safeDrawingPadding().padding(vertical = 8.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Team $team", style = MaterialTheme.typography.headlineLarge)
                OutlinedButton(
                    onClick = onClose,
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (hasPermission) {
                RobotCamera(onPhotoSaved, onClose)
            } else {
                CameraPermissionRequest(onResult = { hasPermission = it })
            }
        }
    }
}

@Composable
private fun CameraPermissionRequest(onResult: (Boolean) -> Unit) {
    val context = LocalContext.current
    var openSettingsIfBlocked by remember { mutableStateOf(false) }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // After two denials Android stops showing the permission question, so the button leads to settings
        if (!granted && openSettingsIfBlocked && !canAskAgain()) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            )
        }
        onResult(granted)
    }

    LaunchedEffect(Unit) { permission.launch(Manifest.permission.CAMERA) }

    Column(
        modifier = Modifier.fillMaxSize().padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Scout-a-lot needs to use the camera to take robot photos.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = {
                openSettingsIfBlocked = !canAskAgain()
                permission.launch(Manifest.permission.CAMERA)
            },
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Allow camera", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun RobotCamera(onPhotoSaved: (String) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    val camera = remember {
        LifecycleCameraController(context).apply { setEnabledUseCases(CameraController.IMAGE_CAPTURE) }
    }

    DisposableEffect(camera, lifecycleOwner) {
        var isClosed = false
        camera.initializationFuture.addListener({
            if (!isClosed) {
                val hasBackCamera = runCatching { camera.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) }.getOrDefault(false)
                if (hasBackCamera) {
                    camera.bindToLifecycle(lifecycleOwner)
                } else {
                    makeText(context, "No camera found", Toast.LENGTH_SHORT).show()
                    onClose()
                }
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            isClosed = true
            camera.unbind()
        }
    }

    fun showError() {
        isSaving = false
        makeText(context, "Couldn't save the photo, please try again", Toast.LENGTH_SHORT).show()
    }

    fun takePhoto() {
        isSaving = true
        camera.takePicture(
            ImageCapture.OutputFileOptions.Builder(cameraFile).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    coroutineScope.launch {
                        val photo = withContext(Dispatchers.IO) { importCameraPhoto() }
                        if (photo != null) {
                            onPhotoSaved(photo)
                            onClose()
                        } else {
                            showError()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) = showError()
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.aspectRatio(3f / 4f)) {
                AndroidView(
                    factory = {
                        PreviewView(it).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            controller = camera
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                // Only the content inside the square is kept
                val fadedColor = MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
                Column {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().background(fadedColor))
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).border(3.dp, Color.White))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().background(fadedColor))
                }
            }
        }
        Text(
            text = "Fit the robot inside the square",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = { takePhoto() },
            modifier = Modifier.size(72.dp),
            enabled = !isSaving,
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = "Take photo",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
