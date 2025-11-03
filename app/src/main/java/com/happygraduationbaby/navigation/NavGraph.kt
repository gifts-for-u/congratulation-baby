package com.happygraduationbaby.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import com.google.accompanist.navigation.animation.AnimatedNavGraphBuilder
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.systemuicontroller.SystemUiController
import com.happygraduationbaby.data.PhotoItem
import com.happygraduationbaby.ui.congrats.CongratsScreen
import com.happygraduationbaby.ui.filter.FilterScreen
import com.happygraduationbaby.ui.main.MainScreen
import com.happygraduationbaby.ui.splash.SplashScreen

private val TransitionSpec = tween<Int>(durationMillis = 300)

fun AnimatedNavGraphBuilder.splashDestination(
    onSplashCompleted: () -> Unit,
    systemUiController: SystemUiController
) {
    composable(
        route = Splash.route,
        enterTransition = { fadeIn(animationSpec = TransitionSpec) },
        exitTransition = { fadeOut(animationSpec = TransitionSpec) }
    ) {
        SplashScreen(
            onFinished = onSplashCompleted,
            systemUiController = systemUiController
        )
    }
}

fun AnimatedNavGraphBuilder.mainDestination(
    photoItems: List<PhotoItem>,
    onFinish: () -> Unit,
    systemUiController: SystemUiController
) {
    composable(
        route = Main.route,
        enterTransition = { fadeIn(animationSpec = TransitionSpec) },
        exitTransition = { fadeOut(animationSpec = TransitionSpec) }
    ) {
        MainScreen(
            photoItems = photoItems,
            onFinish = onFinish,
            systemUiController = systemUiController
        )
    }
}

fun AnimatedNavGraphBuilder.congratsDestination(
    onNavigateFilter: () -> Unit,
    onRestart: () -> Unit,
    systemUiController: SystemUiController
) {
    composable(
        route = Congrats.route,
        enterTransition = { fadeIn(animationSpec = TransitionSpec) },
        exitTransition = { fadeOut(animationSpec = TransitionSpec) }
    ) {
        CongratsScreen(
            onNavigateFilter = onNavigateFilter,
            onRestart = onRestart,
            systemUiController = systemUiController
        )
    }
}

fun AnimatedNavGraphBuilder.filterDestination(
    systemUiController: SystemUiController,
    onNavigateUp: () -> Unit
) {
    composable(
        route = Filter.route,
        enterTransition = { fadeIn(animationSpec = TransitionSpec) },
        exitTransition = { fadeOut(animationSpec = TransitionSpec) }
    ) {
        FilterScreen(
            onNavigateUp = onNavigateUp,
            systemUiController = systemUiController
        )
    }
}

private fun AnimatedContentTransitionScope<*>.fadeIn(animationSpec: tween<Int>) =
    androidx.compose.animation.fadeIn(animationSpec = animationSpec)

private fun AnimatedContentTransitionScope<*>.fadeOut(animationSpec: tween<Int>) =
    androidx.compose.animation.fadeOut(animationSpec = animationSpec)
