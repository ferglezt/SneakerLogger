package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port

import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption

interface PreferencesStorage {
    fun getSortOption(): SortOption
    fun setSortOption(option: SortOption)
}
