// Módulo :datos -> modelos (Cliente, Producto, Pedido...), lógica de negocio (costos, descuentos,
// promociones) y repositorio que maneja las listas en memoria.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "cl.duoc.pizzeriaapp.datos"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        // El modelo usa java.time (LocalDate) y minSdk = 24: se habilita el desugaring.
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // `api` porque la API pública de :datos expone tipos de :utilidades (p. ej. Resultado).
    api(project(":utilidades"))

    // Coroutines: el repositorio expone funciones suspend (carga asincrónica de datos).
    implementation(libs.kotlinx.coroutines.core)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    testImplementation(libs.junit)
}
