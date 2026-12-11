package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.viewmodel.ClienteForm
import cl.duoc.pizzeriaapp.utilidades.formatearTelefono
import cl.duoc.pizzeriaapp.utilidades.validarCorreo

/** Formulario de cliente (registro y edición) con validación en tiempo real. */
@Composable
fun FormularioCliente(
    form: ClienteForm,
    onFormChange: (ClienteForm) -> Unit,
    onRegistrar: () -> Unit,
    modifier: Modifier = Modifier,
    editando: Boolean = false,
    onCancelar: () -> Unit = {}
) {
    val telefonoMalo = form.telefono.isNotEmpty() && formatearTelefono(form.telefono) == null
    val correoMalo = form.correo.isNotEmpty() && validarCorreo(form.correo) == null
    val completo = form.nombre.isNotBlank() && form.direccion.isNotBlank() &&
            formatearTelefono(form.telefono) != null && validarCorreo(form.correo) != null

    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CampoTexto("Nombre", form.nombre, { onFormChange(form.copy(nombre = it)) })
            CampoTexto("Teléfono (ej: 9 1234 5678)", form.telefono,
                { onFormChange(form.copy(telefono = it)) }, KeyboardType.Phone, telefonoMalo)
            CampoTexto("Correo", form.correo,
                { onFormChange(form.copy(correo = it)) }, KeyboardType.Email, correoMalo)
            CampoTexto("Dirección", form.direccion, { onFormChange(form.copy(direccion = it)) })
            CampoTexto("Preferencias de compra (opcional)", form.preferencias,
                { onFormChange(form.copy(preferencias = it)) })
            Button(onClick = onRegistrar, enabled = completo, modifier = Modifier.fillMaxWidth()) {
                Text(if (editando) "Guardar cambios" else "Registrar cliente")
            }
            if (editando) {
                OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar edición") }
            }
        }
    }
}

@Composable
private fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    error: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error,
        supportingText = { if (error) Text("Formato no válido") },
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        modifier = Modifier.fillMaxWidth()
    )
}