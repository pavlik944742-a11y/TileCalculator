package com.example.tilecalculator.viewmodel

import androidx.lifecycle.ViewModel
import com.example.tilecalculator.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {
    private val _plots = MutableStateFlow(listOf(PlotInput()))
    val plots: StateFlow<List<PlotInput>> = _plots.asStateFlow()

    private val _pillowHeight = MutableStateFlow("0.15")
    val pillowHeight: StateFlow<String> = _pillowHeight.asStateFlow()

    private val _materialPrices = MutableStateFlow(MaterialPrices())
    val materialPrices: StateFlow<MaterialPrices> = _materialPrices.asStateFlow()

    private val _workPrices = MutableStateFlow(WorkPrices())
    val workPrices: StateFlow<WorkPrices> = _workPrices.asStateFlow()

    private val _transportCost = MutableStateFlow("0")
    val transportCost: StateFlow<String> = _transportCost.asStateFlow()

    private val _calculationResult = MutableStateFlow(CalculationResult())
    val calculationResult: StateFlow<CalculationResult> = _calculationResult.asStateFlow()

    fun addPlot() {
        _plots.update { it + PlotInput() }
    }

    fun removePlot(id: String) {
        _plots.update { plots ->
            if (plots.size > 1) plots.filter { it.id != id }
            else plots
        }
    }

    fun updatePlot(id: String, plot: PlotInput) {
        _plots.update { plots ->
            plots.map { if (it.id == id) plot else it }
        }
        calculate()
    }

    fun updatePillowHeight(height: String) {
        _pillowHeight.value = height
        calculate()
    }

    fun updateMaterialPrices(prices: MaterialPrices) {
        _materialPrices.value = prices
        calculate()
    }

    fun updateWorkPrices(prices: WorkPrices) {
        _workPrices.value = prices
        calculate()
    }

    fun updateTransportCost(cost: String) {
        _transportCost.value = cost
        calculate()
    }

    fun calculate() {
        val currentPlots = _plots.value
        val height = _pillowHeight.value.toDoubleOrNull() ?: 0.15
        val matPrices = _materialPrices.value
        val workPrices = _workPrices.value
        val transport = _transportCost.value.toDoubleOrNull() ?: 0.0

        val totalArea = currentPlots.sumOf { it.area }
        val totalBorder = currentPlots.sumOf { it.borderLength }
        val totalDrain = currentPlots.sumOf { it.drainLength }
        val volume = totalArea * height

        val tileCost = totalArea * matPrices.tilePrice
        val borderCost = totalBorder * matPrices.borderPrice
        val drainCost = totalDrain * matPrices.drainPrice
        val geotextileCost = totalArea * matPrices.geotextilePrice
        val screeningsCost = volume * matPrices.screeningsPrice
        val cementCost = volume * matPrices.cementPrice
        val sandCost = (totalArea / 10) * matPrices.sandPrice

        val totalMaterials = tileCost + borderCost + drainCost +
                            geotextileCost + screeningsCost + cementCost + sandCost

        val basePrepCost = volume * workPrices.basePreparationPrice
        val tileLayingCost = totalArea * workPrices.tileLayingPrice
        val borderInstallCost = totalBorder * workPrices.borderInstallPrice
        val drainInstallCost = totalDrain * workPrices.drainInstallPrice

        val totalWorks = basePrepCost + tileLayingCost + borderInstallCost + drainInstallCost

        _calculationResult.value = CalculationResult(
            totalArea = totalArea,
            totalBorderLength = totalBorder,
            totalDrainLength = totalDrain,
            pillowVolume = volume,
            materialsCost = totalMaterials,
            worksCost = totalWorks,
            transportCost = transport,
            totalCost = totalMaterials + totalWorks + transport,
            materialBreakdown = mapOf(
                "Плитка" to tileCost,
                "Бордюр" to borderCost,
                "Ливневка" to drainCost,
                "Геотекстиль" to geotextileCost,
                "Отсев" to screeningsCost,
                "Цемент" to cementCost,
                "Песок кварцевый" to sandCost
            ),
            worksBreakdown = mapOf(
                "Подготовка основания" to basePrepCost,
                "Укладка плитки" to tileLayingCost,
                "Установка бордюров" to borderInstallCost,
                "Установка ливневки" to drainInstallCost
            )
        )
    }
}
