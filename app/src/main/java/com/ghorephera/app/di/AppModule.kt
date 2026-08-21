package com.ghorephera.app.di

import android.content.Context
import androidx.room.Room
import com.ghorephera.app.data.local.AppDatabase
import com.ghorephera.app.data.local.FlightDao
import com.ghorephera.app.data.local.GiftDao
import com.ghorephera.app.data.local.PersonDao
import com.ghorephera.app.data.local.PricePointDao
import com.ghorephera.app.data.local.SouvenirDao
import com.ghorephera.app.data.local.TripDao
import com.ghorephera.app.data.repository.FlightRepository
import com.ghorephera.app.data.repository.LocalFlightRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "ghore_phera.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun tripDao(db: AppDatabase): TripDao = db.tripDao()
    @Provides fun personDao(db: AppDatabase): PersonDao = db.personDao()
    @Provides fun giftDao(db: AppDatabase): GiftDao = db.giftDao()
    @Provides fun souvenirDao(db: AppDatabase): SouvenirDao = db.souvenirDao()
    @Provides fun flightDao(db: AppDatabase): FlightDao = db.flightDao()
    @Provides fun pricePointDao(db: AppDatabase): PricePointDao = db.pricePointDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFlightRepository(impl: LocalFlightRepository): FlightRepository
}
