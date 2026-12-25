// Firestrike Mail: calendar tab. Reads the calendars on the device (CalendarContract, synced for example by
// DAVx5) and opens the system calendar app to create or change events. Used only by app-firestrike.
plugins {
    id(ThunderbirdPlugins.Library.androidCompose)
}

android {
    namespace = "io.github.celestial0579.firestrikemail.feature.calendar"
    resourcePrefix = "firestrike_calendar_"
}

dependencies {
    implementation(projects.feature.firestrike.common)

    implementation(libs.androidx.activity.compose)
    implementation(libs.jetbrains.compose.lifecycle.runtime)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
