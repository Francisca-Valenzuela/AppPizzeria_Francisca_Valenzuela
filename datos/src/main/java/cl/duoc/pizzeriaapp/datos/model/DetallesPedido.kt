package cl.duoc.pizzeriaapp.datos.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Tamaño de la pizza: multiplica el precio base de pizzas y combos (las bebidas no cambian). */
enum class Tamano(val descripcion: String, val factor: Double) {
    PERSONAL("Personal", 0.7),
    MEDIANA("Mediana", 1.0),
    FAMILIAR("Familiar", 1.4)
}

/** Ingredientes que se pueden agregar a cualquier pedido. */
val INGREDIENTES_EXTRA = listOf("Queso extra", "Champiñones", "Aceitunas", "Pimentón", "Tocino")
const val PRECIO_EXTRA = 1000.0

private val FORMATO_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss")

/** Entrada del historial de un pedido (registro de actividades). */
data class EventoPedido(val hora: LocalDateTime, val descripcion: String) {
    fun texto(): String = "${hora.format(FORMATO_HORA)} · $descripcion"
}