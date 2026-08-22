package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.UIKit.UIActivityViewController

@Composable
actual fun rememberFileExporter(): FileExporter {
    return remember {
        FileExporter(export = { fileName, content -> exportFile(fileName, content) })
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun exportFile(fileName: String, content: String) {
    val path = NSTemporaryDirectory() + fileName
    val data = content.encodeToByteArray().toNSData()
    NSFileManager.defaultManager.createFileAtPath(path, contents = data, attributes = null)

    val fileUrl = NSURL.fileURLWithPath(path)
    val activityController = UIActivityViewController(
        activityItems = listOf(fileUrl),
        applicationActivities = null,
    )
    topViewController()?.presentViewController(activityController, animated = true, completion = null)
}
