package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.compose.runtime.Composable

class ImagePicker(
    val launchGallery: () -> Unit,
    val launchCamera: () -> Unit,
)

@Composable
expect fun rememberImagePicker(onImagePicked: (ByteArray) -> Unit): ImagePicker
