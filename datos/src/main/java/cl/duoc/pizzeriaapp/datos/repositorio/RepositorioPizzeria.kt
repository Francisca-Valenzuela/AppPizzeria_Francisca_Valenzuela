package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.datos.model.Bebida
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Combo
import cl.duoc.pizzeriaapp.datos.model.Pedido
import cl.duoc.pizzeriaapp.datos.model.Pizza
import cl.duoc.pizzeriaapp.datos.model.Producto
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.utilidades.Resultado
import cl.duoc.pizzeriaapp.utilidades.ejecutarSeguro
import cl.duoc.pizzeriaapp.utilidades.formatearTelefono
import cl.duoc.pizzeriaapp.utilidades.validarCorreo
import cl.duoc.pizzeriaapp.utilidades.validarTexto
import kotlinx.coroutines.delay

/**
 * Maneja las listas de clientes y pedidos de la pizzería (en memoria) y aplica las validaciones
 * del módulo :utilidades antes de registrar datos.
 *
 * Nace vacío; [cargarDatosIniciales] agrega datos de ejemplo de forma asincrónica (coroutines).
 */
class RepositorioPizzeria {

    private val lock = Any()
    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()
    private var siguienteIdPedido = 1

    /** Menú disponible para armar pedidos. */
    val menu: List<Producto> = listOf(
        Pizza("Margarita", 8500.0, listOf("Tomate", "Mozzarella", "Albahaca")),
        Pizza("Pepperoni", 9500.0, listOf("Pepperoni", "Mozzarella")),
        Pizza("Hawaiana", 9000.0, listOf("Jamón", "Piña", "Mozzarella")),
        Pizza("Cuatro quesos", 10500.0, listOf("Mozzarella", "Parmesano", "Gorgonzola", "Provolone")),
        Combo("Combo familiar", 13000.0, listOf("Pepperoni", "Mozzarella"), "Bebida 1,5 L"),
        Bebida("Bebida 1,5 L", 2500.0)
    )

    /** Simula la lectura desde una fuente de datos (red/disco) sin bloquear la interfaz. */
    suspend fun cargarDatosIniciales() {
        delay(RETARDO_CARGA_MS)
        val yaTieneDatos = synchronized(lock) { clientes.isNotEmpty() || pedidos.isNotEmpty() }
        if (yaTieneDatos) return

        val camila = registrarCliente("Camila Rojas", "912345678", "camila.rojas@correo.cl", "Av. Providencia 1234, Santiago")
        val diego = registrarCliente("Diego Fuentes", "987654321", "diego.fuentes@correo.cl", "Los Leones 456, Providencia")
        if (camila is Resultado.Exito) {
            registrarPedido(camila.valor, listOf(menu[0], menu[1], menu[5]))
        }
        if (diego is Resultado.Exito) {
            registrarPedido(diego.valor, listOf(menu[4]))
        }
    }

    fun obtenerClientes(): List<Cliente> = synchronized(lock) { clientes.toList() }

    fun obtenerPedidos(): List<Pedido> = synchronized(lock) { pedidos.toList() }

    fun obtenerResumen(): ResumenPizzeria = synchronized(lock) {
        ResumenPizzeria(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            ultimoCliente = clientes.lastOrNull()?.nombre
        )
    }

    /** Arma el resumen de clientes y pedidos (simula un cálculo que toma tiempo, sin bloquear la UI). */
    suspend fun generarResumen(): ResumenPizzeria {
        delay(RETARDO_RESUMEN_MS)
        return obtenerResumen()
    }

    /** Valida los datos del formulario y registra al cliente. Dos clientes son iguales si coinciden nombre y correo. */
    fun registrarCliente(
        nombre: String,
        telefono: String,
        correo: String,
        direccion: String
    ): Resultado<Cliente> {
        val nombreOk = validarTexto(nombre)
            ?: return Resultado.Error("El nombre es obligatorio.")
        val correoOk = validarCorreo(correo)
            ?: return Resultado.Error("El correo no es válido (ej: nombre@dominio.cl).")
        val telefonoOk = formatearTelefono(telefono)
            ?: return Resultado.Error("El teléfono no es válido (ej: 9 1234 5678).")
        val direccionOk = validarTexto(direccion)
            ?: return Resultado.Error("La dirección es obligatoria.")

        val cliente = Cliente(nombreOk, telefonoOk, correoOk, direccionOk)
        return synchronized(lock) {
            if (cliente in clientes) {
                Resultado.Error("Ya existe un cliente con ese nombre y correo.")
            } else {
                clientes.add(cliente)
                Resultado.Exito(cliente)
            }
        }
    }

    /** Crea un pedido para un cliente ya registrado. La cantidad de productos debe estar entre 1 y 100. */
    fun registrarPedido(cliente: Cliente, productos: List<Producto>): Resultado<Pedido> =
        synchronized(lock) {
            if (cliente !in clientes) {
                Resultado.Error("El cliente no está registrado.")
            } else {
                val resultado = ejecutarSeguro {
                    Pedido(id = siguienteIdPedido, cliente = cliente, productos = productos)
                }
                if (resultado is Resultado.Exito) {
                    pedidos.add(resultado.valor)
                    siguienteIdPedido++
                }
                resultado
            }
        }

    private companion object {
        const val RETARDO_CARGA_MS = 800L
        const val RETARDO_RESUMEN_MS = 1000L
    }
}
