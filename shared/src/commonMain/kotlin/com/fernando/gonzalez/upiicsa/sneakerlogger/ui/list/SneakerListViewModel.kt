package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.DeleteSneakerUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ExportCollectionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.GetSortOptionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.HasExistingCollectionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ImportCollectionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakersUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.SetSortOptionUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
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
    private val exportCollection: ExportCollectionUseCase,
    private val importCollection: ImportCollectionUseCase,
    private val hasExistingCollection: HasExistingCollectionUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sortOption = MutableStateFlow(getSortOption())
    private val sneakers = combine(query, sortOption) { q, sort -> q to sort }
        .flatMapLatest { (q, sort) -> observeSneakers(q, sort) }

    val uiState: StateFlow<SneakerListUiState> = combine(query, sortOption, sneakers) { q, sort, list ->
        SneakerListUiState(query = q, sortOption = sort, sneakers = list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SneakerListUiState())

    private val _exportRequest = Channel<Pair<String, String>>(Channel.BUFFERED)
    val exportRequest: Flow<Pair<String, String>> = _exportRequest.receiveAsFlow()

    private val _message = Channel<String>(Channel.BUFFERED)
    val message: Flow<String> = _message.receiveAsFlow()

    private val _importConfirmationRequest = Channel<String>(Channel.BUFFERED)
    val importConfirmationRequest: Flow<String> = _importConfirmationRequest.receiveAsFlow()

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

    fun onExportClick() {
        viewModelScope.launch {
            try {
                val json = exportCollection()
                _exportRequest.send("sneaker_collection.json" to json)
            } catch (e: Exception) {
                _message.send("Export failed: ${e.message}")
            }
        }
    }

    fun onImportFilePicked(bundleJson: String) {
        viewModelScope.launch {
            if (hasExistingCollection()) {
                _importConfirmationRequest.send(bundleJson)
            } else {
                performImport(bundleJson)
            }
        }
    }

    fun onImportConfirmed(bundleJson: String) {
        viewModelScope.launch {
            performImport(bundleJson)
        }
    }

    private suspend fun performImport(bundleJson: String) {
        try {
            importCollection(bundleJson)
            _message.send("Collection imported")
        } catch (e: Exception) {
            _message.send("Import failed: ${e.message}")
        }
    }
}
