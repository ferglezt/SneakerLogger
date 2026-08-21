package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object SneakerList : Route

    @Serializable
    data object AddSneaker : Route

    @Serializable
    data class SneakerDetail(val sneakerId: Long) : Route

    @Serializable
    data class AddWear(val sneakerId: Long) : Route
}
