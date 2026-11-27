package cl.duoc.pizzeriaapp.utilidades

/**
 * Resultado de una operación que puede fallar.
 * - [Exito] lleva el valor obtenido.
 * - [Error] lleva un mensaje legible que la interfaz puede mostrar directamente al usuario.
 */
sealed class Resultado<out T> {
    data class Exito<out T>(val valor: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

/**
 * Ejecuta [bloque] y convierte las excepciones de validación (require/check, NumberFormatException)
 * en un [Resultado.Error], evitando que la app se cierre por un dato inválido.
 */
inline fun <T> ejecutarSeguro(
    mensajeDefecto: String = "Ocurrió un error inesperado",
    bloque: () -> T
): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (e: IllegalArgumentException) {
        Resultado.Error(e.message ?: mensajeDefecto)
    } catch (e: IllegalStateException) {
        Resultado.Error(e.message ?: mensajeDefecto)
    }
