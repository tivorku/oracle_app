package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun OracleAsyncDrawable(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alpha: Float = 1f
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        alpha = alpha,
        modifier = modifier
    )
}

private data class TwinkleStar(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phase: Float,
    val isGold: Boolean
)

@Composable
fun StarfieldBackdrop(
    goldColor: Color,
    mistColor: Color,
    modifier: Modifier = Modifier,
    starCount: Int = 34
) {
    val stars = remember(starCount) {
        val rng = Random(42)
        List(starCount) {
            TwinkleStar(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 0.8f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                isGold = rng.nextFloat() > 0.45f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "starfield")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        stars.forEach { star ->
            val twinkle = 0.16f + 0.34f * ((sin(phase + star.phase) + 1f) * 0.5f)
            val baseColor = if (star.isGold) goldColor else mistColor
            drawCircle(
                color = baseColor.copy(alpha = twinkle),
                radius = star.radiusDp.dp.toPx(),
                center = Offset(size.width * star.xFraction, size.height * star.yFraction)
            )
        }
    }
}

@Composable
fun OrnamentalDivider(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val gap = 10.dp.toPx()
        val diamondRadius = 4.dp.toPx()

        if (cx - gap > 0f) {
            drawLine(
                color = color.copy(alpha = 0.5f),
                start = Offset(0f, cy),
                end = Offset(cx - gap, cy),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = color.copy(alpha = 0.5f),
                start = Offset(cx + gap, cy),
                end = Offset(size.width, cy),
                strokeWidth = 1.dp.toPx()
            )
        }

        val diamond = Path().apply {
            moveTo(cx, cy - diamondRadius)
            lineTo(cx + diamondRadius, cy)
            lineTo(cx, cy + diamondRadius)
            lineTo(cx - diamondRadius, cy)
            close()
        }
        drawPath(diamond, color = color)
    }
}

@Composable
fun EightPointStarGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = minOf(size.width, size.height) / 2f
        val path = Path()
        val points = 8
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) radius else radius * 0.30f
            val angle = Math.toRadians((i * 180.0 / points) - 90.0)
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = color)
    }
}
