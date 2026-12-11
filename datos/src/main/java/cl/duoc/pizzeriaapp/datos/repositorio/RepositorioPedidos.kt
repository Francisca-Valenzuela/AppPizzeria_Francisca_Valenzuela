package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.datos.model.EventoPedido
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.Repartidor
import cl.duoc.pizzeriaapp.datos.model.Tamano
import cl.duoc.pizzeriaapp.utilidades.Resultado
import cl.duoc.pizzeriaapp.utilidades.ejecutarSeguro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime

/** Contrato de acceso a pedidos (CRUD + historial de cada pedido). */
interface RepositorioPedidos {
    val pedidos: StateFlow<List<Pedido>>
    val repartidores: List<Repartidor>
    fun registrar(
        cliente: Cliente,
        productos: List<Producto>,
        notas: String? = null,
        tamano: Tamano = Tamano.MEDIANA,
        extras: List<String> = emptyList()
    ): Resultado<Pedido>
    fun cambiarEstado(id: Int, estado: EstadoPedido)
    fun eliminar(id: Int): Resultado<Unit>
    /** Mantiene los pedidos apuntando al cliente después de editar sus datos. */
    fun reemplazarCliente(anterior: Cliente, nuevo: Cliente)
}

/** Implementación en memoria. Depende de la interfaz de clientes (DIP). */
class RepositorioPedidosEnMemoria(
    private val repositorioClientes: RepositorioClientes
) : RepositorioPedidos {

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    /** Contador propio: al eliminar pedidos los ids nunca se repiten. */
    private var ultimoId = 0

    override val repartidores: List<Repartidor> = listOf(
        Repartidor("Luis Soto", "911111111", "luis@pizzeria.cl", 1.5),
        Repartidor("Ana Vidal", "922222222", "ana@pizzeria.cl", 2.3)
    )

    override fun registrar(
        cliente: Cliente,
        productos: List<Producto>,
        notas: String?,
        tamano: Tamano,
        extras: List<String>
    ): Resultado<Pedido> {
        if (cliente !in repositorioClientes.clientes.value) {
            return Resultado.Error("El cliente no está registrado.")
        }
        return synchronized(this) {
            val resultado = ejecutarSeguro {
                Pedido(
                    id = ultimoId + 1, cliente = cliente, productos = productos, notas = notas,
                    tamano = tamano, extras = extras,
                    historial = listOf(EventoPedido(LocalDateTime.now(), "Pedido registrado · ${EstadoPedido.EN_PREPARACION.descripcion}"))
                )
            }
            if (resultado is Resultado.Exito) {
                ultimoId++
                _pedidos.update { it + resultado.valor }
            }
            resultado
        }
    }

    /** Cambia el estado, asigna repartidor al salir "En camino" y lo deja registrado en el historial. */
    override fun cambiarEstado(id: Int, estado: EstadoPedido) {
        _pedidos.update { lista ->
            lista.map { p ->
                if (p.id != id || p.estado == estado) {
                    p
                } else {
                    val repartidor = if (estado == EstadoPedido.EN_CAMINO) repartidorMenosOcupado(lista) else p.repartidor
                    val evento = if (estado == EstadoPedido.EN_CAMINO) {
                        "${estado.descripcion} · asignado a ${repartidor?.nombre}"
                    } else {
                        estado.descripcion
                    }
                    p.copiar(estado = estado, repartidor = repartidor, evento = evento)
                }
            }
        }
    }

    /** Asigna el repartidor con menos pedidos en camino (coordinación de entregas). */
    private fun repartidorMenosOcupado(lista: List<Pedido>): Repartidor =
        repartidores.minBy { r ->
            lista.count { it.estado == EstadoPedido.EN_CAMINO && it.repartidor?.nombre == r.nombre }
        }

    override fun eliminar(id: Int): Resultado<Unit> {
        var existia = false
        _pedidos.update { lista ->
            existia = lista.any { it.id == id }
            lista.filterNot { it.id == id }
        }
        return if (existia) Resultado.Exito(Unit) else Resultado.Error("El pedido #$id ya no existe.")
    }

    override fun reemplazarCliente(anterior: Cliente, nuevo: Cliente) {
        _pedidos.update { lista -> lista.map { if (it.cliente == anterior) it.copiar(cliente = nuevo) else it } }
    }
}