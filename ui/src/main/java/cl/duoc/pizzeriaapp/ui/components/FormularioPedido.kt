package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoForm
import cl.duoc.pizzeriaapp.utilidades.aPesos

/** Formulario de pedido sin estado propio: la selección vive en el ViewModel. */
@Composable
fun FormularioPedido(
    clientes: List<Cliente>,
    menu: List<Producto>,
    form: PedidoForm,
    onSeleccionarCliente: (Cliente) -> Unit,
    onAlternarProducto: (Producto) -> Unit,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Cliente", style = MaterialTheme.typography.titleMedium)
            if (clientes.isEmpty()) {
                TextoVacio("Registra un cliente para poder crear pedidos.")
            }
            clientes.forEach { cliente ->
                val elegido = cliente == form.cliente
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = elegido,
                            onClick = { onSeleccionarCliente(cliente) },
                            role = Role.RadioButton
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = elegido, onClick = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = cliente.nombre, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Text(
                text = "Productos",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            menu.forEach { producto ->
                val marcado = producto in form.productos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = marcado,
                            onValueChange = { onAlternarProducto(producto) },
                            role = Role.Checkbox
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = marcado, onCheckedChange = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${producto.nombre} — ${producto.precio.aPesos()}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Button(
                onClick = onRegistrar,
                enabled = form.puedeRegistrar,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Registrar pedido")
            }
        }
    }
}