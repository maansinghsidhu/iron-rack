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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.domain.model.PlateLoadSolution
import io.appfactory.ironrack.domain.model.PlateSpec
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle

/**
 * Signature interactive Canvas Barbell Plate-Loading Sleeve Visualizer.
 * Draws a knurled steel barbell shaft, shoulder collar, sleeve, and proportionally scaled
 * competition-calibrated plates for both sleeves.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarbellSleeveVisualizer(
    solution: PlateLoadSolution,
    modifier: Modifier = Modifier,
) {
    val shaftColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    val sleeveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val knurlColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    val borderStroke = MaterialTheme.colorScheme.outline

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                )
                .border(1.dp, borderStroke, RoundedCornerShape(14.dp))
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
                text = "SLEEVE LOAD (PER SIDE)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    if (solution.perSidePlates.isEmpty()) {
                        "Empty Bar (${solution.unit.format(solution.barWeight)})"
                    } else {
                        "${solution.perSidePlates.size} plates / side"
                    },
                style = TabularSmallStyle,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .semantics {
                        contentDescription =
                            "Barbell sleeve visualization loaded to ${solution.unit.format(solution.achievedWeight)}"
                    },
        ) {
            val midY = size.height / 2f
            val centerX = size.width / 2f
            val shaftHeight = 14.dp.toPx()
            val sleeveHeight = 20.dp.toPx()
            val maxPlateHeight = size.height * 0.88f
            val shoulderHalfSpan = size.width * 0.16f

            // Center shaft
            drawRoundRect(
                color = shaftColor,
                topLeft = Offset(centerX - shoulderHalfSpan, midY - shaftHeight / 2f),
                size = Size(shoulderHalfSpan * 2f, shaftHeight),
                cornerRadius = CornerRadius(4f, 4f),
            )

            // Knurling hash marks on center shaft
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

            // Left & Right Sleeves
            val sleeveLength = (size.width / 2f) - shoulderHalfSpan - 8.dp.toPx()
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

            // Inner sleeve shoulders
            val shoulderWidth = 8.dp.toPx()
            val shoulderHeight = 36.dp.toPx()
            drawRoundRect(
                color = shaftColor,
                topLeft = Offset(centerX - shoulderHalfSpan - shoulderWidth, midY - shoulderHeight / 2f),
                size = Size(shoulderWidth, shoulderHeight),
                cornerRadius = CornerRadius(3f, 3f),
            )
            drawRoundRect(
                color = shaftColor,
                topLeft = Offset(centerX + shoulderHalfSpan, midY - shoulderHeight / 2f),
                size = Size(shoulderWidth, shoulderHeight),
                cornerRadius = CornerRadius(3f, 3f),
            )

            // Plates stacked outward from both shoulders
            val plates = solution.perSidePlates
            val baseSlotWidth =
                if (plates.isEmpty()) {
                    14.dp.toPx()
                } else {
                    ((sleeveLength - 22.dp.toPx()) / plates.size.coerceAtLeast(1)).coerceIn(8.dp.toPx(), 18.dp.toPx())
                }
            val gap = 2.dp.toPx()
            var rightCursor = centerX + shoulderHalfSpan + shoulderWidth + 3.dp.toPx()
            var leftCursor = centerX - shoulderHalfSpan - shoulderWidth - 3.dp.toPx()

            for (plate in plates) {
                val pWidth = (baseSlotWidth * plate.thicknessRatio).coerceIn(7.dp.toPx(), 18.dp.toPx())
                val pHeight = (maxPlateHeight * plate.heightRatio).coerceIn(34.dp.toPx(), maxPlateHeight)
                val fillColor = Color(plate.colorHex)
                val topY = midY - pHeight / 2f

                // Right plate
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(rightCursor, topY),
                    size = Size(pWidth, pHeight),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.35f),
                    topLeft = Offset(rightCursor, topY),
                    size = Size(pWidth, pHeight),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 1.5f),
                )

                // Left plate
                val leftX = leftCursor - pWidth
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(leftX, topY),
                    size = Size(pWidth, pHeight),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.35f),
                    topLeft = Offset(leftX, topY),
                    size = Size(pWidth, pHeight),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 1.5f),
                )

                rightCursor += pWidth + gap
                leftCursor -= (pWidth + gap)
            }

            // Competition lock collars when collars enabled or plates present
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

        // Per-side plate breakdown badges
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

@Composable
private fun PlateBadgePill(spec: PlateSpec, countPerSide: Int) {
    val bg = Color(spec.colorHex)
    val isLightPlate = spec.colorHex == 0xFFE5E7EB || spec.colorHex == 0xFFEAB308 || spec.colorHex == 0xFF9CA3AF
    val textColor = if (isLightPlate) Color(0xFF131518) else Color.White
    val label =
        if (spec.weight % 1.0 == 0.0) {
            "${countPerSide}×${spec.weight.toInt()}${spec.unit.shortLabel}"
        } else {
            "${countPerSide}×${spec.weight}${spec.unit.shortLabel}"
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
