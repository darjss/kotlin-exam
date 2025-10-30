package com.example.midterm.ui.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.midterm.VocabApplication
import com.example.midterm.data.Word
import com.example.midterm.data.WordRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AddEditUiState(
    val foreignWord: String = "",
    val mongolianWord: String = "",
    val isEditMode: Boolean = false,
    val isValid: Boolean = false
)

class AddEditViewModel(
    private val wordRepository: WordRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()
    
    private var currentWordId: Int? = null
    private var isWordLoaded = false
    
    fun loadWord(wordId: Int?) {
        if (wordId != null && !isWordLoaded) {
            currentWordId = wordId
            isWordLoaded = true
            viewModelScope.launch {
                val word = wordRepository.getWord(wordId).firstOrNull()
                word?.let {
                    _uiState.update { state ->
                        state.copy(
                            foreignWord = it.foreignWord,
                            mongolianWord = it.mongolianWord,
                            isEditMode = true,
                            isValid = true
                        )
                    }
                }
            }
        }
    }
    
    fun updateForeignWord(word: String) {
        _uiState.update { state ->
            state.copy(
                foreignWord = word,
                isValid = word.isNotBlank() && state.mongolianWord.isNotBlank()
            )
        }
    }
    
    fun updateMongolianWord(word: String) {
        _uiState.update { state ->
            state.copy(
                mongolianWord = word,
                isValid = word.isNotBlank() && state.foreignWord.isNotBlank()
            )
        }
    }
    
    suspend fun saveWord() {
        val state = _uiState.value
        if (state.isValid) {
                    val word = Word(
                id = currentWordId ?: 0,
                foreignWord = state.foreignWord.trim(),
                mongolianWord = state.mongolianWord.trim()
            )
            
            if (state.isEditMode && currentWordId != null) {
                wordRepository.update(word)
            } else {
                wordRepository.insert(word)
            }
        }
    }
    
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as VocabApplication)
                AddEditViewModel(application.wordRepository)
            }
        }
    }
}
