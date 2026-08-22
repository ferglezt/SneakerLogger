package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberFileImporter(onFilePicked: (String) -> Unit): FileImporter {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                onFilePicked(stream.readBytes().decodeToString())
            }
        }
    }

    return remember {
        FileImporter(import = { launcher.launch("*/*") })
    }
}
