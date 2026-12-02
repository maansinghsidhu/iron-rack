package io.appfactory.ironrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.domain.engine.ExerciseProgressPoint
import io.appfactory.ironrack.domain.model.MuscleVolumeMetric
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.VolumeZone
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.ui.theme.PlateCobalt
import io.appfactory.ironrack.ui.theme.PlateCrimsonBright
import io.appfactory.ironrack.ui.theme.PlateEmerald
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor
import io.appfactory.ironrack.ui.theme.accentSecondaryTextColor

@Composable
fun ExerciseProgressChartCard(
    exerciseName: String,
    points: List<ExerciseProgressPoint>,
    unit: WeightUnit,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("exercise_progress_chart"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = exerciseName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            val best = points.maxOfOrNull { unit.fromKg(it.bestEstimated1RmKg) } ?: 0.0
            Text(
                text = if (best > 0.0) "Est 1RM: ${unit.format(best)}" else "No history yet",
                style = TabularSmallStyle,
                color = accentPrimaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (points.isEmpty()) {
            Text(
                text = "Log working sets for $exerciseName to chart estimated 1RM & tonnage progression.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val values = points.map { unit.fromKg(it.bestEstimated1RmKg).toFloat() }
            Canvas(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .semantics {
                        contentDescription =
                            "$exerciseName estimated 1RM progression across ${points.size} sessions"
                    },
            ) {
                drawProgressSeries(values, lineColor, gridColor, PlateGold)
            }
        }
    }
}

private fun DrawScope.drawProgressSeries(values: List<Float>, lineColor: Color, gridColor: Color, pointColor: Color) {
    val minVal = (values.minOrNull() ?: 0f) * 0.9f
    val maxVal = ((values.maxOrNull() ?: 100f) * 1.05f).coerceAtLeast(minVal + 5f)
    val span = maxVal - minVal
    val padX = 12.dp.toPx()
    val padY = 12.dp.toPx()
    val chartW = size.width - padX * 2f
    val chartH = size.height - padY * 2f

    for (i in 0..2) {
        val y = padY + (chartH * i / 2f)
        drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1f)
    }

    val coords =
        values.mapIndexed { idx, value ->
            val x =
                if (values.size == 1) {
                    size.width / 2f
                } else {
                    padX + (chartW * idx / (values.size - 1).toFloat())
                }
            val y = padY + chartH - ((value - minVal) / span) * chartH
            Offset(x, y)
        }

    if (coords.size >= 2) {
        val path =
            Path().apply {
                moveTo(coords.first().x, coords.first().y)
                coords.drop(1).forEach { lineTo(it.x, it.y) }
            }
        drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
    }

    coords.forEach { pt ->
        drawCircle(color = pointColor, radius = 5.dp.toPx(), center = pt)
    }
}

@Composable
fun VolumeSymmetryHeatmapCard(report: SymmetryReport, modifier: Modifier = Modifier) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("volume_symmetry_heatmap"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "WEEKLY MUSCLE SYMMETRY",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Score ${report.balanceScore}/100",
                style = TabularSmallStyle,
                color = accentSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = report.coachingNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        report.metrics.forEach { metric ->
            SymmetryMetricRow(metric = metric, trackColor = trackColor)
        }
    }
}

@Composable
private fun SymmetryMetricRow(metric: MuscleVolumeMetric, trackColor: Color) {
    val barColor =
        when (metric.zone) {
            VolumeZone.BELOW_MEV -> PlateCobalt
            VolumeZone.OPTIMAL -> PlateEmerald
            VolumeZone.HIGH_MRV -> PlateGold
            VolumeZone.OVER_MRV -> PlateCrimsonBright
        }
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription =
                    "${metric.muscle.displayName}: ${metric.weeklySets} weekly sets, ${metric.zone.label}"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = metric.muscle.displayName,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.32f),
        )
        Canvas(modifier = Modifier.weight(0.46f).height(12.dp)) {
            drawRoundRect(color = trackColor, size = size, cornerRadius = CornerRadius(6f, 6f))
            val clampedWidth = size.width * metric.fillRatio.coerceIn(0f, 1f)
            if (clampedWidth > 0f) {
                drawRoundRect(
                    color = barColor,
                    size = Size(clampedWidth, size.height),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
        Text(
            text = "${metric.weeklySets}s",
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.22f),
        )
    }
}
