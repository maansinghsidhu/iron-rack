package io.appfactory.ironrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.model.PlateLoadSolution
import io.appfactory.ironrack.domain.model.PlateSpec
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarbellSleeveVisualizer(solution: PlateLoadSolution, modifier: Modifier = Modifier) {
    val shaftColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    val sleeveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val knurlColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)

    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("barbell_sleeve_canvas"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.plates_sleeve_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val summaryText =
                if (solution.perSidePlates.isEmpty()) {
                    stringResource(R.string.plates_empty_bar_summary, solution.unit.format(solution.barWeight))
                } else {
                    stringResource(R.string.plates_per_side_summary, solution.perSidePlates.size)
                }
            Text(
                text = summaryText,
                style = TabularSmallStyle,
                color = accentPrimaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val sleeveCd = stringResource(R.string.plates_sleeve_cd, solution.unit.format(solution.achievedWeight))
        Canvas(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(132.dp)
                .semantics {
                    contentDescription = sleeveCd
                },
        ) {
            drawBarbellBase(shaftColor, sleeveColor, knurlColor)
            drawLoadedPlates(solution, shaftColor)
        }

        if (solution.perSidePlates.isNotEmpty()) {
            val grouped = solution.perSidePlates.groupingBy { it.weight }.eachCount()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                grouped.forEach { (weight, count) ->
                    val spec = solution.perSidePlates.first { it.weight == weight }
                    PlateBadgePill(spec = spec, countPerSide = count)
                }
            }
        }
    }
}

private fun DrawScope.drawBarbellBase(shaftColor: Color, sleeveColor: Color, knurlColor: Color) {
    val midY = size.height / 2f
    val centerX = size.width / 2f
    val shaftHeight = 14.dp.toPx()
    val sleeveHeight = 20.dp.toPx()
    val shoulderHalfSpan = size.width * 0.16f
    val sleeveLength = (size.width / 2f) - shoulderHalfSpan - 8.dp.toPx()

    drawRoundRect(
        color = shaftColor,
        topLeft = Offset(centerX - shoulderHalfSpan, midY - shaftHeight / 2f),
        size = Size(shoulderHalfSpan * 2f, shaftHeight),
        cornerRadius = CornerRadius(4f, 4f),
    )

    val knurlStep = 6.dp.toPx()
    var kx = centerX - shoulderHalfSpan + 8.dp.toPx()
    while (kx < centerX + shoulderHalfSpan - 8.dp.toPx()) {
        drawLine(
            color = knurlColor,
            start = Offset(kx, midY - shaftHeight / 2f + 2f),
            end = Offset(kx, midY + shaftHeight / 2f - 2f),
            strokeWidth = 1.5f,
        )
        kx += knurlStep
    }

    drawRoundRect(
        color = sleeveColor,
        topLeft = Offset(8.dp.toPx(), midY - sleeveHeight / 2f),
        size = Size(sleeveLength, sleeveHeight),
        cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
        color = sleeveColor,
        topLeft = Offset(centerX + shoulderHalfSpan, midY - sleeveHeight / 2f),
        size = Size(sleeveLength, sleeveHeight),
        cornerRadius = CornerRadius(4f, 4f),
    )

    val shoulderW = 8.dp.toPx()
    val shoulderH = 36.dp.toPx()
    drawRoundRect(
        color = shaftColor,
        topLeft = Offset(centerX - shoulderHalfSpan - shoulderW, midY - shoulderH / 2f),
        size = Size(shoulderW, shoulderH),
        cornerRadius = CornerRadius(3f, 3f),
    )
    drawRoundRect(
        color = shaftColor,
        topLeft = Offset(centerX + shoulderHalfSpan, midY - shoulderH / 2f),
        size = Size(shoulderW, shoulderH),
        cornerRadius = CornerRadius(3f, 3f),
    )
}

private fun DrawScope.drawLoadedPlates(solution: PlateLoadSolution, shaftColor: Color) {
    val midY = size.height / 2f
    val centerX = size.width / 2f
    val shoulderHalfSpan = size.width * 0.16f
    val sleeveLength = (size.width / 2f) - shoulderHalfSpan - 8.dp.toPx()
    val shoulderW = 8.dp.toPx()
    val maxPlateH = size.height * 0.88f
    val plates = solution.perSidePlates
    val gap = 2.dp.toPx()
    val usableSleeve = (sleeveLength - 22.dp.toPx()).coerceAtLeast(24.dp.toPx())
    val totalThicknessUnits = plates.sumOf { it.thicknessRatio.toDouble() }.toFloat().coerceAtLeast(1f)
    val totalGap = gap * (plates.size - 1).coerceAtLeast(0)
    val unitSlotW =
        if (plates.isEmpty()) {
            14.dp.toPx()
        } else {
            ((usableSleeve - totalGap) / totalThicknessUnits).coerceIn(4.dp.toPx(), 16.dp.toPx())
        }
    var rightCursor = centerX + shoulderHalfSpan + shoulderW + 3.dp.toPx()
    var leftCursor = centerX - shoulderHalfSpan - shoulderW - 3.dp.toPx()

    for (plate in plates) {
        val pW = (unitSlotW * plate.thicknessRatio).coerceIn(4.dp.toPx(), 18.dp.toPx())
        val pH = (maxPlateH * plate.heightRatio).coerceIn(34.dp.toPx(), maxPlateH)
        val fill = Color(plate.colorHex)
        val topY = midY - pH / 2f
        drawPlateRect(rightCursor, topY, pW, pH, fill)
        drawPlateRect(leftCursor - pW, topY, pW, pH, fill)
        rightCursor += pW + gap
        leftCursor -= (pW + gap)
    }

    if (solution.collarsTotal > 0.0 || plates.isNotEmpty()) {
        val collarW = 8.dp.toPx()
        val collarH = 30.dp.toPx()
        val collarColor = if (solution.collarsTotal > 0.0) PlateGold else shaftColor
        drawRoundRect(
            color = collarColor,
            topLeft = Offset(rightCursor + 2f, midY - collarH / 2f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(3f, 3f),
        )
        drawRoundRect(
            color = collarColor,
            topLeft = Offset(leftCursor - collarW - 2f, midY - collarH / 2f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(3f, 3f),
        )
    }
}

private fun DrawScope.drawPlateRect(x: Float, y: Float, w: Float, h: Float, fill: Color) {
    drawRoundRect(fill, Offset(x, y), Size(w, h), CornerRadius(4f, 4f))
    drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(x, y), Size(w, h), CornerRadius(4f, 4f), style = Stroke(1.5f))
}

@Composable
private fun PlateBadgePill(spec: PlateSpec, countPerSide: Int) {
    val bg = Color(spec.colorHex)
    val isLight = spec.colorHex == 0xFFE5E7EB || spec.colorHex == 0xFFEAB308 || spec.colorHex == 0xFF9CA3AF
    val textColor = if (isLight) Color(0xFF131518) else Color.White
    val unitText = stringResource(spec.unit.shortLabelRes)
    val label =
        if (spec.weight % 1.0 == 0.0) {
            "$countPerSide×${spec.weight.toInt()}$unitText"
        } else {
            "$countPerSide×${spec.weight}$unitText"
        }

    Box(
        modifier =
        Modifier
            .background(bg, RoundedCornerShape(6.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = TabularSmallStyle,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
