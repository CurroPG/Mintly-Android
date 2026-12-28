package com.example.mintly_kotlin.features.camera

import android.content.Context
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mintly_kotlin.R
import com.example.mintly_kotlin.core.ui.components.MintlyTopBar
import androidx.camera.core.ExperimentalGetImage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import androidx.annotation.OptIn

@Composable
fun CameraScreen(onBack: () -> Unit, onResult: (ScanResult) -> Unit = {}) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            imageCaptureMode = ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
        }
    }

    Scaffold(
        topBar = {
            MintlyTopBar(title = stringResource(R.string.scan_card), onBack = onBack)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        controller = cameraController
                        cameraController.bindToLifecycle(lifecycleOwner)
                    }
                }
            )
            Button(
                onClick = { takePhoto(context, cameraController, onResult) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
            ) {
                Text(stringResource(R.string.take_photo))
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
private fun takePhoto(
    context: Context,
    cameraController: LifecycleCameraController,
    onResult: (ScanResult) -> Unit
) {
    cameraController.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val mediaImage = image.image
                if (mediaImage == null) {
                    Toast.makeText(context, R.string.photo_error, Toast.LENGTH_SHORT).show()
                    image.close()
                    return
                }
                val inputImage = InputImage.fromMediaImage(
                    mediaImage,
                    image.imageInfo.rotationDegrees
                )
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    .process(inputImage)
                    .addOnSuccessListener { text ->
                        val result = CardTextParser.parse(text.text)
                        Toast.makeText(context, result.toString(), Toast.LENGTH_LONG).show()
                        onResult(result)
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, R.string.photo_error, Toast.LENGTH_SHORT).show()
                    }
                    .addOnCompleteListener {
                        image.close()
                    }
            }

            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(context, R.string.photo_error, Toast.LENGTH_SHORT).show()
            }
        }
    )
}