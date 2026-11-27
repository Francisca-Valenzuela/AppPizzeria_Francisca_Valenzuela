package cl.duoc.pizzeriaapp.datos

import cl.duoc.pizzeriaapp.datos.logica.calcularTotales
import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.utilidades.Resultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositorioPizzeriaTest {

    /** Registra a "Ana Pérez" y devuelve el cliente creado. */
    private fun registrarAna(repo: RepositorioPizzeria): Cliente {
        val resultado = repo.registrarCliente("Ana Pérez", "912345678", "ana@correo.cl", "Calle 1")
        check(resultado is Resultado.Exito) { "No se pudo registrar al cliente de prueba" }
        return resultado.valor
    }

    @Test
    fun registrarCliente_valido_actualizaElResumen() {
        val repo = RepositorioPizzeria()
        registrarAna(repo)
        val resumen = repo.obtenerResumen()
        assertEquals(1, resumen.totalClientes)
        assertEquals(0, resumen.totalPedidos)
        assertEquals("Ana Pérez", resumen.ultimoCliente)
    }

    @Test
    fun registrarCliente_duplicado_devuelveError() {
        val repo = RepositorioPizzeria()
        registrarAna(repo)
        val repetido = repo.registrarCliente("ana pérez", "912345678", "ANA@correo.cl", "Otra calle")
        assertTrue(repetido is Resultado.Error)
        assertEquals(1, repo.obtenerClientes().size)
    }

    @Test
    fun registrarCliente_correoInvalido_devuelveError() {
        val repo = RepositorioPizzeria()
        val resultado = repo.registrarCliente("Ana", "912345678", "correo-malo", "Calle 1")
        assertTrue(resultado is Resultado.Error)
        assertEquals(0, repo.obtenerClientes().size)
    }

    @Test
    fun registrarPedido_conProductos_incrementaElTotalDePedidos() {
        val repo = RepositorioPizzeria()
        val cliente = registrarAna(repo)
        val pedido = repo.registrarPedido(cliente, listOf(repo.menu[0], repo.menu[5]))
        assertTrue(pedido is Resultado.Exito)
        assertEquals(1, repo.obtenerResumen().totalPedidos)
    }

    @Test
    fun registrarPedido_sinProductos_devuelveError() {
        val repo = RepositorioPizzeria()
        val cliente = registrarAna(repo)
        assertTrue(repo.registrarPedido(cliente, emptyList()) is Resultado.Error)
        assertEquals(0, repo.obtenerResumen().totalPedidos)
    }

    @Test
    fun calcularTotales_aplicaIvaSinDescuentoConPocasPizzas() {
        assertEquals(11900.0, calcularTotales(subtotal = 10000.0, cantidadPizzas = 1).total, 0.01)
    }

    @Test
    fun calcularTotales_aplicaDescuentoPorVolumen() {
        // 4 pizzas > 3: 10 % de descuento -> 40000 - 4000 = 36000 + IVA 19 % = 42840
        assertEquals(42840.0, calcularTotales(subtotal = 40000.0, cantidadPizzas = 4).total, 0.01)
    }

    @Test
    fun mensajeDeResumen_incluyeTotalesYUltimoCliente() {
        val mensaje = ResumenPizzeria(totalClientes = 2, totalPedidos = 3, ultimoCliente = "Ana").mensaje()
        assertTrue(mensaje.contains("2 clientes"))
        assertTrue(mensaje.contains("3 pedidos"))
        assertTrue(mensaje.contains("Ana"))
    }
}
