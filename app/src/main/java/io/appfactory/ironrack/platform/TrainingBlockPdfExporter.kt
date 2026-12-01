package io.appfactory.ironrack.platform

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import java.io.File
import java.io.FileOutputStream

/**
 * Pro Printable Training Block Progress PDF Report generator using native Android PdfDocument.
 */
object TrainingBlockPdfExporter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun exportReport(
        context: Context,
        sessions: List<WorkoutSession>,
        mesocycle: MesocyclePlan?,
        symmetry: SymmetryReport,
        unit: WeightUnit,
    ): Result<File> =
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "ironrack-training-block-report.pdf")
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint =
                Paint().apply {
                    color = Color.rgb(19, 21, 24)
                    textSize = 22f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            val subPaint =
                Paint().apply {
                    color = Color.rgb(75, 85, 99)
                    textSize = 12f
                }
            val headerPaint =
                Paint().apply {
                    color = Color.rgb(220, 38, 38)
                    textSize = 14f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            val bodyPaint =
                Paint().apply {
                    color = Color.rgb(31, 41, 55)
                    textSize = 11f
                }

            var y = 48f
            canvas.drawText("IRONRACK — TRAINING BLOCK PROGRESS REPORT", 36f, y, titlePaint)
            y += 22f
            val blockTitle =
                mesocycle?.let { "${it.name} (Week ${it.currentWeek}/${it.weeksCount})" } ?: "Open Training Log"
            canvas.drawText(blockTitle, 36f, y, subPaint)
            y += 28f

            val totalTonnage = unit.fromKg(sessions.sumOf { it.totalTonnageKg }).toLong()
            val totalPrs = sessions.sumOf { it.prCount }
            canvas.drawText("SUMMARY METRICS", 36f, y, headerPaint)
            y += 18f
            val summaryLine =
                "Logged Sessions: ${sessions.size} | Tonnage: $totalTonnage ${unit.shortLabel} | PRs: $totalPrs"
            canvas.drawText(summaryLine, 36f, y, bodyPaint)
            y += 16f
            val symLine =
                "Weekly Symmetry Score: ${symmetry.balanceScore}/100 | " +
                    "Push/Pull: ${symmetry.pushSets}v${symmetry.pullSets}"
            canvas.drawText(symLine, 36f, y, bodyPaint)
            y += 16f
            canvas.drawText("Coach Note: ${symmetry.coachingNote}", 36f, y, bodyPaint)
            y += 28f

            canvas.drawText("WEEKLY MUSCLE VOLUME (SETS)", 36f, y, headerPaint)
            y += 18f
            for (metric in symmetry.metrics) {
                canvas.drawText(
                    "${metric.muscle.displayName}: ${metric.weeklySets} sets (${metric.zone.label})",
                    44f,
                    y,
                    bodyPaint,
                )
                y += 15f
            }

            y += 16f
            canvas.drawText("RECENT WORKOUT SESSIONS", 36f, y, headerPaint)
            y += 18f
            for (session in sessions.take(10)) {
                if (y > PAGE_HEIGHT - 50f) break
                val vol = unit.fromKg(session.totalTonnageKg).toLong()
                val sessionLine =
                    "• ${session.title} — ${session.workingSetCount} sets · $vol ${unit.shortLabel} · " +
                        "${session.prCount} PRs"
                canvas.drawText(sessionLine, 44f, y, bodyPaint)
                y += 15f
            }

            doc.finishPage(page)
            FileOutputStream(outFile).use { stream -> doc.writeTo(stream) }
            doc.close()
            outFile
        }
}
