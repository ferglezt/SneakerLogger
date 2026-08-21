package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.DeleteSneakerUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakersUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SneakerListUiState(
    val query: String = "",
    val sneakers: List<Sneaker> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class SneakerListViewModel(
    private val observeSneakers: ObserveSneakersUseCase,
    private val deleteSneaker: DeleteSneakerUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sneakers = query.flatMapLatest { observeSneakers(it) }

    val uiState: StateFlow<SneakerListUiState> = combine(query, sneakers) { q, list ->
        SneakerListUiState(query = q, sneakers = list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SneakerListUiState())

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onDeleteSneaker(sneakerId: Long) {
        viewModelScope.launch {
            deleteSneaker(sneakerId)
        }
    }
}
