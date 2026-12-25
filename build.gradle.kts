buildscript {
    dependencies {
        // AGP 9 compiles Kotlin itself; this line picks the compiler version
        classpath(libs.kotlin.gradle)
    }
}
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
}
