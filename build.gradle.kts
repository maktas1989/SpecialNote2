plugins {
    alias(libs.plugins.androidApplication).apply(false)
    alias(libs.plugins.androidLibrary).apply(false)
    alias(libs.plugins.kotlinAndroid).apply(false)
    alias(libs.plugins.kotlinMultiplatform).apply(false)
    alias(libs.plugins.compose.compiler).apply(false)

    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.0" apply false
    id("com.google.dagger.hilt.android") version "2.51" apply false
}