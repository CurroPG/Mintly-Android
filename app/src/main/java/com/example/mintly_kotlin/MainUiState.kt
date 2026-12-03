package com.example.mintly_kotlin

import com.example.mintly_kotlin.core.navigation.Route

data class MainUiState(
    val isReady: Boolean = false,
    val startDestination: Route = Route.Login
)