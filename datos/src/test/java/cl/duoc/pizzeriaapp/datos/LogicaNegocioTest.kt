package cl.duoc.pizzeriaapp.datos

import cl.duoc.pizzeriaapp.datos.logica.GeneradorResumen
import cl.duoc.pizzeriaapp.datos.logica.calcularTotales
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.datos.repositorio.CargadorDatosIniciales
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientesEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidosEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioProductosEnMemoria
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicaNegocioTest {

    @Test
    fun calcularTotales_aplicaIvaSinDescuentoConPocasPizzas() {
        assertEquals(11900.0, calcularTotales(subtotal = 10000.0, cantidadPizzas = 1).total, 0.01)
    }

    @Test
    fun calcularTotales_aplicaDescuentoPorVolumen() {
        // 4 pizzas > 3: 10 % -> 40000 - 4000 = 36000 + IVA 19 % = 42840
        assertEquals(42840.0, calcularTotales(subtotal = 40000.0, cantidadPizzas = 4).total, 0.01)
    }

    @Test
    fun mensajeDeResumen_incluyeTotalesYUltimoCliente() {
        val mensaje = ResumenPizzeria(totalClientes = 2, totalPedidos = 3, ultimoCliente = "Ana").mensaje()
        assertTrue(mensaje.contains("2 clientes"))
        assertTrue(mensaje.contains("3 pedidos"))
        assertTrue(mensaje.contains("Ana"))
    }

    @Test
    fun cargadorYGenerador_dejanDosClientesYDosPedidos() = runTest {
        val clientes = RepositorioClientesEnMemoria()
        val productos = RepositorioProductosEnMemoria()
        val pedidos = RepositorioPedidosEnMemoria(clientes)

        CargadorDatosIniciales(clientes, pedidos, productos)()
        val resumen = GeneradorResumen(clientes, pedidos).generar()

        assertEquals(2, resumen.totalClientes)
        assertEquals(2, resumen.totalPedidos)
        assertEquals("Diego Fuentes", resumen.ultimoCliente)
    }
}