package cl.duoc.pizzeriaapp

import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import kotlinx.coroutines.*
import android.net.wifi.WifiManager

class PedidoService : Service() {
    private val scope = MainScope()
    private val receiver = WifiReceiver()

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(CANAL, "Pedidos", NotificationManager.IMPORTANCE_DEFAULT))
        ServiceCompat.startForeground(this, 1, aviso(this, "Seguimiento de pedidos activo"),
            if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0)
        // Intent Filter del Broadcast Receiver
        ContextCompat.registerReceiver(this, receiver,
            IntentFilter().apply {
                addAction("android.net.conn.CONNECTIVITY_CHANGE")
                addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            }, ContextCompat.RECEIVER_NOT_EXPORTED)

        val repo = (application as PizzeriaApplication).contenedor.repositorioPedidos
        val previos = mutableMapOf<Int, EstadoPedido>()
        scope.launch {
            repo.pedidos.collect { lista ->
                lista.forEach { p ->
                    if (previos.put(p.id, p.estado) == p.estado) return@forEach
                    if (p.estado == EstadoPedido.EN_CAMINO) {
                        notificar(this@PedidoService, 100 + p.id, "${p.cliente.nombre}: tu pedido va en camino")
                        launch { // llegada simulada
                            delay(15_000)
                            if (repo.pedidos.value.any { it.id == p.id && it.estado == EstadoPedido.EN_CAMINO })
                                repo.cambiarEstado(p.id, EstadoPedido.ENTREGADO)
                        }
                    }
                    if (p.estado == EstadoPedido.ENTREGADO)
                        notificar(this@PedidoService, 100 + p.id, "${p.cliente.nombre}: tu pedido ha llegado")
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
        fun aviso(c: Context, texto: String): Notification = NotificationCompat.Builder(c, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("PizzeriaApp").setContentText(texto).build()
        fun notificar(c: Context, id: Int, texto: String) =
            c.getSystemService(NotificationManager::class.java).notify(id, aviso(c, texto))
    }
}