package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FormatUtils
import com.example.ui.MeeqatUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MeeqatTheme
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    uiState: MeeqatUiState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = MeeqatTheme.colors
    val prefs = uiState.preferences
    val qibla = uiState.qiblaInfo
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var headingDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationVector == null && (accelerometer == null || magnetometer == null)) {
            hasSensor = false
            return@DisposableEffect onDispose {}
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var hasGravity = false
        var hasGeo = false

        fun updateHeadingFromMatrix() {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val rawDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            // Low-pass smooth circular interpolation
            var delta = rawDeg - headingDeg
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            headingDeg = (headingDeg + delta * 0.18f + 360f) % 360f
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        updateHeadingFromMatrix()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasGeo && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateHeadingFromMatrix()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasGeo = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateHeadingFromMatrix()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val qiblaBearing = qibla.bearingFromNorthDeg.toFloat()
    val relativeDelta = remember(headingDeg, qiblaBearing) {
        var d = qiblaBearing - headingDeg
        while (d > 180f) d -= 360f
        while (d < -180f) d += 360f
        d
    }
    val isAligned = hasSensor && abs(relativeDelta) <= 4f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val accentColor by animateColorAsState(
        targetValue = if (isAligned) colors.aligned else colors.gold,
        animationSpec = tween(300),
        label = "qibla_accent"
    )

    val texturePreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_arabesque_texture)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AsyncImage(
            model = R.drawable.img_arabesque_texture,
            contentDescription = null,
            placeholder = texturePreviewPainter,
            error = texturePreviewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (colors.isDark) 0.24f else 0.06f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = contentPadding.calculateTopPadding() + 12.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.qibla_title),
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = AmiriFontFamily),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = colors.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = prefs.city.nameAr,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
            }

            // Guidance Status Chip
            if (hasSensor) {
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isAligned) Icons.Rounded.CheckCircle else Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = when {
                                isAligned -> stringResource(R.string.qibla_aligned)
                                relativeDelta > 0 -> stringResource(R.string.qibla_turn_right)
                                else -> stringResource(R.string.qibla_turn_left)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                    }
                }
            }

            // Ornate Compass Dial
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f

                    // Outer glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (isAligned) 0.28f else 0.12f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )

                    // Fixed top reference triangle
                    val refPath = Path().apply {
                        moveTo(center.x, center.y - radius * 0.99f)
                        lineTo(center.x - 8.dp.toPx(), center.y - radius * 0.91f)
                        lineTo(center.x + 8.dp.toPx(), center.y - radius * 0.91f)
                        close()
                    }
                    drawPath(refPath, color = accentColor)

                    // Compass face rotated by -heading
                    val compassRotation = if (hasSensor) -headingDeg else 0f
                    rotate(degrees = compassRotation, pivot = center) {
                        val dialR = radius * 0.87f
                        drawCircle(
                            color = if (colors.isDark) Color(0xCC0D232B) else Color(0xF5FFFFFF),
                            radius = dialR,
                            center = center
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.55f),
                            radius = dialR,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = colors.hairline,
                            radius = dialR * 0.68f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Degree ticks
                        for (deg in 0 until 360 step 10) {
                            val rad = (deg - 90) * PI / 180.0
                            val isCardinal = deg % 90 == 0
                            val isMajor = deg % 30 == 0
                            val inner = when {
                                isCardinal -> dialR * 0.78f
                                isMajor -> dialR * 0.83f
                                else -> dialR * 0.88f
                            }
                            val outer = dialR * 0.94f
                            drawLine(
                                color = when {
                                    deg == 0 -> colors.sunsetAccent // North marker
                                    isCardinal -> colors.gold
                                    isMajor -> colors.textPrimary.copy(alpha = 0.7f)
                                    else -> colors.textSecondary.copy(alpha = 0.25f)
                                },
                                start = Offset(
                                    center.x + (inner * cos(rad)).toFloat(),
                                    center.y + (inner * sin(rad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (outer * cos(rad)).toFloat(),
                                    center.y + (outer * sin(rad)).toFloat()
                                ),
                                strokeWidth = if (isCardinal) 3.dp.toPx() else 1.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Qibla Kaaba needle
                        rotate(degrees = qiblaBearing, pivot = center) {
                            val needlePath = Path().apply {
                                moveTo(center.x, center.y - dialR * 0.78f)
                                lineTo(center.x + 12.dp.toPx(), center.y - dialR * 0.12f)
                                lineTo(center.x, center.y - dialR * 0.22f)
                                lineTo(center.x - 12.dp.toPx(), center.y - dialR * 0.12f)
                                close()
                            }
                            drawPath(needlePath, color = accentColor)

                            // Kaaba square symbol near needle tip
                            val kSize = 18.dp.toPx()
                            drawRect(
                                color = if (colors.isDark) Color(0xFF0A1418) else Color(0xFF162426),
                                topLeft = Offset(center.x - kSize / 2f, center.y - dialR * 0.56f),
                                size = androidx.compose.ui.geometry.Size(kSize, kSize)
                            )
                            drawLine(
                                color = accentColor,
                                start = Offset(center.x - kSize / 2f, center.y - dialR * 0.56f + kSize * 0.28f),
                                end = Offset(center.x + kSize / 2f, center.y - dialR * 0.56f + kSize * 0.28f),
                                strokeWidth = 2.5.dp.toPx()
                            )

                            // Tail
                            drawLine(
                                color = colors.textSecondary.copy(alpha = 0.45f),
                                start = Offset(center.x, center.y + 8.dp.toPx()),
                                end = Offset(center.x, center.y + dialR * 0.56f),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Center pivot
                    drawCircle(color = accentColor, radius = 8.dp.toPx(), center = center)
                    drawCircle(
                        color = if (colors.isDark) Color(0xFF0B1C23) else Color.White,
                        radius = 3.5.dp.toPx(),
                        center = center
                    )
                }

                // North label hint
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(64.dp))
                    Text(
                        text = FormatUtils.localizeDigits(
                            "${qibla.bearingFromNorthDeg.roundToInt()}°",
                            prefs.useArabicNumerals
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor
                    )
                }
            }

            // Metrics cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = colors.cardGlass,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.qibla_angle_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.localizeDigits(
                                "${qibla.bearingFromNorthDeg.roundToInt()}°",
                                prefs.useArabicNumerals
                            ),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontSize = 26.sp
                            ),
                            color = colors.gold
                        )
                    }
                }
                Surface(
                    color = colors.cardGlass,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.qibla_distance_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${
                                FormatUtils.localizeDigits(
                                    qibla.distanceKm.roundToInt().toString(),
                                    prefs.useArabicNumerals
                                )
                            } ${stringResource(R.string.qibla_km_unit)}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontSize = 24.sp
                            ),
                            color = colors.teal
                        )
                    }
                }
            }

            // Calibration or No Sensor note
            Surface(
                color = colors.cardGlass,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.teal,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (hasSensor) {
                            stringResource(R.string.qibla_calibration_hint)
                        } else {
                            stringResource(R.string.qibla_no_sensor_note)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
