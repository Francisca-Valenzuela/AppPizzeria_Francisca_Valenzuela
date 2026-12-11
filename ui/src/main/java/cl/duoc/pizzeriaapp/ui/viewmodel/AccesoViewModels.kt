package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.datos.logica.mensajePromocion
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.repositorio.Autenticador
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientes
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidos
import cl.duoc.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

enum class ModoAcceso { LOGIN, SOLICITAR_CODIGO, RESTABLECER }

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val correo: String = "",
    val codigo: String = "",
    val nuevaClave: String = "",
    val modo: ModoAcceso = ModoAcceso.LOGIN,
    val error: String? = null,
    val aviso: String? = null
)

/** Inicio de sesión del personal y recuperación de contraseña. */
class AutenticacionViewModel(private val autenticador: Autenticador) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    val sesion: StateFlow<String?> = autenticador.sesion

    /** Códigos generados: la Activity los "envía" como notificación (simula el correo). */
    private val _codigos = Channel<String>(Channel.BUFFERED)
    val codigosEnviados: Flow<String> = _codigos.receiveAsFlow()

    /** Al escribir se borra el error anterior (validación en tiempo real). */
    fun actualizar(nuevo: LoginUiState) {
        _uiState.value = nuevo.copy(error = null)
    }

    fun cambiarModo(modo: ModoAcceso) = _uiState.update { it.copy(modo = modo, error = null, aviso = null) }

    fun iniciarSesion() {
        val s = _uiState.value
        when (val r = autenticador.iniciarSesion(s.usuario, s.clave)) {
            is Resultado.Exito -> _uiState.value = LoginUiState()
            is Resultado.Error -> _uiState.update { it.copy(clave = "", error = r.mensaje, aviso = null) }
        }
    }

    fun solicitarCodigo() {
        val s = _uiState.value
        when (val r = autenticador.solicitarCodigo(s.usuario, s.correo)) {
            is Resultado.Exito -> {
                _codigos.trySend(r.valor)
                _uiState.update {
                    it.copy(modo = ModoAcceso.RESTABLECER, aviso = "Enviamos un código a ${s.correo.trim()}. Vence en 5 minutos.")
                }
            }
            is Resultado.Error -> _uiState.update { it.copy(error = r.mensaje) }
        }
    }

    fun restablecer() {
        val s = _uiState.value
        when (val r = autenticador.restablecer(s.usuario, s.codigo, s.nuevaClave)) {
            is Resultado.Exito -> _uiState.value =
                LoginUiState(usuario = s.usuario, aviso = "Contraseña actualizada. Ya puedes iniciar sesión.")
            is Resultado.Error -> _uiState.update { it.copy(error = r.mensaje) }
        }
    }

    fun cerrarSesion() = autenticador.cerrarSesion()
}

data class PortalUiState(
    val correo: String = "",
    val cliente: Cliente? = null,
    val pedidos: List<PedidoUi> = emptyList(),
    val error: String? = null,
    val promocion: String? = mensajePromocion(LocalDate.now())
)

/** Acceso de clientes: consultan el estado y el historial de sus pedidos con su correo. */
class PortalClienteViewModel(
    repositorioClientes: RepositorioClientes,
    repositorioPedidos: RepositorioPedidos
) : ViewModel() {

    private val correo = MutableStateFlow("")
    private val consultado = MutableStateFlow<String?>(null)

    /** Se actualiza solo cuando cambia un pedido (seguimiento en tiempo real). */
    val uiState: StateFlow<PortalUiState> = combine(
        correo, consultado, repositorioClientes.clientes, repositorioPedidos.pedidos
    ) { texto, buscado, clientes, pedidos ->
        val cliente = buscado?.let { b -> clientes.firstOrNull { it.correo.equals(b, ignoreCase = true) } }
        PortalUiState(
            correo = texto,
            cliente = cliente,
            pedidos = cliente?.let { c -> pedidos.filter { it.cliente == c }.sortedByDescending { it.id }.map { it.aPedidoUi() } }
                ?: emptyList(),
            error = if (buscado != null && cliente == null) "No encontramos un cliente con ese correo." else null
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PortalUiState())

    fun onCorreo(texto: String) {
        correo.value = texto
        consultado.value = null
    }

    fun consultar() {
        consultado.value = correo.value.trim()
    }
}