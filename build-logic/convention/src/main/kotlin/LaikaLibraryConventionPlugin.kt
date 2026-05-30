import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class LaikaLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.android")
            }

            extensions.configure<LibraryExtension> {
                configureAndroidKotlin(this)

                // Libraries don't need a version but must declare namespace
                defaultConfig {
                    consumerProguardFiles("consumer-rules.pro")
                }
            }

            dependencies.add(
                "coreLibraryDesugaring",
                project.dependencies.create("com.android.tools:desugar_jdk_libs:2.1.2")
            )
        }
    }
}
