package com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage

import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.PreferencesStorage
import platform.Foundation.NSUserDefaults

class IosPreferencesStorage : PreferencesStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getSortOption(): SortOption {
        val name = defaults.stringForKey(KEY_SORT_OPTION) ?: return SortOption.LEAST_RECENTLY_WORN
        return runCatching { SortOption.valueOf(name) }.getOrDefault(SortOption.LEAST_RECENTLY_WORN)
    }

    override fun setSortOption(option: SortOption) {
        defaults.setObject(option.name, KEY_SORT_OPTION)
    }

    private companion object {
        const val KEY_SORT_OPTION = "sort_option"
    }
}
