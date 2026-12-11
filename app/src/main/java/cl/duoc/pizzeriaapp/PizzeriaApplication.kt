package cl.duoc.pizzeriaapp

import android.app.Application
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Punto de inicio de la app: mantiene los repositorios y carga los datos de ejemplo. */
class PizzeriaApplication : Application() {

    /** Vive lo mismo que el proceso: los repositorios no se recrean al rotar la pantalla. */
    val contenedor = ContenedorApp()

    override fun onCreate() {
        super.onCreate()
        PedidoService.crearCanal(this) // antes de cualquier notificación (también la del código de recuperación)
        MainScope().launch { contenedor.cargadorDatosIniciales() }
    }
}