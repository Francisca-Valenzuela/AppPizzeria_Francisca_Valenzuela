package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.datos.logica.GeneradorResumen
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.datos.repositorio.CargadorDatosIniciales
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MENSAJE_CARGA = "Cargando datos..."
const val MENSAJE_RESUMEN = "Generando resumen..."

/** Estado de la pantalla de inicio y del indicador de progreso global. */
data class MainUiState(
    val resumen: ResumenPizzeria = ResumenPizzeria(),
    val cargando: Boolean = true,
    val mensajeProgreso: String = MENSAJE_CARGA
)

/**
 * ViewModel de la pantalla de inicio: carga los datos iniciales y mantiene el resumen
 * actualizado cada vez que cambian clientes o pedidos (aunque se registren desde otra pantalla).
 */
class MainViewModel(
    private val cargarDatosIniciales: CargadorDatosIniciales,
    private val generadorResumen: GeneradorResumen
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            cargarDatosIniciales()
            // collectLatest cancela el resumen en curso si llegan datos nuevos.
            generadorResumen.cambiosDeDatos.collectLatest { actualizarResumen() }
        }
    }

    private suspend fun actualizarResumen() {
        _uiState.update { it.copy(cargando = true, mensajeProgreso = MENSAJE_RESUMEN) }
        val resumen = generadorResumen.generar()
        _uiState.update { it.copy(resumen = resumen, cargando = false) }
    }
}