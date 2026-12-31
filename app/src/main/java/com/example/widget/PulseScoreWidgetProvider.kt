package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import com.example.MainActivity
import com.example.R
import com.example.data.model.FavoriteTeam
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.notifications.LiveNotificationHelper
import org.json.JSONArray
import org.json.JSONObject

class PulseScoreWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "pulse_score_widget_prefs"
        private const val KEY_ROWS = "widget_rows_json"
        private const val KEY_UPDATED = "widget_updated_label"

        fun saveSnapshotAndRefresh(
            context: Context,
            matches: List<MatchItem>,
            favoriteTeams: List<FavoriteTeam>,
            hideSpoilers: Boolean,
            updatedLabel: String
        ) {
            // No widget on the home screen: skip sorting, prefs writes and
            // RemoteViews work on every poll cycle.
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, PulseScoreWidgetProvider::class.java)
            if (manager.getAppWidgetIds(component).isEmpty()) return
            val favKeys = favoriteTeams.map { "${it.leagueId}_${it.teamId}" }.toSet()
            val prioritized = matches
                .sortedWith(
                    compareByDescending<MatchItem> { m ->
                        val awayFav = "${m.league.id}_${m.awayTeam.id}" in favKeys
                        val homeFav = "${m.league.id}_${m.homeTeam.id}" in favKeys
                        if (awayFav || homeFav) 1 else 0
                    }.thenBy { m ->
                        when (m.status) {
                            MatchStatus.LIVE -> 0
                            MatchStatus.UPCOMING -> 1
                            MatchStatus.FINAL -> 2
                        }
                    }.thenBy { it.startTimeMillis }
                )
                .take(3)

            val arr = JSONArray()
            prioritized.forEach { m ->
                val scorePart = when {
                    m.status == MatchStatus.UPCOMING -> "${m.awayTeam.abbreviation} vs ${m.homeTeam.abbreviation}"
                    hideSpoilers -> "${m.awayTeam.abbreviation} • - • ${m.homeTeam.abbreviation}"
                    else -> "${m.awayTeam.abbreviation} ${m.awayTeam.scoreText} : ${m.homeTeam.scoreText} ${m.homeTeam.abbreviation}"
                }
                val statusPart = "${m.league.shortName} · ${m.statusDetail}"
                arr.put(
                    JSONObject()
                        .put("id", m.id)
                        .put("teams", scorePart)
                        .put("status", statusPart)
                        .put("isLive", m.status == MatchStatus.LIVE)
                )
            }

            val rowsJson = arr.toString()
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.getString(KEY_ROWS, null) == rowsJson) return
            prefs.edit {
                putString(KEY_ROWS, rowsJson)
                putString(KEY_UPDATED, updatedLabel.ifBlank { context.getString(R.string.widget_live_tag) })
            }

            refreshAllWidgets(context)
        }

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, PulseScoreWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { widgetId ->
                updateSingleWidget(context, manager, widgetId)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val rawRows = prefs.getString(KEY_ROWS, null)
            val updatedLabel = prefs.getString(KEY_UPDATED, null)
                ?: context.getString(R.string.widget_live_tag)

            val rows = runCatching {
                if (rawRows.isNullOrBlank()) emptyList()
                else {
                    val arr = JSONArray(rawRows)
                    List(arr.length()) { idx -> arr.optJSONObject(idx) }.filterNotNull()
                }
            }.getOrDefault(emptyList())

            val views = RemoteViews(context.packageName, R.layout.widget_pulse_scores)
            views.setTextViewText(R.id.widget_updated, updatedLabel)

            val rootIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val rootPending = PendingIntent.getActivity(
                context,
                9900 + appWidgetId,
                rootIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_header, rootPending)

            val rowViews = listOf(
                Triple(R.id.widget_row_1, R.id.widget_row_1_teams, R.id.widget_row_1_status),
                Triple(R.id.widget_row_2, R.id.widget_row_2_teams, R.id.widget_row_2_status),
                Triple(R.id.widget_row_3, R.id.widget_row_3_teams, R.id.widget_row_3_status)
            )

            if (rows.isEmpty()) {
                views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
                rowViews.forEach { (containerId, _, _) ->
                    views.setViewVisibility(containerId, View.GONE)
                }
            } else {
                views.setViewVisibility(R.id.widget_empty, View.GONE)
                rowViews.forEachIndexed { idx, (containerId, teamsId, statusId) ->
                    val obj = rows.getOrNull(idx)
                    if (obj == null) {
                        views.setViewVisibility(containerId, View.GONE)
                    } else {
                        views.setViewVisibility(containerId, View.VISIBLE)
                        views.setTextViewText(teamsId, obj.optString("teams"))
                        views.setTextViewText(statusId, obj.optString("status"))
                        val isLive = obj.optBoolean("isLive", false)
                        views.setTextColor(
                            statusId,
                            if (isLive) "#FFFF3B5C".toColorInt() else "#FF94A3B8".toColorInt()
                        )
                        val matchId = obj.optString("id")
                        val rowIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            if (matchId.isNotBlank()) {
                                putExtra(LiveNotificationHelper.EXTRA_MATCH_ID, matchId)
                            }
                        }
                        val rowPending = PendingIntent.getActivity(
                            context,
                            9910 + appWidgetId * 4 + idx,
                            rowIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(containerId, rowPending)
                    }
                }
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
