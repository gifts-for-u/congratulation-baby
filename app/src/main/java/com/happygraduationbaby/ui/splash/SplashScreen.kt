package com.happygraduationbaby.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.systemuicontroller.SystemUiController
import com.happygraduationbaby.ui.theme.Primary
import com.happygraduationbaby.ui.theme.OnPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    systemUiController: SystemUiController
) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        systemUiController.setStatusBarColor(Primary, darkIcons = false)
        systemUiController.setNavigationBarColor(Primary, darkIcons = false)

        alpha.animateTo(1f, animationSpec = tween(durationMillis = 2000))
        delay(400)
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 2000))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Primary)
            .graphicsLayer(alpha = alpha.value),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Happy\nGraduation\nBaby!",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displayMedium,
            color = OnPrimary,
            modifier = Modifier.padding(horizontal = 48.dp)
        )
    }
}
