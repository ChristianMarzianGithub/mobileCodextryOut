plugins {
    id("com.android.application") version "8.6.0-alpha07" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false // ✅ Same version as Kotlin
}

tasks.register<Delete>("clean") {
    delete(rootProject.buildDir)
}
