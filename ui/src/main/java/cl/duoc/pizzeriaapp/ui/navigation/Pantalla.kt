package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

/** Pantallas de la app: las usa el menú desplegable (título e ícono) y la navegación. */
enum class Pantalla(val titulo: String, val icono: ImageVector) {
    INICIO("Inicio", Icons.Default.Home),
    CLIENTES("Gestión de clientes", Icons.Default.Person),
    PRODUCTOS("Productos", Icons.Default.Star),
    PEDIDOS("Gestión de pedidos", Icons.Default.ShoppingCart)
}