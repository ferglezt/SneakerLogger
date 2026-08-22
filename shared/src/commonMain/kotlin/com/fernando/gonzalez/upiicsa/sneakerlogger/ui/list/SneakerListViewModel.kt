package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.DeleteSneakerUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.GetSortOptionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakersUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.SetSortOptionUseCase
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
    val sortOption: SortOption = SortOption.LEAST_RECENTLY_WORN,
    val sneakers: List<Sneaker> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class SneakerListViewModel(
    private val observeSneakers: ObserveSneakersUseCase,
    private val deleteSneaker: DeleteSneakerUseCase,
    private val getSortOption: GetSortOptionUseCase,
    private val setSortOption: SetSortOptionUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sortOption = MutableStateFlow(getSortOption())
    private val sneakers = combine(query, sortOption) { q, sort -> q to sort }
        .flatMapLatest { (q, sort) -> observeSneakers(q, sort) }

    val uiState: StateFlow<SneakerListUiState> = combine(query, sortOption, sneakers) { q, sort, list ->
        SneakerListUiState(query = q, sortOption = sort, sneakers = list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SneakerListUiState())

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onSortOptionChange(option: SortOption) {
        sortOption.value = option
        setSortOption(option)
    }

    fun onDeleteSneaker(sneakerId: Long) {
        viewModelScope.launch {
            deleteSneaker(sneakerId)
        }
    }
}
