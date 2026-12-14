package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.edit
import com.example.MainActivity
import com.example.R

private const val WIDGET_PREFS = "examsaathi_widget_prefs"

/**
 * Android Home-Screen Widget displaying the student's live board exam countdown,
 * study streak, and daily question goal progress. Tapping launches ExamSaathi directly.
 */
class ExamSaathiWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun syncWidgetData(
            context: Context,
            streakDays: Int,
            answeredToday: Int,
            dailyGoal: Int,
            countdownText: String,
            isBengali: Boolean
        ) {
            val appCtx = context.applicationContext
            appCtx.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE).edit {
                putInt("streak_days", streakDays.coerceAtLeast(0))
                putInt("answered_today", answeredToday.coerceAtLeast(0))
                putInt("daily_goal", dailyGoal.coerceAtLeast(1))
                putString("countdown_text", countdownText)
                putBoolean("is_bengali", isBengali)
            }
            refreshAllWidgets(appCtx)
        }

        fun refreshAllWidgets(context: Context) {
            try {
                val appCtx = context.applicationContext
                val manager = AppWidgetManager.getInstance(appCtx)
                val component = ComponentName(appCtx, ExamSaathiWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                ids.forEach { id -> updateSingleWidget(appCtx, manager, id) }
            } catch (_: Throwable) {
                // Safe no-op in unit test environments without AppWidgetService
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val streak = prefs.getInt("streak_days", 0)
            val answered = prefs.getInt("answered_today", 0)
            val goal = prefs.getInt("daily_goal", 15).coerceAtLeast(1)
            val isBengali = prefs.getBoolean("is_bengali", true)
            val countdown = prefs.getString("countdown_text", null)
                ?.takeIf { it.isNotBlank() }
                ?: if (isBengali) "বোর্ড প্রস্তুতি" else "Exam Ready"

            val views = RemoteViews(context.packageName, R.layout.widget_examsaathi)
            views.setTextViewText(R.id.widget_title, "ExamSaathi")
            views.setTextViewText(R.id.widget_countdown_badge, countdown)
            views.setTextViewText(
                R.id.widget_streak_value,
                if (isBengali) "🔥 $streak দিন" else "🔥 ${streak}d"
            )
            views.setTextViewText(
                R.id.widget_goal_value,
                "🎯 $answered/$goal"
            )
            views.setTextViewText(
                R.id.widget_cta_hint,
                if (isBengali) "ট্যাপ করে আজকের অনুশীলন শুরু করুন →" else "Tap to continue today's study →"
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
