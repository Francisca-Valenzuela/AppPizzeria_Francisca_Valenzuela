package cl.duoc.pizzeriaapp.datos.repositorio

import cl.duoc.pizzeriaapp.utilidades.Resultado
import cl.duoc.pizzeriaapp.utilidades.hashClave
import cl.duoc.pizzeriaapp.utilidades.validarClave
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.SecureRandom
import java.util.UUID

/** Cuenta del personal autorizado. Solo guarda sal + hash, nunca la contraseña. */
private class CuentaPersonal(val usuario: String, val correo: String, var sal: String, var hash: String)

/** Código de recuperación de un solo uso, con vencimiento e intentos limitados. */
private class CodigoRecuperacion(val codigo: String, val venceEn: Long, var intentos: Int = 0)

/**
 * Autenticación del personal:
 * - contraseñas con hash + sal,
 * - bloqueo temporal tras [MAX_INTENTOS] intentos fallidos,
 * - mensaje genérico que no revela si el usuario existe,
 * - recuperación con código de 6 dígitos que vence en 5 minutos.
 * [reloj] se inyecta para poder probar el bloqueo y el vencimiento.
 */
class Autenticador(private val reloj: () -> Long = System::currentTimeMillis) {

    private val cuentas = mutableMapOf<String, CuentaPersonal>()
    private val intentosFallidos = mutableMapOf<String, Int>()
    private val bloqueadoHasta = mutableMapOf<String, Long>()
    private val codigos = mutableMapOf<String, CodigoRecuperacion>()
    private val aleatorio = SecureRandom()

    private val _sesion = MutableStateFlow<String?>(null)
    /** Usuario con sesión iniciada, o null. */
    val sesion: StateFlow<String?> = _sesion.asStateFlow()

    init {
        crearCuenta("admin", "admin@pizzeria.cl", "Pizza2026")
        crearCuenta("cajero", "cajero@pizzeria.cl", "Caja2026")
    }

    private fun crearCuenta(usuario: String, correo: String, clave: String) {
        val sal = UUID.randomUUID().toString()
        cuentas[usuario] = CuentaPersonal(usuario, correo, sal, hashClave(clave, sal))
    }

    @Synchronized
    fun iniciarSesion(usuario: String, clave: String): Resultado<String> {
        val u = usuario.trim().lowercase()
        if (u.isEmpty() || clave.isEmpty()) return Resultado.Error("Ingresa usuario y contraseña.")

        val ahora = reloj()
        val hasta = bloqueadoHasta[u] ?: 0L
        if (ahora < hasta) {
            return Resultado.Error("Cuenta bloqueada por seguridad. Intenta en ${(hasta - ahora) / 1000 + 1} s.")
        }

        val cuenta = cuentas[u]
        if (cuenta == null || cuenta.hash != hashClave(clave, cuenta.sal)) {
            val intentos = (intentosFallidos[u] ?: 0) + 1
            if (intentos >= MAX_INTENTOS) {
                intentosFallidos.remove(u)
                bloqueadoHasta[u] = ahora + BLOQUEO_MS
                return Resultado.Error("Demasiados intentos fallidos. Cuenta bloqueada por 30 s.")
            }
            intentosFallidos[u] = intentos
            return Resultado.Error("Usuario o contraseña incorrectos (intento $intentos de $MAX_INTENTOS).")
        }

        intentosFallidos.remove(u)
        _sesion.value = u
        return Resultado.Exito(u)
    }

    fun cerrarSesion() {
        _sesion.value = null
    }

    /** Genera el código de recuperación si el usuario y su correo coinciden. */
    @Synchronized
    fun solicitarCodigo(usuario: String, correo: String): Resultado<String> {
        val cuenta = cuentas[usuario.trim().lowercase()]
        if (cuenta == null || !cuenta.correo.equals(correo.trim(), ignoreCase = true)) {
            return Resultado.Error("El usuario y el correo no coinciden con una cuenta registrada.")
        }
        val codigo = aleatorio.nextInt(1_000_000).toString().padStart(6, '0')
        codigos[cuenta.usuario] = CodigoRecuperacion(codigo, reloj() + VIGENCIA_CODIGO_MS)
        return Resultado.Exito(codigo)
    }

    /** Cambia la contraseña si el código es correcto, está vigente y la nueva clave cumple la política. */
    @Synchronized
    fun restablecer(usuario: String, codigo: String, nuevaClave: String): Resultado<Unit> {
        val u = usuario.trim().lowercase()
        val pendiente = codigos[u] ?: return Resultado.Error("Primero solicita un código de recuperación.")
        if (reloj() > pendiente.venceEn) {
            codigos.remove(u)
            return Resultado.Error("El código expiró. Solicita uno nuevo.")
        }
        if (codigo.trim() != pendiente.codigo) {
            pendiente.intentos++
            if (pendiente.intentos >= MAX_INTENTOS) {
                codigos.remove(u)
                return Resultado.Error("Código incorrecto demasiadas veces. Solicita uno nuevo.")
            }
            return Resultado.Error("Código incorrecto.")
        }
        validarClave(nuevaClave)?.let { return Resultado.Error("Contraseña no válida: $it") }

        val cuenta = cuentas.getValue(u)
        cuenta.sal = UUID.randomUUID().toString()
        cuenta.hash = hashClave(nuevaClave, cuenta.sal)
        codigos.remove(u)
        intentosFallidos.remove(u)
        bloqueadoHasta.remove(u)
        return Resultado.Exito(Unit)
    }

    companion object {
        const val MAX_INTENTOS = 3
        const val BLOQUEO_MS = 30_000L
        const val VIGENCIA_CODIGO_MS = 5 * 60_000L
    }
}