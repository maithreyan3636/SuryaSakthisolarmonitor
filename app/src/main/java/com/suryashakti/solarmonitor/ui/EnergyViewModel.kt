package com.suryashakti.solarmonitor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.solarmonitor.data.db.EnergyLog
import com.suryashakti.solarmonitor.data.repository.EnergyRepository
import com.suryashakti.solarmonitor.data.datastore.UserPreferencesRepository
import com.suryashakti.solarmonitor.domain.EnergyCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class EnergyViewModel @Inject constructor(
    private val repository: EnergyRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _weatherCondition = MutableStateFlow("Sunny")
    val weatherCondition: StateFlow<String> = _weatherCondition.asStateFlow()

    private val _currentDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    val last30DaysLogs: StateFlow<List<EnergyLog>> = repository.getLast30Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayLog: StateFlow<EnergyLog?> = last30DaysLogs.map { logs ->
        logs.find { it.date == _currentDate.value }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val perUnitRate: StateFlow<Float> = preferencesRepository.perUnitRate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 8.0f)

    val isLoggedIn: StateFlow<Boolean> = preferencesRepository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val userEmail: StateFlow<String> = preferencesRepository.userEmail
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userMobile: StateFlow<String> = preferencesRepository.userMobile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun login(email: String, mobile: String) {
        viewModelScope.launch {
            preferencesRepository.saveUserInfo(email, mobile)
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferencesRepository.logout()
        }
    }

    fun updateWeather(condition: String) {
        _weatherCondition.value = condition
    }

    fun saveGeneration(capacityKw: Float, hours: Float) {
        viewModelScope.launch {
            val multiplier = EnergyCalculator.weatherMultiplier(_weatherCondition.value)
            val generation = EnergyCalculator.calculateEstimatedGeneration(capacityKw, hours, multiplier)
            
            val currentLog = repository.getLogByDate(_currentDate.value)
            val consumption = currentLog?.consumptionKwh ?: 0f
            val rate = perUnitRate.value
            
            val savings = EnergyCalculator.calculateNetSavings(generation, consumption, rate)
            val exported = (generation - consumption).coerceAtLeast(0f)
            
            val newLog = EnergyLog(
                date = _currentDate.value,
                generationKwh = generation,
                consumptionKwh = consumption,
                weatherCondition = _weatherCondition.value,
                perUnitRate = rate,
                netSavings = savings,
                exportedKwh = exported
            )
            repository.saveLog(newLog)
        }
    }

    fun saveConsumption(prevReading: Float, currReading: Float) {
        viewModelScope.launch {
            val consumption = (currReading - prevReading).coerceAtLeast(0f)
            val currentLog = repository.getLogByDate(_currentDate.value)
            val generation = currentLog?.generationKwh ?: 0f
            val rate = perUnitRate.value
            
            val savings = EnergyCalculator.calculateNetSavings(generation, consumption, rate)
            val exported = (generation - consumption).coerceAtLeast(0f)
            
            val newLog = EnergyLog(
                date = _currentDate.value,
                generationKwh = generation,
                consumptionKwh = consumption,
                weatherCondition = _weatherCondition.value,
                perUnitRate = rate,
                netSavings = savings,
                exportedKwh = exported
            )
            repository.saveLog(newLog)
        }
    }

    fun updateRate(rate: Float) {
        viewModelScope.launch {
            preferencesRepository.updatePerUnitRate(rate)
        }
    }
}
