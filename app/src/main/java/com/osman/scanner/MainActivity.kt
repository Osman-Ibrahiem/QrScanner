package com.osman.scanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.osman.scanner.navigation.Routes
import com.osman.scanner.navigation.routes.homeRoute
import com.osman.scanner.ui.theme.ConfigTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ConfigTheme(
                darkTheme = true
            ) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Routes.Home
                ) {
                    homeRoute(navController)
                }
            }
        }
    }
}