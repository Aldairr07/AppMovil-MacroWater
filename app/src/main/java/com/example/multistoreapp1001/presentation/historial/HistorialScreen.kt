package com.example.multistoreapp1001.presentation.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.multistoreapp1001.domain.model.Metas
import com.example.multistoreapp1001.domain.model.ResumenDia
import com.example.multistoreapp1001.domain.model.TipoComida
import com.example.multistoreapp1001.domain.model.fechaLegible
import com.example.multistoreapp1001.domain.model.formatearNumero
import com.example.multistoreapp1001.ui.theme.ColorAgua
import com.example.multistoreapp1001.ui.theme.ColorCalorias
import com.example.multistoreapp1001.ui.theme.ColorCarbohidratos
import com.example.multistoreapp1001.ui.theme.ColorGrasas
import com.example.multistoreapp1001.ui.theme.ColorProteinas

/** Permite navegar día por día (sin pasarse de hoy) y ver lo consumido de comida y agua ese día. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistorialViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Historial") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SelectorDeDia(
                fecha = estado.fecha,
                esHoy = estado.esHoy,
                onAnterior = viewModel::diaAnterior,
                onSiguiente = viewModel::diaSiguiente
            )

            if (estado.error != null) {
                Text(
                    text = estado.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            TarjetaResumenDia(resumen = estado.resumen, metas = estado.metas)
            TarjetaComidas(resumen = estado.resumen)
        }
    }
}

@Composable
private fun SelectorDeDia(
    fecha: String,
    esHoy: Boolean,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onAnterior) {
            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Día anterior")
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = fechaLegible(fecha),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (esHoy) {
                Text(
                    text = "Hoy",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        IconButton(onClick = onSiguiente, enabled = !esHoy) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = "Día siguiente",
                tint = if (esHoy) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TarjetaResumenDia(resumen: ResumenDia, metas: Metas) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilaRequerimiento("🔥 Calorías", resumen.calorias, metas.calorias, "kcal", ColorCalorias)
            FilaRequerimiento("🥖 Carbohidratos", resumen.carbohidratos, metas.carbohidratos, "g", ColorCarbohidratos)
            FilaRequerimiento("🍗 Proteínas", resumen.proteinas, metas.proteinas, "g", ColorProteinas)
            FilaRequerimiento("🥑 Grasas", resumen.grasas, metas.grasas, "g", ColorGrasas)
            FilaRequerimiento("💧 Agua", resumen.aguaLitros, metas.aguaLitros, "L", ColorAgua)
        }
    }
}

@Composable
private fun FilaRequerimiento(etiqueta: String, consumido: Double, meta: Double, unidad: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiqueta, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            text = "${formatearNumero(consumido)} / ${formatearNumero(meta)} $unidad",
            style = MaterialTheme.typography.bodyMedium,
            color = color
        )
    }
}

@Composable
private fun TarjetaComidas(resumen: ResumenDia) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Por comida", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            TipoComida.entries.forEach { tipo ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${tipo.emoji} ${tipo.nombre}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${formatearNumero(resumen.caloriasPorComida[tipo] ?: 0.0)} kcal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
