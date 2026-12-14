plugins {
    // The Kotlin plugin is shared by :core (JVM) and :app (Android). The Android-only plugins are
    // versioned in app/build.gradle.kts, so :core builds without the Android SDK or Google's Maven.
    kotlin("jvm") version "2.0.21" apply false
}
