package com.suryashakti.solarmonitor.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnergyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(log: EnergyLog)

    @Query("SELECT * FROM energy_log ORDER BY date DESC LIMIT 30")
    fun getLast30Days(): Flow<List<EnergyLog>>

    @Query("SELECT * FROM energy_log WHERE date = :date")
    suspend fun getByDate(date: String): EnergyLog?

    @Query("DELETE FROM energy_log")
    suspend fun deleteAll()
}
