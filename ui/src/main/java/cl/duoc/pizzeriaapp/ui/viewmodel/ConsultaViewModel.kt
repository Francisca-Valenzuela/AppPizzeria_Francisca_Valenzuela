package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioProductos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConsultaUiState(
    val cargando: Boolean = true,
    val menu: List<Producto> = emptyList()
)

/** Gestiona los datos de la pantalla de Productos (consulta del menú). */
class ConsultaViewModel(
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsultaUiState())
    val uiState: StateFlow<ConsultaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val menu = repositorioProductos.obtenerMenu()
            _uiState.update { it.copy(cargando = false, menu = menu) }
        }
    }
}