package com.example.util

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import com.example.R

/**
 * Zero-permission calendar event insertion helper using Android's standard
 * CalendarContract.Events ACTION_INSERT intent.
 */
object CalendarIntentHelper {

    fun addMatchReminder(
        context: Context,
        title: String,
        description: String,
        location: String,
        startTimeMillis: Long,
        durationMinutes: Int = 150,
        reminderLeadMinutes: Int = 30
    ): Boolean {
        val safeStart = if (startTimeMillis > 0L) startTimeMillis else System.currentTimeMillis() + 3600_000L
        val safeEnd = safeStart + durationMinutes * 60_000L
        val noteWithReminder = buildString {
            if (description.isNotBlank()) append(description).append('\n')
            append(context.getString(R.string.calendar_reminder_note_format, reminderLeadMinutes))
        }
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, noteWithReminder)
            if (location.isNotBlank()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            }
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, safeStart)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, safeEnd)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            Toast.makeText(context, context.getString(R.string.calendar_no_app_toast), Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun isWithinQuietHours(hourOfDay: Int, startHour: Int, endHour: Int): Boolean {
        val h = ((hourOfDay % 24) + 24) % 24
        val start = ((startHour % 24) + 24) % 24
        val end = ((endHour % 24) + 24) % 24
        return when {
            start == end -> false
            start < end -> h in start until end
            else -> h >= start || h < end // crosses midnight, e.g., 23 -> 7
        }
    }
}
