import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Applied to every :feature:* module.
 * Gives each feature Compose UI, Hilt DI, and Navigation Compose out of the box.
 */
class LaikaFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("laika.android.library.compose")
            pluginManager.apply("laika.android.hilt")

            dependencies {
                // Navigation
                add("implementation", libs.findLibrary("navigation-compose").get())
                add("implementation", libs.findLibrary("hilt-navigation-compose").get())

                // Lifecycle / ViewModel
                libs.findBundle("lifecycle").ifPresent { add("implementation", it) }

                // Core
                add("implementation", libs.findLibrary("androidx-core-ktx").get())

                // Coroutines
                libs.findBundle("coroutines").ifPresent { add("implementation", it) }

                // Testing
                libs.findBundle("testing-unit").ifPresent { add("testImplementation", it) }
                add("testImplementation", libs.findLibrary("junit5-engine").get())
                libs.findBundle("testing-android").ifPresent { add("androidTestImplementation", it) }
                add("androidTestImplementation", libs.findLibrary("compose-ui-test-junit4").get())
                add("debugImplementation", libs.findLibrary("compose-ui-test-manifest").get())
            }
        }
    }
}
