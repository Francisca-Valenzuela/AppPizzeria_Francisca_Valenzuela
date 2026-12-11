package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Contrato de acceso a clientes (CRUD). Los ViewModels dependen de esta interfaz, no de la implementación. */
interface RepositorioClientes {
    val clientes: StateFlow<List<Cliente>>
    fun registrar(
        nombre: String, telefono: String, correo: String, direccion: String, preferencias: String = ""
    ): Resultado<Cliente>
    fun actualizar(
        original: Cliente, nombre: String, telefono: String, correo: String, direccion: String, preferencias: String
    ): Resultado<Cliente>
    fun eliminar(cliente: Cliente): Resultado<Unit>
}

/** Implementación en memoria. La validación de los datos vive en [Cliente.crear]. */
class RepositorioClientesEnMemoria : RepositorioClientes {

    private val _clientes = MutableStateFlow<List<Cliente>>(emptyList())
    override val clientes: StateFlow<List<Cliente>> = _clientes.asStateFlow()

    override fun registrar(
        nombre: String, telefono: String, correo: String, direccion: String, preferencias: String
    ): Resultado<Cliente> =
        when (val creado = Cliente.crear(nombre, telefono, correo, direccion, preferencias)) {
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

    override fun actualizar(
        original: Cliente, nombre: String, telefono: String, correo: String, direccion: String, preferencias: String
    ): Resultado<Cliente> {
        val nuevo = when (val creado = Cliente.crear(nombre, telefono, correo, direccion, preferencias)) {
            is Resultado.Error -> return creado
            is Resultado.Exito -> creado.valor
        }
        var error: String? = null
        _clientes.update { actuales ->
            val indice = actuales.indexOf(original)
            error = when {
                indice < 0 -> "El cliente ya no existe."
                nuevo != original && nuevo in actuales -> "Ya existe un cliente con ese nombre y correo."
                else -> null
            }
            if (error == null) actuales.toMutableList().apply { set(indice, nuevo) } else actuales
        }
        return error?.let { Resultado.Error(it) } ?: Resultado.Exito(nuevo)
    }

    override fun eliminar(cliente: Cliente): Resultado<Unit> {
        var existia = false
        _clientes.update { actuales ->
            existia = cliente in actuales
            actuales - cliente
        }
        return if (existia) Resultado.Exito(Unit) else Resultado.Error("El cliente ya no existe.")
    }
}