package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Contrato de acceso a clientes. Los ViewModels dependen de esta interfaz, no de la implementación. */
interface RepositorioClientes {
    val clientes: StateFlow<List<Cliente>>
    fun registrar(nombre: String, telefono: String, correo: String, direccion: String): Resultado<Cliente>
}

/** Implementación en memoria. Solo guarda y entrega clientes (la validación vive en [Cliente.crear]). */
class RepositorioClientesEnMemoria : RepositorioClientes {

    private val _clientes = MutableStateFlow<List<Cliente>>(emptyList())
    override val clientes: StateFlow<List<Cliente>> = _clientes.asStateFlow()

    override fun registrar(
        nombre: String,
        telefono: String,
        correo: String,
        direccion: String
    ): Resultado<Cliente> =
        when (val creado = Cliente.crear(nombre, telefono, correo, direccion)) {
            is Resultado.Error -> creado
            is Resultado.Exito -> agregar(creado.valor)
        }

    private fun agregar(cliente: Cliente): Resultado<Cliente> {
        var duplicado = false
        _clientes.update { actuales ->
            duplicado = cliente in actuales
            if (duplicado) actuales else actuales + cliente
        }
        return if (duplicado) {
            Resultado.Error("Ya existe un cliente con ese nombre y correo.")
        } else {
            Resultado.Exito(cliente)
        }
    }
}