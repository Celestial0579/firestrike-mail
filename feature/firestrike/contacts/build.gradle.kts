// Firestrike Mail: contacts tab. Reads the address books on the device (ContactsContract, synced for example by
// DAVx5) and opens the system contacts app to create or change contacts. Used only by app-firestrike.
plugins {
    id(ThunderbirdPlugins.Library.androidCompose)
}

android {
    namespace = "io.github.celestial0579.firestrikemail.feature.contacts"
    resourcePrefix = "firestrike_contacts_"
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
