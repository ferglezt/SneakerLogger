package com.fernando.gonzalez.upiicsa.sneakerlogger.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.fernando.gonzalez.upiicsa.sneakerlogger.db.SneakerDatabase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerDetail
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerImportEntry
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.WearRecord
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.repository.SneakerRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class SneakerRepositoryImpl(
    private val database: SneakerDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SneakerRepository {

    override fun observeSneakers(query: String, sortOption: SortOption): Flow<List<Sneaker>> {
        val normalizedQuery = query.trim().takeIf { it.isNotEmpty() }
        return database.sneakerQueries
            .selectSneakers(normalizedQuery) { id, name, imagePath, wearCount, lastWorn ->
                Sneaker(
                    id = id,
                    name = name,
                    imagePath = imagePath,
                    wearCount = wearCount,
                    lastWornDate = lastWorn?.let(LocalDate::parse),
                )
            }
            .asFlow()
            .mapToList(ioDispatcher)
            .map { it.sortedWith(comparatorFor(sortOption)) }
    }

    private fun comparatorFor(sortOption: SortOption): Comparator<Sneaker> {
        val byNameAsc = compareBy<Sneaker> { it.name.lowercase() }
        return when (sortOption) {
            SortOption.LEAST_RECENTLY_WORN ->
                compareBy<Sneaker, LocalDate?>(nullsFirst()) { it.lastWornDate }.then(byNameAsc)
            SortOption.MOST_RECENTLY_WORN ->
                compareBy<Sneaker, LocalDate?>(nullsLast(reverseOrder())) { it.lastWornDate }.then(byNameAsc)
            SortOption.HIGHEST_WEAR_COUNT ->
                compareByDescending<Sneaker> { it.wearCount }.then(byNameAsc)
            SortOption.LOWEST_WEAR_COUNT ->
                compareBy<Sneaker> { it.wearCount }.then(byNameAsc)
            SortOption.NAME_ASC -> byNameAsc
            SortOption.NAME_DESC -> compareByDescending<Sneaker> { it.name.lowercase() }
        }
    }

    override fun observeSneakerDetail(sneakerId: Long): Flow<SneakerDetail?> {
        val sneakerFlow = database.sneakerQueries
            .selectSneakerById(sneakerId)
            .asFlow()
            .mapToOneOrNull(ioDispatcher)
        val historyFlow = database.sneakerQueries
            .selectWearHistory(sneakerId) { id, wearDate -> WearRecord(id, LocalDate.parse(wearDate)) }
            .asFlow()
            .mapToList(ioDispatcher)

        return combine(sneakerFlow, historyFlow) { sneaker, history ->
            sneaker?.let {
                SneakerDetail(
                    id = it.id,
                    name = it.name,
                    imagePath = it.imagePath,
                    wearHistory = history,
                )
            }
        }
    }

    override suspend fun addSneaker(name: String, imagePath: String?): Long = withContext(ioDispatcher) {
        database.sneakerQueries.transactionWithResult {
            database.sneakerQueries.insertSneaker(name, imagePath)
            database.sneakerQueries.lastInsertRowId().executeAsOne()
        }
    }

    override suspend fun addWear(sneakerId: Long, date: LocalDate) {
        withContext(ioDispatcher) {
            database.sneakerQueries.insertWear(sneakerId, date.toString())
        }
    }

    override suspend fun deleteSneaker(sneakerId: Long) {
        withContext(ioDispatcher) {
            database.sneakerQueries.transaction {
                database.sneakerQueries.deleteWearEntriesForSneaker(sneakerId)
                database.sneakerQueries.deleteSneaker(sneakerId)
            }
        }
    }

    override suspend fun deleteWear(wearId: Long) {
        withContext(ioDispatcher) {
            database.sneakerQueries.deleteWearEntry(wearId)
        }
    }

    override suspend fun updateSneakerImage(sneakerId: Long, imagePath: String) {
        withContext(ioDispatcher) {
            database.sneakerQueries.updateSneakerImage(imagePath, sneakerId)
        }
    }

    override suspend fun updateSneakerName(sneakerId: Long, name: String) {
        withContext(ioDispatcher) {
            database.sneakerQueries.updateSneakerName(name, sneakerId)
        }
    }

    override suspend fun sneakerNameExists(name: String, excludeSneakerId: Long?): Boolean = withContext(ioDispatcher) {
        database.sneakerQueries.sneakerNameExists(name, excludeSneakerId).executeAsOne()
    }

    override suspend fun getAllSneakersForExport(): List<SneakerDetail> = withContext(ioDispatcher) {
        val sneakers = database.sneakerQueries.selectAllSneakers().executeAsList()
        val wearEntries = database.sneakerQueries.selectAllWearEntries().executeAsList()
        sneakers.map { sneaker ->
            SneakerDetail(
                id = sneaker.id,
                name = sneaker.name,
                imagePath = sneaker.imagePath,
                wearHistory = wearEntries
                    .filter { it.sneakerId == sneaker.id }
                    .map { WearRecord(it.id, LocalDate.parse(it.wearDate)) },
            )
        }
    }

    override suspend fun replaceAllSneakers(entries: List<SneakerImportEntry>) {
        withContext(ioDispatcher) {
            database.sneakerQueries.transaction {
                database.sneakerQueries.deleteAllWearEntries()
                database.sneakerQueries.deleteAllSneakers()
                entries.forEach { entry ->
                    database.sneakerQueries.insertSneaker(entry.name, entry.imagePath)
                    val sneakerId = database.sneakerQueries.lastInsertRowId().executeAsOne()
                    entry.wearDates.forEach { date ->
                        database.sneakerQueries.insertWear(sneakerId, date.toString())
                    }
                }
            }
        }
    }

    override suspend fun hasAnySneakers(): Boolean = withContext(ioDispatcher) {
        database.sneakerQueries.sneakerCount().executeAsOne() > 0
    }
}
