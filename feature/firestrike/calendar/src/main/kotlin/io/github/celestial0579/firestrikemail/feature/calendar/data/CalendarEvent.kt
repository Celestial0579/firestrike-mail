package io.github.celestial0579.firestrikemail.feature.calendar.data

/**
 * One occurrence of a calendar event (recurring events have one per occurrence).
 *
 * @param begin Start in milliseconds since the epoch. For all-day events it is midnight UTC of the first day.
 * @param end End (exclusive) in milliseconds since the epoch.
 * @param color Display color as ARGB, if the calendar has one.
 */
data class CalendarEvent(
    val eventId: Long,
    val title: String,
    val begin: Long,
    val end: Long,
    val isAllDay: Boolean,
    val location: String? = null,
    val color: Int? = null,
    val calendarName: String? = null,
)
