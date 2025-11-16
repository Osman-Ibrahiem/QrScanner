package com.osman.scanner.navigation

import kotlinx.serialization.Serializable

sealed interface Routes {

    @Serializable
    data object Home : Routes
}