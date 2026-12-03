package cl.duoc.pizzeriaapp.datos

import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientesEnMemoria
import cl.duoc.pizzeriaapp.utilidades.Resultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositorioClientesTest {

    private val repo = RepositorioClientesEnMemoria()

    @Test
    fun registrar_valido_agregaElClienteYEmiteLaLista() {
        val resultado = repo.registrar("Ana Pérez", "912345678", "ana@correo.cl", "Calle 1")
        assertTrue(resultado is Resultado.Exito)
        assertEquals(1, repo.clientes.value.size)
        assertEquals("+56 (9) 1234-5678", repo.clientes.value.first().telefono)
    }

    @Test
    fun registrar_duplicado_devuelveError() {
        repo.registrar("Ana Pérez", "912345678", "ana@correo.cl", "Calle 1")
        val repetido = repo.registrar("ana pérez", "912345678", "ANA@correo.cl", "Otra calle")
        assertTrue(repetido is Resultado.Error)
        assertEquals(1, repo.clientes.value.size)
    }

    @Test
    fun registrar_correoInvalido_devuelveError() {
        val resultado = repo.registrar("Ana", "912345678", "correo-malo", "Calle 1")
        assertTrue(resultado is Resultado.Error)
        assertTrue(repo.clientes.value.isEmpty())
    }
}