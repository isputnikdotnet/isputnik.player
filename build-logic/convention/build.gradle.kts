import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "net.isputnik.laika.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.plugins.android.application.get().let  { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" })
    compileOnly(libs.plugins.android.library.get().let      { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" })
    compileOnly(libs.plugins.kotlin.android.get().let       { "org.jetbrains.kotlin:kotlin-gradle-plugin:${it.version}" })
    compileOnly(libs.plugins.kotlin.compose.get().let       { "org.jetbrains.kotlin:kotlin-gradle-plugin:${it.version}" })
    compileOnly(libs.plugins.ksp.get().let                  { "com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:${it.version}" })
    compileOnly(libs.plugins.hilt.get().let                 { "com.google.dagger:hilt-android-gradle-plugin:${it.version}" })
}

gradlePlugin {
    plugins {
        // Android Application
        register("laikaApplication") {
            id = "laika.android.application"
            implementationClass = "LaikaApplicationConventionPlugin"
        }
        // Android Application + Compose
        register("laikaApplicationCompose") {
            id = "laika.android.application.compose"
            implementationClass = "LaikaApplicationComposeConventionPlugin"
        }
        // Android Library
        register("laikaLibrary") {
            id = "laika.android.library"
            implementationClass = "LaikaLibraryConventionPlugin"
        }
        // Android Library + Compose
        register("laikaLibraryCompose") {
            id = "laika.android.library.compose"
            implementationClass = "LaikaLibraryComposeConventionPlugin"
        }
        // Feature module (Library + Compose + Hilt + Navigation)
        register("laikaFeature") {
            id = "laika.android.feature"
            implementationClass = "LaikaFeatureConventionPlugin"
        }
        // Hilt
        register("laikaHilt") {
            id = "laika.android.hilt"
            implementationClass = "LaikaHiltConventionPlugin"
        }
        // Room
        register("laikaRoom") {
            id = "laika.android.room"
            implementationClass = "LaikaRoomConventionPlugin"
        }
        // Pure JVM/Kotlin library (domain, utils)
        register("laikaKotlinLibrary") {
            id = "laika.kotlin.library"
            implementationClass = "LaikaKotlinLibraryConventionPlugin"
        }
    }
}
