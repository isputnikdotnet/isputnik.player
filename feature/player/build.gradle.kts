plugins {
    id("laika.android.feature")
    id("laika.android.hilt")
}

android {
    namespace = "net.isputnik.laika.feature.player"
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
}
