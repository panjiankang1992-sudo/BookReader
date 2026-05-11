plugins {
    // Kotlin 2.0.0 配合 KSP 2.0.0-1.0.24
    kotlin("multiplatform") version "2.0.0" apply false
    kotlin("android") version "2.0.0" apply false
    kotlin("plugin.serialization") version "2.0.0" apply false

    // Android Gradle Plugin
    id("com.android.application") version "8.5.0" apply false
    id("com.android.library") version "8.5.0" apply false

    // Room 数据库 - KSP 2.0.0 匹配 Kotlin 2.0.0
    id("com.google.devtools.ksp") version "2.0.0-1.0.24" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
