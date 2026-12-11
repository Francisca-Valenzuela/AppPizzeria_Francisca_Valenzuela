package cl.duoc.pizzeriaapp

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.ui.components.FormularioPedido
import cl.duoc.pizzeriaapp.ui.navigation.Pantalla
import cl.duoc.pizzeriaapp.ui.screens.*
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.viewmodel.*

/**
 * Base de todas las actividades: exige sesión iniciada (salvo en [requiereSesion] = false),
 * pide el permiso de notificaciones, inicia el servicio y dibuja el contenido Compose.
 */
abstract class BaseActivity : ComponentActivity() {
    protected val contenedor get() = (application as PizzeriaApplication).contenedor
    protected val registro: RegistroViewModel by viewModels { contenedor.fabricaViewModels }
    protected open val requiereSesion = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (requiereSesion && contenedor.autenticador.sesion.value == null) {
            irA(LoginActivity::class.java, limpiarPila = true) // sin sesión no se ven datos sensibles
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        ContextCompat.startForegroundService(this, Intent(this, PedidoService::class.java))
        setContent { PizzeriaAppTheme { Contenido() } }
    }

    protected fun irA(destino: Class<*>, limpiarPila: Boolean = false) {
        val intent = Intent(this, destino) // Intent explícito
        if (limpiarPila) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        if (limpiarPila) finish()
    }

    /** Muestra los avisos del ViewModel (éxitos y errores) como Snackbar. */
    @Composable
    protected fun avisosDeRegistro(): SnackbarHostState {
        val snack = remember { SnackbarHostState() }
        LaunchedEffect(Unit) { registro.avisos.collect { snack.showSnackbar(it) } }
        return snack
    }

    @Composable abstract fun Contenido()
}

/** Pantalla de inicio de sesión (launcher) con recuperación de contraseña. */
class LoginActivity : BaseActivity() {
    override val requiereSesion = false
    private val acceso: AutenticacionViewModel by viewModels { contenedor.fabricaViewModels }

    @Composable override fun Contenido() {
        val estado by acceso.uiState.collectAsState()
        val sesion by acceso.sesion.collectAsState()
        val snack = remember { SnackbarHostState() }

        LaunchedEffect(sesion) { if (sesion != null) irA(MainActivity::class.java, limpiarPila = true) }
        LaunchedEffect(Unit) {
            acceso.codigosEnviados.collect { codigo ->
                val texto = "Tu código de recuperación es $codigo (vence en 5 minutos)"
                // Simula el envío por correo; si las notificaciones están bloqueadas se muestra en pantalla.
                if (NotificationManagerCompat.from(this@LoginActivity).areNotificationsEnabled()) {
                    PedidoService.notificar(this@LoginActivity, PedidoService.ID_CODIGO, texto)
                } else {
                    snack.showSnackbar("$texto [modo demo]")
                }
            }
        }
        PantallaBase("PizzeriaApp", snackbar = snack) {
            PantallaAcceso(
                estado = estado,
                onCambio = acceso::actualizar,
                onIngresar = acceso::iniciarSesion,
                onSolicitarCodigo = acceso::solicitarCodigo,
                onRestablecer = acceso::restablecer,
                onModo = acceso::cambiarModo,
                onPortalCliente = { irA(PortalClienteActivity::class.java) }
            )
        }
    }
}

/** Acceso de clientes: consultan sus pedidos sin credenciales del personal. */
class PortalClienteActivity : BaseActivity() {
    override val requiereSesion = false
    private val portal: PortalClienteViewModel by viewModels { contenedor.fabricaViewModels }

    @Composable override fun Contenido() {
        val estado by portal.uiState.collectAsState()
        PantallaBase("Mis pedidos", ::finish) {
            PantallaPortalCliente(estado, portal::onCorreo, portal::consultar)
        }
    }
}

class MainActivity : BaseActivity() {
    private val main: MainViewModel by viewModels { contenedor.fabricaViewModels }

    @Composable override fun Contenido() {
        val estado by main.uiState.collectAsState()
        val usuario by contenedor.autenticador.sesion.collectAsState()
        PantallaBase("Pizzería · ${usuario.orEmpty()}") {
            PantallaInicial(estado.resumen, estado.cargando,
                onNavegar = { destino ->
                    irA(when (destino) {
                        Pantalla.INICIO -> MainActivity::class.java
                        Pantalla.NUEVO_PEDIDO -> FormularioActivity::class.java
                        Pantalla.PEDIDOS -> PedidosActivity::class.java
                        Pantalla.CLIENTES -> ClientesActivity::class.java
                        Pantalla.REPARTIDORES -> RepartidoresActivity::class.java
                        Pantalla.PRODUCTOS -> ProductosActivity::class.java
                    })
                },
                onCerrarSesion = {
                    contenedor.autenticador.cerrarSesion()
                    irA(LoginActivity::class.java, limpiarPila = true)
                })
        }
    }
}

class ClientesActivity : BaseActivity() {
    @Composable override fun Contenido() {
        val estado by registro.uiState.collectAsState()
        PantallaBase("Clientes", ::finish, avisosDeRegistro()) {
            PantallaClientes(
                clientes = estado.clientesVisibles,
                filtros = estado.filtrosClientes,
                form = estado.clienteForm,
                editando = estado.clienteEditando != null,
                onFiltros = registro::filtrarClientes,
                onFormChange = registro::onClienteFormChange,
                onGuardar = registro::registrarCliente,
                onCancelarEdicion = registro::cancelarEdicion,
                onEditar = registro::editarCliente,
                onEliminar = registro::eliminarCliente
            )
        }
    }
}

class FormularioActivity : BaseActivity() {
    @Composable override fun Contenido() {
        val estado by registro.uiState.collectAsState()
        PantallaBase("Nuevo pedido", ::finish, avisosDeRegistro()) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FormularioPedido(
                    clientes = estado.clientes, menu = estado.menu, form = estado.pedidoForm,
                    onSeleccionarCliente = { registro.seleccionarCliente(it) },
                    onAlternarProducto = { registro.alternarProducto(it) },
                    onTamano = { registro.cambiarTamano(it) },
                    onAlternarExtra = { registro.alternarExtra(it) },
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
        val destacado = intent.data?.lastPathSegment?.toIntOrNull() // enlace externo
        PantallaBase("Pedidos", ::finish, avisosDeRegistro()) {
            PantallaPedidos(
                pedidos = estado.pedidosVisibles,
                filtros = estado.filtrosPedidos,
                destacado = destacado,
                onFiltros = registro::filtrarPedidos,
                onAvanzar = registro::avanzarPedido,
                onCancelar = registro::cancelarPedido,
                onEliminar = { registro.eliminarPedido(it) },
                onCompartir = { compartir("Pedido #${it.id} de ${it.cliente}: ${it.estado}, total ${it.total}") },
                onExportar = ::exportar
            )
        }
    }

    private fun compartir(texto: String) { // Intent implícito
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        try {
            startActivity(Intent.createChooser(envio, "Compartir pedido"))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No hay apps para compartir", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportar() { // lee desde el Content Provider
        val texto = StringBuilder("id;cliente;estado;total\n")
        try {
            contentResolver.query(PedidosProvider.URI, null, null, null, null)?.use { c ->
                while (c.moveToNext()) texto.appendLine((0 until c.columnCount).joinToString(";") { c.getString(it) })
            }
            compartir(texto.toString())
        } catch (e: SecurityException) {
            Toast.makeText(this, "Sin permiso para leer los pedidos", Toast.LENGTH_SHORT).show()
        }
    }
}