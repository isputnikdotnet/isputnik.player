plugins {
    id("laika.android.application.compose")
    id("laika.android.hilt")
}

android {
    namespace = "net.isputnik.laika"

    defaultConfig {
        applicationId = "net.isputnik.laika"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // ── Core ─────────────────────────────────────────────────────────────────
    implementation(project(":core:ui"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))

    // ── Features ─────────────────────────────────────────────────────────────
    implementation(project(":feature:home"))
    implementation(project(":feature:library"))
    implementation(project(":feature:player"))
    implementation(project(":feature:bookmarks"))
    implementation(project(":feature:downloads"))
    implementation(project(":feature:settings"))

    // ── Service ──────────────────────────────────────────────────────────────
    implementation(project(":service:playback"))

    // ── AndroidX ─────────────────────────────────────────────────────────────
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")

    // ── Compose ──────────────────────────────────────────────────────────────
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // ── Logging ──────────────────────────────────────────────────────────────
    implementation("com.jakewharton.timber:timber:5.0.1")
}