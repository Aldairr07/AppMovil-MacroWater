package com.example.multistoreapp1001.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.multistoreapp1001.domain.validacion.ValidadorAlimento
import com.example.multistoreapp1001.domain.model.Metas
import com.example.multistoreapp1001.domain.model.RegistroAgua
import com.example.multistoreapp1001.domain.model.ResumenDia
import com.example.multistoreapp1001.domain.model.TipoComida
import com.example.multistoreapp1001.domain.model.formatearNumero
import com.example.multistoreapp1001.domain.model.progreso
import com.example.multistoreapp1001.presentation.component.ProgressRing
import com.example.multistoreapp1001.ui.theme.ColorAgua
import com.example.multistoreapp1001.ui.theme.ColorCalorias
import com.example.multistoreapp1001.ui.theme.ColorCarbohidratos
import com.example.multistoreapp1001.ui.theme.ColorGrasas
import com.example.multistoreapp1001.ui.theme.ColorProteinas
import com.example.multistoreapp1001.ui.theme.MultiStoreApp1001Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onOpenComida: (TipoComida) -> Unit,
    onOpenAlimentos: () -> Unit,
    onOpenHistorial: () -> Unit,
    onOpenRequerimientos: () -> Unit,
    onOpenPerfil: () -> Unit,
    modifier: Modifier = Modifier,
    resumen: ResumenDia = ResumenDia(),
    metas: Metas = Metas(),
    correo: String? = null,
    nombre: String = "",
    registrosAgua: List<RegistroAgua> = emptyList(),
    onCerrarSesion: () -> Unit = {},
    onAgregarAgua: (Double) -> Unit = {},
    onEliminarAgua: (RegistroAgua) -> Unit = {}
) {
    val fecha = remember { fechaDeHoy() }
    var mostrarDialogoAgua by remember { mutableStateOf(false) }
    var registroAEliminar by remember { mutableStateOf<RegistroAgua?>(null) }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HOY",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = fecha,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val textoEncabezado = if (nombre.isNotBlank()) nombre else correo
                    if (textoEncabezado != null) {
                        Text(
                            text = textoEncabezado,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onCerrarSesion) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Cerrar sesión"
                    )
                }
            }

            TarjetaCalorias(resumen = resumen, metas = metas)
            TarjetaMacros(resumen = resumen, metas = metas)
            TarjetaAgua(
                resumen = resumen,
                metas = metas,
                registros = registrosAgua,
                onAgregar = { mostrarDialogoAgua = true },
                onEliminar = { registroAEliminar = it }
            )

            Text(
                text = "Comidas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            TipoComida.entries.forEach { tipo ->
                TarjetaComida(
                    tipo = tipo,
                    calorias = resumen.caloriasPorComida[tipo] ?: 0.0,
                    onClick = { onOpenComida(tipo) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaAcceso("🎯", "Requerimientos", onOpenRequerimientos, Modifier.weight(1f))
                TarjetaAcceso("🍏", "Alimentos", onOpenAlimentos, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaAcceso("📅", "Historial", onOpenHistorial, Modifier.weight(1f))
                TarjetaAcceso("👤", "Perfil", onOpenPerfil, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (mostrarDialogoAgua) {
        DialogoAgregarAgua(
            onConfirmar = { litros ->
                onAgregarAgua(litros)
                mostrarDialogoAgua = false
            },
            onCancelar = { mostrarDialogoAgua = false }
        )
    }

    val aEliminar = registroAEliminar
    if (aEliminar != null) {
        AlertDialog(
            onDismissRequest = { registroAEliminar = null },
            title = { Text("Quitar registro de agua") },
            text = {
                Text(
                    "¿Quitar este registro de ${formatearNumero(aEliminar.litros)} L? " +
                        "El total y el porcentaje de hoy se recalculan."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onEliminarAgua(aEliminar)
                    registroAEliminar = null
                }) { Text("Quitar") }
            },
            dismissButton = {
                TextButton(onClick = { registroAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

/** Cuadro para registrar agua consumida: atajos de cantidades comunes o una cantidad personalizada. */
@Composable
private fun DialogoAgregarAgua(
    onConfirmar: (Double) -> Unit,
    onCancelar: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    val personalizado = ValidadorAlimento.parsearNumero(texto)?.takeIf { it > 0 }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Registrar agua") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "¿Cuánta agua tomaste?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.25 to "250 ml", 0.5 to "500 ml", 1.0 to "1 L").forEach { (litros, etiqueta) ->
                        TextButton(onClick = { onConfirmar(litros) }) { Text(etiqueta) }
                    }
                }
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Otra cantidad (litros)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { personalizado?.let(onConfirmar) },
                enabled = personalizado != null
            ) { Text("Agregar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@Composable
private fun TarjetaCalorias(resumen: ResumenDia, metas: Metas) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProgressRing(
                progress = progreso(resumen.calorias, metas.calorias),
                color = ColorCalorias,
                strokeWidth = 14.dp,
                modifier = Modifier.size(140.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔥", fontSize = 22.sp)
                    Text(
                        text = formatearNumero(resumen.calorias),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "kcal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text("Calorías", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${formatearNumero(resumen.calorias)} / ${formatearNumero(metas.calorias)} kcal",
                    style = MaterialTheme.typography.bodyLarge
                )
                val restantes = (metas.calorias - resumen.calorias).coerceAtLeast(0.0)
                Text(
                    text = "Restan ${formatearNumero(restantes)} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TarjetaMacros(resumen: ResumenDia, metas: Metas) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AnilloMacro("Carbohidratos", resumen.carbohidratos, metas.carbohidratos, ColorCarbohidratos)
            AnilloMacro("Proteínas", resumen.proteinas, metas.proteinas, ColorProteinas)
            AnilloMacro("Grasas", resumen.grasas, metas.grasas, ColorGrasas)
        }
    }
}

@Composable
private fun AnilloMacro(nombre: String, consumido: Double, meta: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ProgressRing(
            progress = progreso(consumido, meta),
            color = color,
            strokeWidth = 9.dp,
            modifier = Modifier.size(84.dp)
        ) {
            Text(
                text = "${formatearNumero(consumido)} g",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = nombre,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            textAlign = TextAlign.Center
        )
        Text(
            text = "de ${formatearNumero(meta)} g",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TarjetaAgua(
    resumen: ResumenDia,
    metas: Metas,
    registros: List<RegistroAgua>,
    onAgregar: () -> Unit,
    onEliminar: (RegistroAgua) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("💧 Agua", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${formatearNumero(resumen.aguaLitros)} / ${formatearNumero(metas.aguaLitros)} L",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    IconButton(onClick = onAgregar) {
                        Icon(Icons.Filled.Add, contentDescription = "Registrar agua")
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progreso(resumen.aguaLitros, metas.aguaLitros) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = ColorAgua,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            if (registros.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    registros.forEach { registro ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatearNumero(registro.litros)} L",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { onEliminar(registro) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Quitar registro de ${formatearNumero(registro.litros)} L",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaComida(tipo: TipoComida, calorias: Double, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(tipo.emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tipo.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${formatearNumero(calorias)} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Agregar a ${tipo.nombre}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TarjetaAcceso(
    emoji: String,
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

private fun fechaDeHoy(): String {
    val formato = SimpleDateFormat("EEEE d 'de' MMMM", Locale.forLanguageTag("es-MX"))
    return formato.format(Date()).replaceFirstChar { it.uppercase() }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MultiStoreApp1001Theme(dynamicColor = false) {
        HomeScreen(
            onOpenComida = {},
            onOpenAlimentos = {},
            onOpenHistorial = {},
            onOpenRequerimientos = {},
            onOpenPerfil = {}
        )
    }
}
