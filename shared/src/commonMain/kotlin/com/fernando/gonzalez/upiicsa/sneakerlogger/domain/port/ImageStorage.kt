package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port

interface ImageStorage {
    fun saveImage(bytes: ByteArray): String
    fun deleteImage(path: String)
}
