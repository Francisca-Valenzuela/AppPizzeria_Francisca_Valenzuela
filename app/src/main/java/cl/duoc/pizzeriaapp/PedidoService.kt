package cl.duoc.pizzeriaapp

import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.datos.logica.mensajePromocion
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import kotlinx.coroutines.*
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Servicio en primer plano que vigila los pedidos y envía notificaciones automáticas
 * según condiciones predefinidas:
 * - Pedido "En camino"            → aviso al cliente.
 * - 10 s después                  → "tu pedido llega en unos minutos" (próximo a ser entregado).
 * - 15 s después                  → se marca "Entregado" y avisa la llegada (entrega simulada).
 * - Pedido en preparación > 1 min → recordatorio al personal.
 * - Promoción vigente             → aviso de promoción al iniciar.
 */
class PedidoService : Service() {
    private val scope = MainScope()
    private val receiver = WifiReceiver()

    override fun onCreate() {
        super.onCreate()
        ServiceCompat.startForeground(this, 1, aviso(this, "Seguimiento de pedidos activo"),
            if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0)
        // Intent Filter del Broadcast Receiver
        ContextCompat.registerReceiver(this, receiver,
            IntentFilter().apply {
                addAction("android.net.conn.CONNECTIVITY_CHANGE")
                addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            }, ContextCompat.RECEIVER_NOT_EXPORTED)

        mensajePromocion(LocalDate.now())?.let { notificar(this, ID_PROMOCION, it) }

        val repo = (application as PizzeriaApplication).contenedor.repositorioPedidos
        fun sigueEnCamino(id: Int) = repo.pedidos.value.any { it.id == id && it.estado == EstadoPedido.EN_CAMINO }

        val previos = mutableMapOf<Int, EstadoPedido>()
        scope.launch {
            repo.pedidos.collect { lista ->
                lista.forEach { p ->
                    if (previos.put(p.id, p.estado) == p.estado) return@forEach
                    when (p.estado) {
                        EstadoPedido.EN_CAMINO -> {
                            notificar(this@PedidoService, 100 + p.id, "${p.cliente.nombre}: tu pedido va en camino")
                            launch {
                                delay(10_000)
                                if (sigueEnCamino(p.id)) notificar(this@PedidoService, 100 + p.id,
                                    "${p.cliente.nombre}: tu pedido llega en unos minutos")
                                delay(5_000)
                                if (sigueEnCamino(p.id)) repo.cambiarEstado(p.id, EstadoPedido.ENTREGADO)
                            }
                        }
                        EstadoPedido.ENTREGADO ->
                            notificar(this@PedidoService, 100 + p.id, "${p.cliente.nombre}: tu pedido ha llegado")
                        else -> Unit
                    }
                }
            }
        }

        // Recordatorio de pedidos demorados (revisión periódica, sin bloquear la UI).
        val recordados = mutableSetOf<Int>()
        scope.launch {
            while (isActive) {
                delay(15_000)
                val ahora = LocalDateTime.now()
                repo.pedidos.value
                    .filter { it.estado == EstadoPedido.EN_PREPARACION && it.id !in recordados }
                    .filter { p -> p.creadoEn?.let { Duration.between(it, ahora).seconds >= 60 } == true }
                    .forEach { p ->
                        recordados += p.id
                        notificar(this@PedidoService, 200 + p.id,
                            "Recordatorio: el pedido #${p.id} de ${p.cliente.nombre} lleva más de 1 minuto en preparación")
                    }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_NOT_STICKY
    override fun onTimeout(startId: Int, fgsType: Int) = stopSelf()
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        unregisterReceiver(receiver)
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CANAL = "pedidos"
        const val ID_PROMOCION = 3
        const val ID_CODIGO = 4

        fun crearCanal(c: Context) {
            if (Build.VERSION.SDK_INT >= 26) c.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(NotificationChannel(CANAL, "Pedidos", NotificationManager.IMPORTANCE_DEFAULT))
        }

        fun aviso(c: Context, texto: String): Notification = NotificationCompat.Builder(c, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("PizzeriaApp").setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .build()

        /** Si el usuario negó el permiso, Android descarta la notificación sin cerrar la app. */
        fun notificar(c: Context, id: Int, texto: String) =
            c.getSystemService(NotificationManager::class.java).notify(id, aviso(c, texto))
    }
}