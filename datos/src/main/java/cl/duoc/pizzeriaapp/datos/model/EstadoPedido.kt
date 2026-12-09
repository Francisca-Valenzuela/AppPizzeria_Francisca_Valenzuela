package cl.duoc.pizzeriaapp.datos.model

/**
 * Estados posibles de un pedido.
 * [estaCompletado] indica si la preparación ya terminó.
 */
enum class EstadoPedido(val descripcion: String, val estaCompletado: Boolean) {
    EN_PREPARACION("En preparación", false),
    LISTO("Listo", true),
    EN_CAMINO("En camino", true),
    ENTREGADO("Entregado", true),
    CANCELADO("Cancelado", false)
}
