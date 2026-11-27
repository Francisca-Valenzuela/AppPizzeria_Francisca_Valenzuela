package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import cl.duoc.pizzeriaapp.datos.repositorio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.ui.screens.AppPizzeria
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.viewmodel.PizzeriaViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: PizzeriaViewModel by viewModels {
        PizzeriaViewModelFactory(RepositorioPizzeria())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                AppPizzeria(viewModel = viewModel)
            }
        }
    }
}