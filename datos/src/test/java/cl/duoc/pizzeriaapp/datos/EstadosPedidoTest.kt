package cl.duoc.pizzeriaapp.datos

import cl.duoc.pizzeriaapp.datos.model.*
import cl.duoc.pizzeriaapp.datos.repositorio.*
import cl.duoc.pizzeriaapp.utilidades.Resultado
import org.junit.Assert.*
import org.junit.Test

/** Verifica el cambio de estado, la asignación de repartidor y las notas. */
class EstadosPedidoTest {
    private val clientes = RepositorioClientesEnMemoria()
    private val pedidos = RepositorioPedidosEnMemoria(clientes)

    private fun crearPedido() {
        val cliente = (clientes.registrar("Ana", "912345678", "ana@correo.cl", "Calle 1")
                as Resultado.Exito).valor
        pedidos.registrar(cliente, listOf(Pizza("Margarita", 8500.0, emptyList())), "Timbre 2")
    }

    @Test
    fun enCamino_asignaRepartidorYConservaNotas() {
        crearPedido()
        pedidos.cambiarEstado(1, EstadoPedido.EN_CAMINO)
        val p = pedidos.pedidos.value.single()
        assertEquals(EstadoPedido.EN_CAMINO, p.estado)
        assertNotNull(p.repartidor)
        assertEquals("Timbre 2", p.notas)
    }

    @Test
    fun cancelar_mantieneElPedidoComoCancelado() {
        crearPedido()
        pedidos.cambiarEstado(1, EstadoPedido.CANCELADO)
        assertEquals(EstadoPedido.CANCELADO, pedidos.pedidos.value.single().estado)
    }
}