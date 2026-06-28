package com.example.tilecalculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tilecalculator.model.EdgeType
import com.example.tilecalculator.model.PlotInput
import com.example.tilecalculator.viewmodel.CalculatorViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val plots by viewModel.plots.collectAsState()
    val pillowHeight by viewModel.pillowHeight.collectAsState()
    val materialPrices by viewModel.materialPrices.collectAsState()
    val workPrices by viewModel.workPrices.collectAsState()
    val transportCost by viewModel.transportCost.collectAsState()
    val result by viewModel.calculationResult.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Калькулятор укладки плитки") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Участки укладки",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            items(plots, key = { it.id }) { plot ->
                PlotInputCard(
                    plot = plot,
                    onUpdate = { updatedPlot ->
                        viewModel.updatePlot(plot.id, updatedPlot)
                    },
                    onDelete = {
                        viewModel.removePlot(plot.id)
                    }
                )
            }

            item {
                Button(
                    onClick = { viewModel.addPlot() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Добавить участок")
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Параметры основания",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pillowHeight,
                            onValueChange = { viewModel.updatePillowHeight(it) },
                            label = { Text("Высота подушки (м)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                PriceSection(
                    title = "Цены на материалы",
                    prices = listOf(
                        "Плитка (руб/м²)" to materialPrices.tilePrice,
                        "Бордюр (руб/м)" to materialPrices.borderPrice,
                        "Ливневка (руб/м)" to materialPrices.drainPrice,
                        "Геотекстиль (руб/м²)" to materialPrices.geotextilePrice,
                        "Отсев (руб/м³)" to materialPrices.screeningsPrice,
                        "Цемент (руб/меш)" to materialPrices.cementPrice,
                        "Песок кварц. (руб/10м²)" to materialPrices.sandPrice
                    ),
                    onPriceChange = { index, value ->
                        val newPrices = materialPrices.copy(
                            tilePrice = if (index == 0) value else materialPrices.tilePrice,
                            borderPrice = if (index == 1) value else materialPrices.borderPrice,
                            drainPrice = if (index == 2) value else materialPrices.drainPrice,
                            geotextilePrice = if (index == 3) value else materialPrices.geotextilePrice,
                            screeningsPrice = if (index == 4) value else materialPrices.screeningsPrice,
                            cementPrice = if (index == 5) value else materialPrices.cementPrice,
                            sandPrice = if (index == 6) value else materialPrices.sandPrice
                        )
                        viewModel.updateMaterialPrices(newPrices)
                    }
                )
            }

            item {
                PriceSection(
                    title = "Цены на работы",
                    prices = listOf(
                        "Подготовка основания (руб/м³)" to workPrices.basePreparationPrice,
                        "Укладка плитки (руб/м²)" to workPrices.tileLayingPrice,
                        "Установка бордюров (руб/м)" to workPrices.borderInstallPrice,
                        "Установка ливневки (руб/м)" to workPrices.drainInstallPrice
                    ),
                    onPriceChange = { index, value ->
                        val newPrices = workPrices.copy(
                            basePreparationPrice = if (index == 0) value else workPrices.basePreparationPrice,
                            tileLayingPrice = if (index == 1) value else workPrices.tileLayingPrice,
                            borderInstallPrice = if (index == 2) value else workPrices.borderInstallPrice,
                            drainInstallPrice = if (index == 3) value else workPrices.drainInstallPrice
                        )
                        viewModel.updateWorkPrices(newPrices)
                    }
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Транспортные расходы",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = transportCost,
                            onValueChange = { viewModel.updateTransportCost(it) },
                            label = { Text("Стоимость доставки (руб)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                ResultsSection(result = result)
            }
        }
    }
}

@Composable
fun PlotInputCard(
    plot: PlotInput,
    onUpdate: (PlotInput) -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Участок", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = plot.length,
                    onValueChange = { onUpdate(plot.copy(length = it)) },
                    label = { Text("Длина (м)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = plot.width,
                    onValueChange = { onUpdate(plot.copy(width = it)) },
                    label = { Text("Ширина (м)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Тип кромки по ширине:", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EdgeType.values().forEach { edgeType ->
                    FilterChip(
                        selected = plot.edgeType == edgeType,
                        onClick = { onUpdate(plot.copy(edgeType = edgeType)) },
                        label = { Text(edgeType.code.ifEmpty { "Нет" }) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            if (plot.area > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Площадь: ${"%.2f".format(plot.area)} м² | " +
                    "Бордюр: ${"%.2f".format(plot.borderLength)} м | " +
                    "Ливневка: ${"%.2f".format(plot.drainLength)} м",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PriceSection(
    title: String,
    prices: List<Pair<String, Double>>,
    onPriceChange: (Int, Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            prices.forEachIndexed { index, (name, price) ->
                OutlinedTextField(
                    value = price.toString(),
                    onValueChange = { 
                        onPriceChange(index, it.toDoubleOrNull() ?: 0.0)
                    },
                    label = { Text(name) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun ResultsSection(result: com.example.tilecalculator.model.CalculationResult) {
    val numberFormat = NumberFormat.getNumberInstance(Locale("ru"))
    numberFormat.maximumFractionDigits = 0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Результаты расчета",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Объемы работ:", fontWeight = FontWeight.Bold)
            Text("Общая площадь: ${"%.2f".format(result.totalArea)} м²")
            Text("Длина бордюра: ${"%.2f".format(result.totalBorderLength)} м")
            Text("Длина ливневки: ${"%.2f".format(result.totalDrainLength)} м")
            Text("Объем подушки: ${"%.2f".format(result.pillowVolume)} м³")
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Материалы:", fontWeight = FontWeight.Bold)
            result.materialBreakdown.forEach { (name, cost) ->
                Text("$name: ${numberFormat.format(cost)} руб.")
            }
            Text(
                "Итого материалы: ${numberFormat.format(result.materialsCost)} руб.",
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Работы:", fontWeight = FontWeight.Bold)
            result.worksBreakdown.forEach { (name, cost) ->
                Text("$name: ${numberFormat.format(cost)} руб.")
            }
            Text(
                "Итого работы: ${numberFormat.format(result.worksCost)} руб.",
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Транспорт: ${numberFormat.format(result.transportCost)} руб.")
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "ОБЩАЯ СТОИМОСТЬ: ${numberFormat.format(result.totalCost)} руб.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
