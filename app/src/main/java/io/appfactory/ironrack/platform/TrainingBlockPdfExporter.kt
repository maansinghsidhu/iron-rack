package io.appfactory.ironrack.platform

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.catalog.localizedBuiltInRoutineNameRes
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.ui.localizedCoachingNote
import java.io.File
import java.io.FileOutputStream

private class PdfPaints {
    val title = Paint().apply {
        color = Color.rgb(19, 21, 24)
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val sub = Paint().apply {
        color = Color.rgb(75, 85, 99)
        textSize = 12f
    }
    val header = Paint().apply {
        color = Color.rgb(220, 38, 38)
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val body = Paint().apply {
        color = Color.rgb(31, 41, 55)
        textSize = 11f
    }
}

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
    ): Result<File> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "ironrack-training-block-report.pdf")
        val doc = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            val loc = AppLocaleManager.wrapContext(context)
            val paints = PdfPaints()

            var y = drawHeaderAndSummary(page.canvas, loc, paints, sessions, mesocycle, symmetry, unit)
            y = drawMuscleVolumeSection(page.canvas, loc, paints, symmetry, y)
            drawRecentSessionsSection(page.canvas, loc, paints, sessions, unit, y)

            doc.finishPage(page)
            FileOutputStream(outFile).use { stream -> doc.writeTo(stream) }
        } finally {
            doc.close()
        }
        outFile
    }

    @Suppress("LongParameterList")
    private fun drawHeaderAndSummary(
        canvas: Canvas,
        loc: Context,
        paints: PdfPaints,
        sessions: List<WorkoutSession>,
        mesocycle: MesocyclePlan?,
        symmetry: SymmetryReport,
        unit: WeightUnit,
    ): Float {
        val unitLabel = loc.getString(unit.shortLabelRes)
        var y = 48f
        canvas.drawText(loc.getString(R.string.pdf_report_title), 36f, y, paints.title)
        y += 22f
        canvas.drawText(resolveBlockSubtitle(loc, mesocycle), 36f, y, paints.sub)
        y += 28f

        val totalTonnage = unit.fromKg(sessions.sumOf { it.totalTonnageKg }).toLong()
        val totalPrs = sessions.sumOf { it.prCount }
        canvas.drawText(loc.getString(R.string.pdf_summary_header), 36f, y, paints.header)
        y += 18f
        canvas.drawText(
            loc.getString(R.string.pdf_summary_line, sessions.size, totalTonnage, unitLabel, totalPrs),
            36f,
            y,
            paints.body,
        )
        y += 16f
        canvas.drawText(
            loc.getString(R.string.pdf_symmetry_line, symmetry.balanceScore, symmetry.pushSets, symmetry.pullSets),
            36f,
            y,
            paints.body,
        )
        y += 16f
        canvas.drawText(
            loc.getString(R.string.pdf_coach_note, symmetry.localizedCoachingNote(loc)),
            36f,
            y,
            paints.body,
        )
        return y + 28f
    }

    private fun drawMuscleVolumeSection(
        canvas: Canvas,
        loc: Context,
        paints: PdfPaints,
        symmetry: SymmetryReport,
        startY: Float,
    ): Float {
        var y = startY
        canvas.drawText(loc.getString(R.string.pdf_muscle_volume_header), 36f, y, paints.header)
        y += 18f
        for (metric in symmetry.metrics) {
            val rowText = loc.getString(
                R.string.pdf_muscle_volume_row,
                loc.getString(metric.muscle.displayNameRes),
                metric.weeklySets,
                loc.getString(metric.zone.labelRes),
            )
            canvas.drawText(rowText, 44f, y, paints.body)
            y += 15f
        }
        return y + 16f
    }

    @Suppress("LongParameterList")
    private fun drawRecentSessionsSection(
        canvas: Canvas,
        loc: Context,
        paints: PdfPaints,
        sessions: List<WorkoutSession>,
        unit: WeightUnit,
        startY: Float,
    ) {
        val unitLabel = loc.getString(unit.shortLabelRes)
        var y = startY
        canvas.drawText(loc.getString(R.string.pdf_recent_sessions_header), 36f, y, paints.header)
        y += 18f
        for (session in sessions.take(10)) {
            if (y > PAGE_HEIGHT - 50f) break
            val vol = unit.fromKg(session.totalTonnageKg).toLong()
            val line = loc.getString(
                R.string.pdf_session_row,
                resolveSessionTitle(loc, session),
                session.workingSetCount,
                vol,
                unitLabel,
                session.prCount,
            )
            canvas.drawText(line, 44f, y, paints.body)
            y += 15f
        }
    }

    private fun resolveBlockSubtitle(loc: Context, mesocycle: MesocyclePlan?): String = mesocycle?.let {
        val mesoName =
            if (it.id == "meso_default" && it.name == "6-Week Hypertrophy & Strength Block") {
                loc.getString(R.string.mesocycle_default_name)
            } else {
                it.name
            }
        loc.getString(R.string.pdf_block_subtitle, mesoName, it.currentWeek, it.weeksCount)
    } ?: loc.getString(R.string.pdf_open_training_log)

    private fun resolveSessionTitle(loc: Context, session: WorkoutSession): String =
        localizedBuiltInRoutineNameRes(session.routineId)?.let { loc.getString(it) }
            ?: if (session.title == "Freestyle Iron Session") {
                loc.getString(R.string.default_workout_title)
            } else {
                session.title
            }
}
