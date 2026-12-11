package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.datos.model.ResumenPizzeria
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.TarjetaResumen
import cl.duoc.pizzeriaapp.ui.components.TituloSeccion
import cl.duoc.pizzeriaapp.ui.navigation.Pantalla
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

/** Pantalla principal: logo, resumen y botones de navegación. */
@Composable
fun PantallaInicial(
    resumen: ResumenPizzeria,
    cargando: Boolean,
    onNavegar: (Pantalla) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Encabezado()

        AnimatedVisibility(
            visible = !cargando,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(300))
        ) {
            TarjetaResumen(resumen)
        }

        TituloSeccion("¿Qué quieres hacer?")
        Pantalla.entries.filter { it != Pantalla.INICIO }.forEach { destino ->
            Button(onClick = { onNavegar(destino) }, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = destino.icono, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(destino.titulo)
            }
        }
        OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}

@Composable
private fun Encabezado() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Image(
            painter = painterResource(R.drawable.logo_pizzeria),
            contentDescription = "Logo de la pizzería",
            modifier = Modifier.size(120.dp)
        )
        Text(
            text = "Bienvenidos a la mejor pizzería de la ciudad",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Gestión de clientes, pedidos y repartidores",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaInicialPreview() {
    PizzeriaAppTheme {
        PantallaInicial(
            resumen = ResumenPizzeria(2, 2, "Diego Fuentes"),
            cargando = false,
            onNavegar = {},
            onCerrarSesion = {}
        )
    }
}