package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model

import kotlinx.datetime.LocalDate

data class SneakerImportEntry(
    val name: String,
    val imagePath: String?,
    val wearDates: List<LocalDate>,
)
