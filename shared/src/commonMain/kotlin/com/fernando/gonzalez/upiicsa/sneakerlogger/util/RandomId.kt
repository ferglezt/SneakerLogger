package com.fernando.gonzalez.upiicsa.sneakerlogger.util

import kotlin.random.Random

fun randomId(): String = buildString {
    repeat(24) { append(Random.nextInt(0, 16).toString(16)) }
}
