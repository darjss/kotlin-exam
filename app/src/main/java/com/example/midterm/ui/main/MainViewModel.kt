package com.example.midterm.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.midterm.VocabApplication
import com.example.midterm.data.SettingsRepository
import com.example.midterm.data.Word
import com.example.midterm.data.WordRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MainUiState(
    val words: List<Word> = emptyList(),
    val currentIndex: Int = 0,
    val displayMode: Int = 0,
    val isRevealed: Boolean = false
)

class MainViewModel(
    private val wordRepository: WordRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val _currentIndex = MutableStateFlow(0)
    private val _isRevealed = MutableStateFlow(false)
    
    val uiState: StateFlow<MainUiState> = combine(
        wordRepository.allWords,
        _currentIndex,
        settingsRepository.displayMode,
        _isRevealed
    ) { words, index, mode, revealed ->
        MainUiState(
            words = words,
            currentIndex = if (words.isEmpty()) 0 else index.coerceIn(0, words.size - 1),
            displayMode = mode,
            isRevealed = revealed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )
    
    fun nextWord() {
        val state = uiState.value
        if (state.currentIndex < state.words.size - 1) {
            _currentIndex.value = state.currentIndex + 1
            _isRevealed.value = false
        }
    }
    
    fun previousWord() {
        val state = uiState.value
        if (state.currentIndex > 0) {
            _currentIndex.value = state.currentIndex - 1
            _isRevealed.value = false
        }
    }
    
    fun revealWord() {
        _isRevealed.value = true
    }
    
    fun deleteCurrentWord() {
        viewModelScope.launch {
            val state = uiState.value
            if (state.words.isNotEmpty()) {
                val wordToDelete = state.words[state.currentIndex]
                wordRepository.delete(wordToDelete)
                if (_currentIndex.value >= state.words.size - 1) {
                    _currentIndex.value = (state.words.size - 2).coerceAtLeast(0)
                }
            }
        }
    }
    
    fun resetReveal() {
        _isRevealed.value = false
    }
    
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as VocabApplication)
                MainViewModel(
                    application.wordRepository,
                    application.settingsRepository
                )
            }
        }
    }
}
