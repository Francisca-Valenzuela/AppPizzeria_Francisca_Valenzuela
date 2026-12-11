package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.INGREDIENTES_EXTRA
import cl.duoc.pizzeriaapp.datos.model.PRECIO_EXTRA
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.Tamano
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoForm
import cl.duoc.pizzeriaapp.utilidades.aPesos

/**
 * Formulario de pedido sin estado propio: cliente, tipo de pizza, tamaño, ingredientes extra
 * y preferencias de entrega, con validación en tiempo real.
 */
@Composable
fun FormularioPedido(
    clientes: List<Cliente>,
    menu: List<Producto>,
    form: PedidoForm,
    onSeleccionarCliente: (Cliente) -> Unit,
    onAlternarProducto: (Producto) -> Unit,
    onTamano: (Tamano) -> Unit,
    onAlternarExtra: (String) -> Unit,
    onNotas: (String) -> Unit,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notasLargas = form.notas.length > 100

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
            if (form.cliente == null) MensajeError("Selecciona un cliente")

            Text("Tipo de pizza y productos", style = MaterialTheme.typography.titleMedium)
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
                    Column {
                        Text("${producto.nombre} — ${producto.precio.aPesos()}")
                        if (producto.ingredientes.isNotEmpty()) {
                            Text(
                                producto.ingredientes.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (form.productos.isEmpty()) MensajeError("Elige al menos un producto")

            Text("Tamaño", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tamano.entries.forEach { t ->
                    FilterChip(selected = form.tamano == t, onClick = { onTamano(t) }, label = { Text(t.descripcion) })
                }
            }

            Text("Ingredientes extra (+${PRECIO_EXTRA.aPesos()} c/u)", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                INGREDIENTES_EXTRA.forEach { extra ->
                    FilterChip(selected = extra in form.extras, onClick = { onAlternarExtra(extra) }, label = { Text(extra) })
                }
            }

            OutlinedTextField(
                value = form.notas,
                onValueChange = onNotas,
                label = { Text("Preferencias de entrega") },
                placeholder = { Text("Ej: tocar timbre, dejar en conserjería") },
                isError = notasLargas,
                supportingText = {
                    Text(if (notasLargas) "Máximo 100 caracteres (${form.notas.length}/100)"
                    else "${form.notas.length}/100")
                },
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

@Composable
private fun MensajeError(texto: String) = Text(
    texto,
    color = MaterialTheme.colorScheme.error,
    style = MaterialTheme.typography.bodySmall
)