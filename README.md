# PizzeriaApp – Aplicando Android UI (Exp 3 · Semana 8 · PMY2201)

App en Kotlin, Jetpack Compose y Material 3 para gestionar clientes, pedidos y repartidores.

## Arquitectura
MVVM en los módulos `:app`, `:ui`, `:datos` y `:utilidades`.

## Componentes
| Componente | Clase | Función |
|---|---|---|
| Activity | Main, Clientes, Formulario, Pedidos, Repartidores, Productos | Pantallas |
| Service | PedidoService | Servicio en primer plano que notifica "en camino" y "ha llegado" |
| Content Provider | PedidosProvider | Lectura de pedidos protegida con el permiso `LEER_PEDIDOS` |
| Broadcast Receiver | WifiReceiver | Avisa cuando el Wi-Fi se activa o la conexión pasa a Wi-Fi |

## Intents
- Explícitos: navegación entre actividades.
- Implícito: `ACTION_SEND` para compartir o exportar pedidos.
- Intent Filter de Activity: enlace `pizzeria://pedido/{id}`.
- Intent Filter del receiver: `CONNECTIVITY_CHANGE` y `WIFI_STATE_CHANGED`.

## Ejecución y pruebas
Abrir en Android Studio y ejecutar `app`.
Pruebas: `./gradlew test` y `./gradlew connectedAndroidTest` (esta última requiere un emulador o dispositivo).

Probar el enlace externo:
```
adb shell am start -a android.intent.action.VIEW -d "pizzeria://pedido/2"
```

## Evidencias
Las capturas de cada funcionalidad están en `Evidencias.docx`.

## Limitaciones
- Los datos están en memoria y se reinician al cerrar el proceso.
- La llegada del pedido se simula a los 15 segundos.
- El Content Provider es de solo lectura.