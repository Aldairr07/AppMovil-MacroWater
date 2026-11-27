package com.example.multistoreapp1001.presentation.alimentos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.multistoreapp1001.domain.model.Alimento
import com.example.multistoreapp1001.domain.model.formatearNumero
import com.example.multistoreapp1001.presentation.component.CampoBusqueda
import com.example.multistoreapp1001.ui.theme.ColorCarbohidratos
import com.example.multistoreapp1001.ui.theme.ColorGrasas
import com.example.multistoreapp1001.ui.theme.ColorProteinas

/** Lista de todos los alimentos del usuario, con botón para agregar y para editar cada uno. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlimentosScreen(
    onBack: () -> Unit,
    onAgregar: () -> Unit,
    onEditar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlimentosViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    var alimentoAEliminar by remember { mutableStateOf<Alimento?>(null) }
    var busqueda by remember { mutableStateOf("") }
    val alimentosFiltrados = remember(estado.alimentos, busqueda) {
        if (busqueda.isBlank()) {
            estado.alimentos
        } else {
            estado.alimentos.filter { it.nombre.contains(busqueda, ignoreCase = true) }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Alimentos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAgregar,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Agregar alimento") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                estado.cargando -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                estado.alimentos.isEmpty() -> MensajeCentral(
                    texto = estado.error
                        ?: "Todavía no hay alimentos.\nToca \"Agregar alimento\" para crear el primero.",
                    esError = estado.error != null
                )

                else -> Column {
                    if (estado.error != null) {
                        Text(
                            text = estado.error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    CampoBusqueda(
                        valor = busqueda,
                        onValorCambia = { busqueda = it },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    if (alimentosFiltrados.isEmpty()) {
                        Text(
                            text = "No se encontraron alimentos con \"$busqueda\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(alimentosFiltrados, key = { it.id }) { alimento ->
                                TarjetaAlimento(
                                    alimento = alimento,
                                    onEditar = { onEditar(alimento.id) },
                                    onEliminar = { alimentoAEliminar = alimento }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val aEliminar = alimentoAEliminar
    if (aEliminar != null) {
        AlertDialog(
            onDismissRequest = { alimentoAEliminar = null },
            title = { Text("Eliminar alimento") },
            text = {
                Text(
                    "¿Eliminar \"${aEliminar.nombre}\" del catálogo? Esto no afecta lo que ya " +
                        "registraste en días anteriores."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(aEliminar)
                    alimentoAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { alimentoAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun MensajeCentral(texto: String, esError: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = if (esError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TarjetaAlimento(alimento: Alimento, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEditar() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alimento.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${formatearNumero(alimento.calorias)} kcal · por 100 g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "P ${formatearNumero(alimento.proteinas)} g",
                        style = MaterialTheme.typography.labelLarge,
                        color = ColorProteinas
                    )
                    Text(
                        "C ${formatearNumero(alimento.carbohidratos)} g",
                        style = MaterialTheme.typography.labelLarge,
                        color = ColorCarbohidratos
                    )
                    Text(
                        "G ${formatearNumero(alimento.grasas)} g",
                        style = MaterialTheme.typography.labelLarge,
                        color = ColorGrasas
                    )
                }
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar ${alimento.nombre}")
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${alimento.nombre}")
            }
        }
    }
}
