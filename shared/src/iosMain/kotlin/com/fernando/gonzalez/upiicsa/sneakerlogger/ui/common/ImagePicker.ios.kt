package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toByteArray
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSData
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject

private var activeImagePickerDelegate: ImagePickerDelegate? = null

@Composable
actual fun rememberImagePicker(onImagePicked: (ByteArray) -> Unit): ImagePicker {
    return remember {

        ImagePicker(
            launchGallery = {
                presentImagePicker(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary,
                    onImagePicked,
                )
            },
            launchCamera = {
                presentImagePicker(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
                    onImagePicked,
                )
            },
        )
    }
}

private fun presentImagePicker(
    sourceType: UIImagePickerControllerSourceType,
    onImagePicked: (ByteArray) -> Unit,
) {
    if (!UIImagePickerController.isSourceTypeAvailable(sourceType)) return
    val rootViewController = topViewController() ?: return

    val picker = UIImagePickerController()
    picker.sourceType = sourceType

    val delegate = ImagePickerDelegate(
        onPicked = { data ->
            rootViewController.dismissViewControllerAnimated(true, completion = null)
            activeImagePickerDelegate = null
            onImagePicked(data)
        },
        onCancelled = {
            rootViewController.dismissViewControllerAnimated(true, completion = null)
            activeImagePickerDelegate = null
        },
    )
    activeImagePickerDelegate = delegate
    picker.delegate = delegate

    rootViewController.presentViewController(picker, animated = true, completion = null)
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}

@OptIn(ExperimentalForeignApi::class)
private class ImagePickerDelegate(
    val onPicked: (ByteArray) -> Unit,
    val onCancelled: () -> Unit,
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        val data: NSData? = image?.let { UIImageJPEGRepresentation(it, 0.9) }
        if (data != null) {
            onPicked(data.toByteArray())
        } else {
            onCancelled()
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        onCancelled()
    }
}
