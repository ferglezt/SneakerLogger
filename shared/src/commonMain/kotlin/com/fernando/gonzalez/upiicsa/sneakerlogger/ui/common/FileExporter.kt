package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.compose.runtime.Composable

class FileExporter(
    val export: (fileName: String, content: String) -> Unit,
)

@Composable
expect fun rememberFileExporter(): FileExporter
