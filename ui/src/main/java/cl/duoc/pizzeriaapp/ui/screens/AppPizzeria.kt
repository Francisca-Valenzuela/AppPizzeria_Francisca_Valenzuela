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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.pizzeriaapp.datos.model.Bebida
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Pizza
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.ui.components.IndicadorProgreso
import cl.duoc.pizzeriaapp.ui.components.MenuDesplegable
import cl.duoc.pizzeriaapp.ui.navigation.Pantalla
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.viewmodel.ClienteForm
import cl.duoc.pizzeriaapp.ui.viewmodel.ConsultaUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistroUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistroViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.aPedidoUi

/** Duración de cada fade: primero sale la pantalla actual y después entra la nueva. */
private const val DURACION_FADE_MS = 300

/** Conecta los tres ViewModels con la vista: recolecta su estado y recibe los avisos (Snackbar). */
@Composable
fun AppPizzeria(
    mainViewModel: MainViewModel,
    registroViewModel: RegistroViewModel,
    consultaViewModel: ConsultaViewModel,
    modifier: Modifier = Modifier
) {
    val main by mainViewModel.uiState.collectAsStateWithLifecycle()
    val registro by registroViewModel.uiState.collectAsStateWithLifecycle()
    val consulta by consultaViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(registroViewModel) {
        registroViewModel.avisos.collect { snackbarHostState.showSnackbar(it) }
    }

    ContenidoAppPizzeria(
        main = main,
        registro = registro,
        consulta = consulta,
        snackbarHostState = snackbarHostState,
        onClienteFormChange = registroViewModel::onClienteFormChange,
        onRegistrarCliente = registroViewModel::registrarCliente,
        onSeleccionarCliente = registroViewModel::seleccionarCliente,
        onAlternarProducto = registroViewModel::alternarProducto,
        onRegistrarPedido = registroViewModel::registrarPedido,
        modifier = modifier
    )
}

/** Vista pura: solo dibuja el estado recibido y reenvía eventos (sin lógica de negocio). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoAppPizzeria(
    main: MainUiState,
    registro: RegistroUiState,
    consulta: ConsultaUiState,
    snackbarHostState: SnackbarHostState,
    onClienteFormChange: (ClienteForm) -> Unit,
    onRegistrarCliente: () -> Unit,
    onSeleccionarCliente: (Cliente) -> Unit,
    onAlternarProducto: (Producto) -> Unit,
    onRegistrarPedido: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado puramente visual (navegación y animación de entrada).
    var pantallaActual by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    var iniciado by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { iniciado = true }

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
            IndicadorProgreso(
                visible = main.cargando,
                mensaje = main.mensajeProgreso,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Pantalla.entries.forEach { pantalla ->
                    key(pantalla) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = iniciado && pantallaActual == pantalla,
                            enter = fadeIn(tween(DURACION_FADE_MS, delayMillis = DURACION_FADE_MS)),
                            exit = fadeOut(tween(DURACION_FADE_MS))
                        ) {
                            when (pantalla) {
                                Pantalla.INICIO -> PantallaInicial(
                                    resumen = main.resumen,
                                    cargando = main.cargando,
                                    onNavegar = { pantallaActual = it }
                                )
                                Pantalla.CLIENTES -> PantallaClientes(
                                    clientes = registro.clientes,
                                    form = registro.clienteForm,
                                    cargando = main.cargando,
                                    onFormChange = onClienteFormChange,
                                    onRegistrar = onRegistrarCliente
                                )
                                Pantalla.PRODUCTOS -> PantallaProductos(estado = consulta)
                                Pantalla.PEDIDOS -> PantallaPedidos(
                                    pedidos = registro.pedidos,
                                    clientes = registro.clientes,
                                    menu = registro.menu,
                                    form = registro.pedidoForm,
                                    cargando = main.cargando,
                                    onSeleccionarCliente = onSeleccionarCliente,
                                    onAlternarProducto = onAlternarProducto,
                                    onRegistrar = onRegistrarPedido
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
    val cliente = Cliente("Camila Rojas", "+56 (9) 1234-5678", "camila@correo.cl", "Av. Providencia 1234")
    val menu = listOf(Pizza("Margarita", 8500.0, listOf("Tomate", "Mozzarella")), Bebida("Bebida 1,5 L", 2500.0))
    val pedido = Pedido(id = 1, cliente = cliente, productos = menu).aPedidoUi()
    PizzeriaAppTheme {
        ContenidoAppPizzeria(
            main = MainUiState(resumen = ResumenPizzeria(1, 1, cliente.nombre), cargando = false),
            registro = RegistroUiState(clientes = listOf(cliente), pedidos = listOf(pedido), menu = menu),
            consulta = ConsultaUiState(cargando = false, menu = menu),
            snackbarHostState = remember { SnackbarHostState() },
            onClienteFormChange = {},
            onRegistrarCliente = {},
            onSeleccionarCliente = {},
            onAlternarProducto = {},
            onRegistrarPedido = {}
        )
    }
}