// Firestrike Mail: hand-off of calendar and contact sync to DAVx5 (see FIRESTRIKE.md). Finds the CalDAV and
// CardDAV server of the mail domain (RFC 6764) and opens the DAVx5 login screen. Contains no DAVx5 code.
plugins {
    id(ThunderbirdPlugins.Library.androidCompose)
}

android {
    namespace = "io.github.celestial0579.firestrikemail.feature.dav"
    resourcePrefix = "firestrike_dav_"
}

dependencies {
    implementation(projects.feature.firestrike.common)
    implementation(projects.core.ui.theme.api)
    implementation(projects.legacy.ui.base)

    implementation(libs.androidx.activity.compose)
    implementation(libs.jetbrains.compose.lifecycle.runtime)
    implementation(libs.minidns.hla)
    implementation(libs.okhttp)

    testImplementation(libs.okhttp.mockwebserver)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
