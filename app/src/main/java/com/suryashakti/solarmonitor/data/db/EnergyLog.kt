package com.suryashakti.solarmonitor.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "energy_log")
data class EnergyLog(
    @PrimaryKey val date: String,   // "YYYY-MM-DD"
    val generationKwh: Float,
    val consumptionKwh: Float,
    val weatherCondition: String,   // "Sunny"|"Partly Cloudy"|"Cloudy"
    val perUnitRate: Float,
    val netSavings: Float,          // = min(generation, consumption) * perUnitRate
    val exportedKwh: Float          // = max(0, generation - consumption)
)
