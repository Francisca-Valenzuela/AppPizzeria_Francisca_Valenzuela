package cl.duoc.pizzeriaapp.ui.screens


import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Repartidor
import cl.duoc.pizzeriaapp.ui.components.DialogoConfirmacion
import cl.duoc.pizzeriaapp.ui.components.TarjetaSeguimiento
import cl.duoc.pizzeriaapp.ui.components.TextoVacio
import cl.duoc.pizzeriaapp.ui.viewmodel.FiltrosPedidos
import cl.duoc.pizzeriaapp.ui.viewmodel.OrdenPedidos
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoUi

/** Estructura común: barra superior, botón volver, avisos y ancho máximo adaptable. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBase(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    contenido: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    if (onVolver != null) {
                        IconButton(onClick = onVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { margen ->
        Box(
            modifier = Modifier.fillMaxSize().padding(margen),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(Modifier.widthIn(max = 600.dp)) { contenido() }
        }
    }
}

/**
 * Pedidos: búsqueda, filtro por estado (categorías), orden y listado con
 * actualizar / cancelar / eliminar / compartir e historial de cada pedido.
 */
@Composable
fun PantallaPedidos(
    pedidos: List<PedidoUi>,
    filtros: FiltrosPedidos,
    destacado: Int?,
    onFiltros: (FiltrosPedidos) -> Unit,
    onAvanzar: (Int) -> Unit,
    onCancelar: (Int) -> Unit,
    onEliminar: (Int) -> Unit,
    onCompartir: (PedidoUi) -> Unit,
    onExportar: () -> Unit
) {
    var porEliminar by remember { mutableStateOf<PedidoUi?>(null) }
    // El pedido recibido por el enlace externo aparece primero; solo se reordena si cambia la lista.
    val ordenados = remember(pedidos, destacado) { pedidos.sortedByDescending { it.id == destacado } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = filtros.texto,
                onValueChange = { onFiltros(filtros.copy(texto = it)) },
                label = { Text("Buscar por cliente o N° de pedido") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(filtros.estado == null, { onFiltros(filtros.copy(estado = null)) }, { Text("Todos") })
                EstadoPedido.entries.forEach { e ->
                    FilterChip(filtros.estado == e, { onFiltros(filtros.copy(estado = e)) }, { Text(e.descripcion) })
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OrdenPedidos.entries.forEach { o ->
                    FilterChip(filtros.orden == o, { onFiltros(filtros.copy(orden = o)) }, { Text(o.etiqueta) })
                }
            }
        }
        item {
            Button(onClick = onExportar, modifier = Modifier.fillMaxWidth()) { Text("Exportar lista") }
        }
        if (ordenados.isEmpty()) item { TextoVacio("No hay pedidos con esos filtros.") }
        items(ordenados, key = { it.id }) { pedido ->
            TarjetaSeguimiento(pedido, Modifier.animateItem(), destacado = pedido.id == destacado) {
                TextButton(onClick = { onAvanzar(pedido.id) }, enabled = !pedido.finalizado) { Text("Actualizar") }
                TextButton(onClick = { onCancelar(pedido.id) }, enabled = !pedido.finalizado) { Text("Cancelar") }
                TextButton(onClick = { onCompartir(pedido) }) { Text("Compartir") }
                TextButton(onClick = { porEliminar = pedido }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    porEliminar?.let { p ->
        DialogoConfirmacion("¿Eliminar el pedido #${p.id} de ${p.cliente}?",
            onConfirmar = { onEliminar(p.id) }, onDescartar = { porEliminar = null })
    }
}

/** Seguimiento: muestra cada repartidor y sus pedidos en camino. */
@Composable
fun PantallaRepartidores(repartidores: List<Repartidor>, pedidos: List<Pedido>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(repartidores) { repartidor ->
            val enRuta = pedidos.filter {
                it.estado == EstadoPedido.EN_CAMINO && it.repartidor?.nombre == repartidor.nombre
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(repartidor.nombre, style = MaterialTheme.typography.titleMedium)
                    if (enRuta.isEmpty()) Text("Disponible")
                    enRuta.forEach { Text("En camino: #${it.id} a ${it.cliente.direccion}") }
                }
            }
        }
    }
}