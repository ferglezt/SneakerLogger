package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addwear

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.AddWearUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.today
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class AddWearViewModel(
    private val sneakerId: Long,
    private val addWear: AddWearUseCase,
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(today())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _saved = Channel<Unit>(Channel.BUFFERED)
    val saved: Flow<Unit> = _saved.receiveAsFlow()

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
    }

    fun onSaveClick() {
        viewModelScope.launch {
            addWear(sneakerId, _selectedDate.value)
            _saved.send(Unit)
        }
    }
}
