package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoUi
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.utilidades.aPesos
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 8.dp)
    )
}

@Composable
fun TextoVacio(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/** Tarjeta de cliente. Si se entregan [onEditar] y [onEliminar] muestra las acciones del CRUD. */
@Composable
fun TarjetaCliente(
    cliente: Cliente,
    modifier: Modifier = Modifier,
    onEditar: (() -> Unit)? = null,
    onEliminar: (() -> Unit)? = null
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = cliente.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = "Tel: ${cliente.telefono}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Correo: ${cliente.correo}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Dirección: ${cliente.direccion}", style = MaterialTheme.typography.bodyMedium)
            if (cliente.preferencias.isNotBlank()) {
                Text(text = "Preferencias: ${cliente.preferencias}", style = MaterialTheme.typography.bodyMedium)
            }
            if (onEditar != null && onEliminar != null) {
                Row {
                    TextButton(onClick = onEditar) { Text("Editar") }
                    TextButton(onClick = onEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

/**
 * Tarjeta de seguimiento de un pedido: detalle, estado e historial desplegable con fade.
 * [acciones] permite agregar botones (el portal del cliente no tiene acciones).
 */
@Composable
fun TarjetaSeguimiento(
    pedido: PedidoUi,
    modifier: Modifier = Modifier,
    destacado: Boolean = false,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    var verHistorial by rememberSaveable(pedido.id) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = if (destacado) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        else CardDefaults.cardColors()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#${pedido.id} · ${pedido.cliente}", style = MaterialTheme.typography.titleMedium)
                Text(pedido.estado, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            pedido.lineas.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            Text(pedido.detalle, style = MaterialTheme.typography.bodyMedium)
            pedido.notas?.let { Text("Entrega: $it", style = MaterialTheme.typography.bodyMedium) }
            pedido.repartidor?.let { Text("Repartidor: $it", style = MaterialTheme.typography.bodyMedium) }
            Text("Total: ${pedido.total}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = { verHistorial = !verHistorial }) {
                Text(if (verHistorial) "Ocultar historial" else "Ver historial (${pedido.historial.size})")
            }
            AnimatedVisibility(visible = verHistorial, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                Column {
                    pedido.historial.forEach {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(content = acciones)
        }
    }
}

/** Confirmación antes de eliminar: evita pérdidas de datos por un toque accidental. */
@Composable
fun DialogoConfirmacion(texto: String, onConfirmar: () -> Unit, onDescartar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDescartar,
        title = { Text("Confirmar eliminación") },
        text = { Text(texto) },
        confirmButton = {
            TextButton(onClick = { onConfirmar(); onDescartar() }) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDescartar) { Text("Cancelar") } }
    )
}


/** Menú de la pizzería: todos los productos en una sola tarjeta. */
@Composable
fun TarjetaMenu(menu: List<Producto>, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            menu.forEachIndexed { indice, producto ->
                if (indice > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${producto.nombre} (${producto.categoria.descripcion})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = producto.precio.aPesos(), style = MaterialTheme.typography.titleMedium)
                }
                if (producto.ingredientes.isNotEmpty()) {
                    Text(
                        text = producto.ingredientes.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
