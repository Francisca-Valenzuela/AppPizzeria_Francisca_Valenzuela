package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.EstadoPedido
import cl.duoc.pizzeriaapp.datos.model.INGREDIENTES_EXTRA
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.Tamano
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Campos del formulario de cliente. */
data class ClienteForm(
    val nombre: String = "",
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = "",
    val preferencias: String = ""
)

/** Selección y datos del formulario de pedido. [notas] = preferencias de entrega. */
data class PedidoForm(
    val cliente: Cliente? = null,
    val productos: Set<Producto> = emptySet(),
    val notas: String = "",
    val tamano: Tamano = Tamano.MEDIANA,
    val extras: Set<String> = emptySet()
) {
    val puedeRegistrar: Boolean
        get() = cliente != null && productos.isNotEmpty() && notas.length <= 100
}

enum class OrdenClientes(val etiqueta: String) { NOMBRE_AZ("Nombre A-Z"), NOMBRE_ZA("Nombre Z-A") }
enum class OrdenPedidos(val etiqueta: String) { RECIENTES("Recientes"), ANTIGUOS("Antiguos"), TOTAL("Mayor total") }

data class FiltrosClientes(val texto: String = "", val orden: OrdenClientes = OrdenClientes.NOMBRE_AZ)

/** [estado] = categoría elegida (null = todas). */
data class FiltrosPedidos(
    val texto: String = "",
    val estado: EstadoPedido? = null,
    val orden: OrdenPedidos = OrdenPedidos.RECIENTES
)

data class RegistroUiState(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<PedidoUi> = emptyList(),
    val menu: List<Producto> = emptyList(),
    val clienteForm: ClienteForm = ClienteForm(),
    val pedidoForm: PedidoForm = PedidoForm(),
    val clienteEditando: Cliente? = null,
    val filtrosClientes: FiltrosClientes = FiltrosClientes(),
    val clientesVisibles: List<Cliente> = emptyList(),
    val filtrosPedidos: FiltrosPedidos = FiltrosPedidos(),
    val pedidosVisibles: List<PedidoUi> = emptyList()
)

private val ESTADOS_FINALES = setOf(EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO)

/** Lógica de presentación (MVVM) de clientes y pedidos: CRUD, filtros, orden y avisos. */
class RegistroViewModel(
    private val repositorioClientes: RepositorioClientes,
    private val repositorioPedidos: RepositorioPedidos,
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    private val clienteForm = MutableStateFlow(ClienteForm())
    private val pedidoForm = MutableStateFlow(PedidoForm())
    private val clienteEditando = MutableStateFlow<Cliente?>(null)
    private val menu = MutableStateFlow<List<Producto>>(emptyList())
    private val filtrosClientes = MutableStateFlow(FiltrosClientes())
    private val filtrosPedidos = MutableStateFlow(FiltrosPedidos())

    /** Eventos de una sola vez (Snackbar). */
    private val _avisos = Channel<String>(Channel.BUFFERED)
    val avisos: Flow<String> = _avisos.receiveAsFlow()

    private val formularios = combine(clienteForm, pedidoForm, clienteEditando) { c, p, e -> Triple(c, p, e) }
    private val filtros = combine(filtrosClientes, filtrosPedidos) { c, p -> c to p }

    /** Cualquier cambio en repositorios, formularios o filtros recalcula la vista en tiempo real. */
    val uiState: StateFlow<RegistroUiState> = combine(
        repositorioClientes.clientes, repositorioPedidos.pedidos, menu, formularios, filtros
    ) { clientes, pedidos, productos, (formCliente, formPedido, editando), (filtroC, filtroP) ->
        RegistroUiState(
            clientes = clientes,
            pedidos = pedidos.map { it.aPedidoUi() },
            menu = productos,
            clienteForm = formCliente,
            pedidoForm = formPedido,
            clienteEditando = editando,
            filtrosClientes = filtroC,
            clientesVisibles = filtrar(clientes, filtroC),
            filtrosPedidos = filtroP,
            pedidosVisibles = filtrar(pedidos, filtroP)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RegistroUiState())

    init {
        viewModelScope.launch { menu.value = repositorioProductos.obtenerMenu() }
    }

    // --- Filtros y orden ---

    fun filtrarClientes(filtros: FiltrosClientes) { filtrosClientes.value = filtros }
    fun filtrarPedidos(filtros: FiltrosPedidos) { filtrosPedidos.value = filtros }

    private fun filtrar(lista: List<Cliente>, f: FiltrosClientes): List<Cliente> {
        val texto = f.texto.trim()
        val filtrados = lista.filter {
            texto.isEmpty() || it.nombre.contains(texto, true) || it.correo.contains(texto, true) || it.telefono.contains(texto)
        }
        return when (f.orden) {
            OrdenClientes.NOMBRE_AZ -> filtrados.sortedBy { it.nombre.lowercase() }
            OrdenClientes.NOMBRE_ZA -> filtrados.sortedByDescending { it.nombre.lowercase() }
        }
    }

    private fun filtrar(lista: List<Pedido>, f: FiltrosPedidos): List<PedidoUi> {
        val texto = f.texto.trim()
        val filtrados = lista.filter { p ->
            (f.estado == null || p.estado == f.estado) &&
                    (texto.isEmpty() || p.cliente.nombre.contains(texto, true) || p.id.toString() == texto)
        }
        val ordenados = when (f.orden) {
            OrdenPedidos.RECIENTES -> filtrados.sortedByDescending { it.id }
            OrdenPedidos.ANTIGUOS -> filtrados.sortedBy { it.id }
            OrdenPedidos.TOTAL -> filtrados.sortedByDescending { it.calcularTotal().total }
        }
        return ordenados.map { it.aPedidoUi() }
    }

    // --- Clientes (crear, actualizar, eliminar) ---

    fun onClienteFormChange(form: ClienteForm) {
        clienteForm.value = form
    }

    /** Registra un cliente nuevo o guarda los cambios del cliente en edición. */
    fun registrarCliente() {
        val f = clienteForm.value
        val original = clienteEditando.value
        val resultado = if (original == null) {
            repositorioClientes.registrar(f.nombre, f.telefono, f.correo, f.direccion, f.preferencias)
        } else {
            repositorioClientes.actualizar(original, f.nombre, f.telefono, f.correo, f.direccion, f.preferencias)
        }
        when (resultado) {
            is Resultado.Exito -> {
                if (original != null) {
                    repositorioPedidos.reemplazarCliente(original, resultado.valor)
                    if (pedidoForm.value.cliente == original) pedidoForm.update { it.copy(cliente = resultado.valor) }
                }
                cancelarEdicion()
                avisar("Cliente ${resultado.valor.nombre} ${if (original == null) "registrado" else "actualizado"}.")
            }
            is Resultado.Error -> avisar(resultado.mensaje)
        }
    }

    fun editarCliente(cliente: Cliente) {
        clienteEditando.value = cliente
        clienteForm.value = ClienteForm(cliente.nombre, cliente.telefono, cliente.correo, cliente.direccion, cliente.preferencias)
    }

    fun cancelarEdicion() {
        clienteEditando.value = null
        clienteForm.value = ClienteForm()
    }

    /** No permite eliminar un cliente con pedidos en curso (protege la integridad de los datos). */
    fun eliminarCliente(cliente: Cliente) {
        if (repositorioPedidos.pedidos.value.any { it.cliente == cliente && it.estado !in ESTADOS_FINALES }) {
            return avisar("No se puede eliminar a ${cliente.nombre}: tiene pedidos en curso.")
        }
        when (val r = repositorioClientes.eliminar(cliente)) {
            is Resultado.Exito -> {
                if (clienteEditando.value == cliente) cancelarEdicion()
                if (pedidoForm.value.cliente == cliente) pedidoForm.update { it.copy(cliente = null) }
                avisar("Cliente ${cliente.nombre} eliminado.")
            }
            is Resultado.Error -> avisar(r.mensaje)
        }
    }

    // --- Pedidos (crear, actualizar estado, cancelar, eliminar) ---

    fun seleccionarCliente(cliente: Cliente) = pedidoForm.update { it.copy(cliente = cliente) }

    fun alternarProducto(producto: Producto) = pedidoForm.update {
        it.copy(productos = if (producto in it.productos) it.productos - producto else it.productos + producto)
    }

    fun cambiarTamano(tamano: Tamano) = pedidoForm.update { it.copy(tamano = tamano) }

    fun alternarExtra(extra: String) = pedidoForm.update {
        it.copy(extras = if (extra in it.extras) it.extras - extra else it.extras + extra)
    }

    fun cambiarNotas(texto: String) = pedidoForm.update { it.copy(notas = texto) }

    fun registrarPedido() {
        val form = pedidoForm.value
        val cliente = form.cliente ?: return avisar("Selecciona un cliente.")
        if (!form.puedeRegistrar) return avisar("Revisa los datos del pedido.")
        val productos = menu.value.filter { it in form.productos }
        val notas = form.notas.trim().ifEmpty { null }
        val extras = INGREDIENTES_EXTRA.filter { it in form.extras }
        when (val resultado = repositorioPedidos.registrar(cliente, productos, notas, form.tamano, extras)) {
            is Resultado.Exito -> {
                pedidoForm.value = PedidoForm()
                avisar("Pedido #${resultado.valor.id} registrado para ${cliente.nombre}.")
            }
            is Resultado.Error -> avisar(resultado.mensaje)
        }
    }

    /** En preparación → Listo → En camino → Entregado. */
    fun avanzarPedido(id: Int) {
        val actual = repositorioPedidos.pedidos.value.firstOrNull { it.id == id }
            ?: return avisar("El pedido #$id ya no existe.")
        val siguiente = when (actual.estado) {
            EstadoPedido.EN_PREPARACION -> EstadoPedido.LISTO
            EstadoPedido.LISTO -> EstadoPedido.EN_CAMINO
            EstadoPedido.EN_CAMINO -> EstadoPedido.ENTREGADO
            else -> return avisar("El pedido #$id ya está ${actual.estado.descripcion.lowercase()}.")
        }
        repositorioPedidos.cambiarEstado(id, siguiente)
        avisar("Pedido #$id: ${siguiente.descripcion}.")
    }

    fun cancelarPedido(id: Int) {
        repositorioPedidos.cambiarEstado(id, EstadoPedido.CANCELADO)
        avisar("Pedido #$id cancelado.")
    }

    fun eliminarPedido(id: Int) = when (val r = repositorioPedidos.eliminar(id)) {
        is Resultado.Exito -> avisar("Pedido #$id eliminado.")
        is Resultado.Error -> avisar(r.mensaje)
    }

    private fun avisar(mensaje: String) {
        _avisos.trySend(mensaje)
    }
}