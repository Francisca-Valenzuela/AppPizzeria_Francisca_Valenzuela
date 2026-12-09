package cl.duoc.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.ui.components.FormularioPedido
import cl.duoc.pizzeriaapp.ui.navigation.Pantalla
import cl.duoc.pizzeriaapp.ui.screens.*
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.viewmodel.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier

abstract class BaseActivity : ComponentActivity() {
    protected val contenedor get() = (application as PizzeriaApplication).contenedor
    protected val registro: RegistroViewModel by viewModels { contenedor.fabricaViewModels }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContextCompat.startForegroundService(this, Intent(this, PedidoService::class.java))
        setContent { PizzeriaAppTheme { Contenido() } }
    }

    @Composable abstract fun Contenido()
}

class MainActivity : BaseActivity() {
    private val main: MainViewModel by viewModels { contenedor.fabricaViewModels }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    @Composable override fun Contenido() {
        val estado by main.uiState.collectAsState()
        PantallaBase("Pizzería") {
            PantallaInicial(estado.resumen, estado.cargando, onNavegar = { destino ->
                val clase = when (destino) {
                    Pantalla.INICIO -> MainActivity::class.java
                    Pantalla.NUEVO_PEDIDO -> FormularioActivity::class.java
                    Pantalla.PEDIDOS -> PedidosActivity::class.java
                    Pantalla.CLIENTES -> ClientesActivity::class.java
                    Pantalla.REPARTIDORES -> RepartidoresActivity::class.java
                    Pantalla.PRODUCTOS -> ProductosActivity::class.java
                }
                startActivity(Intent(this, clase)) // Intent explícito
            })
        }
    }
}

class ClientesActivity : BaseActivity() {
    @Composable override fun Contenido() {
        val estado by registro.uiState.collectAsState()
        val snack = remember { SnackbarHostState() }
        LaunchedEffect(Unit) { registro.avisos.collect { snack.showSnackbar(it) } }
        PantallaBase("Clientes", ::finish, snack) {
            PantallaClientes(estado.clientes, estado.clienteForm, false,
                registro::onClienteFormChange, registro::registrarCliente)
        }
    }
}

class FormularioActivity : BaseActivity() {
    @Composable override fun Contenido() {
        val estado by registro.uiState.collectAsState()
        val snack = remember { SnackbarHostState() }
        LaunchedEffect(Unit) { registro.avisos.collect { snack.showSnackbar(it) } }
        PantallaBase("Nuevo pedido", ::finish, snack) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FormularioPedido(
                    clientes = estado.clientes, menu = estado.menu, form = estado.pedidoForm,
                    onSeleccionarCliente = { registro.seleccionarCliente(it) },
                    onAlternarProducto = { registro.alternarProducto(it) },
                    onNotas = { registro.cambiarNotas(it) },
                    onRegistrar = registro::registrarPedido
                )
            }
        }
    }
}

class ProductosActivity : BaseActivity() {
    private val consulta: ConsultaViewModel by viewModels { contenedor.fabricaViewModels }

    @Composable override fun Contenido() {
        val estado by consulta.uiState.collectAsState()
        PantallaBase("Productos", ::finish) { PantallaProductos(estado) }
    }
}

class RepartidoresActivity : BaseActivity() {
    @Composable override fun Contenido() {
        val repo = contenedor.repositorioPedidos
        val pedidos by repo.pedidos.collectAsState()
        PantallaBase("Seguimiento de repartidores", ::finish) {
            PantallaRepartidores(repo.repartidores, pedidos)
        }
    }
}

class PedidosActivity : BaseActivity() {
    @Composable override fun Contenido() {
        val estado by registro.uiState.collectAsState()
        val repo = contenedor.repositorioPedidos
        val destacado = intent.data?.lastPathSegment?.toIntOrNull() // enlace externo
        PantallaBase("Pedidos", ::finish) {
            PantallaPedidos(estado.pedidos, destacado,
                onAvanzar = { id ->
                    val actual = repo.pedidos.value.first { it.id == id }.estado
                    val siguiente = when (actual) {
                        EstadoPedido.EN_PREPARACION -> EstadoPedido.LISTO
                        EstadoPedido.LISTO -> EstadoPedido.EN_CAMINO
                        else -> EstadoPedido.ENTREGADO
                    }
                    repo.cambiarEstado(id, siguiente)
                },
                onCancelar = { repo.cambiarEstado(it, EstadoPedido.CANCELADO) },
                onCompartir = { compartir("Pedido #${it.id} de ${it.cliente}: ${it.estado}, total ${it.total}") },
                onExportar = ::exportar)
        }
    }

    private fun compartir(texto: String) { // Intent implícito
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, "Compartir pedido"))
    }

    private fun exportar() { // lee desde el Content Provider
        val texto = StringBuilder("id;cliente;estado;total\n")
        contentResolver.query(PedidosProvider.URI, null, null, null, null)?.use { c ->
            while (c.moveToNext()) texto.appendLine((0 until c.columnCount).joinToString(";") { c.getString(it) })
        }
        compartir(texto.toString())
    }
}