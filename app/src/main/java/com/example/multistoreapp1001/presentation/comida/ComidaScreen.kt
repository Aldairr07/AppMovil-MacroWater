package com.example.multistoreapp1001.presentation.comida

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.multistoreapp1001.domain.calculo.CalculadoraMacros
import com.example.multistoreapp1001.domain.calculo.Macros
import com.example.multistoreapp1001.domain.model.Alimento
import com.example.multistoreapp1001.domain.model.Consumo
import com.example.multistoreapp1001.domain.model.formatearNumero
import com.example.multistoreapp1001.domain.validacion.ValidadorConsumo
import com.example.multistoreapp1001.presentation.component.CampoBusqueda
import com.example.multistoreapp1001.ui.theme.ColorCarbohidratos
import com.example.multistoreapp1001.ui.theme.ColorGrasas
import com.example.multistoreapp1001.ui.theme.ColorProteinas

/** Lo que se está haciendo en este momento con un cuadro de diálogo. */
private sealed interface Dialogo {
    data class Agregar(val alimento: Alimento) : Dialogo
    data class Editar(val consumo: Consumo) : Dialogo
    data class Eliminar(val consumo: Consumo) : Dialogo
}

/**
 * Pantalla de una comida (Desayuno, Almuerzo, Comida o Cena): muestra lo que ya se agregó hoy
 * y el catálogo de alimentos para agregar más indicando los gramos consumidos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComidaScreen(
    onBack: () -> Unit,
    onIrAAlimentos: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ComidaViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    var dialogo by remember { mutableStateOf<Dialogo?>(null) }
    var busqueda by remember { mutableStateOf("") }
    val total = CalculadoraMacros.total(estado.consumos)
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
                title = { Text(viewModel.tipo.nombre) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (estado.cargando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (estado.error != null) {
                    item {
                        Text(
                            text = estado.error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                item { TarjetaTotal(nombreComida = viewModel.tipo.nombre, total = total) }

                item { Encabezado("Consumido en ${viewModel.tipo.nombre.lowercase()}") }
                if (estado.consumos.isEmpty()) {
                    item {
                        Text(
                            text = "Todavía no has agregado alimentos a esta comida.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(estado.consumos, key = { "c_" + it.id }) { consumo ->
                        TarjetaConsumo(
                            consumo = consumo,
                            onEditar = { dialogo = Dialogo.Editar(consumo) },
                            onEliminar = { dialogo = Dialogo.Eliminar(consumo) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Encabezado("Agregar alimento")
                }
                if (estado.alimentos.isEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Todavía no tienes alimentos en tu catálogo. Crea el primero para poder agregarlo aquí.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onIrAAlimentos) { Text("Ir a Alimentos") }
                        }
                    }
                } else {
                    item {
                        CampoBusqueda(valor = busqueda, onValorCambia = { busqueda = it })
                    }
                    if (alimentosFiltrados.isEmpty()) {
                        item {
                            Text(
                                text = "No se encontraron alimentos con \"$busqueda\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(alimentosFiltrados, key = { "a_" + it.id }) { alimento ->
                            TarjetaAlimentoParaAgregar(
                                alimento = alimento,
                                onClick = { dialogo = Dialogo.Agregar(alimento) }
                            )
                        }
                    }
                }
            }
        }
    }

    when (val actual = dialogo) {
        is Dialogo.Agregar -> DialogoGramos(
            titulo = "Agregar a ${viewModel.tipo.nombre.lowercase()}",
            nombreAlimento = actual.alimento.nombre,
            base = Macros(
                actual.alimento.calorias,
                actual.alimento.proteinas,
                actual.alimento.carbohidratos,
                actual.alimento.grasas
            ),
            gramosIniciales = "",
            textoConfirmar = "Agregar",
            onConfirmar = { gramos ->
                viewModel.agregar(actual.alimento, gramos)
                dialogo = null
            },
            onCancelar = { dialogo = null }
        )

        is Dialogo.Editar -> DialogoGramos(
            titulo = "Editar cantidad",
            nombreAlimento = actual.consumo.nombre,
            base = Macros(
                actual.consumo.caloriasBase,
                actual.consumo.proteinasBase,
                actual.consumo.carbohidratosBase,
                actual.consumo.grasasBase
            ),
            gramosIniciales = formatearNumero(actual.consumo.gramos),
            textoConfirmar = "Guardar",
            onConfirmar = { gramos ->
                viewModel.cambiarGramos(actual.consumo, gramos)
                dialogo = null
            },
            onCancelar = { dialogo = null }
        )

        is Dialogo.Eliminar -> AlertDialog(
            onDismissRequest = { dialogo = null },
            title = { Text("Quitar alimento") },
            text = {
                Text("¿Quitar ${actual.consumo.nombre} de ${viewModel.tipo.nombre.lowercase()}? Los totales del día se actualizarán.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(actual.consumo)
                    dialogo = null
                }) { Text("Quitar") }
            },
            dismissButton = {
                TextButton(onClick = { dialogo = null }) { Text("Cancelar") }
            }
        )

        null -> Unit
    }
}

@Composable
private fun Encabezado(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun TarjetaTotal(nombreComida: String, total: Macros) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Total de $nombreComida",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${formatearNumero(total.calorias)} kcal",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            FilaMacros(total, colorear = false)
        }
    }
}

@Composable
private fun FilaMacros(macros: Macros, colorear: Boolean = true) {
    val neutro = MaterialTheme.colorScheme.onPrimaryContainer
    Row(
        modifier = Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "P ${formatearNumero(macros.proteinas)} g",
            style = MaterialTheme.typography.labelLarge,
            color = if (colorear) ColorProteinas else neutro
        )
        Text(
            "C ${formatearNumero(macros.carbohidratos)} g",
            style = MaterialTheme.typography.labelLarge,
            color = if (colorear) ColorCarbohidratos else neutro
        )
        Text(
            "G ${formatearNumero(macros.grasas)} g",
            style = MaterialTheme.typography.labelLarge,
            color = if (colorear) ColorGrasas else neutro
        )
    }
}

@Composable
private fun TarjetaConsumo(consumo: Consumo, onEditar: () -> Unit, onEliminar: () -> Unit) {
    val macros = CalculadoraMacros.deConsumo(consumo)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = consumo.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${formatearNumero(consumo.gramos)} g · ${formatearNumero(macros.calorias)} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilaMacros(macros)
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar cantidad de ${consumo.nombre}")
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Quitar ${consumo.nombre}")
            }
        }
    }
}

@Composable
private fun TarjetaAlimentoParaAgregar(alimento: Alimento, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 12.dp),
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
                FilaMacros(
                    Macros(alimento.calorias, alimento.proteinas, alimento.carbohidratos, alimento.grasas)
                )
            }
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Agregar ${alimento.nombre}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Cuadro para capturar los gramos; muestra en vivo cuántos macros aportan. */
@Composable
private fun DialogoGramos(
    titulo: String,
    nombreAlimento: String,
    base: Macros,
    gramosIniciales: String,
    textoConfirmar: String,
    onConfirmar: (Double) -> Unit,
    onCancelar: () -> Unit
) {
    var texto by remember { mutableStateOf(gramosIniciales) }
    var error by remember { mutableStateOf<String?>(null) }

    val gramos = ValidadorConsumo.parsearGramos(texto)
    val vista = if (gramos != null) {
        CalculadoraMacros.calcular(base.calorias, base.proteinas, base.carbohidratos, base.grasas, gramos)
    } else null
    val mensajeError = error

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(nombreAlimento, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it; error = null },
                    label = { Text("Gramos consumidos") },
                    singleLine = true,
                    isError = mensajeError != null,
                    supportingText = if (mensajeError != null) {
                        { Text(mensajeError) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                if (vista != null) {
                    Text(
                        text = "Aporta: ${formatearNumero(vista.calorias)} kcal\n" +
                            "P ${formatearNumero(vista.proteinas)} g · " +
                            "C ${formatearNumero(vista.carbohidratos)} g · " +
                            "G ${formatearNumero(vista.grasas)} g",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val problema = ValidadorConsumo.validarGramos(texto)
                val valor = ValidadorConsumo.parsearGramos(texto)
                if (problema != null || valor == null) {
                    error = problema ?: "Escribe un número válido (por ejemplo 150)."
                } else {
                    onConfirmar(valor)
                }
            }) { Text(textoConfirmar) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
