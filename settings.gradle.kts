pluginManagement {
    repositories {
        google()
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

rootProject.name = "elektrikci-cep-araci"

include(":core")
// Android modülü yalnızca Android SDK varsa dahil edilir.
// Böylece hesap motoru (core) SDK olmayan makinede de test edilebilir: ./gradlew :core:test -PcoreOnly
if (!providers.gradleProperty("coreOnly").isPresent) {
    include(":app")
}
