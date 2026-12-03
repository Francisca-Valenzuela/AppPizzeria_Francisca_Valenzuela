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
    api(project(":utilidades"))
    // `api`: la API pública de :datos expone Flow/StateFlow
    api(libs.kotlinx.coroutines.core)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}