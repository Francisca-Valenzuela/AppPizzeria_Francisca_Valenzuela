# PizzeriaApp – Utilizando patrones en Aplicaciones Móviles (Exp 3 · Semana 7 · PMY2201)

Aplicación Android (Kotlin + Jetpack Compose) para gestionar **clientes, menú de productos y pedidos** de una pizzería, organizada en una arquitectura multimódulo con Gradle.

## Arquitectura MVVM (Exp 3 · Semana 7)

| Capa | Módulo / paquete | Responsabilidad |
|---|---|---|
| **Model** | `:datos` → `model`, `logica`, `repositorio` | Entidades, reglas de negocio (descuentos, IVA, validación de Cliente) y repositorios (interfaz + implementación en memoria) |
| **ViewModel** | `:ui` → `viewmodel` | `MainViewModel` (inicio/resumen), `RegistroViewModel` (formularios Cliente y Pedido), `ConsultaViewModel` (Productos). Exponen `StateFlow<UiState>` |
| **View** | `:ui` → `screens`, `components` | Composables sin lógica de negocio; reciben estado y lambdas |
| **Composition root** | `:app` | `PizzeriaApplication`, `ContenedorApp` (DI manual), `MainActivity` |

Flujo de datos (unidireccional):

```text
View --evento--> ViewModel --> Repositorio (interfaz) --> Model
View <--StateFlow<UiState>-- ViewModel
```