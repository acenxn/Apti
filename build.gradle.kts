buildscript {
    dependencies { classpath(libs.kotlin.plugin) }
}
plugins {
    alias(libs.plugins.application) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
