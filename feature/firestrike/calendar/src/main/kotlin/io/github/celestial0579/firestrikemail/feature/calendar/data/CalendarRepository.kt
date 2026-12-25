package io.github.celestial0579.firestrikemail.feature.calendar.data

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import android.provider.CalendarContract.Instances
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

/**
 * Read access to the calendars on the device.
 */
interface CalendarRepository {
    /**
     * All visible event occurrences that overlap the range, sorted by start.
     */
    suspend fun loadEvents(rangeStart: Long, rangeEnd: Long): List<CalendarEvent>

    /**
     * Emits whenever calendar data on the device changes (for example after a sync).
     */
    fun observeChanges(): Flow<Unit>
}

internal class ContentResolverCalendarRepository(
    context: Context,
) : CalendarRepository {
    private val contentResolver = context.contentResolver

    override suspend fun loadEvents(rangeStart: Long, rangeEnd: Long): List<CalendarEvent> =
        withContext(Dispatchers.IO) {
            val uri = Instances.CONTENT_URI.buildUpon()
                .also { builder ->
                    ContentUris.appendId(builder, rangeStart)
                    ContentUris.appendId(builder, rangeEnd)
                }
                .build()

            try {
                contentResolver.query(uri, PROJECTION, "${Instances.VISIBLE} = 1", null, "${Instances.BEGIN} ASC")
                    ?.use { cursor -> cursor.readEvents() }
                    .orEmpty()
            } catch (_: SecurityException) {
                // The permission was revoked in the meantime; the screen asks again when it resumes.
                emptyList()
            }
        }

    override fun observeChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        try {
            contentResolver.registerContentObserver(CalendarContract.CONTENT_URI, true, observer)
        } catch (_: SecurityException) {
            close()
            return@callbackFlow
        }
        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }

    private fun Cursor.readEvents(): List<CalendarEvent> = buildList {
        while (moveToNext()) {
            add(
                CalendarEvent(
                    eventId = getLong(COLUMN_EVENT_ID),
                    begin = getLong(COLUMN_BEGIN),
                    end = getLong(COLUMN_END),
                    title = getString(COLUMN_TITLE).orEmpty(),
                    isAllDay = getInt(COLUMN_ALL_DAY) != 0,
                    location = getString(COLUMN_LOCATION)?.takeIf { it.isNotBlank() },
                    color = if (isNull(COLUMN_COLOR)) null else getInt(COLUMN_COLOR),
                    calendarName = getString(COLUMN_CALENDAR_NAME),
                ),
            )
        }
    }

    private companion object {
        val PROJECTION = arrayOf(
            Instances.EVENT_ID,
            Instances.BEGIN,
            Instances.END,
            Instances.TITLE,
            Instances.ALL_DAY,
            Instances.EVENT_LOCATION,
            Instances.DISPLAY_COLOR,
            Instances.CALENDAR_DISPLAY_NAME,
        )
        const val COLUMN_EVENT_ID = 0
        const val COLUMN_BEGIN = 1
        const val COLUMN_END = 2
        const val COLUMN_TITLE = 3
        const val COLUMN_ALL_DAY = 4
        const val COLUMN_LOCATION = 5
        const val COLUMN_COLOR = 6
        const val COLUMN_CALENDAR_NAME = 7
    }
}
