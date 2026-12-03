package cl.duoc.pizzeriaapp.ui

import cl.duoc.pizzeriaapp.datos.logica.GeneradorResumen
import cl.duoc.pizzeriaapp.datos.repositorio.CargadorDatosIniciales
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioClientesEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPedidosEnMemoria
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioProductosEnMemoria
import cl.duoc.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistroViewModel

/** Los tres ViewModels comparten los mismos repositorios, igual que en la app real. */
class EntornoPrueba {
    private val clientes = RepositorioClientesEnMemoria()
    private val productos = RepositorioProductosEnMemoria()
    private val pedidos = RepositorioPedidosEnMemoria(clientes)

    val main = MainViewModel(CargadorDatosIniciales(clientes, pedidos, productos), GeneradorResumen(clientes, pedidos))
    val registro = RegistroViewModel(clientes, pedidos, productos)
    val consulta = ConsultaViewModel(productos)
}