package com.suryashakti.solarmonitor.data.repository

import com.suryashakti.solarmonitor.data.db.EnergyDao
import com.suryashakti.solarmonitor.data.db.EnergyLog
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnergyRepository @Inject constructor(
    private val energyDao: EnergyDao
) {
    fun getLast30Days(): Flow<List<EnergyLog>> = energyDao.getLast30Days()

    suspend fun getLogByDate(date: String): EnergyLog? = energyDao.getByDate(date)

    suspend fun saveLog(log: EnergyLog) = energyDao.insertOrReplace(log)

    suspend fun deleteAll() = energyDao.deleteAll()
}
