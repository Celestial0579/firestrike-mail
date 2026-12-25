package io.github.celestial0579.firestrikemail.feature.calendar.ui

import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent

/**
 * Intents to the calendar app of the device: events are created and changed there, never in this app.
 */
internal object CalendarIntents {
    fun insert(beginMillis: Long, endMillis: Long): Intent {
        return Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
    }

    fun view(event: CalendarEvent): Intent {
        return Intent(Intent.ACTION_VIEW, eventUri(event))
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.begin)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.end)
    }

    fun edit(event: CalendarEvent): Intent {
        return Intent(Intent.ACTION_EDIT, eventUri(event))
    }

    private fun eventUri(event: CalendarEvent): Uri {
        return ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.eventId)
    }
}
