package io.github.celestial0579.firestrikemail.feature.calendar

import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarRepository
import io.github.celestial0579.firestrikemail.feature.calendar.data.ContentResolverCalendarRepository
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarClock
import io.github.celestial0579.firestrikemail.feature.calendar.domain.SystemCalendarClock
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureFirestrikeCalendarModule: Module = module {
    factory<CalendarRepository> { ContentResolverCalendarRepository(context = androidContext()) }
    factory<CalendarClock> { SystemCalendarClock() }

    viewModel {
        CalendarViewModel(
            repository = get(),
            clock = get(),
        )
    }
}
