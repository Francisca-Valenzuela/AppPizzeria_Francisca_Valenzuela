package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.ui.components.DialogoConfirmacion
import cl.duoc.pizzeriaapp.ui.components.FormularioCliente
import cl.duoc.pizzeriaapp.ui.components.TarjetaCliente
import cl.duoc.pizzeriaapp.ui.components.TarjetaMenu
import cl.duoc.pizzeriaapp.ui.components.TextoVacio
import cl.duoc.pizzeriaapp.ui.components.TituloSeccion
import cl.duoc.pizzeriaapp.ui.viewmodel.ClienteForm
import cl.duoc.pizzeriaapp.ui.viewmodel.ConsultaUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.FiltrosClientes
import cl.duoc.pizzeriaapp.ui.viewmodel.OrdenClientes
import kotlinx.coroutines.launch

/** Gestión de clientes: formulario (crear/editar), búsqueda, orden y listado con editar/eliminar. */
@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    filtros: FiltrosClientes,
    form: ClienteForm,
    editando: Boolean,
    onFiltros: (FiltrosClientes) -> Unit,
    onFormChange: (ClienteForm) -> Unit,
    onGuardar: () -> Unit,
    onCancelarEdicion: () -> Unit,
    onEditar: (Cliente) -> Unit,
    onEliminar: (Cliente) -> Unit,
    modifier: Modifier = Modifier
) {
    var porEliminar by remember { mutableStateOf<Cliente?>(null) }
    val lista = rememberLazyListState()
    val alcance = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = lista,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloSeccion(if (editando) "Editar cliente" else "Registrar cliente") }
        item {
            FormularioCliente(
                form = form, onFormChange = onFormChange, onRegistrar = onGuardar,
                editando = editando, onCancelar = onCancelarEdicion
            )
        }

        item { TituloSeccion("Clientes registrados") }
        item {
            OutlinedTextField(
                value = filtros.texto,
                onValueChange = { onFiltros(filtros.copy(texto = it)) },
                label = { Text("Buscar por nombre, correo o teléfono") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OrdenClientes.entries.forEach { orden ->
                    FilterChip(
                        selected = filtros.orden == orden,
                        onClick = { onFiltros(filtros.copy(orden = orden)) },
                        label = { Text(orden.etiqueta) }
                    )
                }
            }
        }
        if (clientes.isEmpty()) {
            item { TextoVacio("No hay clientes que coincidan.") }
        }
        items(clientes, key = { "${it.nombre}|${it.correo}" }) { cliente ->
            TarjetaCliente(
                cliente,
                Modifier.animateItem(),
                onEditar = {
                    onEditar(cliente)
                    alcance.launch { lista.animateScrollToItem(0) } // sube al formulario
                },
                onEliminar = { porEliminar = cliente }
            )
        }
    }

    porEliminar?.let { c ->
        DialogoConfirmacion("¿Eliminar a ${c.nombre}? Esta acción no se puede deshacer.",
            onConfirmar = { onEliminar(c) }, onDescartar = { porEliminar = null })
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

