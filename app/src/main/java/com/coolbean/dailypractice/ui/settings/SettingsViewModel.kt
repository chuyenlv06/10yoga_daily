package com.coolbean.dailypractice.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolbean.dailypractice.data.Difficulty
import com.coolbean.dailypractice.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)

    val difficulty: StateFlow<Difficulty> = repository.difficulty
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Difficulty.DEFAULT)

    fun setDifficulty(difficulty: Difficulty) {
        viewModelScope.launch { repository.setDifficulty(difficulty) }
    }
}
