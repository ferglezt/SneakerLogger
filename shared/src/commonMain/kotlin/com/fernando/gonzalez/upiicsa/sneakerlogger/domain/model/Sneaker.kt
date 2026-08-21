package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model

import kotlinx.datetime.LocalDate

data class Sneaker(
    val id: Long,
    val name: String,
    val imagePath: String?,
    val wearCount: Long,
    val lastWornDate: LocalDate?,
)

data class SneakerDetail(
    val id: Long,
    val name: String,
    val imagePath: String?,
    val wearHistory: List<WearRecord>,
)

data class WearRecord(
    val id: Long,
    val date: LocalDate,
)
