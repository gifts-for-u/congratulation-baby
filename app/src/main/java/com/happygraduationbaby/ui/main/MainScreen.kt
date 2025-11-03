package com.happygraduationbaby.ui.main

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.PagerState
import com.google.accompanist.pager.rememberPagerState
import com.google.accompanist.systemuicontroller.SystemUiController
import com.happygraduationbaby.data.PhotoItem
import com.happygraduationbaby.R
import com.happygraduationbaby.ui.theme.InversePrimary
import com.happygraduationbaby.ui.theme.OnSecondary
import com.happygraduationbaby.ui.theme.OnSurface
import com.happygraduationbaby.ui.theme.OnTertiary
import com.happygraduationbaby.ui.theme.PrimaryContainer
import com.happygraduationbaby.ui.theme.Secondary
import com.happygraduationbaby.ui.theme.Surface
import com.happygraduationbaby.ui.theme.Tertiary
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalPagerApi::class)
@Composable
fun MainScreen(
    photoItems: List<PhotoItem>,
    onFinish: () -> Unit,
    systemUiController: SystemUiController
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { photoItems.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        systemUiController.setStatusBarColor(InversePrimary, darkIcons = true)
        systemUiController.setNavigationBarColor(InversePrimary, darkIcons = true)
    }

    Scaffold(
        containerColor = InversePrimary
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(vertical = 32.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Kenangan Kelulusan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    val scale = 1f - 0.12f * pageOffset.absoluteValue.coerceIn(0f, 1f)

                    PhotoCard(
                        item = photoItems[page],
                        modifier = Modifier
                            .graphicsLayerScale(scale)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PagerControls(
                    pagerState = pagerState,
                    onPrevious = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage - 1,
                                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    onNext = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage + 1,
                                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                val isLastPage = pagerState.currentPage == photoItems.lastIndex
                Button(
                    onClick = onFinish,
                    enabled = isLastPage,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Tertiary,
                        contentColor = OnTertiary,
                        disabledContainerColor = Tertiary.copy(alpha = 0.4f),
                        disabledContentColor = OnTertiary.copy(alpha = 0.4f)
                    )
                ) {
                    Text(text = "Finish ✨", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(
    item: PhotoItem,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(shape),
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = shape,
        border = androidx.compose.foundation.BorderStroke(5.dp, PrimaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(shape)
                    .border(width = 5.dp, color = PrimaryContainer, shape = shape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.assetRes),
                    contentDescription = item.caption.ifEmpty { "Foto kelulusan" },
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (item.date.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = item.date,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurface
                )
            }
            if (item.caption.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
private fun PagerControls(
    pagerState: PagerState,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val atStart = pagerState.currentPage == 0
    val atEnd = pagerState.currentPage == pagerState.pageCount - 1

    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledIconButton(
            onClick = onPrevious,
            enabled = !atStart,
            colors = FilledIconButtonDefaults.filledIconButtonColors(
                containerColor = Secondary,
                contentColor = OnSecondary,
                disabledContainerColor = Secondary.copy(alpha = 0.3f),
                disabledContentColor = OnSecondary.copy(alpha = 0.3f)
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = stringResource(id = R.string.content_description_previous)
            )
        }

        FilledIconButton(
            onClick = onNext,
            enabled = !atEnd,
            colors = FilledIconButtonDefaults.filledIconButtonColors(
                containerColor = Secondary,
                contentColor = OnSecondary,
                disabledContainerColor = Secondary.copy(alpha = 0.3f),
                disabledContentColor = OnSecondary.copy(alpha = 0.3f)
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = stringResource(id = R.string.content_description_next)
            )
        }
    }
}

private fun Modifier.graphicsLayerScale(scale: Float): Modifier =
    this.scale(scale)
