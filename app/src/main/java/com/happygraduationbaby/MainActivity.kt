package com.happygraduationbaby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.happygraduationbaby.data.PhotoRepository
import com.happygraduationbaby.navigation.Destination
import com.happygraduationbaby.navigation.Filter
import com.happygraduationbaby.navigation.Main
import com.happygraduationbaby.navigation.Splash
import com.happygraduationbaby.navigation.congratsDestination
import com.happygraduationbaby.navigation.filterDestination
import com.happygraduationbaby.navigation.mainDestination
import com.happygraduationbaby.navigation.splashDestination
import com.happygraduationbaby.ui.theme.HappyGraduationBabyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HappyGraduationBabyApp()
        }
    }
}

@Composable
fun HappyGraduationBabyApp() {
    HappyGraduationBabyTheme {
        val navController = rememberAnimatedNavController()
        val systemUiController = rememberSystemUiController()

        AnimatedNavHost(
            navController = navController,
            startDestination = Splash.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            splashDestination(
                onSplashCompleted = {
                    navController.navigate(Main.route) {
                        popUpTo(Splash.route) { inclusive = true }
                    }
                },
                systemUiController = systemUiController
            )

            mainDestination(
                photoItems = PhotoRepository.photoItems,
                onFinish = { navController.navigate(Destination.Congrats.route) },
                systemUiController = systemUiController
            )

            congratsDestination(
                onNavigateFilter = { navController.navigate(Filter.route) },
                onRestart = {
                    navController.navigate(Main.route) {
                        popUpTo(0)
                    }
                },
                systemUiController = systemUiController
            )

            filterDestination(
                systemUiController = systemUiController,
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
