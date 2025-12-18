package com.example.innotechstore.ui.screen.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.innotechstore.R
import com.example.innotechstore.ui.navigation.model.Screen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {
    // Animasi state
    var startAnim by remember { mutableStateOf(false) }
    var fadeOut by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = when {
            fadeOut -> 1.1f
            startAnim -> 1f
            else -> 0.8f
        },
        animationSpec = tween(durationMillis = 1200, easing = LinearOutSlowInEasing),
        label = ""
    )

    val alphaLogo by animateFloatAsState(
        targetValue = when {
            fadeOut -> 0f
            startAnim -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 800),
        label = ""
    )

    val alphaText by animateFloatAsState(
        targetValue = when {
            fadeOut -> 0f
            startAnim -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 1000, delayMillis = 600),
        label = ""
    )

    // Jalankan animasi dan transisi
    LaunchedEffect(Unit) {
        startAnim = true
        delay(2000) // tampil dulu 2 detik
        fadeOut = true // animasi keluar
        delay(500) // beri waktu fadeOut selesai

        // Navigasi halus ke WelcomeScreen
        navController.navigate(Screen.Welcome.route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    // UI Splash
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B1B1B)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Logo animasi
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Innotech Logo",
                modifier = Modifier
                    .size(180.dp)
                    .scale(scale)
                    .alpha(alphaLogo)
            )

            Spacer(modifier = Modifier.height(16.dp))


        }
    }
}
