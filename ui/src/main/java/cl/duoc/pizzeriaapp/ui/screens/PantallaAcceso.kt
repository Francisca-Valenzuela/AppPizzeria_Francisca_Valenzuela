package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.TarjetaSeguimiento
import cl.duoc.pizzeriaapp.ui.components.TextoVacio
import cl.duoc.pizzeriaapp.ui.components.TituloSeccion
import cl.duoc.pizzeriaapp.ui.viewmodel.LoginUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.ModoAcceso
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalUiState
import cl.duoc.pizzeriaapp.utilidades.validarClave
import cl.duoc.pizzeriaapp.utilidades.validarCorreo

/** Inicio de sesión del personal + recuperación de contraseña, con transiciones fade entre pasos. */
@Composable
fun PantallaAcceso(
    estado: LoginUiState,
    onCambio: (LoginUiState) -> Unit,
    onIngresar: () -> Unit,
    onSolicitarCodigo: () -> Unit,
    onRestablecer: () -> Unit,
    onModo: (ModoAcceso) -> Unit,
    onPortalCliente: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(painterResource(R.drawable.logo_pizzeria), contentDescription = "Logo de la pizzería", Modifier.size(110.dp))
        Text("Acceso del personal", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)

        AnimatedContent(
            targetState = estado.modo,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "modoAcceso"
        ) { modo ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (modo) {
                    ModoAcceso.LOGIN -> {
                        Campo("Usuario", estado.usuario, { onCambio(estado.copy(usuario = it)) })
                        Campo("Contraseña", estado.clave, { onCambio(estado.copy(clave = it)) }, esClave = true)
                        Button(
                            onClick = onIngresar,
                            enabled = estado.usuario.isNotBlank() && estado.clave.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Iniciar sesión") }
                        TextButton(onClick = { onModo(ModoAcceso.SOLICITAR_CODIGO) }) { Text("¿Olvidaste tu contraseña?") }
                    }
                    ModoAcceso.SOLICITAR_CODIGO -> {
                        val correoMalo = estado.correo.isNotEmpty() && validarCorreo(estado.correo) == null
                        Campo("Usuario", estado.usuario, { onCambio(estado.copy(usuario = it)) })
                        Campo("Correo registrado", estado.correo, { onCambio(estado.copy(correo = it)) },
                            KeyboardType.Email, if (correoMalo) "Formato de correo no válido" else null)
                        Button(
                            onClick = onSolicitarCodigo,
                            enabled = estado.usuario.isNotBlank() && validarCorreo(estado.correo) != null,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Enviar código") }
                        TextButton(onClick = { onModo(ModoAcceso.LOGIN) }) { Text("Volver al inicio de sesión") }
                    }
                    ModoAcceso.RESTABLECER -> {
                        val problemaClave = estado.nuevaClave.takeIf { it.isNotEmpty() }?.let { validarClave(it) }
                        Campo("Código de 6 dígitos", estado.codigo,
                            { onCambio(estado.copy(codigo = it.filter(Char::isDigit).take(6))) }, KeyboardType.Number)
                        Campo("Nueva contraseña", estado.nuevaClave, { onCambio(estado.copy(nuevaClave = it)) },
                            esClave = true, error = problemaClave, ayuda = "Mínimo 8 caracteres, con letras y números")
                        Button(
                            onClick = onRestablecer,
                            enabled = estado.codigo.length == 6 && validarClave(estado.nuevaClave) == null,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Restablecer contraseña") }
                        TextButton(onClick = { onModo(ModoAcceso.LOGIN) }) { Text("Volver al inicio de sesión") }
                    }
                }
            }
        }

        AnimatedVisibility(visible = estado.error != null, enter = fadeIn(), exit = fadeOut()) {
            Text(estado.error.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        AnimatedVisibility(visible = estado.aviso != null, enter = fadeIn(), exit = fadeOut()) {
            Text(estado.aviso.orEmpty(), color = MaterialTheme.colorScheme.primary)
        }

        HorizontalDivider()
        OutlinedButton(onClick = onPortalCliente, modifier = Modifier.fillMaxWidth()) {
            Text("Soy cliente: consultar mis pedidos")
        }
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    tipo: KeyboardType = KeyboardType.Text,
    error: String? = null,
    esClave: Boolean = false,
    ayuda: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error != null,
        supportingText = { (error ?: ayuda)?.let { Text(it) } },
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else tipo),
        modifier = Modifier.fillMaxWidth()
    )
}

/** Portal del cliente: promoción vigente, estado e historial de sus pedidos en tiempo real. */
@Composable
fun PantallaPortalCliente(
    estado: PortalUiState,
    onCorreo: (String) -> Unit,
    onConsultar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        estado.promocion?.let { promo ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text("🎉 $promo", Modifier.padding(16.dp))
                }
            }
        }
        item {
            OutlinedTextField(
                value = estado.correo,
                onValueChange = onCorreo,
                label = { Text("Tu correo registrado") },
                singleLine = true,
                isError = estado.error != null,
                supportingText = { estado.error?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Button(onClick = onConsultar, enabled = validarCorreo(estado.correo) != null, modifier = Modifier.fillMaxWidth()) {
                Text("Consultar mis pedidos")
            }
        }
        estado.cliente?.let { cliente ->
            item { TituloSeccion("Pedidos de ${cliente.nombre}") }
            if (estado.pedidos.isEmpty()) item { TextoVacio("Aún no tienes pedidos.") }
            items(estado.pedidos, key = { it.id }) { pedido ->
                TarjetaSeguimiento(pedido, Modifier.animateItem())
            }
        }
    }
}