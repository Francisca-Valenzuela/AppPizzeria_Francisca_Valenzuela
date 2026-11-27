# PizzeriaApp – Integrando Kotlin en Android Studio (Exp 2 · Semana 5 · PMY2201)

Aplicación Android (Kotlin + Jetpack Compose) para gestionar **clientes, menú de productos y pedidos** de una pizzería, organizada en una arquitectura multimódulo con Gradle.

## Estructura modular

```text
PizzeriaApp/
├── settings.gradle.kts          ← declara los módulos: :app, :ui, :datos, :utilidades
├── build.gradle.kts             ← plugins globales
├── gradle/libs.versions.toml    ← catálogo centralizado de versiones y dependencias
├── gradle.properties
├── app/            (Módulo principal)
│   ├── build.gradle.kts         ← ensambla :ui, :datos y :utilidades
│   └── src/main/java/cl/duoc/pizzeriaapp/
│       └── MainActivity.kt      ← punto de entrada, instancia ViewModel y carga PizzeriaAppTheme
├── ui/             (Módulo de interfaz)
│   ├── build.gradle.kts         ← Jetpack Compose, Material 3, ViewModel, LiveData, Coroutines
│   └── src/main/java/cl/duoc/pizzeriaapp/ui/
│       ├── viewmodel/           PizzeriaViewModel y PizzeriaViewModelFactory
│       ├── screens/             PantallaInicial (stateless + @Preview)
│       ├── components/          TarjetaResumen, Tarjetas, FormularioCliente, FormularioPedido
│       └── theme/               PizzeriaAppTheme, Color, Type (modo claro y oscuro)
├── datos/          (Módulo de datos y lógica de negocio)
│   ├── build.gradle.kts         ← Coroutines, desugaring (LocalDate) y dependencia api(:utilidades)
│   └── src/main/java/cl/duoc/pizzeriaapp/datos/
│       ├── model/               Usuario, Cliente, Repartidor, Producto, Pizza, Combo, Bebida, Pedido, EstadoPedido, Categoria, Promocionable, TotalesPedido, ResumenPizzeria
│       ├── logica/              Calculos (descuento por volumen e IVA 19 %) y Promociones (@Promocionable)
│       └── repositorio/         RepositorioPizzeria (listas en memoria, carga asíncrona con coroutines)
└── utilidades/     (Módulo base reutilizable)
    ├── build.gradle.kts         ← módulo base sin dependencias internas
    └── src/main/java/cl/duoc/pizzeriaapp/utilidades/
        ├── Validaciones.kt      validarTexto, validarCorreo, formatearTelefono, validarCantidad
        ├── Resultado.kt         sealed class Resultado<T> (Exito / Error) y ejecutarSeguro
        └── Formato.kt           extensión Double.aPesos() (formato CLP)