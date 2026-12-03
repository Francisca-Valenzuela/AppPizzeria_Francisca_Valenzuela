package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Bebida
import cl.duoc.pizzeriaapp.datos.model.Combo
import cl.duoc.pizzeriaapp.datos.model.Pizza
import cl.duoc.pizzeriaapp.datos.model.Producto
import kotlinx.coroutines.delay

/** Contrato de acceso al menú de productos. */
interface RepositorioProductos {
    suspend fun obtenerMenu(): List<Producto>
}

class RepositorioProductosEnMemoria : RepositorioProductos {

    private val menu: List<Producto> = listOf(
        Pizza("Margarita", 8500.0, listOf("Tomate", "Mozzarella", "Albahaca")),
        Pizza("Pepperoni", 9500.0, listOf("Pepperoni", "Mozzarella")),
        Pizza("Hawaiana", 9000.0, listOf("Jamón", "Piña", "Mozzarella")),
        Pizza("Cuatro quesos", 10500.0, listOf("Mozzarella", "Parmesano", "Gorgonzola", "Provolone")),
        Combo("Combo familiar", 13000.0, listOf("Pepperoni", "Mozzarella"), "Bebida 1,5 L"),
        Bebida("Bebida 1,5 L", 2500.0)
    )

    /** Simula una lectura desde red/disco sin bloquear la interfaz. */
    override suspend fun obtenerMenu(): List<Producto> {
        delay(RETARDO_MS)
        return menu
    }

    private companion object {
        const val RETARDO_MS = 500L
    }
}