# PizzeriaApp – EFT (Semana 9 · PMY2201)

App nativa en Kotlin, Jetpack Compose y Material 3 para digitalizar la operación de una pizzería:
inicio de sesión del personal, pedidos, clientes, repartidores, notificaciones automáticas y portal de clientes.

## Credenciales de prueba
| Usuario | Contraseña | Correo (recuperación) |
|---|---|---|
| `admin` | `Pizza2026` | admin@pizzeria.cl |
| `cajero` | `Caja2026` | cajero@pizzeria.cl |

Portal de clientes (sin contraseña): `camila.rojas@correo.cl` o `diego.fuentes@correo.cl`.

## Requerimientos y dónde se cumplen
| Requerimiento | Implementación |
|---|---|
| 1. Autenticación segura | `Autenticador` (`:datos`): hash SHA-256 con sal, bloqueo de 30 s tras 3 intentos, mensaje genérico. `LoginActivity` + `PantallaAcceso`. Todas las pantallas del personal exigen sesión (`BaseActivity`). Botón "Cerrar sesión". |
| 1. Recuperación de contraseña | Usuario + correo → código de 6 dígitos (notificación, simula el correo), vence en 5 min, 3 intentos; nueva clave con política (8+ caracteres, letras y números). |
| 2. CRUD de entidades | Clientes: crear, editar, eliminar (con confirmación; no se elimina si tiene pedidos en curso). Pedidos: crear, actualizar estado, cancelar, eliminar. |
| 2. Organización en listas y categorías | Clientes: búsqueda y orden A-Z / Z-A. Pedidos: búsqueda, filtro por estado (categorías) y orden por fecha o total. |
| 3. Registro de eventos | Cada pedido guarda su historial (registro, cambios de estado, repartidor asignado) con fecha y hora. Seguimiento en tiempo real con `StateFlow`. |
| Detalle del pedido | Tipo de pizza (productos con ingredientes), tamaño, ingredientes extra y preferencias de entrega. |
| Coordinación de entregas | Al pasar a "En camino" se asigna el repartidor con menos entregas activas. |
| 4. Notificaciones automáticas | `PedidoService`: en camino, próximo a llegar (10 s), entregado (15 s), recordatorio de pedido demorado (>1 min en preparación), promoción vigente. `WifiReceiver`: aviso de sincronización. |
| Acceso de clientes | `PortalClienteActivity`: el cliente consulta estado e historial de sus pedidos con su correo y ve la promoción vigente. |
| 5. Interfaz | Botones, textos, imágenes, formularios, tarjetas, chips; layouts `Column`, `Row`, `Box`, `LazyColumn`, `Scaffold`. Ancho máximo adaptable. |
| 6. Animaciones | Fade in/out: errores y avisos del login, cambio de paso (`AnimatedContent`), resumen inicial, historial desplegable y aparición/desaparición de ítems (`animateItem`). |
| 7. Manejo de errores | `Resultado` (`Exito`/`Error`) en toda la capa de datos, `ejecutarSeguro` para excepciones, validación en tiempo real en formularios, Snackbar con mensajes claros, `try/catch` al compartir o leer el Content Provider. |
| 8. Optimización | Trabajo asíncrono con corrutinas, listas perezosas con `key`, estado inmutable con `StateFlow`/`stateIn(WhileSubscribed)` y `remember` para cálculos de la vista. |
| Arquitectura | MVVM en módulos `:app` (Android), `:ui` (Compose + ViewModels), `:datos` (modelos, lógica y repositorios), `:utilidades` (validaciones, seguridad, formato). |

## Componentes Android
| Componente | Clase | Función |
|---|---|---|
| Activity | Login, PortalCliente, Main, Clientes, Formulario, Pedidos, Repartidores, Productos | Pantallas |
| Service | PedidoService | Servicio en primer plano con notificaciones automáticas |
| Content Provider | PedidosProvider | Lectura de pedidos protegida con el permiso `LEER_PEDIDOS` |
| Broadcast Receiver | WifiReceiver | Avisa cuando el Wi-Fi se activa |

## Ejecución, pruebas y APK
- Ejecutar: abrir en Android Studio y correr `app`.
- Pruebas: `./gradlew test` y `./gradlew connectedAndroidTest` (requiere emulador).
- APK: **Build > Build App Bundle(s) / APK(s) > Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk`.
- Enlace externo: `adb shell am start -a android.intent.action.VIEW -d "pizzeria://pedido/2"`

## Limitaciones
- Datos y sesión en memoria: se reinician al cerrar el proceso.
- El código de recuperación se entrega por notificación (simula el correo).
- La entrega se simula a los 15 segundos de salir "En camino".