package com.game.application.ui.components.animations

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BattleStarBallsWithAnimatedBorder(
    radius: Dp = 150.dp,
    dotCoreImage: Painter,
    dotGlowImage: Painter,
    imageSize: Dp = 40.dp,
    durationMillis: Int = 4000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "circleImageRotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    val density = LocalDensity.current
    val radiusPx = with(density) { radius.toPx() }
    val imageSizePx = with(density) { imageSize.toPx() }

    Box(
        modifier = Modifier.size(radius * 2)
    ) {
        val centerOffset = with(density) { radius.toPx() }

        val angleRad = Math.toRadians(angle.toDouble())
        val xOffset = radiusPx * cos(angleRad).toFloat()
        val yOffset = radiusPx * sin(angleRad).toFloat()

        val offset = Offset(
            x = centerOffset + xOffset - imageSizePx / 2,
            y = centerOffset + yOffset - imageSizePx / 2
        )

        Image(
            painter = dotGlowImage,
            contentDescription = null,
            modifier = Modifier
                .absoluteOffset { IntOffset(offset.x.toInt(), offset.y.toInt()) }
                .size(imageSize)
        )

        Image(
            painter = dotCoreImage,
            contentDescription = null,
            modifier = Modifier
                .absoluteOffset { IntOffset(offset.x.toInt(), offset.y.toInt()) }
                .size(imageSize)
        )
    }
}