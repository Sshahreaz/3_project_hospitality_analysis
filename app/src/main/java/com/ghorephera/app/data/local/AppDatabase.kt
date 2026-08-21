package com.ghorephera.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.model.Gift
import com.ghorephera.app.data.model.Person
import com.ghorephera.app.data.model.PricePoint
import com.ghorephera.app.data.model.Souvenir
import com.ghorephera.app.data.model.Trip

@Database(
    entities = [
        Trip::class,
        Person::class,
        Gift::class,
        Souvenir::class,
        FlightOffer::class,
        PricePoint::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun personDao(): PersonDao
    abstract fun giftDao(): GiftDao
    abstract fun souvenirDao(): SouvenirDao
    abstract fun flightDao(): FlightDao
    abstract fun pricePointDao(): PricePointDao
}
