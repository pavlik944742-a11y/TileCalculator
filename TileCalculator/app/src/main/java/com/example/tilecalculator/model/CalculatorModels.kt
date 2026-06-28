package com.example.tilecalculator.model

import java.util.UUID

data class PlotInput(
    val id: String = UUID.randomUUID().toString(),
    val length: String = "",
    val width: String = "",
    val edgeType: EdgeType = EdgeType.NONE
) {
    val area: Double
        get() = (length.toDoubleOrNull() ?: 0.0) * (width.toDoubleOrNull() ?: 0.0)
    
    val borderLength: Double
        get() = when (edgeType) {
            EdgeType.BORDER, EdgeType.BOTH -> width.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    
    val drainLength: Double
        get() = when (edgeType) {
            EdgeType.DRAIN, EdgeType.BOTH -> width.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
}

enum class EdgeType(val displayName: String, val code: String) {
    NONE("Нет", ""),
    BORDER("Бордюр (б)", "б"),
    DRAIN("Ливневка (л)", "л"),
    BOTH("Бордюр + Ливневка (бл)", "бл")
}

data class MaterialPrices(
    val tilePrice: Double = 800.0,
    val borderPrice: Double = 350.0,
    val drainPrice: Double = 1200.0,
    val geotextilePrice: Double = 60.0,
    val screeningsPrice: Double = 650.0,
    val cementPrice: Double = 550.0,
    val sandPrice: Double = 240.0
)

data class WorkPrices(
    val basePreparationPrice: Double = 600.0,
    val tileLayingPrice: Double = 500.0,
    val borderInstallPrice: Double = 400.0,
    val drainInstallPrice: Double = 700.0
)

data class CalculationResult(
    val totalArea: Double = 0.0,
    val totalBorderLength: Double = 0.0,
    val totalDrainLength: Double = 0.0,
    val pillowVolume: Double = 0.0,
    val materialsCost: Double = 0.0,
    val worksCost: Double = 0.0,
    val transportCost: Double = 0.0,
    val totalCost: Double = 0.0,
    val materialBreakdown: Map<String, Double> = emptyMap(),
    val worksBreakdown: Map<String, Double> = emptyMap()
)
