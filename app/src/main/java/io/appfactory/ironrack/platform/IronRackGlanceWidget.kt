package io.appfactory.ironrack.platform

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.appfactory.ironrack.MainActivity
import io.appfactory.ironrack.R
import io.appfactory.ironrack.data.local.IronRackDatabase
import io.appfactory.ironrack.data.local.toDomain
import io.appfactory.ironrack.data.preferences.IronRackPreferencesRepository
import io.appfactory.ironrack.data.preferences.getSnapshot
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.catalog.nameRes
import io.appfactory.ironrack.domain.engine.ProgressiveOverloadEngine
import java.text.NumberFormat
import java.util.Locale

class IronRackWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = IronRackGlanceWidget()
}

private data class WidgetGymSummary(
    val nextWorkoutName: String,
    val weeklyTonnageLabel: String,
    val sessionsThisWeekLabel: String,
)

/**
 * Jetpack Glance Home Screen Widget: "Next Workout & Weekly Tonnage".
 */
class IronRackGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val locContext = AppLocaleManager.wrapContext(context)
        val summary = loadSummary(locContext)
        provideContent {
            IronRackWidgetContent(context = locContext, summary = summary)
        }
    }

    private suspend fun loadSummary(context: Context): WidgetGymSummary {
        val db = IronRackDatabase.getInstance(context)
        val prefs = IronRackPreferencesRepository(context).getSnapshot()
        val sessionEntities = db.workoutDao().getSessionsSnapshot()
        val setEntities =
            db
                .workoutDao()
                .getAllSetsSnapshot()
                .map { it.toDomain() }
                .groupBy { it.sessionId }
        val sessions = sessionEntities.map { it.toDomain(setEntities[it.id].orEmpty()) }
        val now = System.currentTimeMillis()
        val weeklyKg = ProgressiveOverloadEngine.weeklyTonnageKg(sessions, now)
        val displayTonnage = prefs.weightUnit.fromKg(weeklyKg).toLong()
        val unitLabel = context.getString(prefs.weightUnit.shortLabelRes)
        val formatted =
            "${NumberFormat.getIntegerInstance(Locale.getDefault()).format(displayTonnage)} $unitLabel"

        val lastRoutineId = sessions.firstOrNull()?.routineId
        val routines = StarterPrograms.builtInRoutines
        val lastIdx = routines.indexOfFirst { it.id == lastRoutineId }
        val nextRoutine = routines[(lastIdx + 1) % routines.size]
        val nextName = nextRoutine.nameRes?.let { context.getString(it) } ?: nextRoutine.name
        val weekCount = sessions.count { it.startedAtEpochMs >= now - 7L * 86_400_000L }

        return WidgetGymSummary(
            nextWorkoutName = nextName,
            weeklyTonnageLabel = formatted,
            sessionsThisWeekLabel = context.getString(R.string.widget_sessions_week, weekCount),
        )
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(IronRackGlanceWidget::class.java)
                val widget = IronRackGlanceWidget()
                ids.forEach { glanceId -> widget.update(context, glanceId) }
            }
        }
    }
}

@Composable
private fun IronRackWidgetContent(context: Context, summary: WidgetGymSummary) {
    val bg = ColorProvider(Color(0xFF131518))
    val card = ColorProvider(Color(0xFF1E2229))
    val chalk = ColorProvider(Color(0xFFF2F0EB))
    val muted = ColorProvider(Color(0xFF9CA3AF))
    val crimson = ColorProvider(Color(0xFFDC2626))
    val cobalt = ColorProvider(Color(0xFF2563EB))
    val gold = ColorProvider(Color(0xFFEAB308))

    Column(
        modifier =
        GlanceModifier
            .fillMaxSize()
            .background(bg)
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.brand_name_upper),
                style = TextStyle(color = crimson, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = summary.sessionsThisWeekLabel,
                style = TextStyle(color = gold, fontSize = 10.sp, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Column(
            modifier =
            GlanceModifier
                .fillMaxWidth()
                .background(card)
                .cornerRadius(10.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = summary.weeklyTonnageLabel,
                style = TextStyle(color = chalk, fontSize = 20.sp, fontWeight = FontWeight.Bold),
            )
            Text(
                text = context.getString(R.string.widget_next_workout, summary.nextWorkoutName),
                style = TextStyle(color = muted, fontSize = 12.sp, fontWeight = FontWeight.Medium),
            )
        }
        Spacer(modifier = GlanceModifier.height(10.dp))
        WidgetActionsRow(context = context, crimson = crimson, cobalt = cobalt, chalk = chalk)
    }
}

@Composable
private fun WidgetActionsRow(context: Context, crimson: ColorProvider, cobalt: ColorProvider, chalk: ColorProvider) {
    val startIntent =
        Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_START_WORKOUT
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
    val platesIntent =
        Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_PLATE_CALC
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Column(
            modifier =
            GlanceModifier
                .defaultWeight()
                .height(48.dp)
                .background(crimson)
                .cornerRadius(8.dp)
                .clickable(actionStartActivity(startIntent)),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
            Text(
                text = context.getString(R.string.widget_action_start_lift),
                style = TextStyle(color = chalk, fontSize = 13.sp, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Column(
            modifier =
            GlanceModifier
                .defaultWeight()
                .height(48.dp)
                .background(cobalt)
                .cornerRadius(8.dp)
                .clickable(actionStartActivity(platesIntent)),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
            Text(
                text = context.getString(R.string.widget_action_plate_calc),
                style = TextStyle(color = chalk, fontSize = 13.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}
