package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.ui.components.FormularioCliente
import cl.duoc.pizzeriaapp.ui.components.FormularioPedido
import cl.duoc.pizzeriaapp.ui.components.TarjetaCliente
import cl.duoc.pizzeriaapp.ui.components.TarjetaMenu
import cl.duoc.pizzeriaapp.ui.components.TarjetaPedido
import cl.duoc.pizzeriaapp.ui.components.TextoVacio
import cl.duoc.pizzeriaapp.ui.components.TituloSeccion
import cl.duoc.pizzeriaapp.ui.viewmodel.ClienteForm
import cl.duoc.pizzeriaapp.ui.viewmodel.ConsultaUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoForm
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoUi

/** Gestión de clientes: listado + formulario de registro (estado en RegistroViewModel). */
@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    form: ClienteForm,
    cargando: Boolean,
    onFormChange: (ClienteForm) -> Unit,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloSeccion("Clientes registrados") }
        if (clientes.isEmpty()) {
            if (!cargando) item { TextoVacio("Aún no hay clientes registrados.") }
        } else {
            items(clientes) { cliente -> TarjetaCliente(cliente) }
        }

        item { TituloSeccion("Registrar cliente") }
        item { FormularioCliente(form = form, onFormChange = onFormChange, onRegistrar = onRegistrar) }
    }
}

/** Productos: menú completo (estado en ConsultaViewModel). */
@Composable
fun PantallaProductos(
    estado: ConsultaUiState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloSeccion("Menú de la pizzería") }
        if (estado.cargando) {
            item { TextoVacio("Cargando menú...") }
        } else {
            item { TarjetaMenu(estado.menu) }
        }
    }
}

