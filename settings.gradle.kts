pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
    // Resolve KSP's implementation directly from Maven Central instead of
    // relying on the plugin-marker artifact, which has intermittently failed
    // resolution in GitHub Actions even though the implementation is published.
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.google.devtools.ksp") {
                useModule("com.google.devtools.ksp:symbol-processing-gradle-plugin:${requested.version}")
            }
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "VyroCut"
include(":app")
