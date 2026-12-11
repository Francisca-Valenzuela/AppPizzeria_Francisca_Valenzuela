package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.delay
import cl.duoc.pizzeriaapp.datos.model.Tamano

/** Carga datos de ejemplo de forma asincrónica (una sola responsabilidad: sembrar los repositorios). */
class CargadorDatosIniciales(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos,
    private val productos: RepositorioProductos
) {
    suspend operator fun invoke() {
        delay(RETARDO_CARGA_MS)
        if (clientes.clientes.value.isNotEmpty() || pedidos.pedidos.value.isNotEmpty()) return

        val menu = productos.obtenerMenu()
        fun producto(nombre: String) = menu.first { it.nombre == nombre }

        val camila = clientes.registrar("Camila Rojas", "912345678", "camila.rojas@correo.cl", "Av. Providencia 1234, Santiago", "Sin cebolla, paga con tarjeta")
        val diego = clientes.registrar("Diego Fuentes", "987654321", "diego.fuentes@correo.cl", "Los Leones 456, Providencia", "Prefiere masa delgada")
        if (camila is Resultado.Exito) {
            pedidos.registrar(camila.valor, listOf(producto("Margarita"), producto("Pepperoni"), producto("Bebida 1,5 L")))
        }
        if (diego is Resultado.Exito) {
            pedidos.registrar(diego.valor, listOf(producto("Combo familiar")), "Dejar en conserjería", Tamano.FAMILIAR, listOf("Aceitunas"))
        }
    }

    private companion object {
        const val RETARDO_CARGA_MS = 800L
    }
}