package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientes
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidos
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioProductos
import cl.duoc.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Campos del formulario de cliente. */
data class ClienteForm(
    val nombre: String = "",
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = ""
)

/** Selección y datos del formulario de pedido. */
data class PedidoForm(
    val cliente: Cliente? = null,
    val productos: Set<Producto> = emptySet(),
    val notas: String = ""
) {
    val puedeRegistrar: Boolean
        get() = cliente != null && productos.isNotEmpty() && notas.length <= 100
}

data class RegistroUiState(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<PedidoUi> = emptyList(),
    val menu: List<Producto> = emptyList(),
    val clienteForm: ClienteForm = ClienteForm(),
    val pedidoForm: PedidoForm = PedidoForm()
)

/** Lógica de presentación de los formularios de Cliente y Pedido. */
class RegistroViewModel(
    private val repositorioClientes: RepositorioClientes,
    private val repositorioPedidos: RepositorioPedidos,
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    private val clienteForm = MutableStateFlow(ClienteForm())
    private val pedidoForm = MutableStateFlow(PedidoForm())
    private val menu = MutableStateFlow<List<Producto>>(emptyList())
    private val pedidosUi: Flow<List<PedidoUi>> =
        repositorioPedidos.pedidos.map { lista -> lista.map { it.aPedidoUi() } }

    /** Eventos de una sola vez (Snackbar). */
    private val _avisos = Channel<String>(Channel.BUFFERED)
    val avisos: Flow<String> = _avisos.receiveAsFlow()

    val uiState: StateFlow<RegistroUiState> = combine(
        repositorioClientes.clientes, pedidosUi, menu, clienteForm, pedidoForm
    ) { clientes, pedidos, productos, formCliente, formPedido ->
        RegistroUiState(clientes, pedidos, productos, formCliente, formPedido)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RegistroUiState())

    init {
        viewModelScope.launch { menu.value = repositorioProductos.obtenerMenu() }
    }

    // --- Formulario de cliente ---

    fun onClienteFormChange(form: ClienteForm) {
        clienteForm.value = form
    }

    fun registrarCliente() {
        val f = clienteForm.value
        when (val resultado = repositorioClientes.registrar(f.nombre, f.telefono, f.correo, f.direccion)) {
            is Resultado.Exito -> {
                clienteForm.value = ClienteForm()
                avisar("Cliente ${resultado.valor.nombre} registrado.")
            }
            is Resultado.Error -> avisar(resultado.mensaje)
        }
    }

    // --- Formulario de pedido ---

    fun seleccionarCliente(cliente: Cliente) = pedidoForm.update { it.copy(cliente = cliente) }

    fun alternarProducto(producto: Producto) = pedidoForm.update {
        it.copy(productos = if (producto in it.productos) it.productos - producto else it.productos + producto)
    }

    fun cambiarNotas(texto: String) = pedidoForm.update { it.copy(notas = texto) }

    fun registrarPedido() {
        val form = pedidoForm.value
        val cliente = form.cliente ?: return
        if (!form.puedeRegistrar) return
        val productos = menu.value.filter { it in form.productos }
        val notas = form.notas.trim().ifEmpty { null }
        when (val resultado = repositorioPedidos.registrar(cliente, productos, notas)) {
            is Resultado.Exito -> {
                pedidoForm.value = PedidoForm()
                avisar("Pedido #${resultado.valor.id} registrado para ${cliente.nombre}.")
            }
            is Resultado.Error -> avisar(resultado.mensaje)
        }
    }

    private fun avisar(mensaje: String) {
        _avisos.trySend(mensaje)
    }
}