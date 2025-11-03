package com.happygraduationbaby.ui.congrats

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.systemuicontroller.SystemUiController
import com.happygraduationbaby.ui.theme.InversePrimary
import com.happygraduationbaby.ui.theme.OnSurface
import com.happygraduationbaby.ui.theme.OnTertiary
import com.happygraduationbaby.ui.theme.Primary
import com.happygraduationbaby.ui.theme.Secondary
import com.happygraduationbaby.ui.theme.SurfaceVariant
import com.happygraduationbaby.ui.theme.Tertiary
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun CongratsScreen(
    onNavigateFilter: () -> Unit,
    onRestart: () -> Unit,
    systemUiController: SystemUiController
) {
    var showConfetti by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        systemUiController.setStatusBarColor(InversePrimary, darkIcons = false)
        systemUiController.setNavigationBarColor(InversePrimary, darkIcons = false)
        delay(10_000)
        showConfetti = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InversePrimary),
        contentAlignment = Alignment.Center
    ) {
        if (showConfetti) {
            ConfettiOverlay()
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Selamat wisuda, sayang!\nTerima kasih sudah berjuang tanpa henti.\nMari rayakan momen ini dengan senyum terbesar!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = OnSurface
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onNavigateFilter,
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnTertiary)
            ) {
                Text(text = "Coba Filter 🎭", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onRestart,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Secondary),
                border = androidx.compose.foundation.BorderStroke(2.dp, Secondary)
            ) {
                Text(text = "Ulangi Lagi 💕", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun ConfettiOverlay() {
    val particles = remember { createParticles() }
    val transition = rememberInfiniteTransition(label = "confetti")
    val animations = remember(particles) {
        particles.mapIndexed { index, particle ->
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = particle.duration, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                    initialStartOffset = StartOffset(particle.delay)
                ),
                label = "particle-$index"
            )
        }
    }

    val density = LocalDensity.current

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEachIndexed { index, particle ->
            val progress = animations[index].value
            val width = size.width
            val height = size.height
            val xFraction = loopFraction(particle.startX + particle.velocityX * progress)
            val yFraction = loopFraction(particle.startY + particle.velocityY * progress)
            val x = xFraction * width
            val y = yFraction * height
            val sizePx = with(density) { particle.sizeDp.toPx() }
            drawLine(
                color = particle.color,
                start = Offset(x, y),
                end = Offset(x + particle.tilt * sizePx, y + sizePx),
                strokeWidth = sizePx / 2f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun loopFraction(value: Float): Float {
    val mod = value % 1f
    return if (mod < 0f) mod + 1f else mod
}

data class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val velocityX: Float,
    val velocityY: Float,
    val color: Color,
    val sizeDp: Float,
    val duration: Int,
    val delay: Int,
    val tilt: Float
)

private fun createParticles(): List<ConfettiParticle> {
    val colors = listOf(Primary, Tertiary, Secondary, SurfaceVariant)
    val random = Random(0xC0FFEE)
    val emitters = listOf(
        Pair(-1f to -1f, Pair(1f, 1f)),
        Pair(1f to -1f, Pair(-1f, 1f)),
        Pair(-1f to 1f, Pair(1f, -1f)),
        Pair(1f to 1f, Pair(-1f, -1f))
    )

    return emitters.flatMap { (corner, velocity) ->
        List(24) {
            val startX = if (corner.first < 0) 0f else 1f
            val startY = if (corner.second < 0) 0f else 1f
            ConfettiParticle(
                startX = startX,
                startY = startY,
                velocityX = velocity.first * (0.4f + random.nextFloat() * 0.6f),
                velocityY = velocity.second * (0.4f + random.nextFloat() * 0.6f),
                color = colors.random(random),
                sizeDp = 6f + random.nextFloat() * 6f,
                duration = 3500 + random.nextInt(2000),
                delay = random.nextInt(2000),
                tilt = if (velocity.first > 0) 0.5f else -0.5f
            )
        }
    }
}
