package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.FormatUtils
import com.example.model.WeatherCategory
import com.example.ui.theme.MeeqatTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun weatherIconAndTint(
    category: WeatherCategory,
    isDay: Boolean,
    goldColor: Color,
    tealColor: Color,
    rainColor: Color,
    sunsetColor: Color,
    secondaryText: Color
): Pair<ImageVector, Color> {
    return when (category) {
        WeatherCategory.CLEAR -> {
            if (isDay) Icons.Rounded.WbSunny to goldColor
            else Icons.Rounded.NightsStay to Color(0xFFAAD8FF)
        }
        WeatherCategory.PARTLY_CLOUDY -> {
            if (isDay) Icons.Rounded.WbCloudy to goldColor.copy(alpha = 0.9f)
            else Icons.Rounded.CloudQueue to Color(0xFFB3CFD6)
        }
        WeatherCategory.CLOUDY -> Icons.Rounded.Cloud to secondaryText
        WeatherCategory.FOG -> Icons.Rounded.Grain to secondaryText.copy(alpha = 0.8f)
        WeatherCategory.DRIZZLE -> Icons.Rounded.WaterDrop to tealColor
        WeatherCategory.RAIN -> Icons.Rounded.WaterDrop to rainColor
        WeatherCategory.SNOW -> Icons.Rounded.AcUnit to Color(0xFFB9E6FF)
        WeatherCategory.STORM -> Icons.Rounded.Thunderstorm to sunsetColor
    }
}

@Composable
fun WeatherIconBadge(
    category: WeatherCategory,
    isDay: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp
) {
    val colors = MeeqatTheme.colors
    val (icon, tint) = weatherIconAndTint(
        category = category,
        isDay = isDay,
        goldColor = colors.gold,
        tealColor = colors.teal,
        rainColor = colors.rainAccent,
        sunsetColor = colors.sunsetAccent,
        secondaryText = colors.textSecondary
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun SunTrajectoryArc(
    sunriseMinutes: Int,
    sunsetMinutes: Int,
    currentMinutes: Int,
    is24Hour: Boolean,
    useArabicNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    val totalDay = (sunsetMinutes - sunriseMinutes).coerceAtLeast(1)
    val rawFraction = (currentMinutes - sunriseMinutes).toFloat() / totalDay.toFloat()
    val clampedFraction = rawFraction.coerceIn(0f, 1f)
    val isSunUp = currentMinutes in sunriseMinutes..sunsetMinutes

    Column(modifier = modifier.fillMaxWidth()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
            ) {
                val padH = 26.dp.toPx()
                val arcW = size.width - padH * 2f
                val baseY = size.height - 14.dp.toPx()
                val arcH = (size.height - 32.dp.toPx()).coerceAtMost(arcW / 2f)
                val centerX = size.width / 2f
                val ovalTopLeft = Offset(centerX - arcH, baseY - arcH)
                val ovalSize = Size(arcH * 2f, arcH * 2f)

                // Horizon dashed line
                drawLine(
                    color = colors.hairline,
                    start = Offset(padH * 0.5f, baseY),
                    end = Offset(size.width - padH * 0.5f, baseY),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                // Full inactive arc
                drawArc(
                    color = colors.textSecondary.copy(alpha = 0.22f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = ovalTopLeft,
                    size = ovalSize,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )

                // Active elapsed golden arc
                if (rawFraction > 0f) {
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(colors.sunriseAccent, colors.gold, colors.sunsetAccent),
                            startX = ovalTopLeft.x,
                            endX = ovalTopLeft.x + ovalSize.width
                        ),
                        startAngle = 180f,
                        sweepAngle = 180f * clampedFraction,
                        useCenter = false,
                        topLeft = ovalTopLeft,
                        size = ovalSize,
                        style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Sun orb position
                val angleRad = PI * (1.0 - clampedFraction)
                val sunX = centerX + (arcH * cos(angleRad)).toFloat()
                val sunY = baseY - (arcH * sin(angleRad)).toFloat()

                if (isSunUp) {
                    drawCircle(
                        color = colors.gold.copy(alpha = 0.28f),
                        radius = 14.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = colors.goldSoft,
                        radius = 6.5.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                } else {
                    drawCircle(
                        color = colors.teal.copy(alpha = 0.25f),
                        radius = 10.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = colors.teal,
                        radius = 4.5.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                }

                // Horizon endpoint dots
                drawCircle(
                    color = colors.sunriseAccent,
                    radius = 4.dp.toPx(),
                    center = Offset(ovalTopLeft.x, baseY)
                )
                drawCircle(
                    color = colors.sunsetAccent,
                    radius = 4.dp.toPx(),
                    center = Offset(ovalTopLeft.x + ovalSize.width, baseY)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = null,
                    tint = colors.sunriseAccent,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "الشروق",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = FormatUtils.formatMinutes(sunriseMinutes, is24Hour, useArabicNumerals),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "الغروب",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = FormatUtils.formatMinutes(sunsetMinutes, is24Hour, useArabicNumerals),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = null,
                    tint = colors.sunsetAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
