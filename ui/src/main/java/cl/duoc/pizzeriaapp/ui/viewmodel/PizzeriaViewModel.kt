package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Une la lógica Kotlin (:datos) con la interfaz Compose (:ui).
 * Expone los datos como LiveData. Mientras se piden datos al módulo :datos publica
 * [cargando] y un [mensajeProgreso] ("Cargando datos...", "Generando resumen...").
 */
class PizzeriaViewModel(private val repositorio: RepositorioPizzeria) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _resumen = MutableLiveData(ResumenPizzeria())
    val resumen: LiveData<ResumenPizzeria> = _resumen

    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando

    /** Mensaje personalizado que acompaña al indicador de progreso. */
    private val _mensajeProgreso = MutableLiveData(MENSAJE_CARGA)
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    /** Mensaje de confirmación o error para mostrar una sola vez (Snackbar). */
    private val _aviso = MutableLiveData<String?>(null)
    val aviso: LiveData<String?> = _aviso

    val menu: List<Producto> = repositorio.menu

    /** Trabajo de carga en curso; si llega uno nuevo se cancela el anterior. */
    private var trabajoCarga: Job? = null

    init {
        cargarDatosIniciales()
    }

    /** Operación asincrónica con coroutines: la interfaz muestra el progreso mientras tanto. */
    private fun cargarDatosIniciales() {
        trabajoCarga = viewModelScope.launch {
            _cargando.value = true
            _mensajeProgreso.value = MENSAJE_CARGA
            repositorio.cargarDatosIniciales()
            publicarListas()
            generarResumen()
            _cargando.value = false
        }
    }

    /** Vuelve a generar el resumen mostrando "Generando resumen..." (se usa tras registrar datos). */
    private fun actualizarResumen() {
        trabajoCarga?.cancel()
        trabajoCarga = viewModelScope.launch {
            _cargando.value = true
            generarResumen()
            _cargando.value = false
        }
    }

    private suspend fun generarResumen() {
        _mensajeProgreso.value = MENSAJE_RESUMEN
        _resumen.value = repositorio.generarResumen()
    }

    /** Devuelve true si el cliente se registró (el formulario usa el valor para limpiarse). */
    fun registrarCliente(nombre: String, telefono: String, correo: String, direccion: String): Boolean =
        when (val resultado = repositorio.registrarCliente(nombre, telefono, correo, direccion)) {
            is Resultado.Exito -> {
                publicarListas()
                actualizarResumen()
                _aviso.value = "Cliente ${resultado.valor.nombre} registrado."
                true
            }
            is Resultado.Error -> {
                _aviso.value = resultado.mensaje
                false
            }
        }

    /** Devuelve true si el pedido se registró. */
    fun registrarPedido(cliente: Cliente, productos: List<Producto>): Boolean =
        when (val resultado = repositorio.registrarPedido(cliente, productos)) {
            is Resultado.Exito -> {
                publicarListas()
                actualizarResumen()
                _aviso.value = "Pedido #${resultado.valor.id} registrado para ${cliente.nombre}."
                true
            }
            is Resultado.Error -> {
                _aviso.value = resultado.mensaje
                false
            }
        }

    fun avisoMostrado() {
        _aviso.value = null
    }

    private fun publicarListas() {
        _clientes.value = repositorio.obtenerClientes()
        _pedidos.value = repositorio.obtenerPedidos()
    }

    private companion object {
        const val MENSAJE_CARGA = "Cargando datos..."
        const val MENSAJE_RESUMEN = "Generando resumen..."
    }
}

/** Permite crear el ViewModel con el repositorio como parámetro (desde MainActivity). */
class PizzeriaViewModelFactory(
    private val repositorio: RepositorioPizzeria
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PizzeriaViewModel::class.java)) {
            "ViewModel desconocido: ${modelClass.name}"
        }
        return PizzeriaViewModel(repositorio) as T
    }
}