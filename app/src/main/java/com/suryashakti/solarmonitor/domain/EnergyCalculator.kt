package com.suryashakti.solarmonitor.domain

import kotlin.math.min

object EnergyCalculator {

    fun calculateNetSavings(generation: Float, consumption: Float, rate: Float): Float {
        val solarUsed = min(generation, consumption)
        return solarUsed * rate
    }

    fun calculateGEIScore(generation: Float, consumption: Float): Int {
        if (consumption <= 0f) return 0
        return ((generation / consumption) * 100).toInt().coerceAtMost(100)
    }

    fun weatherMultiplier(condition: String): Float = when (condition) {
        "Sunny" -> 1.0f
        "Partly Cloudy" -> 0.65f
        "Cloudy" -> 0.25f
        else -> 0.25f
    }

    fun calculateEstimatedGeneration(capacityKw: Float, hours: Float, weatherFactor: Float): Float {
        return capacityKw * hours * weatherFactor
    }
}
