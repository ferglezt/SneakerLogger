package com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage

import android.content.Context
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.ImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.randomId
import java.io.File

class AndroidImageStorage(private val context: Context) : ImageStorage {
    override fun saveImage(bytes: ByteArray): String {
        val dir = File(context.filesDir, "sneaker_images").apply { if (!exists()) mkdirs() }
        val file = File(dir, "${randomId()}.jpg")
        file.writeBytes(bytes)
        return file.absolutePath
    }

    override fun readImage(path: String): ByteArray = File(path).readBytes()

    override fun deleteImage(path: String) {
        File(path).delete()
    }
}
