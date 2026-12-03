package cl.duoc.pizzeriaapp.datos.logica

import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientes
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Arma el resumen de la pantalla de inicio a partir de los repositorios. */
class GeneradorResumen(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos
) {
    /** Emite cada vez que cambian los clientes o los pedidos. */
    val cambiosDeDatos: Flow<Unit> =
        combine(clientes.clientes, pedidos.pedidos) { _, _ -> }

    /** Simula un cálculo que toma tiempo, sin bloquear la UI. */
    suspend fun generar(): ResumenPizzeria {
        delay(RETARDO_RESUMEN_MS)
        val listaClientes = clientes.clientes.value
        return ResumenPizzeria(
            totalClientes = listaClientes.size,
            totalPedidos = pedidos.pedidos.value.size,
            ultimoCliente = listaClientes.lastOrNull()?.nombre
        )
    }

    private companion object {
        const val RETARDO_RESUMEN_MS = 1000L
    }
}