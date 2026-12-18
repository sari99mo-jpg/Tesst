package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AstronomicalCalculator
import com.example.ui.MeeqatUiState
import com.example.ui.components.LocationPillChip
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TabularDisplayStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    state: MeeqatUiState,
    onOpenCitySearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val context = LocalContext.current

    var deviceAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        deviceAzimuthDeg = deg
                        sensorAvailable = true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (hasGravity && hasMag && rotationSensor == null) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        deviceAzimuthDeg = deg
                        sensorAvailable = true
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val qiblaBearing = state.qiblaBearingDeg.toFloat()
    val relativeAngle = if (sensorAvailable) (qiblaBearing - deviceAzimuthDeg + 360f) % 360f else qiblaBearing
    val diffToZero = minOf(relativeAngle, 360f - relativeAngle)
    val isAligned = sensorAvailable && diffToZero <= 5f

    val animatedCompassRotation by animateFloatAsState(
        targetValue = if (sensorAvailable) -deviceAzimuthDeg else 0f,
        animationSpec = spring(),
        label = "compassRotation"
    )
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = relativeAngle,
        animationSpec = spring(),
        label = "needleRotation"
    )

    val dirLabel = AstronomicalCalculator.bearingDirectionLabel(state.qiblaBearingDeg, isArabic)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "اتجاه القبلة" else "Qibla Direction"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                LocationPillChip(
                    cityLabel = state.schedule.city.displayLabel(isArabic),
                    onClick = onOpenCitySearch
                )
            }

            // Large Modern Circular Compass
            item {
                MeeqatCard(
                    goldHighlighted = true,
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val radius = size.minDimension / 2f - 10.dp.toPx()
                                val center = Offset(size.width / 2f, size.height / 2f)

                                // Outer compass dial rotating with north
                                rotate(degrees = animatedCompassRotation, pivot = center) {
                                    drawCircle(
                                        color = ElevatedCardSurface,
                                        radius = radius,
                                        center = center
                                    )
                                    drawCircle(
                                        color = if (isAligned) EmeraldAccent else GoldBorder,
                                        radius = radius,
                                        center = center,
                                        style = Stroke(width = 2.5.dp.toPx())
                                    )

                                    // Degree ticks
                                    for (deg in 0 until 360 step 10) {
                                        val isMajor = deg % 30 == 0
                                        val rad = (deg - 90) * PI / 180.0
                                        val outerR = radius - 6.dp.toPx()
                                        val innerR = outerR - if (isMajor) 12.dp.toPx() else 6.dp.toPx()
                                        drawLine(
                                            color = if (deg == 0) GoldPrimary else TextSecondary.copy(alpha = if (isMajor) 0.7f else 0.3f),
                                            start = Offset(
                                                center.x + (cos(rad) * innerR).toFloat(),
                                                center.y + (sin(rad) * innerR).toFloat()
                                            ),
                                            end = Offset(
                                                center.x + (cos(rad) * outerR).toFloat(),
                                                center.y + (sin(rad) * outerR).toFloat()
                                            ),
                                            strokeWidth = if (deg == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }

                                // Qibla Directional Pointer Needle
                                rotate(degrees = animatedNeedleRotation, pivot = center) {
                                    val arrowColor = if (isAligned) EmeraldAccent else GoldPrimary
                                    val pointerPath = Path().apply {
                                        moveTo(center.x, center.y - radius + 24.dp.toPx())
                                        lineTo(center.x - 13.dp.toPx(), center.y - 10.dp.toPx())
                                        lineTo(center.x, center.y - 22.dp.toPx())
                                        lineTo(center.x + 13.dp.toPx(), center.y - 10.dp.toPx())
                                        close()
                                    }
                                    drawPath(pointerPath, color = arrowColor)
                                    drawLine(
                                        color = arrowColor.copy(alpha = 0.45f),
                                        start = center,
                                        end = Offset(center.x, center.y + radius * 0.45f),
                                        strokeWidth = 3.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // Center Kaaba Badge
                            Surface(
                                shape = CircleShape,
                                color = CardSurface,
                                border = BorderStroke(2.dp, if (isAligned) EmeraldAccent else GoldPrimary)
                            ) {
                                Box(
                                    modifier = Modifier.size(54.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mosque,
                                        contentDescription = "القبلة",
                                        tint = if (isAligned) EmeraldAccent else GoldPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        // Degree & Bearing Status
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.qiblaBearingDeg.roundToInt()}° $dirLabel",
                                style = TabularDisplayStyle.copy(fontSize = 30.sp),
                                color = if (isAligned) EmeraldAccent else GoldPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isAligned) EmeraldSoft else GoldSoftTint,
                                border = BorderStroke(1.dp, if (isAligned) EmeraldAccent.copy(alpha = 0.4f) else GoldBorder)
                            ) {
                                Text(
                                    text = when {
                                        isAligned -> "أنت متجه الآن نحو القبلة تماماً"
                                        sensorAvailable -> "حرّك الهاتف حتى يتطابق المؤشر الذهبي"
                                        else -> "المستشعر غير متاح — عرض الزاوية الفلكية المحسوبة"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAligned) EmeraldAccent else GoldPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "المسافة إلى الكعبة المشرفة: ${state.distanceToKaabaKm} كم",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Calibration & Magnetic Interference Tips
            item {
                MeeqatCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CompassCalibration,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "نصائح دقة البوصلة والمعايرة",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "• حرّك الهاتف على شكل رقم (8) في الهواء لمعايرة المستشعر المغناطيسي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.Sensors,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ابتعد عن الأجسام المعدنية والمغناطيسات القوية أو حافظات الهاتف المغناطيسية أثناء القياس.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
