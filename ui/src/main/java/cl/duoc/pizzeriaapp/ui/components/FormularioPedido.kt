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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.utilidades.aPesos

/**
 * Formulario para crear un pedido: se elige un cliente registrado y uno o más productos del menú.
 * [onRegistrar] devuelve true si el pedido quedó registrado; en ese caso se limpia la selección.
 */
@Composable
fun FormularioPedido(
    clientes: List<Cliente>,
    menu: List<Producto>,
    onRegistrar: (Cliente, List<Producto>) -> Boolean,
    modifier: Modifier = Modifier
) {
    var indiceCliente by remember { mutableIntStateOf(-1) }
    val seleccionados = remember { mutableStateListOf<Int>() }
    val clienteElegido = clientes.getOrNull(indiceCliente)

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Cliente", style = MaterialTheme.typography.titleMedium)
            if (clientes.isEmpty()) {
                TextoVacio("Registra un cliente para poder crear pedidos.")
            }
            clientes.forEachIndexed { indice, cliente ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = indice == indiceCliente,
                            onClick = { indiceCliente = indice },
                            role = Role.RadioButton
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = indice == indiceCliente, onClick = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = cliente.nombre, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Text(
                text = "Productos",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            menu.forEachIndexed { indice, producto ->
                val marcado = indice in seleccionados
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = marcado,
                            onValueChange = { activo ->
                                if (activo) seleccionados.add(indice) else seleccionados.remove(indice)
                            },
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
                onClick = {
                    if (clienteElegido != null) {
                        val productos = seleccionados.sorted().map { menu[it] }
                        if (onRegistrar(clienteElegido, productos)) {
                            seleccionados.clear()
                            indiceCliente = -1
                        }
                    }
                },
                enabled = clienteElegido != null && seleccionados.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Registrar pedido")
            }
        }
    }
}
