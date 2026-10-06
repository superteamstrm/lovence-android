pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google(); mavenCentral()
        maven(url = "https://gitlab.com/api/v4/projects/67253583/packages/maven")   // Skarb SDK (GitLab package registry)
    }
}
rootProject.name = "Lovence"
include(":app")
