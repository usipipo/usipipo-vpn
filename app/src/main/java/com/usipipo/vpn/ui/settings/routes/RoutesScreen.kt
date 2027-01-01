package com.usipipo.vpn.ui.settings.routes

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.data.RoutesConfig
import com.usipipo.vpn.ui.components.UsipipoCard
import com.usipipo.vpn.ui.theme.UsipipoTheme

/**
 * Subpantalla de Ajustes: túnel dividido. Modo y lista de destinos, comunes a todos
 * los perfiles.
 *
 * Recibe valores planos en lugar de un ViewModel para poder previsualizarla sin
 * depender del ciclo de vida. [onAdd] devuelve `false` si el destino no es válido.
 */
@Composable
fun RoutesScreen(
    mode: RoutesConfig.Mode,
    entries: List<String>,
    onModeChange: (RoutesConfig.Mode) -> Unit,
    onAdd: (String) -> Boolean,
    onRemove: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Cabecera(onBack)

            UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    TituloGrupo(stringResource(R.string.routes_mode))
                    RoutesConfig.Mode.entries.forEach { opcion ->
                        Opcion(
                            label = stringResource(opcion.labelRes()),
                            selected = opcion == mode,
                            onClick = { onModeChange(opcion) },
                        )
                    }
                }
            }

            UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    TituloGrupo(stringResource(R.string.routes_destinations))
                    NuevoDestino(onAdd)
                    if (entries.isEmpty()) {
                        Text(
                            text = stringResource(R.string.routes_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    } else {
                        entries.forEach { destino -> FilaDestino(destino, onRemove) }
                    }
                }
            }

            Text(
                text = stringResource(R.string.routes_explanation),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@StringRes
private fun RoutesConfig.Mode.labelRes(): Int = when (this) {
    RoutesConfig.Mode.AllExcept -> R.string.routes_mode_all_except
    RoutesConfig.Mode.Only -> R.string.routes_mode_only
}

@Composable
private fun Cabecera(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.cd_back),
            )
        }
        Text(
            text = stringResource(R.string.routes_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun TituloGrupo(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun Opcion(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = stringResource(R.string.appearance_selected),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Campo para escribir un destino y botón para añadirlo; avisa si no es válido. */
@Composable
private fun NuevoDestino(onAdd: (String) -> Boolean) {
    var texto by remember { mutableStateOf("") }
    var invalido by remember { mutableStateOf(false) }

    fun enviar() {
        if (texto.isBlank()) return
        invalido = !onAdd(texto)
        if (!invalido) texto = ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = {
                texto = it
                invalido = false
            },
            modifier = Modifier.weight(1f),
            singleLine = true,
            isError = invalido,
            placeholder = { Text(stringResource(R.string.routes_hint)) },
            supportingText = if (invalido) {
                { Text(stringResource(R.string.routes_invalid)) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { enviar() }),
        )
        TextButton(onClick = ::enviar) { Text(stringResource(R.string.routes_add)) }
    }
}

@Composable
private fun FilaDestino(destino: String, onRemove: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = destino,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onRemove(destino) }) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.routes_remove),
            )
        }
    }
}

@Preview(name = "Rutas claro", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Rutas oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoutesScreenPreview() {
    UsipipoTheme {
        RoutesScreen(
            mode = RoutesConfig.Mode.AllExcept,
            entries = listOf("ejemplo.com", "10.0.0.0/8"),
            onModeChange = {},
            onAdd = { true },
            onRemove = {},
            onBack = {},
        )
    }
}
