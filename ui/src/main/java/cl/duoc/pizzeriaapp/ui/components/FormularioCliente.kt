package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.viewmodel.ClienteForm

/** Formulario sin estado propio: muestra [form] y avisa los cambios hacia el ViewModel. */
@Composable
fun FormularioCliente(
    form: ClienteForm,
    onFormChange: (ClienteForm) -> Unit,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampoTexto("Nombre", form.nombre, { onFormChange(form.copy(nombre = it)) })
            CampoTexto("Teléfono (ej: 9 1234 5678)", form.telefono, { onFormChange(form.copy(telefono = it)) }, KeyboardType.Phone)
            CampoTexto("Correo", form.correo, { onFormChange(form.copy(correo = it)) }, KeyboardType.Email)
            CampoTexto("Dirección", form.direccion, { onFormChange(form.copy(direccion = it)) })
            Button(onClick = onRegistrar, modifier = Modifier.fillMaxWidth()) {
                Text("Registrar cliente")
            }
        }
    }
}

@Composable
private fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    tipoTeclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        modifier = Modifier.fillMaxWidth()
    )
}