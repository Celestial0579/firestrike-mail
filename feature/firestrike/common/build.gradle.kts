// Firestrike Mail: shared building blocks of the Firestrike feature modules (permission handling,
// square buttons, icons). Used only by the Firestrike modules and app-firestrike, see FIRESTRIKE.md.
plugins {
    id(ThunderbirdPlugins.Library.androidCompose)
}

android {
    namespace = "io.github.celestial0579.firestrikemail.feature.common"
    resourcePrefix = "firestrike_common_"
}

dependencies {
    api(projects.core.ui.contract)

    implementation(libs.androidx.activity.compose)
    implementation(libs.jetbrains.compose.lifecycle.runtime)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
