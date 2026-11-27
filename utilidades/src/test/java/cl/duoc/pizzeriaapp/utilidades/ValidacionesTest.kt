package cl.duoc.pizzeriaapp.utilidades

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun correoValido_seDevuelveSinEspacios() {
        assertEquals("ana@correo.cl", validarCorreo("  ana@correo.cl "))
    }

    @Test
    fun correoInvalido_devuelveNull() {
        assertNull(validarCorreo("sin-arroba"))
    }

    @Test
    fun telefonoMovilChileno_seFormateaConCodigoDePais() {
        assertEquals("+56 (9) 1234-5678", formatearTelefono("912345678"))
    }

    @Test
    fun telefonoInvalido_devuelveNull() {
        assertNull(formatearTelefono("12345"))
    }

    @Test
    fun cantidadFueraDeRango_devuelveNull() {
        assertNull(validarCantidad("0"))
        assertNull(validarCantidad("101"))
        assertEquals(5, validarCantidad("5"))
    }

    @Test
    fun ejecutarSeguro_convierteExcepcionEnError() {
        val resultado = ejecutarSeguro { require(false) { "dato inválido" } }
        assertEquals(Resultado.Error("dato inválido"), resultado)
    }

    @Test
    fun ejecutarSeguro_devuelveExitoConElValor() {
        val resultado = ejecutarSeguro { 2 + 2 }
        assertTrue(resultado is Resultado.Exito)
        assertEquals(4, (resultado as Resultado.Exito<Int>).valor)
    }
}
