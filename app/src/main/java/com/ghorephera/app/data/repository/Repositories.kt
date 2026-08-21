package com.ghorephera.app.data.repository

import com.ghorephera.app.data.local.FlightDao
import com.ghorephera.app.data.local.GiftDao
import com.ghorephera.app.data.local.PersonDao
import com.ghorephera.app.data.local.PricePointDao
import com.ghorephera.app.data.local.SouvenirDao
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.model.Gift
import com.ghorephera.app.data.model.Person
import com.ghorephera.app.data.model.PricePoint
import com.ghorephera.app.data.model.Souvenir
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

interface FlightRepository {
    fun observeOffers(): Flow<List<FlightOffer>>
    fun observeCheapest(): Flow<FlightOffer?>
    fun observePriceHistory(): Flow<List<PricePoint>>
    fun loadSeedMeta(): com.ghorephera.app.data.model.FlightSeedMeta
    suspend fun refresh(): Result<Unit>
}

@Singleton
class LocalFlightRepository @Inject constructor(
    private val flightDao: FlightDao,
    private val pricePointDao: PricePointDao,
    private val seedRepository: SeedRepository
) : FlightRepository {
    override fun observeOffers() = flightDao.observeAll()
    override fun observeCheapest() = flightDao.observeCheapest()
    override fun observePriceHistory() = pricePointDao.observeAll()
    override fun loadSeedMeta() = seedRepository.loadFlightSeedMeta()
    override suspend fun refresh() = runCatching { seedRepository.reloadFlightsFromSeed() }
}

@Singleton
class GiftRepository @Inject constructor(
    private val personDao: PersonDao,
    private val giftDao: GiftDao
) {
    fun observePeople(): Flow<List<Person>> = personDao.observeAll()
    fun observeGifts(): Flow<List<Gift>> = giftDao.observeAll()
    fun observeGiftCount(): Flow<Int> = giftDao.observeCount()
    fun observeBoughtCount(): Flow<Int> = giftDao.observeBoughtCount()
    fun observeSpentUsd(): Flow<Double> = giftDao.observeSpentUsd()
    suspend fun setBought(id: Long, bought: Boolean) = giftDao.setBought(id, bought)
    suspend fun insertGift(gift: Gift) = giftDao.insert(gift)
    suspend fun updateGift(gift: Gift) = giftDao.update(gift)
    suspend fun deleteGift(gift: Gift) = giftDao.delete(gift)
    suspend fun insertPerson(person: Person): Long = personDao.insert(person)
    suspend fun updatePerson(person: Person) = personDao.update(person)
    suspend fun deletePerson(person: Person) = personDao.delete(person)
}

@Singleton
class SouvenirRepository @Inject constructor(
    private val souvenirDao: SouvenirDao
) {
    fun observeAll(): Flow<List<Souvenir>> = souvenirDao.observeAll()
    suspend fun setPacked(id: Long, packed: Boolean) = souvenirDao.setPacked(id, packed)
    suspend fun insert(s: Souvenir) = souvenirDao.insert(s)
    suspend fun update(s: Souvenir) = souvenirDao.update(s)
    suspend fun delete(s: Souvenir) = souvenirDao.delete(s)
}
