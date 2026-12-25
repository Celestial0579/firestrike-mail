package io.github.celestial0579.firestrikemail.feature.calendar.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import io.github.celestial0579.firestrikemail.feature.calendar.R
import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarDay
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarMonth
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import android.text.format.DateFormat as AndroidDateFormat

/**
 * Date and time texts in the language and 12/24-hour setting of the device.
 */
internal class CalendarFormats(
    private val context: Context,
    locale: Locale,
    private val timeZone: TimeZone,
) {
    private val dayFormat = dateFormat(locale, "EEEEdMMMM")
    private val monthFormat = dateFormat(locale, "MMMMyyyy")
    private val timeFormat = AndroidDateFormat.getTimeFormat(context).apply { timeZone = this@CalendarFormats.timeZone }
    private val shortWeekdays: Array<String> = DateFormatSymbols.getInstance(locale).shortWeekdays

    fun day(day: CalendarDay): String = dayFormat.format(Date(day.startMillis(UTC)))

    fun month(month: CalendarMonth): String = monthFormat.format(Date(month.firstDay.startMillis(UTC)))

    /** Short name of a weekday (`Calendar.SUNDAY` to `Calendar.SATURDAY`). */
    fun weekday(weekday: Int): String = shortWeekdays.getOrElse(weekday) { "" }

    fun timeRange(event: CalendarEvent): String {
        return context.getString(
            R.string.firestrike_calendar_time_range,
            timeFormat.format(Date(event.begin)),
            timeFormat.format(Date(event.end)),
        )
    }

    private companion object {
        val UTC: TimeZone = TimeZone.getTimeZone("UTC")

        fun dateFormat(locale: Locale, skeleton: String): SimpleDateFormat {
            return SimpleDateFormat(AndroidDateFormat.getBestDateTimePattern(locale, skeleton), locale).apply {
                timeZone = UTC
            }
        }
    }
}

@Composable
internal fun rememberCalendarFormats(timeZone: TimeZone): CalendarFormats {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    return remember(context, locale, timeZone) {
        CalendarFormats(context = context, locale = locale, timeZone = timeZone)
    }
}
