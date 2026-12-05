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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.engine.ExerciseProgressPoint
import io.appfactory.ironrack.domain.model.MuscleVolumeMetric
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.VolumeZone
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.ui.localizedCoachingNote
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
            val finitePoints = points.filter { it.bestEstimated1RmKg.isFinite() }
            val best = finitePoints.maxOfOrNull { unit.fromKg(it.bestEstimated1RmKg) } ?: 0.0
            Text(
                text =
                if (best > 0.0) {
                    stringResource(R.string.analytics_est_1rm, unit.format(best))
                } else {
                    stringResource(R.string.analytics_no_history)
                },
                style = TabularSmallStyle,
                color = accentPrimaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val finitePoints = points.filter { it.bestEstimated1RmKg.isFinite() }
        if (finitePoints.isEmpty()) {
            Text(
                text = stringResource(R.string.analytics_empty_chart, exerciseName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val values = finitePoints.map { unit.fromKg(it.bestEstimated1RmKg).toFloat() }.filter { it.isFinite() }
            val chartCd = stringResource(R.string.analytics_chart_cd, exerciseName, finitePoints.size)
            Canvas(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .semantics {
                        contentDescription = chartCd
                    },
            ) {
                drawProgressSeries(values, lineColor, gridColor, PlateGold)
            }
        }
    }
}

private fun DrawScope.drawProgressSeries(values: List<Float>, lineColor: Color, gridColor: Color, pointColor: Color) {
    val finiteValues = values.filter { it.isFinite() }
    if (finiteValues.isEmpty()) return
    val minVal = (finiteValues.minOrNull() ?: 0f) * 0.9f
    val maxVal = ((finiteValues.maxOrNull() ?: 100f) * 1.05f).coerceAtLeast(minVal + 5f)
    val span = (maxVal - minVal).takeIf { it.isFinite() && it > 0f } ?: 1f
    val padX = 12.dp.toPx()
    val padY = 12.dp.toPx()
    val chartW = size.width - padX * 2f
    val chartH = size.height - padY * 2f

    for (i in 0..2) {
        val y = padY + (chartH * i / 2f)
        drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1f)
    }

    val coords =
        finiteValues.mapIndexed { idx, value ->
            val x =
                if (finiteValues.size == 1) {
                    size.width / 2f
                } else {
                    padX + (chartW * idx / (finiteValues.size - 1).toFloat())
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
                text = stringResource(R.string.analytics_symmetry_title),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.analytics_symmetry_score, report.balanceScore),
                style = TabularSmallStyle,
                color = accentSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = report.localizedCoachingNote(),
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
    val muscleName = stringResource(metric.muscle.displayNameRes)
    val zoneLabel = stringResource(metric.zone.labelRes)
    val rowCd = stringResource(R.string.analytics_symmetry_row_cd, muscleName, metric.weeklySets, zoneLabel)
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = rowCd
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = muscleName,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.32f),
        )
        Canvas(modifier = Modifier.weight(0.46f).height(12.dp)) {
            drawRoundRect(color = trackColor, size = size, cornerRadius = CornerRadius(6f, 6f))
            val clampedWidth = size.width * metric.fillRatio.coerceIn(0f, 1f)
            if (clampedWidth > 0f) {
                val barLeft = if (layoutDirection == LayoutDirection.Rtl) size.width - clampedWidth else 0f
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(barLeft, 0f),
                    size = Size(clampedWidth, size.height),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
        Text(
            text = stringResource(R.string.analytics_symmetry_sets_short, metric.weeklySets),
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.22f),
        )
    }
}
