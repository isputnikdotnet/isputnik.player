plugins {
    id("laika.android.library")
    id("laika.android.hilt")
    id("laika.android.room")
}

android {
    namespace = "net.isputnik.laika.core.data"
}

dependencies {
    implementation(project(":core:domain"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.documentfile:documentfile:1.0.1")
}