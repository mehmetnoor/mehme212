package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.OutfitFontFamily
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogAstrolabeClock(
    epochMillis: Long,
    timezoneId: String,
    prayerProgress: Float,
    useArabicNumerals: Boolean,
    is24Hour: Boolean,
    modifier: Modifier = Modifier,
    dialSize: Dp = 228.dp
) {
    val colors = MeeqatTheme.colors
    val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
        timeInMillis = epochMillis
    }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val animatedProgress by animateFloatAsState(
        targetValue = prayerProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "prayer_arc_progress"
    )

    val secondAngle = second * 6f
    val minuteAngle = minute * 6f + second * 0.1f
    val hourAngle = (hour % 12) * 30f + minute * 0.5f

    val digitalTimeText = FormatUtils.formatMinutes(
        hour * 60 + minute,
        is24Hour = is24Hour,
        useArabicDigits = useArabicNumerals,
        includePeriod = !is24Hour
    )

    Box(
        modifier = modifier
            .size(dialSize)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f

            // Ambient radial glow behind the dial
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.gold.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                        colors.teal.copy(alpha = if (colors.isDark) 0.08f else 0.05f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Outer prayer progress track
            val trackRadius = radius * 0.94f
            val trackStroke = radius * 0.032f
            drawCircle(
                color = colors.gold.copy(alpha = 0.16f),
                radius = trackRadius,
                center = center,
                style = Stroke(width = trackStroke)
            )

            // Active prayer progress arc
            val arcInset = radius - trackRadius
            val arcSize = Size(trackRadius * 2f, trackRadius * 2f)
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(colors.teal, colors.gold, colors.goldSoft, colors.teal),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = Offset(arcInset, arcInset),
                size = arcSize,
                style = Stroke(width = trackStroke, cap = StrokeCap.Round)
            )

            // Glowing progress tip marker
            val tipRad = Math.toRadians((-90f + animatedProgress * 360f).toDouble())
            val tipOffset = Offset(
                x = center.x + (trackRadius * cos(tipRad)).toFloat(),
                y = center.y + (trackRadius * sin(tipRad)).toFloat()
            )
            drawCircle(
                color = colors.goldSoft.copy(alpha = 0.35f),
                radius = trackStroke * 1.9f,
                center = tipOffset
            )
            drawCircle(
                color = colors.goldSoft,
                radius = trackStroke * 0.9f,
                center = tipOffset
            )

            // Inner dial face
            val dialRadius = radius * 0.86f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (colors.isDark) {
                        listOf(Color(0xFF14313B), Color(0xFF0A1B22))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF1ECE1))
                    },
                    center = Offset(center.x, center.y - dialRadius * 0.25f),
                    radius = dialRadius * 1.25f
                ),
                radius = dialRadius,
                center = center
            )

            // Fine filigree inner rings (astrolabe motif)
            drawCircle(
                color = colors.gold.copy(alpha = 0.42f),
                radius = dialRadius,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(
                color = colors.gold.copy(alpha = 0.14f),
                radius = dialRadius * 0.72f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = colors.teal.copy(alpha = 0.12f),
                radius = dialRadius * 0.45f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )

            // Faint 8-pointed Islamic star watermark inside dial
            drawSubtleEightPointStar(
                center = center,
                outerR = dialRadius * 0.43f,
                color = colors.gold.copy(alpha = if (colors.isDark) 0.10f else 0.08f)
            )

            // 60 ticks & 12 hour markers
            for (i in 0 until 60) {
                val angle = i * 6.0 * PI / 180.0 - PI / 2.0
                val isHour = i % 5 == 0
                val isCardinal = i % 15 == 0
                val outer = dialRadius * 0.93f
                val inner = when {
                    isCardinal -> dialRadius * 0.78f
                    isHour -> dialRadius * 0.82f
                    else -> dialRadius * 0.885f
                }
                val start = Offset(
                    center.x + (inner * cos(angle)).toFloat(),
                    center.y + (inner * sin(angle)).toFloat()
                )
                val end = Offset(
                    center.x + (outer * cos(angle)).toFloat(),
                    center.y + (outer * sin(angle)).toFloat()
                )
                drawLine(
                    color = when {
                        isCardinal -> colors.gold
                        isHour -> colors.textPrimary.copy(alpha = 0.82f)
                        else -> colors.textSecondary.copy(alpha = 0.30f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = when {
                        isCardinal -> 3.0.dp.toPx()
                        isHour -> 1.8.dp.toPx()
                        else -> 0.9.dp.toPx()
                    },
                    cap = StrokeCap.Round
                )

                // Tiny jewel dot on cardinal points
                if (isCardinal) {
                    val dotR = dialRadius * 0.715f
                    drawCircle(
                        color = colors.gold,
                        radius = 2.4.dp.toPx(),
                        center = Offset(
                            center.x + (dotR * cos(angle)).toFloat(),
                            center.y + (dotR * sin(angle)).toFloat()
                        )
                    )
                }
            }

            // Hour hand (tapered gold sword)
            rotate(degrees = hourAngle, pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y - dialRadius * 0.50f)
                    lineTo(center.x + dialRadius * 0.042f, center.y - dialRadius * 0.12f)
                    lineTo(center.x + dialRadius * 0.022f, center.y + dialRadius * 0.11f)
                    lineTo(center.x - dialRadius * 0.022f, center.y + dialRadius * 0.11f)
                    lineTo(center.x - dialRadius * 0.042f, center.y - dialRadius * 0.12f)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(colors.goldSoft, colors.gold),
                        startY = center.y - dialRadius * 0.50f,
                        endY = center.y + dialRadius * 0.11f
                    )
                )
            }

            // Minute hand (slim luminous parchment/ink sword)
            rotate(degrees = minuteAngle, pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y - dialRadius * 0.71f)
                    lineTo(center.x + dialRadius * 0.028f, center.y - dialRadius * 0.14f)
                    lineTo(center.x + dialRadius * 0.015f, center.y + dialRadius * 0.14f)
                    lineTo(center.x - dialRadius * 0.015f, center.y + dialRadius * 0.14f)
                    lineTo(center.x - dialRadius * 0.028f, center.y - dialRadius * 0.14f)
                    close()
                }
                drawPath(path = path, color = colors.textPrimary)
            }

            // Second hand (luminous teal sweeping needle with ring counterweight)
            rotate(degrees = secondAngle, pivot = center) {
                drawLine(
                    color = colors.teal,
                    start = Offset(center.x, center.y + dialRadius * 0.18f),
                    end = Offset(center.x, center.y - dialRadius * 0.78f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = colors.teal,
                    radius = dialRadius * 0.038f,
                    center = Offset(center.x, center.y + dialRadius * 0.19f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = colors.teal,
                    radius = 2.6.dp.toPx(),
                    center = Offset(center.x, center.y - dialRadius * 0.63f)
                )
            }

            // Center pivot jewel
            drawCircle(
                color = colors.gold,
                radius = 5.6.dp.toPx(),
                center = center
            )
            drawCircle(
                color = if (colors.isDark) Color(0xFF0A1B22) else Color.White,
                radius = 2.3.dp.toPx(),
                center = center
            )
        }

        // Crisp subtle digital readout in lower dial quadrant
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = digitalTimeText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textSecondary.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = dialSize * 0.23f)
            )
        }
    }
}

private fun DrawScope.drawSubtleEightPointStar(
    center: Offset,
    outerR: Float,
    color: Color
) {
    val squareSide = outerR * 1.414f
    val half = squareSide / 2f
    val stroke = Stroke(width = 1.dp.toPx())
    drawRect(
        color = color,
        topLeft = Offset(center.x - half, center.y - half),
        size = Size(squareSide, squareSide),
        style = stroke
    )
    rotate(degrees = 45f, pivot = center) {
        drawRect(
            color = color,
            topLeft = Offset(center.x - half, center.y - half),
            size = Size(squareSide, squareSide),
            style = stroke
        )
    }
}

@Composable
fun DigitalLuxuryClock(
    epochMillis: Long,
    timezoneId: String,
    is24Hour: Boolean,
    useArabicNumerals: Boolean,
    modifier: Modifier = Modifier,
    timeFontSize: TextUnit = 66.sp,
    secondsFontSize: TextUnit = 24.sp
) {
    val colors = MeeqatTheme.colors
    val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
        timeInMillis = epochMillis
    }
    val h24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val displayHour = if (is24Hour) {
        "%02d".format(h24)
    } else {
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        "%02d".format(h12)
    }
    val displayMin = "%02d".format(minute)
    val displaySec = "%02d".format(second)
    val periodAr = if (h24 < 12) "ص" else "م"

    val colonAlpha = if (second % 2 == 0) 1f else 0.42f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = FormatUtils.localizeDigits(displayHour, useArabicNumerals),
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = timeFontSize,
                        letterSpacing = (-2).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = ":",
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraLight,
                        fontSize = timeFontSize * 0.9f
                    ),
                    color = colors.gold.copy(alpha = colonAlpha),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Text(
                    text = FormatUtils.localizeDigits(displayMin, useArabicNumerals),
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = timeFontSize,
                        letterSpacing = (-2).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.size(10.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = FormatUtils.localizeDigits(displaySec, useArabicNumerals),
                        style = TextStyle(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = secondsFontSize,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.teal
                    )
                    if (!is24Hour) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = periodAr,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.gold
                        )
                    }
                }
            }
        }
    }
}
