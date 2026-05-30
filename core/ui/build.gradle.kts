plugins {
    id("laika.android.library.compose")
}

android {
    namespace = "net.isputnik.laika.core.ui"
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    api("androidx.compose.ui:ui")
    api("androidx.compose.ui:ui-graphics")
    api("androidx.compose.ui:ui-tooling-preview")
    api("androidx.compose.material3:material3")
    api("androidx.compose.material:material-icons-extended")
    api("io.coil-kt.coil3:coil-compose:3.0.2")
    api("io.coil-kt.coil3:coil-network-okhttp:3.0.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}