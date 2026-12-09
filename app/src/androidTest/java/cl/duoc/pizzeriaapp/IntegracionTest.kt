package cl.duoc.pizzeriaapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class IntegracionTest {
    companion object {
        /** Evita que el diálogo de notificaciones tape la pantalla. */
        @BeforeClass @JvmStatic
        fun permisos() {
            if (Build.VERSION.SDK_INT >= 33) InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission("cl.duoc.pizzeriaapp", "android.permission.POST_NOTIFICATIONS")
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
}