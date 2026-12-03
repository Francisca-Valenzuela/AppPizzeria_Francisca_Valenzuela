package cl.duoc.pizzeriaapp.ui

import cl.duoc.pizzeriaapp.ui.viewmodel.ClienteForm
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoForm
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsIntegracionTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    /** uiState usa WhileSubscribed: se necesita un colector activo durante la prueba. */
    private fun TestScope.observar(entorno: EntornoPrueba) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            entorno.registro.uiState.collect {}
        }
    }

    private val anaValida = ClienteForm("Ana Pérez", "912345678", "ana@correo.cl", "Calle 1")

    // ---------- MainViewModel ----------

    @Test
    fun main_alIniciar_cargaDatosYGeneraElResumen() = runTest {
        val e = EntornoPrueba()
        assertTrue(e.main.uiState.value.cargando)

        advanceUntilIdle()

        val estado = e.main.uiState.value
        assertFalse(estado.cargando)
        assertEquals(2, estado.resumen.totalClientes)
        assertEquals(2, estado.resumen.totalPedidos)
    }

    @Test
    fun main_seActualizaCuandoRegistroViewModelRegistraUnCliente() = runTest {
        val e = EntornoPrueba()
        observar(e)
        advanceUntilIdle()

        e.registro.onClienteFormChange(anaValida)
        e.registro.registrarCliente()
        advanceUntilIdle()

        val resumen = e.main.uiState.value.resumen
        assertEquals(3, resumen.totalClientes)
        assertEquals("Ana Pérez", resumen.ultimoCliente)
    }

    // ---------- RegistroViewModel ----------

    @Test
    fun registro_clienteValido_apareceEnLaListaLimpiaElFormularioYAvisa() = runTest {
        val e = EntornoPrueba()
        observar(e)

        e.registro.onClienteFormChange(anaValida)
        e.registro.registrarCliente()

        val estado = e.registro.uiState.value
        assertTrue(estado.clientes.any { it.nombre == "Ana Pérez" })
        assertEquals(ClienteForm(), estado.clienteForm)
        assertEquals("Cliente Ana Pérez registrado.", e.registro.avisos.first())
    }

    @Test
    fun registro_correoInvalido_avisaElErrorYConservaElFormulario() = runTest {
        val e = EntornoPrueba()
        observar(e)
        val invalido = anaValida.copy(correo = "correo-malo")

        e.registro.onClienteFormChange(invalido)
        e.registro.registrarCliente()

        assertEquals(invalido, e.registro.uiState.value.clienteForm)
        assertTrue(e.registro.uiState.value.clientes.isEmpty())
        assertTrue(e.registro.avisos.first().contains("correo", ignoreCase = true))
    }

    @Test
    fun registro_pedidoSinSeleccion_noPuedeRegistrar() = runTest {
        val e = EntornoPrueba()
        observar(e)
        assertFalse(e.registro.uiState.value.pedidoForm.puedeRegistrar)
    }

    @Test
    fun registro_pedidoConClienteYProductos_creaElPedidoYLimpiaLaSeleccion() = runTest {
        val e = EntornoPrueba()
        observar(e)
        advanceUntilIdle() // carga el menú

        e.registro.onClienteFormChange(anaValida)
        e.registro.registrarCliente()
        val ana = e.registro.uiState.value.clientes.first { it.nombre == "Ana Pérez" }
        val menu = e.registro.uiState.value.menu

        e.registro.seleccionarCliente(ana)
        e.registro.alternarProducto(menu[0])
        e.registro.alternarProducto(menu[5])
        assertTrue(e.registro.uiState.value.pedidoForm.puedeRegistrar)

        e.registro.registrarPedido()

        val estado = e.registro.uiState.value
        assertEquals(PedidoForm(), estado.pedidoForm)
        val pedido = estado.pedidos.last()
        assertEquals("Ana Pérez", pedido.cliente)
        assertEquals(2, pedido.lineas.size)
    }

    // ---------- ConsultaViewModel ----------

    @Test
    fun consulta_cargaElMenuDeProductos() = runTest {
        val e = EntornoPrueba()
        assertTrue(e.consulta.uiState.value.cargando)

        advanceUntilIdle()

        assertFalse(e.consulta.uiState.value.cargando)
        assertEquals(6, e.consulta.uiState.value.menu.size)
    }
}