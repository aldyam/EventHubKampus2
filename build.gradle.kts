plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // Versi 1.9.20 lebih stabil untuk SDK 36
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.20" apply false
}