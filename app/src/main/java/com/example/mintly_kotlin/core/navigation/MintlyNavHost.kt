package com.example.mintly_kotlin.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mintly_kotlin.features.camera.CameraScreen
import com.example.mintly_kotlin.features.cart.CartScreen
import com.example.mintly_kotlin.features.collection.CollectionScreen
import com.example.mintly_kotlin.features.game.GameScreen
import com.example.mintly_kotlin.features.home.HomeScreen
import com.example.mintly_kotlin.features.register.RegisterScreen
import com.example.mintly_kotlin.features.shop.ShopScreen
import com.example.mintly_kotlin.features.login.LoginScreen

@Composable
fun MintlyNavHost(
    startDestination: Route,
    controller: NavHostController = rememberNavController()
    ) {
    NavHost(navController = controller, startDestination = startDestination) {
        composable<Route.Home> {
            HomeScreen(
                toCardCollection = { controller.navigate(Route.CardCollection) },
                toShop = { controller.navigate(Route.Shop) },
                toCart = { controller.navigate(Route.Cart) },
                toRegister = { controller.navigate(Route.Register) },
                toGame = { controller.navigate(Route.Game) },
                toCamera = { controller.navigate(Route.Camera) }
            )
        }
        composable<Route.CardCollection> {
            CollectionScreen(toHome = { controller.popBackStack() })
        }
        composable<Route.Shop> {
            ShopScreen(
                toHome = { controller.popBackStack() },
                toCart = { controller.navigate(Route.Cart) },
                toGame = { controller.navigate(Route.Game) }
            )
        }
        composable<Route.Cart> {
            CartScreen(toHome = { controller.popBackStack() })
        }
        composable<Route.Login> {
            LoginScreen(
                onLoginSuccess = {
                    controller.navigate(Route.Home) {
                        popUpTo<Route.Login> { inclusive = true }
                    }
                },
                toRegister = { controller.navigate(Route.Register) }
            )
        }
        composable<Route.Register> {
            RegisterScreen(
                toHome = { controller.popBackStack() },
                onRegistered = {
                    controller.navigate(Route.Home) {
                        popUpTo<Route.Login> { inclusive = true }
                    }
                }
            )
        }
        composable<Route.Game> {
            GameScreen(toHome = { controller.popBackStack() })
        }
        composable<Route.Camera> {
            CameraScreen(onBack = { controller.popBackStack() })
        }
    }
}