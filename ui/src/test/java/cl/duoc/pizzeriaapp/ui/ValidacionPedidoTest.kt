package cl.duoc.pizzeriaapp.ui

import cl.duoc.pizzeriaapp.datos.model.Cliente
import cl.duoc.pizzeriaapp.datos.model.Pizza
import cl.duoc.pizzeriaapp.ui.viewmodel.PedidoForm
import org.junit.Assert.*
import org.junit.Test

class ValidacionPedidoTest {
    private val form = PedidoForm(
        Cliente("Ana", "912345678", "ana@correo.cl", "Calle 1"),
        setOf(Pizza("Margarita", 8500.0, emptyList()))
    )

    @Test
    fun notasRespetanElMaximo() {
        assertTrue(form.copy(notas = "a".repeat(100)).puedeRegistrar)
        assertFalse(form.copy(notas = "a".repeat(101)).puedeRegistrar)
    }
}