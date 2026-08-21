package com.fernando.gonzalez.upiicsa.sneakerlogger

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform