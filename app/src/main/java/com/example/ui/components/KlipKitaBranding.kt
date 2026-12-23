package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrandAqua
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandLiveRed
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandVerifiedBlue
import com.example.ui.theme.KlipKitaThemeTokens
import com.example.ui.theme.PhoenixDeepBlue
import com.example.ui.theme.PhoenixGlowCyan
import com.example.ui.theme.PhoenixIce
import com.example.ui.theme.VinylDark
import com.example.ui.theme.VinylRing

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    val bgColor = MaterialTheme.colorScheme.background
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "auroraDrift",
    )

    Box(modifier = modifier.fillMaxSize().background(bgColor)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(extra.auroraTopLeft, Color.Transparent),
                    center = Offset(w * (0.12f + drift * 0.14f), h * 0.12f),
                    radius = w * 0.82f,
                ),
                radius = w * 0.82f,
                center = Offset(w * (0.12f + drift * 0.14f), h * 0.12f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(extra.auroraTopRight, Color.Transparent),
                    center = Offset(w * (0.90f - drift * 0.12f), h * 0.22f),
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = Offset(w * (0.90f - drift * 0.12f), h * 0.22f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(extra.auroraBottom, Color.Transparent),
                    center = Offset(w * 0.50f, h * (0.90f - drift * 0.08f)),
                    radius = w * 0.90f,
                ),
                radius = w * 0.90f,
                center = Offset(w * 0.50f, h * (0.90f - drift * 0.08f)),
            )
        }
        content()
    }
}

@Composable
fun BluePhoenixLogo(
    size: Dp = 38.dp,
    modifier: Modifier = Modifier,
) {
    val desc = stringResource(R.string.cd_app_logo)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0B1120), PhoenixDeepBlue, BrandBlue)
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(BrandCyan, BrandBlue, BrandPink.copy(alpha = 0.6f))),
                shape = RoundedCornerShape(size * 0.28f),
            )
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val sx = this.size.width / 36f
            val sy = this.size.height / 36f
            scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                val phoenixPath = Path().apply {
                    moveTo(18f, 3f)
                    cubicTo(16.5f, 6f, 14f, 7.5f, 14f, 10.5f)
                    cubicTo(14f, 11.9f, 14.8f, 13f, 15.8f, 13.7f)
                    cubicTo(13f, 12.7f, 10f, 9.9f, 7f, 10.5f)
                    cubicTo(8.8f, 12.7f, 9.4f, 14.9f, 9.1f, 16.7f)
                    cubicTo(6.9f, 15.9f, 5.1f, 16.2f, 3.5f, 17.1f)
                    cubicTo(5.8f, 18.5f, 7.3f, 20.6f, 7.7f, 22.7f)
                    cubicTo(9.5f, 22.4f, 11.2f, 23f, 12.5f, 24.2f)
                    cubicTo(11.4f, 26.2f, 10.7f, 28.6f, 11f, 31.5f)
                    cubicTo(13.5f, 29.7f, 15.8f, 27f, 17f, 23.9f)
                    cubicTo(18.2f, 27f, 20.5f, 29.7f, 23f, 31.5f)
                    cubicTo(23.3f, 28.6f, 22.6f, 26.2f, 21.5f, 24.2f)
                    cubicTo(22.8f, 23f, 24.5f, 22.4f, 26.3f, 22.7f)
                    cubicTo(26.7f, 20.6f, 28.2f, 18.5f, 30.5f, 17.1f)
                    cubicTo(28.9f, 16.2f, 27.1f, 15.9f, 24.9f, 16.7f)
                    cubicTo(24.6f, 14.9f, 25.2f, 12.7f, 27f, 10.5f)
                    cubicTo(24f, 9.9f, 21f, 12.7f, 18.2f, 13.7f)
                    cubicTo(19.2f, 13f, 20f, 11.9f, 20f, 10.5f)
                    cubicTo(20f, 7.5f, 19.5f, 6f, 18f, 3f)
                    close()
                }
                drawPath(
                    path = phoenixPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(BrandCyan, BrandBlue, PhoenixDeepBlue),
                        startY = 3f,
                        endY = 32f,
                    ),
                )
                drawPath(
                    path = phoenixPath,
                    color = PhoenixIce,
                    style = Stroke(width = 0.9f, join = StrokeJoin.Round, cap = StrokeCap.Round),
                )
                val corePath = Path().apply {
                    moveTo(18f, 8f)
                    cubicTo(19.1f, 9.8f, 19.6f, 11.5f, 19.2f, 13.1f)
                    cubicTo(18.8f, 14.7f, 18f, 15.6f, 18f, 15.6f)
                    cubicTo(18f, 15.6f, 17.2f, 14.7f, 16.8f, 13.1f)
                    cubicTo(16.4f, 11.5f, 16.9f, 9.8f, 18f, 8f)
                    close()
                }
                drawPath(path = corePath, color = PhoenixIce)
                val arc = Path().apply {
                    moveTo(11f, 15.5f)
                    cubicTo(13.2f, 17.1f, 15.4f, 18f, 18f, 18f)
                    cubicTo(20.6f, 18f, 22.8f, 17.1f, 25f, 15.5f)
                }
                drawPath(
                    path = arc,
                    color = PhoenixGlowCyan,
                    style = Stroke(width = 1.2f, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
fun VerifiedBadge(size: Dp = 15.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(BrandVerifiedBlue),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = "Terverifikasi",
            tint = Color.White,
            modifier = Modifier.size(size * 0.72f),
        )
    }
}

@Composable
fun LivePulseDot(size: Dp = 8.dp) {
    val transition = rememberInfiniteTransition(label = "liveDot")
    val pulse by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse",
    )
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "alpha",
    )
    Box(
        modifier = Modifier
            .size(size)
            .scale(pulse)
            .alpha(alpha)
            .clip(CircleShape)
            .background(Color.White),
    )
}

@Composable
fun LivePillBadge(
    text: String = "LIVE",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.horizontalGradient(listOf(BrandLiveRed, BrandPink)))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        LivePulseDot(size = 6.dp)
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp,
        )
    }
}

@Composable
fun AnimatedEqualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val durations = listOf(560, 820, 480, 740, 620)
    val colors = listOf(Color.White, Color.White.copy(alpha = 0.85f), BrandAqua, Color.White, BrandPink)
    val heights = durations.mapIndexed { idx, dur ->
        transition.animateFloat(
            initialValue = 0.22f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(dur, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bar$idx",
        )
    }

    Row(
        modifier = modifier.height(34.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        heights.forEachIndexed { idx, anim ->
            val fraction = if (isPlaying) anim.value else 0.28f
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(34.dp * fraction)
                    .clip(RoundedCornerShape(50))
                    .background(colors[idx]),
            )
        }
    }
}

@Composable
fun SpinningVinylDisc(
    avatarColors: List<Color>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "vinyl")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "vinylRot",
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .rotate(if (isPlaying) rotation else 0f)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(listOf(VinylDark, VinylRing, VinylDark, VinylRing, VinylDark))
            )
            .border(2.dp, Color.Black.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(avatarColors))
                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
        )
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    content: @Composable () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    Surface(
        modifier = modifier,
        shape = shape,
        color = extra.glassSurface,
        border = BorderStroke(1.dp, extra.glassBorder),
    ) {
        content()
    }
}
