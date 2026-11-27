package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.navigation.Pantalla

/**
 * Botón de la barra superior que abre un DropdownMenu con las funcionalidades clave.
 * Cada opción tiene un ícono; la pantalla actual se marca con un check.
 */
@Composable
fun MenuDesplegable(
    pantallaActual: Pantalla,
    onNavegar: (Pantalla) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(onClick = { expandido = true }) {
            Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Abrir menú")
        }
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Pantalla.entries.forEach { pantalla ->
                DropdownMenuItem(
                    text = { Text(pantalla.titulo) },
                    leadingIcon = { Icon(pantalla.icono, contentDescription = null) },
                    trailingIcon = {
                        if (pantalla == pantallaActual) {
                            Icon(Icons.Default.Check, contentDescription = "Pantalla actual")
                        }
                    },
                    onClick = {
                        expandido = false
                        onNavegar(pantalla)
                    }
                )
            }
        }
    }
}