package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.Repartidor
import cl.duoc.pizzeriaapp.utilidades.Resultado
import cl.duoc.pizzeriaapp.utilidades.ejecutarSeguro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Contrato de acceso a pedidos. */
interface RepositorioPedidos {
    val pedidos: StateFlow<List<Pedido>>
    val repartidores: List<Repartidor>
    fun registrar(cliente: Cliente, productos: List<Producto>, notas: String? = null): Resultado<Pedido>
    fun cambiarEstado(id: Int, estado: EstadoPedido)
}

/** Implementación en memoria. Depende de la interfaz de clientes (DIP). */
class RepositorioPedidosEnMemoria(
    private val repositorioClientes: RepositorioClientes
) : RepositorioPedidos {

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    override val repartidores: List<Repartidor> = listOf(
        Repartidor("Luis Soto", "911111111", "luis@pizzeria.cl", 1.5),
        Repartidor("Ana Vidal", "922222222", "ana@pizzeria.cl", 2.3)
    )

    override fun registrar(cliente: Cliente, productos: List<Producto>, notas: String?): Resultado<Pedido> {
        if (cliente !in repositorioClientes.clientes.value) {
            return Resultado.Error("El cliente no está registrado.")
        }
        return synchronized(this) {
            val resultado = ejecutarSeguro {
                Pedido(id = _pedidos.value.size + 1, cliente = cliente, productos = productos, notas = notas)
            }
            if (resultado is Resultado.Exito) {
                _pedidos.update { it + resultado.valor }
            }
            resultado
        }
    }

    /** Crea una copia del pedido para que el StateFlow detecte el cambio. */
    override fun cambiarEstado(id: Int, estado: EstadoPedido) {
        _pedidos.update { lista ->
            lista.map { p ->
                if (p.id != id) {
                    p
                } else {
                    val repartidor = if (estado == EstadoPedido.EN_CAMINO) {
                        repartidores[id % repartidores.size]
                    } else {
                        p.repartidor
                    }
                    Pedido(p.id, p.cliente, p.productos, p.notas, estado, repartidor, p.fecha)
                }
            }
        }
    }
}