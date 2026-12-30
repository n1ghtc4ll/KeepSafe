package com.example.cardioproject.workout.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardioproject.core.ui.theme.HeartRateCurveRed
import com.example.cardioproject.core.ui.theme.Zone1Blue
import com.example.cardioproject.core.ui.theme.Zone2Green
import com.example.cardioproject.core.ui.theme.Zone3Yellow
import com.example.cardioproject.core.ui.theme.Zone4Orange
import com.example.cardioproject.core.ui.theme.Zone5Red
import com.example.cardioproject.settings.domain.model.HeartRateZone

import com.example.cardioproject.workout.domain.model.TabataPhaseStart


internal fun TabataPhaseStart.boundaryFraction(sampleCount: Int): Float =
    ((sampleIndex - 0.5f) / (sampleCount - 1).coerceAtLeast(1)).coerceIn(0f, 1f)

data class HeartRateChartSeries(
    val readings: List<Int>,
    val color: Color,
    val dashed: Boolean = false
) {
    fun linePathEffect(dashLength: Float, gapLength: Float): PathEffect? =
        if (dashed) PathEffect.dashPathEffect(floatArrayOf(dashLength, gapLength)) else null
}

@Composable
fun HeartRateChartWithZones(
    heartRateHistory: List<Int>,
    zones: List<HeartRateZone>,
    modifier: Modifier = Modifier,
    phases: List<TabataPhaseStart> = emptyList()
) {
    HeartRateChartWithZones(
        series = listOf(HeartRateChartSeries(heartRateHistory, HeartRateCurveRed)),
        zones = zones,
        modifier = modifier,
        compareBySample = false,
        phases = phases
    )
}

@Composable
fun HeartRateChartWithZones(
    series: List<HeartRateChartSeries>,
    zones: List<HeartRateZone>,
    modifier: Modifier = Modifier,
    compareBySample: Boolean = true,
    phases: List<TabataPhaseStart> = emptyList()
) {
    val zoneMin = zones.minOfOrNull { it.lowerBpm } ?: 40
    val zoneMax = zones.maxOfOrNull { it.upperBpm } ?: 200
    val minBpm = remember(series, zoneMin) {
        val sampleMin = series.mapNotNull { it.readings.minOrNull() }.minOrNull()
        minOf(zoneMin.toFloat(), sampleMin?.let { it - 5f } ?: zoneMin.toFloat())
    }
    val maxBpm = remember(series, zoneMax) {
        val sampleMax = series.mapNotNull { it.readings.maxOrNull() }.maxOrNull()
        maxOf(zoneMax.toFloat(), sampleMax?.let { it + 5f } ?: zoneMax.toFloat())
    }
    val sampleCount = series.maxOfOrNull { it.readings.size } ?: 0
    val lastTick = if (compareBySample) sampleCount - 1 else sampleCount
    val xAxisSpan = lastTick.coerceAtLeast(1)
    val totalRange = (maxBpm - minBpm).coerceAtLeast(1f)

    var scaleX by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }

    val textMeasurer = rememberTextMeasurer()
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = axisColor)
    val phaseLabels = remember(phases, textMeasurer, labelStyle) {
        phases.map { it.phase.phaseName }.distinct().associateWith {
            textMeasurer.measure(it, style = labelStyle, maxLines = 1)
        }
    }
    val primaryColor = MaterialTheme.colorScheme.primary

    val startBpmStep = ((minBpm.toInt() / 20) * 20).coerceAtLeast(0)
    val endBpmStep = (((maxBpm.toInt() + 19) / 20) * 20)
    val bpmSteps = (startBpmStep..endBpmStep step 20).filter { it.toFloat() in minBpm..maxBpm }

    val niceSteps = listOf(1, 2, 5, 10, 15, 30, 60, 120, 180, 300, 600, 1200, 1800, 3600)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        val hasBoundedHeight = constraints.hasBoundedHeight && maxHeight != Dp.Unspecified && maxHeight < 1000.dp

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = if (hasBoundedHeight) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clipToBounds()
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scaleX * zoom).coerceIn(1f, 10f)
                        val canvasWidth = (size.width - 32.dp.toPx()).coerceAtLeast(1f)
                        val contentWidth = canvasWidth * newScale
                        val maxScroll = (contentWidth - canvasWidth).coerceAtLeast(0f)

                        val newOffset = (offsetX + pan.x).coerceIn(-maxScroll, 0f)

                        scaleX = newScale
                        offsetX = newOffset
                    }
                }
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val yAxisMarginLeft = 32.dp.toPx()
                    val xAxisMarginBottom = 22.dp.toPx()
                    val showPhases = phases.isNotEmpty() && sampleCount > 1
                    val labelHeight = if (showPhases) phaseLabels.values.maxOf { it.size.height }.toFloat() else 0f
                    val stripHeight = if (showPhases) 6.dp.toPx() else 0f
                    val topMargin = labelHeight + stripHeight + 10.dp.toPx()

                    val graphWidth = size.width - yAxisMarginLeft
                    val graphHeight = size.height - xAxisMarginBottom - topMargin
                    val heightPerBpm = graphHeight / totalRange

                    if (graphWidth <= 0f || graphHeight <= 0f) return@Canvas
                    val visibleSpan = (xAxisSpan / scaleX).coerceAtLeast(1f)
                    val rawStep = visibleSpan / 5f
                    val stepSec = niceSteps.firstOrNull { it >= rawStep } ?: 3600

                    clipRect(
                        left = yAxisMarginLeft,
                        top = 0f,
                        right = size.width,
                        bottom = topMargin + graphHeight
                    ) {
                        zones.forEach { zone ->
                            val topY = topMargin + graphHeight - ((zone.upperBpm.toFloat() - minBpm) * heightPerBpm)
                            val bottomY = topMargin + graphHeight - ((zone.lowerBpm.toFloat() - minBpm) * heightPerBpm)

                            val zoneColor = when (zone.label) {
                                "Зона 1" -> Zone1Blue.copy(alpha = 0.2f)
                                "Зона 2" -> Zone2Green.copy(alpha = 0.2f)
                                "Зона 3" -> Zone3Yellow.copy(alpha = 0.2f)
                                "Зона 4" -> Zone4Orange.copy(alpha = 0.2f)
                                "Зона 5" -> Zone5Red.copy(alpha = 0.2f)
                                else -> Color(0xFFE57373).copy(alpha = 0.2f)
                            }

                            drawRect(
                                color = zoneColor,
                                topLeft = Offset(yAxisMarginLeft, topY.coerceIn(topMargin, topMargin + graphHeight)),
                                size = Size(graphWidth, (bottomY - topY).coerceAtLeast(1f))
                            )
                        }

                        bpmSteps.forEach { bpm ->
                            val y = topMargin + graphHeight - ((bpm.toFloat() - minBpm) * heightPerBpm)
                            if (y in topMargin..(topMargin + graphHeight)) {
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.35f),
                                    start = Offset(yAxisMarginLeft, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                        }

                        if (sampleCount > 0) {
                            val totalWidth = graphWidth * scaleX
                            var t = 0
                            while (t <= lastTick) {
                                val progress = t.toFloat() / xAxisSpan
                                val x = yAxisMarginLeft + offsetX + progress * totalWidth
                                if (x in (yAxisMarginLeft - 1f)..(size.width + 1f)) {
                                    drawLine(
                                        color = Color.LightGray.copy(alpha = 0.3f),
                                        start = Offset(x, topMargin),
                                        end = Offset(x, topMargin + graphHeight),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                                t += stepSec
                            }
                        }

                        if (showPhases) {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))
                            var left = yAxisMarginLeft
                            phases.forEachIndexed { index, phase ->
                                val next = phases.getOrNull(index + 1)
                                val right = if (next == null) size.width else {
                                    yAxisMarginLeft + offsetX + next.boundaryFraction(sampleCount) * graphWidth * scaleX
                                }
                                val visibleRight = minOf(right, size.width)
                                val width = visibleRight - left
                                if (width > 0f) {
                                    drawRect(
                                        color = Color(phase.colorHex),
                                        topLeft = Offset(left, topMargin - stripHeight),
                                        size = Size(width, stripHeight)
                                    )
                                    val label = phaseLabels.getValue(phase.phase.phaseName)
                                    if (label.size.width + 8.dp.toPx() <= width) {
                                        drawText(label, topLeft = Offset(left + (width - label.size.width) / 2, 0f))
                                    }
                                }
                                if (next != null && right in yAxisMarginLeft..size.width) {
                                    drawLine(
                                        color = axisColor,
                                        start = Offset(right, topMargin),
                                        end = Offset(right, topMargin + graphHeight),
                                        strokeWidth = 1.5.dp.toPx(),
                                        pathEffect = dash
                                    )
                                }
                                left = maxOf(right, yAxisMarginLeft)
                            }
                        }

                        series.forEach { curve ->
                            val span = if (compareBySample) xAxisSpan else (curve.readings.size - 1).coerceAtLeast(1)
                            val widthStep = graphWidth * scaleX / span
                            val path = Path()
                            curve.readings.forEachIndexed { index, bpm ->
                                val x = yAxisMarginLeft + offsetX + index * widthStep
                                val y = topMargin + graphHeight - ((bpm.toFloat() - minBpm) * heightPerBpm)
                                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                if (curve.readings.size == 1) {
                                    drawCircle(curve.color, radius = 3.dp.toPx(), center = Offset(x, y))
                                }
                            }
                            drawPath(
                                path = path,
                                color = curve.color,
                                style = Stroke(
                                    width = 2.5.dp.toPx(),
                                    pathEffect = curve.linePathEffect(8.dp.toPx(), 4.dp.toPx())
                                )
                            )
                        }
                    }

                    drawLine(
                        color = axisColor.copy(alpha = 0.6f),
                        start = Offset(yAxisMarginLeft, topMargin),
                        end = Offset(yAxisMarginLeft, topMargin + graphHeight),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    drawLine(
                        color = axisColor.copy(alpha = 0.6f),
                        start = Offset(yAxisMarginLeft, topMargin + graphHeight),
                        end = Offset(size.width, topMargin + graphHeight),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    bpmSteps.forEach { bpm ->
                        val y = topMargin + graphHeight - ((bpm.toFloat() - minBpm) * heightPerBpm)
                        if (y in (topMargin - 2f)..(topMargin + graphHeight + 2f)) {
                            // Засечка Y
                            drawLine(
                                color = axisColor,
                                start = Offset(yAxisMarginLeft - 4.dp.toPx(), y),
                                end = Offset(yAxisMarginLeft, y),
                                strokeWidth = 1.5.dp.toPx()
                            )

                            val textResult = textMeasurer.measure(
                                text = "$bpm",
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    color = axisColor,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            drawText(
                                textLayoutResult = textResult,
                                topLeft = Offset(
                                    x = yAxisMarginLeft - 6.dp.toPx() - textResult.size.width,
                                    y = y - textResult.size.height / 2f
                                )
                            )
                        }
                    }

                    if (sampleCount > 0) {
                        val totalWidth = graphWidth * scaleX
                        var t = 0
                        while (t <= lastTick) {
                            val progress = t.toFloat() / xAxisSpan
                            val x = yAxisMarginLeft + offsetX + progress * totalWidth

                            if (x in yAxisMarginLeft..(size.width + 1f)) {
                                drawLine(
                                    color = axisColor,
                                    start = Offset(x, topMargin + graphHeight),
                                    end = Offset(x, topMargin + graphHeight + 4.dp.toPx()),
                                    strokeWidth = 1.5.dp.toPx()
                                )

                                val labelText = when {
                                    compareBySample -> "${t + 1}"
                                    stepSec >= 60 -> "${t / 60}м${if (t % 60 != 0) "${t % 60}с" else ""}"
                                    else -> "${t}с"
                                }

                                val textResult = textMeasurer.measure(
                                    text = labelText,
                                    style = TextStyle(fontSize = 10.sp, color = axisColor)
                                )

                                val labelX = (x - textResult.size.width / 2f)
                                    .coerceIn(yAxisMarginLeft, (size.width - textResult.size.width).coerceAtLeast(yAxisMarginLeft))

                                drawText(
                                    textLayoutResult = textResult,
                                    topLeft = Offset(
                                        x = labelX,
                                        y = topMargin + graphHeight + 5.dp.toPx()
                                    )
                                )
                            }
                            t += stepSec
                        }
                    }

                    if (scaleX > 1.01f) {
                        val trackY = topMargin + graphHeight - 2.dp.toPx()
                        val trackWidth = graphWidth
                        val trackHeight = 3.dp.toPx()

                        drawRoundRect(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            topLeft = Offset(yAxisMarginLeft, trackY),
                            size = Size(trackWidth, trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2f)
                        )

                        val thumbWidth = (trackWidth / scaleX).coerceIn(16.dp.toPx().coerceAtMost(trackWidth), trackWidth)
                        val maxScroll = trackWidth * scaleX - trackWidth
                        val scrollRatio = if (maxScroll > 0) (-offsetX / maxScroll) else 0f
                        val thumbLeft = yAxisMarginLeft + (scrollRatio * (trackWidth - thumbWidth)).coerceIn(0f, trackWidth - thumbWidth)

                        drawRoundRect(
                            color = primaryColor.copy(alpha = 0.85f),
                            topLeft = Offset(thumbLeft, trackY),
                            size = Size(thumbWidth, trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2f)
                        )
                    }
                }
            }
        }
    }
}
