package cl.duoc.pizzeriaapp

import android.app.Application

class PizzeriaApplication : Application() {
    /** Vive lo mismo que el proceso: los repositorios no se recrean al rotar la pantalla. */
    val contenedor = ContenedorApp()
}