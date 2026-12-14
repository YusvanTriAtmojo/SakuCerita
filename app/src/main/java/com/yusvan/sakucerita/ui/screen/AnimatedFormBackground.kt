package com.yusvan.sakucerita.ui.screen

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedFormBackground(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(
        label = "formBackgroundAnimation"
    )

    val circle1Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "formCircle1"
    )

    val circle2Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "formCircle2"
    )

    val circle3Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "formCircle3"
    )

    Box(
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .offset(
                    x = (-70).dp,
                    y = circle1Offset.dp
                )
                .size(200.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(
                    x = 75.dp,
                    y = circle2Offset.dp
                )
                .size(225.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.17f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(
                    x = 65.dp,
                    y = circle3Offset.dp
                )
                .size(160.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(
                    x = 110.dp,
                    y = (-90).dp
                )
                .size(42.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(
                    x = (-105).dp,
                    y = (-90).dp
                )
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f))
        )
    }
}