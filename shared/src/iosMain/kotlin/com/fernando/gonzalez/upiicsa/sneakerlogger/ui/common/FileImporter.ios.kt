package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toByteArray
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeData
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.darwin.NSObject

private var activeDocumentPickerDelegate: DocumentPickerDelegate? = null

@Composable
actual fun rememberFileImporter(onFilePicked: (String) -> Unit): FileImporter {
    return remember {
        FileImporter(import = { presentDocumentPicker(onFilePicked) })
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun presentDocumentPicker(onFilePicked: (String) -> Unit) {
    val rootViewController = topViewController() ?: return
    val picker = UIDocumentPickerViewController(
        forOpeningContentTypes = listOf(UTTypeJSON, UTTypeData),
        asCopy = true,
    )

    val delegate = DocumentPickerDelegate(
        onPicked = { url ->
            activeDocumentPickerDelegate = null
            val didStartAccess = url.startAccessingSecurityScopedResource()
            val data = url.path?.let { NSFileManager.defaultManager.contentsAtPath(it) }
            if (didStartAccess) url.stopAccessingSecurityScopedResource()
            data?.toByteArray()?.decodeToString()?.let(onFilePicked)
        },
        onCancelled = { activeDocumentPickerDelegate = null },
    )
    activeDocumentPickerDelegate = delegate
    picker.delegate = delegate

    rootViewController.presentViewController(picker, animated = true, completion = null)
}

@OptIn(ExperimentalForeignApi::class)
private class DocumentPickerDelegate(
    val onPicked: (NSURL) -> Unit,
    val onCancelled: () -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {

    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        if (url != null) onPicked(url) else onCancelled()
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onCancelled()
    }
}
