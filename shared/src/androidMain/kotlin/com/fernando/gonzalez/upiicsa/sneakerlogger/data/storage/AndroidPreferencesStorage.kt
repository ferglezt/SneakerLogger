package com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage

import android.content.Context
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.PreferencesStorage

class AndroidPreferencesStorage(context: Context) : PreferencesStorage {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSortOption(): SortOption {
        val name = prefs.getString(KEY_SORT_OPTION, null) ?: return SortOption.LEAST_RECENTLY_WORN
        return runCatching { SortOption.valueOf(name) }.getOrDefault(SortOption.LEAST_RECENTLY_WORN)
    }

    override fun setSortOption(option: SortOption) {
        prefs.edit().putString(KEY_SORT_OPTION, option.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "sneaker_logger_prefs"
        const val KEY_SORT_OPTION = "sort_option"
    }
}
