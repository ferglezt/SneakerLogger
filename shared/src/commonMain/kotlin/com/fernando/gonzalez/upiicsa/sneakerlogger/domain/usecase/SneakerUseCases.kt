package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase

import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.DuplicateSneakerNameException
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerDetail
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.ImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.PreferencesStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.repository.SneakerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class ObserveSneakersUseCase(private val repository: SneakerRepository) {
    operator fun invoke(query: String, sortOption: SortOption): Flow<List<Sneaker>> =
        repository.observeSneakers(query, sortOption)
}

class GetSortOptionUseCase(private val preferences: PreferencesStorage) {
    operator fun invoke(): SortOption = preferences.getSortOption()
}

class SetSortOptionUseCase(private val preferences: PreferencesStorage) {
    operator fun invoke(option: SortOption) {
        preferences.setSortOption(option)
    }
}

class ObserveSneakerDetailUseCase(private val repository: SneakerRepository) {
    operator fun invoke(sneakerId: Long): Flow<SneakerDetail?> = repository.observeSneakerDetail(sneakerId)
}

class AddSneakerUseCase(
    private val repository: SneakerRepository,
    private val imageStorage: ImageStorage,
) {
    suspend operator fun invoke(name: String, imageBytes: ByteArray?): Long {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Sneaker name must not be blank" }
        if (repository.sneakerNameExists(trimmedName, excludeSneakerId = null)) {
            throw DuplicateSneakerNameException(trimmedName)
        }
        val imagePath = imageBytes?.let { imageStorage.saveImage(it) }
        return repository.addSneaker(trimmedName, imagePath)
    }
}

class AddWearUseCase(private val repository: SneakerRepository) {
    suspend operator fun invoke(sneakerId: Long, date: LocalDate) {
        repository.addWear(sneakerId, date)
    }
}

class DeleteSneakerUseCase(private val repository: SneakerRepository) {
    suspend operator fun invoke(sneakerId: Long) {
        repository.deleteSneaker(sneakerId)
    }
}

class DeleteWearUseCase(private val repository: SneakerRepository) {
    suspend operator fun invoke(wearId: Long) {
        repository.deleteWear(wearId)
    }
}

class UpdateSneakerImageUseCase(
    private val repository: SneakerRepository,
    private val imageStorage: ImageStorage,
) {
    suspend operator fun invoke(sneakerId: Long, imageBytes: ByteArray, previousImagePath: String?) {
        val newImagePath = imageStorage.saveImage(imageBytes)
        repository.updateSneakerImage(sneakerId, newImagePath)
        previousImagePath?.let { imageStorage.deleteImage(it) }
    }
}

class UpdateSneakerNameUseCase(private val repository: SneakerRepository) {
    suspend operator fun invoke(sneakerId: Long, name: String) {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Sneaker name must not be blank" }
        if (repository.sneakerNameExists(trimmedName, excludeSneakerId = sneakerId)) {
            throw DuplicateSneakerNameException(trimmedName)
        }
        repository.updateSneakerName(sneakerId, trimmedName)
    }
}
