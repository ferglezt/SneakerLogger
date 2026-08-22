package com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage

import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.ImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.randomId
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toByteArray
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

class IosImageStorage : ImageStorage {
    @OptIn(ExperimentalForeignApi::class)
    override fun saveImage(bytes: ByteArray): String {
        val fileManager = NSFileManager.defaultManager
        val documentsUrl = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
            .first() as NSURL
        val imagesDir = documentsUrl.URLByAppendingPathComponent("sneaker_images")!!
        if (fileManager.fileExistsAtPath(imagesDir.path!!).not()) {
            fileManager.createDirectoryAtURL(imagesDir, true, null, null)
        }
        val fileUrl = imagesDir.URLByAppendingPathComponent("${randomId()}.jpg")!!
        val filePath = fileUrl.path!!
        fileManager.createFileAtPath(filePath, contents = bytes.toNSData(), attributes = null)
        return filePath
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun readImage(path: String): ByteArray =
        NSFileManager.defaultManager.contentsAtPath(path)?.toByteArray() ?: ByteArray(0)

    @OptIn(ExperimentalForeignApi::class)
    override fun deleteImage(path: String) {
        NSFileManager.defaultManager.removeItemAtPath(path, error = null)
    }
}
