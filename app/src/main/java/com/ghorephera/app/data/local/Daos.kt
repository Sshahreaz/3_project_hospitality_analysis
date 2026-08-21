package com.ghorephera.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.model.Gift
import com.ghorephera.app.data.model.Person
import com.ghorephera.app.data.model.PricePoint
import com.ghorephera.app.data.model.Souvenir
import com.ghorephera.app.data.model.Trip
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Query("SELECT * FROM trips WHERE id = 1 LIMIT 1")
    fun observeTrip(): Flow<Trip?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(trip: Trip)
}

@Dao
interface PersonDao {
    @Query("SELECT * FROM people ORDER BY id ASC")
    fun observeAll(): Flow<List<Person>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(person: Person): Long

    @Update
    suspend fun update(person: Person)

    @Delete
    suspend fun delete(person: Person)
}

@Dao
interface GiftDao {
    @Query("SELECT * FROM gifts ORDER BY id ASC")
    fun observeAll(): Flow<List<Gift>>

    @Query("SELECT COUNT(*) FROM gifts")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM gifts WHERE bought = 1")
    fun observeBoughtCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(priceUsd), 0) FROM gifts WHERE bought = 1")
    fun observeSpentUsd(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(gift: Gift): Long

    @Update
    suspend fun update(gift: Gift)

    @Delete
    suspend fun delete(gift: Gift)

    @Query("UPDATE gifts SET bought = :bought WHERE id = :id")
    suspend fun setBought(id: Long, bought: Boolean)
}

@Dao
interface SouvenirDao {
    @Query("SELECT * FROM souvenirs ORDER BY id ASC")
    fun observeAll(): Flow<List<Souvenir>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(souvenir: Souvenir): Long

    @Update
    suspend fun update(souvenir: Souvenir)

    @Delete
    suspend fun delete(souvenir: Souvenir)

    @Query("UPDATE souvenirs SET packed = :packed WHERE id = :id")
    suspend fun setPacked(id: Long, packed: Boolean)
}

@Dao
interface FlightDao {
    @Query("SELECT * FROM flight_offers ORDER BY priceUsd ASC")
    fun observeAll(): Flow<List<FlightOffer>>

    @Query("SELECT * FROM flight_offers ORDER BY priceUsd ASC LIMIT 1")
    fun observeCheapest(): Flow<FlightOffer?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(offers: List<FlightOffer>)

    @Query("DELETE FROM flight_offers")
    suspend fun clear()
}

@Dao
interface PricePointDao {
    @Query("SELECT * FROM price_points ORDER BY weekStart ASC")
    fun observeAll(): Flow<List<PricePoint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(points: List<PricePoint>)

    @Query("DELETE FROM price_points")
    suspend fun clear()
}
