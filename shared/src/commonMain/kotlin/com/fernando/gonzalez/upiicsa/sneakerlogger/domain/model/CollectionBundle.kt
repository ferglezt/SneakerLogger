package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CollectionBundle(
    val version: Int = 1,
    val sneakers: List<ExportedSneaker>,
)

@Serializable
data class ExportedSneaker(
    val name: String,
    val imageBase64: String?,
    val wearDates: List<String>,
)
