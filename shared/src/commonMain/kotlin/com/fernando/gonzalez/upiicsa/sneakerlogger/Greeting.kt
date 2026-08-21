package com.fernando.gonzalez.upiicsa.sneakerlogger

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return sayHello(platform.name)
    }
}