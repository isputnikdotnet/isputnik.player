pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }

}

rootProject.name = "iSputnikPlayer"

// ── Application ───────────────────────────────────────────────────────────────
include(":app")

// ── Core ──────────────────────────────────────────────────────────────────────
include(":core:ui")
include(":core:data")
include(":core:domain")

// ── Features ──────────────────────────────────────────────────────────────────
include(":feature:home")
include(":feature:player")
include(":feature:library")
include(":feature:bookmarks")
include(":feature:downloads")
include(":feature:settings")

// ── Services ──────────────────────────────────────────────────────────────────
include(":service:playback")

// ── Network ───────────────────────────────────────────────────────────────────
include(":network:isputnik")
