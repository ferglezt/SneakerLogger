package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.compose.runtime.Composable

class FileImporter(
    val import: () -> Unit,
)

@Composable
expect fun rememberFileImporter(onFilePicked: (String) -> Unit): FileImporter
