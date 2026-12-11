package cl.duoc.pizzeriaapp.datos.model

import cl.duoc.pizzeriaapp.utilidades.Resultado
import cl.duoc.pizzeriaapp.utilidades.formatearTelefono
import cl.duoc.pizzeriaapp.utilidades.validarCorreo
import cl.duoc.pizzeriaapp.utilidades.validarTexto

/**
 * Cliente de la pizzería. Dos clientes son iguales si coinciden su nombre y su correo.
 * Se crea con [Cliente.crear], que valida los datos y devuelve un [Resultado].
 * Se puede desestructurar: val (nombre, correo, telefono) = cliente
 */
class Cliente(
    nombre: String,
    telefono: String,
    correo: String,
    val direccion: String,
    val preferencias: String = ""
) : Usuario(nombre, telefono, correo) {

    override fun presentarse(): String =
        "Cliente: $nombre | Tel: $telefono | Correo: $correo | Dirección: $direccion"

    operator fun component1(): String = nombre
    operator fun component2(): String = correo
    operator fun component3(): String = telefono

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Cliente) return false
        return nombre.trim().equals(other.nombre.trim(), ignoreCase = true) &&
                correo.trim().equals(other.correo.trim(), ignoreCase = true)
    }

    override fun hashCode(): Int =
        31 * nombre.trim().lowercase().hashCode() + correo.trim().lowercase().hashCode()

    override fun toString(): String = "$nombre <$correo>"

    companion object {
        /** Valida los datos del formulario y crea el cliente, o devuelve un error legible. */
        fun crear(nombre: String, telefono: String, correo: String, direccion: String, preferencias: String = ""): Resultado<Cliente> {
            val nombreOk = validarTexto(nombre)
                ?: return Resultado.Error("El nombre es obligatorio.")
            val correoOk = validarCorreo(correo)
                ?: return Resultado.Error("El correo no es válido (ej: nombre@dominio.cl).")
            val telefonoOk = formatearTelefono(telefono)
                ?: return Resultado.Error("El teléfono no es válido (ej: 9 1234 5678).")
            val direccionOk = validarTexto(direccion)
                ?: return Resultado.Error("La dirección es obligatoria.")
            return Resultado.Exito(Cliente(nombreOk, telefonoOk, correoOk, direccionOk, preferencias.trim()))
        }
    }
}