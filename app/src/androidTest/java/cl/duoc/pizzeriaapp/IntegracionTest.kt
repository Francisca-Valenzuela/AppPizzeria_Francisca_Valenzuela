package cl.duoc.pizzeriaapp

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import org.junit.Assert.*
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class IntegracionTest {
    companion object {
        /** Permiso de notificaciones + sesión iniciada (las pantallas exigen login). */
        @BeforeClass @JvmStatic
        fun preparar() {
            if (Build.VERSION.SDK_INT >= 33) InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission("cl.duoc.pizzeriaapp", "android.permission.POST_NOTIFICATIONS")
            ApplicationProvider.getApplicationContext<PizzeriaApplication>()
                .contenedor.autenticador.iniciarSesion("admin", "Pizza2026")
        }
    }

    @get:Rule val regla = createAndroidComposeRule<MainActivity>()
    private val contexto: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun botonRepartidores_abreSuActividad() {
        regla.onNodeWithText("Repartidores").performScrollTo().performClick()
        regla.onNodeWithText("Seguimiento de repartidores").assertIsDisplayed()
    }

    @Test
    fun provider_entregaLasColumnas() {
        contexto.contentResolver.query(PedidosProvider.URI, null, null, null, null)!!.use {
            assertArrayEquals(arrayOf("_id", "cliente", "estado", "total"), it.columnNames)
        }
    }

    @Test
    fun enlaceExterno_abrePedidos() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("pizzeria://pedido/2"))
            .setPackage(contexto.packageName)
        ActivityScenario.launch<PedidosActivity>(intent).use { escenario ->
            escenario.onActivity { assertEquals("2", it.intent.data?.lastPathSegment) }
        }
    }

    @Test
    fun pedidoEnCamino_servicioNotifica() {
        val repo = (contexto as PizzeriaApplication).contenedor.repositorioPedidos
        regla.waitUntil(5_000) { repo.pedidos.value.isNotEmpty() }
        val id = repo.pedidos.value.first().id
        repo.cambiarEstado(id, EstadoPedido.EN_CAMINO)
        regla.waitUntil(5_000) { notificacionActiva(100 + id) }
    }

    @Test
    fun wifiActivado_receiverAvisa() {
        val intent = Intent(WifiManager.WIFI_STATE_CHANGED_ACTION)
            .putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_ENABLED)
        // El Toast del receiver necesita el hilo principal.
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            WifiReceiver().onReceive(contexto, intent)
        }
        regla.waitUntil(5_000) { notificacionActiva(2) }
    }

    private fun notificacionActiva(id: Int) =
        contexto.getSystemService(NotificationManager::class.java)
            .activeNotifications.any { it.id == id }
}
