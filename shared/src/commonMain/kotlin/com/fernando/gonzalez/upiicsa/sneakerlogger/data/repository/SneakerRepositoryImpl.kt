package com.fernando.gonzalez.upiicsa.sneakerlogger.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.fernando.gonzalez.upiicsa.sneakerlogger.db.SneakerDatabase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerDetail
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.WearRecord
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.repository.SneakerRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class SneakerRepositoryImpl(
    private val database: SneakerDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SneakerRepository {

    override fun observeSneakers(query: String): Flow<List<Sneaker>> {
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
}
