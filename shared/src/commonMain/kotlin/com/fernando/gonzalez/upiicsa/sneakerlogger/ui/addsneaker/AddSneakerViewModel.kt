package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addsneaker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.DuplicateSneakerNameException
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.AddSneakerUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class AddSneakerUiState(
    val name: String = "",
    val imageBytes: ByteArray? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
)

class AddSneakerViewModel(
    private val addSneaker: AddSneakerUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddSneakerUiState())
    val uiState: StateFlow<AddSneakerUiState> = _uiState.asStateFlow()

    private val _saved = Channel<Long>(Channel.BUFFERED)
    val saved: Flow<Long> = _saved.receiveAsFlow()

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name, error = null)
    }

    fun onImagePicked(bytes: ByteArray) {
        _uiState.value = _uiState.value.copy(imageBytes = bytes)
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.value = state.copy(error = "Name is required")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            try {
                val newSneakerId = addSneaker(state.name, state.imageBytes)
                _uiState.value = _uiState.value.copy(isSaving = false)
                _saved.send(newSneakerId)
            } catch (e: DuplicateSneakerNameException) {
                _uiState.value = _uiState.value.copy(isSaving = false, error = e.message)
            }
        }
    }
}
