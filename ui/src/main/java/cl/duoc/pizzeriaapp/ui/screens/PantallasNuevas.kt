package cl.duoc.pizzeriaapp.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Repartidor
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

/** Listado dinámico de pedidos con acciones para actualizar, cancelar y compartir. */
@Composable
fun PantallaPedidos(
    pedidos: List<PedidoUi>,
    destacado: Int?,
    onAvanzar: (Int) -> Unit,
    onCancelar: (Int) -> Unit,
    onCompartir: (PedidoUi) -> Unit,
    onExportar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(onClick = onExportar, modifier = Modifier.fillMaxWidth()) {
                Text("Exportar lista")
            }
        }
        // El pedido recibido por el enlace externo aparece primero.
        items(pedidos.sortedByDescending { it.id == destacado }, key = { it.id }) { pedido ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(pedido.cliente, style = MaterialTheme.typography.titleMedium)
                    Text("Pedido #${pedido.id} · ${pedido.estado} · ${pedido.total}")
                    Row {
                        TextButton(
                            onClick = { onAvanzar(pedido.id) },
                            enabled = !pedido.finalizado
                        ) { Text("Actualizar") }
                        TextButton(
                            onClick = { onCancelar(pedido.id) },
                            enabled = !pedido.finalizado
                        ) { Text("Cancelar") }
                        TextButton(onClick = { onCompartir(pedido) }) { Text("Compartir") }
                    }
                }
            }
        }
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