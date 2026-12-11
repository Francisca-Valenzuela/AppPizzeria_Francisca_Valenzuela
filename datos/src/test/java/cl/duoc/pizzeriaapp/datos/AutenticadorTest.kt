package cl.duoc.pizzeriaapp.datos

import cl.duoc.pizzeriaapp.datos.repositorio.Autenticador
import cl.duoc.pizzeriaapp.utilidades.Resultado
import org.junit.Assert.*
import org.junit.Test

class AutenticadorTest {
    private var ahora = 0L
    private val auth = Autenticador { ahora }

    @Test
    fun credencialesCorrectas_inicianSesion() {
        assertTrue(auth.iniciarSesion("admin", "Pizza2026") is Resultado.Exito)
        assertEquals("admin", auth.sesion.value)
    }

    @Test
    fun tresIntentosFallidos_bloqueanLaCuentaHastaQuePaseElTiempo() {
        repeat(3) { auth.iniciarSesion("admin", "mala") }
        assertTrue(auth.iniciarSesion("admin", "Pizza2026") is Resultado.Error)
        ahora += Autenticador.BLOQUEO_MS + 1
        assertTrue(auth.iniciarSesion("admin", "Pizza2026") is Resultado.Exito)
    }

    @Test
    fun recuperacion_cambiaLaClaveYRechazaCodigoVencido() {
        val codigo = (auth.solicitarCodigo("admin", "admin@pizzeria.cl") as Resultado.Exito).valor
        assertTrue(auth.restablecer("admin", codigo, "corta") is Resultado.Error) // política de clave
        assertTrue(auth.restablecer("admin", codigo, "NuevaClave1") is Resultado.Exito)
        assertTrue(auth.iniciarSesion("admin", "NuevaClave1") is Resultado.Exito)

        val otro = (auth.solicitarCodigo("admin", "admin@pizzeria.cl") as Resultado.Exito).valor
        ahora += Autenticador.VIGENCIA_CODIGO_MS + 1
        assertTrue(auth.restablecer("admin", otro, "OtraClave2") is Resultado.Error)
    }
}