package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.repository

import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerDetail
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerImportEntry
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface SneakerRepository {
    fun observeSneakers(query: String, sortOption: SortOption): Flow<List<Sneaker>>
    fun observeSneakerDetail(sneakerId: Long): Flow<SneakerDetail?>
    suspend fun addSneaker(name: String, imagePath: String?): Long
    suspend fun addWear(sneakerId: Long, date: LocalDate)
    suspend fun deleteSneaker(sneakerId: Long)
    suspend fun deleteWear(wearId: Long)
    suspend fun updateSneakerImage(sneakerId: Long, imagePath: String)
    suspend fun updateSneakerName(sneakerId: Long, name: String)
    suspend fun sneakerNameExists(name: String, excludeSneakerId: Long?): Boolean
    suspend fun getAllSneakersForExport(): List<SneakerDetail>
    suspend fun replaceAllSneakers(entries: List<SneakerImportEntry>)
    suspend fun hasAnySneakers(): Boolean
}
