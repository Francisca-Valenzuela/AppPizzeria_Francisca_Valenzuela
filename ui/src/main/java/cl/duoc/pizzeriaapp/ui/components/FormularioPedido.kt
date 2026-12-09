package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoForm
import cl.duoc.pizzeriaapp.utilidades.aPesos

/** Formulario de pedido sin estado propio. */
@Composable
fun FormularioPedido(
    clientes: List<Cliente>,
    menu: List<Producto>,
    form: PedidoForm,
    onSeleccionarCliente: (Cliente) -> Unit,
    onAlternarProducto: (Producto) -> Unit,
    onNotas: (String) -> Unit,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Cliente", style = MaterialTheme.typography.titleMedium)
            if (clientes.isEmpty()) TextoVacio("Registra un cliente para poder crear pedidos.")
            clientes.forEach { cliente ->
                val elegido = cliente == form.cliente
                Row(
                    modifier = Modifier.fillMaxWidth().selectable(
                        selected = elegido,
                        onClick = { onSeleccionarCliente(cliente) },
                        role = Role.RadioButton
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = elegido, onClick = null)
                    Spacer(Modifier.width(8.dp))
                    Text(cliente.nombre)
                }
            }

            Text("Productos", style = MaterialTheme.typography.titleMedium)
            menu.forEach { producto ->
                val marcado = producto in form.productos
                Row(
                    modifier = Modifier.fillMaxWidth().toggleable(
                        value = marcado,
                        onValueChange = { onAlternarProducto(producto) },
                        role = Role.Checkbox
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = marcado, onCheckedChange = null)
                    Spacer(Modifier.width(8.dp))
                    Text("${producto.nombre} — ${producto.precio.aPesos()}")
                }
            }

            OutlinedTextField(
                value = form.notas,
                onValueChange = onNotas,
                label = { Text("Indicaciones de entrega") },
                isError = form.notas.length > 100,
                supportingText = { Text("${form.notas.length}/100") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onRegistrar,
                enabled = form.puedeRegistrar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar pedido")
            }
        }
    }
}