// AGP 9 compiles Kotlin in Android modules itself (built-in Kotlin). The pure :game module
// uses the Kotlin JVM plugin of the same Kotlin version.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
}
