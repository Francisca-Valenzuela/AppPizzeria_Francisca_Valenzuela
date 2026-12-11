package cl.duoc.pizzeriaapp

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.datos.logica.GeneradorResumen
import cl.duoc.pizzeriaapp.datos.repositorio.Autenticador
import cl.duoc.pizzeriaapp.datos.repositorio.CargadorDatosIniciales
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientes
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientesEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidos
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidosEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioProductos
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioProductosEnMemoria
import cl.duoc.pizzeriaapp.ui.viewmodel.AutenticacionViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalClienteViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistroViewModel

/** Crea una sola vez los repositorios compartidos, el autenticador y la fábrica de ViewModels. */
class ContenedorApp {

    private val repositorioClientes: RepositorioClientes = RepositorioClientesEnMemoria()
    private val repositorioProductos: RepositorioProductos = RepositorioProductosEnMemoria()
    val repositorioPedidos: RepositorioPedidos = RepositorioPedidosEnMemoria(repositorioClientes)

    val autenticador = Autenticador()

    val cargadorDatosIniciales =
        CargadorDatosIniciales(repositorioClientes, repositorioPedidos, repositorioProductos)
    private val generadorResumen = GeneradorResumen(repositorioClientes, repositorioPedidos)

    val fabricaViewModels: ViewModelProvider.Factory = viewModelFactory {
        initializer { MainViewModel(cargadorDatosIniciales, generadorResumen) }
        initializer { RegistroViewModel(repositorioClientes, repositorioPedidos, repositorioProductos) }
        initializer { ConsultaViewModel(repositorioProductos) }
        initializer { AutenticacionViewModel(autenticador) }
        initializer { PortalClienteViewModel(repositorioClientes, repositorioPedidos) }
    }
}