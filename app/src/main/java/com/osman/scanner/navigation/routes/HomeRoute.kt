package com.osman.scanner.navigation.routes

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.osman.home_ui.HomeScreen
import com.osman.home_ui.HomeViewModel
import com.osman.scanner.navigation.Routes

fun NavGraphBuilder.homeRoute(
    navController: NavController,
) {
    composable<Routes.Home> {
        val viewModel: HomeViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val action by viewModel.action.collectAsStateWithLifecycle(null)

        HomeScreen(
            onEvent = viewModel::sendEvent,
            state = state,
            oneTimeAction = action,
        )
    }
}