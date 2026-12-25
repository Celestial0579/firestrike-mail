// Firestrike Mail: white-label app module (see docs/engineering/adr/0006-white-label-architecture.md and
// FIRESTRIKE.md). Wired like app-k9mail; only Firestrike configuration, resources and Koin modules live here.
plugins {
    id(ThunderbirdPlugins.App.androidCompose)
    alias(libs.plugins.tb.app.versioning)
}

val testCoverageEnabled = providers
    .gradleProperty("testCoverageEnabled")
    .isPresent

android {
    namespace = "io.github.celestial0579.firestrikemail"

    defaultConfig {
        applicationId = "io.github.celestial0579.firestrikemail"
        testApplicationId = "io.github.celestial0579.firestrikemail.tests"

        // versionName follows the upstream release the branch is based on (THUNDERBIRD_26_1).
        // versionCode = major * 10000 + minor * 100 + Firestrike patch level.
        versionCode = 260100
        versionName = "26.1"

        buildConfigField("String", "CLIENT_INFO_APP_NAME", "\"Firestrike Mail\"")
    }

    androidResources {
        // Firestrike Mail ships English and German only, so that no upstream translation with upstream
        // branding ends up in the app. Keep in sync with the string array "supported_languages" in
        // src/main/res/values/arrays.xml.
        localeFilters += listOf(
            "en",
            "de",
        )
    }

    buildTypes {
        val isCI = providers.gradleProperty("ci")
            .map(String::toBoolean)
            .orElse(false)
        release {
            // No signing config: release builds are unsigned until the store upload key is set up.

            isMinifyEnabled = !isCI.get()
            isShrinkResources = !isCI.get()

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }

        debug {
            applicationIdSuffix = ".debug"

            enableUnitTestCoverage = testCoverageEnabled
            enableAndroidTestCoverage = testCoverageEnabled

            isMinifyEnabled = false
        }
    }

    // Only the "foss" flavor: no Google Play billing.
    flavorDimensions += listOf("app")
    productFlavors {
        create("foss") {
            dimension = "app"
            buildConfigField("String", "PRODUCT_FLAVOR_APP", "\"foss\"")
        }
    }

    packaging {
        jniLibs {
            excludes += listOf("kotlin/**")
        }

        resources {
            excludes += listOf(
                "META-INF/*.kotlin_module",
                "META-INF/*.version",
                "kotlin/**",
                "DebugProbesKt.bin",
            )
        }
    }
}

dependencies {
    implementation(projects.appCommon)
    implementation(projects.appFirestrike.theme)
    implementation(projects.core.ui.compose.common)
    implementation(projects.core.ui.legacy.theme2.common)
    implementation(projects.feature.launcher)
    implementation(projects.feature.mail.message.list.api)
    implementation(projects.feature.mail.message.list.internal)
    implementation(projects.feature.mail.message.reader.api)

    implementation(projects.legacy.core)
    implementation(projects.legacy.ui.legacy)

    implementation(projects.core.featureflag)

    implementation(projects.feature.autodiscovery.api)
    implementation(projects.feature.account.settings.impl)

    implementation(projects.feature.funding.noop)
    implementation(projects.feature.migration.launcher.noop)
    implementation(projects.feature.onboarding.migration.noop)
    implementation(projects.feature.telemetry.noop)
    implementation(projects.feature.widget.messageList)
    implementation(projects.feature.widget.messageListGlance)
    implementation(projects.feature.widget.shortcut)
    implementation(projects.feature.widget.unread)

    // Firestrike Mail: calendar and contacts tabs and the DAVx5 hand-off (see FIRESTRIKE.md)
    implementation(projects.feature.firestrike.common)
    implementation(projects.feature.firestrike.dav)
    implementation(projects.feature.firestrike.calendar)
    implementation(projects.feature.firestrike.contacts)
    implementation(libs.androidx.core.ktx)
    // Supertypes of the shared AccountSettingsFragment, which the account settings hook refers to
    implementation(libs.androidx.preference)
    implementation(libs.preferencex)

    implementation(libs.androidx.work.runtime)

    debugImplementation(projects.backend.demo)
    debugImplementation(projects.feature.autodiscovery.demo)

    // Required for DependencyInjectionTest
    testImplementation(projects.feature.account.api)
    testImplementation(projects.feature.account.common)
    testImplementation(projects.feature.thundermail.internal.common)
    testImplementation(projects.plugins.openpgpApiLib.openpgpApi)
    testImplementation(projects.feature.changelog.api)
    testImplementation(projects.feature.changelog.internal)

    testImplementation(libs.appauth)
    testImplementation(libs.robolectric)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
