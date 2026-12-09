package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

/** Destinos de la app, con título e ícono. */
enum class Pantalla(val titulo: String, val icono: ImageVector) {
    INICIO("Inicio", Icons.Default.Home),
    NUEVO_PEDIDO("Nuevo pedido", Icons.Default.Add),
    PEDIDOS("Pedidos", Icons.Default.ShoppingCart),
    CLIENTES("Clientes", Icons.Default.Person),
    REPARTIDORES("Repartidores", Icons.Default.Place),
    PRODUCTOS("Productos", Icons.Default.Star)
}