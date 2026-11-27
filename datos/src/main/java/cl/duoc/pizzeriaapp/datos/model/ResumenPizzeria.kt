package cl.duoc.pizzeriaapp.datos.model

/**
 * Resumen de los datos registrados en la pizzería.
 * [mensaje] arma el texto que se muestra en la pantalla inicial.
 */
data class ResumenPizzeria(
    val totalClientes: Int = 0,
    val totalPedidos: Int = 0,
    val ultimoCliente: String? = null
) {
    fun mensaje(): String {
        val clientes = if (totalClientes == 1) "1 cliente registrado" else "$totalClientes clientes registrados"
        val pedidos = if (totalPedidos == 1) "1 pedido realizado" else "$totalPedidos pedidos realizados"
        val ultimo = if (ultimoCliente != null) {
            "El último cliente registrado es $ultimoCliente."
        } else {
            "Todavía no hay clientes registrados."
        }
        return "Hay $clientes y $pedidos. $ultimo"
    }
}
