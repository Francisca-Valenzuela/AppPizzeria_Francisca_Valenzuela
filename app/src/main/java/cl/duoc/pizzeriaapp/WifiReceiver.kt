package cl.duoc.pizzeriaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.util.Log
import android.widget.Toast

/** Avisa cuando el Wi-Fi se activa o la conexión activa pasa a ser Wi-Fi. */
class WifiReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val porWifi = cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val wifiActivado = intent.action == WifiManager.WIFI_STATE_CHANGED_ACTION &&
                intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1) == WifiManager.WIFI_STATE_ENABLED

        Log.d("PizzeriaWifi", "accion=${intent.action} porWifi=$porWifi wifiActivado=$wifiActivado")

        if (porWifi || wifiActivado) {
            val texto = "Wi-Fi conectado: puedes sincronizar los pedidos"
            Toast.makeText(context, texto, Toast.LENGTH_LONG).show()
            PedidoService.notificar(context, 2, texto)
        }
    }
}