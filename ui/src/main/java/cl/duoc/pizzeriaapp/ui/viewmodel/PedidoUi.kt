package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.utilidades.aPesos

/** Pedido listo para mostrar en la vista. */
data class PedidoUi(
    val id: Int,
    val estado: String,
    val cliente: String,
    val lineas: List<String>,
    val subtotal: String,
    val descuento: String?,
    val iva: String,
    val total: String,
    val finalizado: Boolean
)

fun Pedido.aPedidoUi(): PedidoUi {
    val totales = calcularTotal()
    return PedidoUi(
        id = id,
        estado = estado.descripcion,
        cliente = cliente.nombre,
        lineas = productos.map { "• ${it.nombre} — ${it.precio.aPesos()}" },
        subtotal = totales.subtotal.aPesos(),
        descuento = totales.descuento.takeIf { it > 0 }?.let { "-${it.aPesos()}" },
        iva = totales.impuestos.aPesos(),
        total = totales.total.aPesos(),
        finalizado = estado == EstadoPedido.ENTREGADO || estado == EstadoPedido.CANCELADO
    )
}