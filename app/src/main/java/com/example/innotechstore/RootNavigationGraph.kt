package com.example.innotechstore

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.navigation.graph.authNav
import com.example.innotechstore.ui.navigation.model.Screen
import com.example.innotechstore.ui.screen.main.MainScreen
import com.example.innotechstore.ui.screen.main.MainViewModel
import com.example.innotechstore.ui.screen.splash.SplashScreen
import com.example.innotechstore.ui.screen.registration.welcome.WelcomeScreen
import com.example.innotechstore.ui.theme.InnotechStoreTheme
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.animation.*
import androidx.compose.animation.core.tween


@Composable
fun RootNavigationGraph(
    navController: NavHostController,
    viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = ViewModelFactory.getInstance(
            context = LocalContext.current
        )
    ),
    onDataLoaded: () -> Unit = {}
) {
    val session by viewModel.getSession().observeAsState()

    // 🧭 Semua rute utama aplikasi
    NavHost(
        navController = navController,
        route = Screen.Root.route,
        startDestination = Screen.Splash.route
    ) {
        // Splash → Welcome
        composable(
            route = Screen.Splash.route,
            enterTransition = { fadeIn(animationSpec = tween(600)) },
            exitTransition = { fadeOut(animationSpec = tween(600)) }
        ) {
            SplashScreen(navController = navController)
        }

        // Welcome → Auth (Login/Register)
        composable(
            route = Screen.Welcome.route,
            enterTransition = { fadeIn(animationSpec = tween(600)) },
            exitTransition = { fadeOut(animationSpec = tween(600)) }
        ) {
            WelcomeScreen(navController = navController)
        }

        // Auth navigation (login, register, dsb)
        authNav(navController = navController)

        // Main (halaman utama sesudah login)
        composable(
            route = Screen.MainNav.route,
            enterTransition = {
                fadeIn(animationSpec = tween(400))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(400))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(400))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(400))
            }
        ) {
            MainScreen()
        }
    }
}

    @Preview
@Composable
private fun RootNavigationGraphPreview() {
    InnotechStoreTheme {
        RootNavigationGraph(navController = rememberNavController())
    }
}
