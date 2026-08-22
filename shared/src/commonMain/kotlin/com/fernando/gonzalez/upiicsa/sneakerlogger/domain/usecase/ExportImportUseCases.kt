package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase

import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.CollectionBundle
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.ExportedSneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerImportEntry
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.ImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.repository.SneakerRepository
import kotlin.io.encoding.Base64
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json

class ExportCollectionUseCase(
    private val repository: SneakerRepository,
    private val imageStorage: ImageStorage,
) {
    suspend operator fun invoke(): String {
        val sneakers = repository.getAllSneakersForExport()
        val exported = sneakers.map { detail ->
            ExportedSneaker(
                name = detail.name,
                imageBase64 = detail.imagePath?.let { Base64.encode(imageStorage.readImage(it)) },
                wearDates = detail.wearHistory.map { it.date.toString() },
            )
        }
        return Json.encodeToString(CollectionBundle(sneakers = exported))
    }
}

class HasExistingCollectionUseCase(private val repository: SneakerRepository) {
    suspend operator fun invoke(): Boolean = repository.hasAnySneakers()
}

class ImportCollectionUseCase(
    private val repository: SneakerRepository,
    private val imageStorage: ImageStorage,
) {
    suspend operator fun invoke(bundleJson: String) {
        val bundle = Json.decodeFromString<CollectionBundle>(bundleJson)
        val oldImagePaths = repository.getAllSneakersForExport().mapNotNull { it.imagePath }

        val entries = bundle.sneakers.map { exported ->
            SneakerImportEntry(
                name = exported.name,
                imagePath = exported.imageBase64?.let { imageStorage.saveImage(Base64.decode(it)) },
                wearDates = exported.wearDates.map(LocalDate::parse),
            )
        }

        repository.replaceAllSneakers(entries)
        oldImagePaths.forEach { imageStorage.deleteImage(it) }
    }
}
