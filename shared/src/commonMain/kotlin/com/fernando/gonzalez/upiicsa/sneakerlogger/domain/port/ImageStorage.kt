package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port

interface ImageStorage {
    fun saveImage(bytes: ByteArray): String
    fun readImage(path: String): ByteArray
    fun deleteImage(path: String)
}
