package cl.duoc.pizzeriaapp.datos

import cl.duoc.pizzeriaapp.datos.model.Bebida
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Pizza
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientesEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidosEnMemoria
import cl.duoc.pizzeriaapp.utilidades.Resultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositorioPedidosTest {

    private val clientes = RepositorioClientesEnMemoria()
    private val repo = RepositorioPedidosEnMemoria(clientes)
    private val pizza = Pizza("Margarita", 8500.0, listOf("Tomate"))
    private val bebida = Bebida("Bebida 1,5 L", 2500.0)

    private fun registrarAna(): Cliente {
        val r = clientes.registrar("Ana Pérez", "912345678", "ana@correo.cl", "Calle 1")
        check(r is Resultado.Exito)
        return r.valor
    }

    @Test
    fun registrar_conProductos_agregaElPedidoConId1() {
        val resultado = repo.registrar(registrarAna(), listOf(pizza, bebida))
        assertTrue(resultado is Resultado.Exito)
        assertEquals(1, repo.pedidos.value.size)
        assertEquals(1, repo.pedidos.value.first().id)
    }

    @Test
    fun registrar_sinProductos_devuelveError() {
        assertTrue(repo.registrar(registrarAna(), emptyList()) is Resultado.Error)
        assertTrue(repo.pedidos.value.isEmpty())
    }

    @Test
    fun registrar_clienteNoRegistrado_devuelveError() {
        val intruso = Cliente("Luis", "+56 (9) 1111-2222", "luis@correo.cl", "Calle 9")
        assertTrue(repo.registrar(intruso, listOf(pizza)) is Resultado.Error)
    }

    @Test
    fun eliminar_quitaElPedidoYNoRepiteIds() {
        val ana = registrarAna()
        repo.registrar(ana, listOf(pizza))
        repo.registrar(ana, listOf(bebida))
        assertTrue(repo.eliminar(2) is Resultado.Exito)
        val nuevo = repo.registrar(ana, listOf(pizza)) as Resultado.Exito
        assertEquals(3, nuevo.valor.id)
        assertTrue(repo.eliminar(99) is Resultado.Error)
    }
}