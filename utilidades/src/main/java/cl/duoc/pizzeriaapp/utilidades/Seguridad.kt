package cl.duoc.pizzeriaapp.utilidades

import java.security.MessageDigest

/**
 * Hash SHA-256 de la clave con sal. Así nunca se guarda la contraseña en texto plano.
 * ponytail: SHA-256 con sal basta para una app en memoria; con un backend real usar bcrypt/PBKDF2.
 */
fun hashClave(clave: String, sal: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest((sal + clave).toByteArray())
        .joinToString("") { "%02x".format(it) }

/** Política de contraseñas. Devuelve el problema encontrado o null si la clave es válida. */
fun validarClave(clave: String): String? = when {
    clave.length < 8 -> "Debe tener al menos 8 caracteres."
    clave.none { it.isDigit() } -> "Debe incluir al menos un número."
    clave.none { it.isLetter() } -> "Debe incluir al menos una letra."
    else -> null
}