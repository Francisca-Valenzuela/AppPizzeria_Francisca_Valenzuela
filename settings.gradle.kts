pluginManagement {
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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "PizzeriaApp"

// Estructura modular del proyecto
include(":app")         // punto de entrada: MainActivity, manifiesto y recursos de la aplicación
include(":ui")          // pantallas y componentes Jetpack Compose, tema y ViewModel
include(":datos")       // modelos (Cliente, Producto, Pedido), lógica de negocio y repositorio
include(":utilidades")  // validaciones, formato y manejo de errores reutilizables
