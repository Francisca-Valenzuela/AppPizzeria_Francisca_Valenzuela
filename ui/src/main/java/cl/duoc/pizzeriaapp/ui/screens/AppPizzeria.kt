package cl.duoc.pizzeriaapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.ui.components.IndicadorProgreso
import cl.duoc.pizzeriaapp.ui.components.MenuDesplegable
import cl.duoc.pizzeriaapp.ui.navigation.Pantalla
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.viewmodel.PizzeriaViewModel

/** Duración de cada fade: primero sale la pantalla actual y después entra la nueva. */
private const val DURACION_FADE_MS = 300

/** Observa los LiveData del [PizzeriaViewModel] y delega el dibujo en [ContenidoAppPizzeria]. */
@Composable
fun AppPizzeria(viewModel: PizzeriaViewModel, modifier: Modifier = Modifier) {
    val clientes by viewModel.clientes.observeAsState(emptyList())
    val pedidos by viewModel.pedidos.observeAsState(emptyList())
    val resumen by viewModel.resumen.observeAsState(ResumenPizzeria())
    val cargando by viewModel.cargando.observeAsState(true)
    val mensajeProgreso by viewModel.mensajeProgreso.observeAsState("Cargando datos...")
    val aviso by viewModel.aviso.observeAsState()

    ContenidoAppPizzeria(
        clientes = clientes,
        pedidos = pedidos,
        menu = viewModel.menu,
        resumen = resumen,
        cargando = cargando,
        mensajeProgreso = mensajeProgreso,
        aviso = aviso,
        onAvisoMostrado = viewModel::avisoMostrado,
        onRegistrarCliente = viewModel::registrarCliente,
        onRegistrarPedido = viewModel::registrarPedido,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoAppPizzeria(
    clientes: List<Cliente>,
    pedidos: List<Pedido>,
    menu: List<Producto>,
    resumen: ResumenPizzeria,
    cargando: Boolean,
    mensajeProgreso: String,
    aviso: String?,
    onAvisoMostrado: () -> Unit,
    onRegistrarCliente: (String, String, String, String) -> Boolean,
    onRegistrarPedido: (Cliente, List<Producto>) -> Boolean,
    modifier: Modifier = Modifier
) {
    var pantallaActual by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    // Falso en la primera composición: al pasar a true la pantalla principal entra con Fade In.
    var iniciado by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { iniciado = true }

    LaunchedEffect(aviso) {
        if (aviso != null) {
            snackbarHostState.showSnackbar(aviso)
            onAvisoMostrado()
        }
    }

    // Botón "atrás": desde cualquier pantalla vuelve al inicio (con la misma transición).
    BackHandler(enabled = pantallaActual != Pantalla.INICIO) {
        pantallaActual = Pantalla.INICIO
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    AnimatedContent(
                        targetState = pantallaActual.titulo,
                        transitionSpec = {
                            fadeIn(tween(DURACION_FADE_MS, delayMillis = DURACION_FADE_MS)) togetherWith
                                    fadeOut(tween(DURACION_FADE_MS))
                        },
                        label = "tituloPantalla"
                    ) { titulo -> Text(titulo) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    MenuDesplegable(
                        pantallaActual = pantallaActual,
                        onNavegar = { pantallaActual = it }
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Progreso visible en todas las pantallas mientras se piden datos al módulo :datos.
            IndicadorProgreso(
                visible = cargando,
                mensaje = mensajeProgreso,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Pantalla.entries.forEach { pantalla ->
                    key(pantalla) {
                        // Nombre completo para usar la versión sin receptor (no la de ColumnScope).
                        androidx.compose.animation.AnimatedVisibility(
                            visible = iniciado && pantallaActual == pantalla,
                            // Fade Out de la pantalla que sale y, después, Fade In de la que entra.
                            enter = fadeIn(tween(DURACION_FADE_MS, delayMillis = DURACION_FADE_MS)),
                            exit = fadeOut(tween(DURACION_FADE_MS))
                        ) {
                            when (pantalla) {
                                Pantalla.INICIO -> PantallaInicial(
                                    resumen = resumen,
                                    cargando = cargando,
                                    onNavegar = { pantallaActual = it }
                                )
                                Pantalla.CLIENTES -> PantallaClientes(
                                    clientes = clientes,
                                    cargando = cargando,
                                    onRegistrarCliente = onRegistrarCliente
                                )
                                Pantalla.PRODUCTOS -> PantallaProductos(menu = menu)
                                Pantalla.PEDIDOS -> PantallaPedidos(
                                    pedidos = pedidos,
                                    clientes = clientes,
                                    menu = menu,
                                    cargando = cargando,
                                    onRegistrarPedido = onRegistrarPedido
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun AppPizzeriaPreview() {
    val repositorio = RepositorioPizzeria()
    val cliente = Cliente("Camila Rojas", "+56 (9) 1234-5678", "camila@correo.cl", "Av. Providencia 1234")
    val pedido = Pedido(id = 1, cliente = cliente, productos = listOf(repositorio.menu[0], repositorio.menu[5]))
    PizzeriaAppTheme {
        ContenidoAppPizzeria(
            clientes = listOf(cliente),
            pedidos = listOf(pedido),
            menu = repositorio.menu,
            resumen = ResumenPizzeria(1, 1, cliente.nombre),
            cargando = false,
            mensajeProgreso = "Cargando datos...",
            aviso = null,
            onAvisoMostrado = {},
            onRegistrarCliente = { _, _, _, _ -> true },
            onRegistrarPedido = { _, _ -> true }
        )
    }
}