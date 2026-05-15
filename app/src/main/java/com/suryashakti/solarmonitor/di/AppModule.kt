package com.suryashakti.solarmonitor.di

import android.content.Context
import androidx.room.Room
import com.suryashakti.solarmonitor.data.db.AppDatabase
import com.suryashakti.solarmonitor.data.db.EnergyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "surya_shakti_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideEnergyDao(database: AppDatabase): EnergyDao {
        return database.energyDao()
    }

    @Provides
    @Singleton
    fun provideEnergyRepository(energyDao: EnergyDao): com.suryashakti.solarmonitor.data.repository.EnergyRepository {
        return com.suryashakti.solarmonitor.data.repository.EnergyRepository(energyDao)
    }

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(@dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context): com.suryashakti.solarmonitor.data.datastore.UserPreferencesRepository {
        return com.suryashakti.solarmonitor.data.datastore.UserPreferencesRepository(context)
    }
}
