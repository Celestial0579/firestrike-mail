// Firestrike Mail: Compose (Bolt) theme and brand images for the shared Compose screens.
// The brand image in src/commonMain/composeResources/drawable/ is not Apache-licensed, see FIRESTRIKE.md.
plugins {
    id(ThunderbirdPlugins.Library.kmpCompose)
}

kotlin {
    android {
        namespace = "io.github.celestial0579.firestrikemail.theme"
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "io.github.celestial0579.firestrikemail.theme.resources"
    generateResClass = always
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
