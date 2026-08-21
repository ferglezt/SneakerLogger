package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SneakerDetail
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakerDetailUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SneakerDetailViewModel(
    private val sneakerId: Long,
    observeSneakerDetail: ObserveSneakerDetailUseCase,
) : ViewModel() {

    val detail: StateFlow<SneakerDetail?> = observeSneakerDetail(sneakerId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
