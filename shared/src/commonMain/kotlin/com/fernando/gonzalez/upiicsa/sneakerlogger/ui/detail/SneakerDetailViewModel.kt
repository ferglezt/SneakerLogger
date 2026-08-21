package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.DuplicateSneakerNameException
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerDetail
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.DeleteWearUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakerDetailUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.UpdateSneakerImageUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.UpdateSneakerNameUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SneakerDetailViewModel(
    private val sneakerId: Long,
    observeSneakerDetail: ObserveSneakerDetailUseCase,
    private val deleteWear: DeleteWearUseCase,
    private val updateSneakerImage: UpdateSneakerImageUseCase,
    private val updateSneakerName: UpdateSneakerNameUseCase,
) : ViewModel() {

    val detail: StateFlow<SneakerDetail?> = observeSneakerDetail(sneakerId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _errorMessage = Channel<String>(Channel.BUFFERED)
    val errorMessage: Flow<String> = _errorMessage.receiveAsFlow()

    fun onDeleteWear(wearId: Long) {
        viewModelScope.launch {
            deleteWear(wearId)
        }
    }

    fun onImagePicked(bytes: ByteArray) {
        viewModelScope.launch {
            updateSneakerImage(sneakerId, bytes, detail.value?.imagePath)
        }
    }

    fun onNameEdited(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed == detail.value?.name) return
        viewModelScope.launch {
            try {
                updateSneakerName(sneakerId, trimmed)
            } catch (e: DuplicateSneakerNameException) {
                _errorMessage.send(e.message ?: "That name is already taken")
            }
        }
    }
}
