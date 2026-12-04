package com.example.mintly_kotlin.features.camera

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mintly_kotlin.R
import com.example.mintly_kotlin.core.ui.components.MintlyTopBar

@Composable
fun CameraScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            MintlyTopBar(title = stringResource(R.string.scan_card), onBack = onBack)
        }
    ) { innerPadding ->
        Text("Cámara", modifier = Modifier.padding(innerPadding))
    }
}