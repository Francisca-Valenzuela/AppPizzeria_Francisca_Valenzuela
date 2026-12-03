package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.utilidades.Resultado
import cl.duoc.pizzeriaapp.utilidades.ejecutarSeguro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Contrato de acceso a pedidos. */
interface RepositorioPedidos {
    val pedidos: StateFlow<List<Pedido>>
    fun registrar(cliente: Cliente, productos: List<Producto>): Resultado<Pedido>
}

/** Implementación en memoria. Depende de la interfaz de clientes (DIP), no de su implementación. */
class RepositorioPedidosEnMemoria(
    private val repositorioClientes: RepositorioClientes
) : RepositorioPedidos {

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    override fun registrar(cliente: Cliente, productos: List<Producto>): Resultado<Pedido> {
        if (cliente !in repositorioClientes.clientes.value) {
            return Resultado.Error("El cliente no está registrado.")
        }
        return synchronized(this) {
            val resultado = ejecutarSeguro {
                Pedido(id = _pedidos.value.size + 1, cliente = cliente, productos = productos)
            }
            if (resultado is Resultado.Exito) {
                _pedidos.update { it + resultado.valor }
            }
            resultado
        }
    }
}