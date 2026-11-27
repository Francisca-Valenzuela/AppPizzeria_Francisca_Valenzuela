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
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.utilidades.aPesos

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

@Composable
fun TarjetaCliente(cliente: Cliente, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = cliente.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = "Tel: ${cliente.telefono}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Correo: ${cliente.correo}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Dirección: ${cliente.direccion}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun TarjetaPedido(pedido: Pedido, modifier: Modifier = Modifier) {
    val totales = pedido.calcularTotal()
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = pedido.estado.descripcion,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(text = "Cliente: ${pedido.cliente.nombre}", style = MaterialTheme.typography.bodyMedium)
            pedido.productos.forEach { producto ->
                Text(
                    text = "• ${producto.nombre} — ${producto.precio.aPesos()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            FilaMonto("Subtotal", totales.subtotal.aPesos())
            if (totales.descuento > 0) {
                FilaMonto("Descuento", "-${totales.descuento.aPesos()}")
            }
            FilaMonto("IVA", totales.impuestos.aPesos())
            FilaMonto("Total", totales.total.aPesos(), destacado = true)
        }
    }
}

@Composable
private fun FilaMonto(etiqueta: String, monto: String, destacado: Boolean = false) {
    val estilo = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, style = estilo, fontWeight = if (destacado) FontWeight.Bold else null)
        Text(text = monto, style = estilo, fontWeight = if (destacado) FontWeight.Bold else null)
    }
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
