package com.simpleq.ui.screens.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.Answer
import com.simpleq.data.repository.AnswerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class JournalUiState {
    object Loading : JournalUiState()
    data class Ready(val entries: List<Pair<Answer, String>>) : JournalUiState()
    data class Error(val message: String) : JournalUiState()
}

class JournalViewModel : ViewModel() {

    private val auth = Firebase.auth

    private val _uiState = MutableStateFlow<JournalUiState>(JournalUiState.Loading)
    val uiState: StateFlow<JournalUiState> = _uiState

    init {
        load()
    }

    fun load() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = JournalUiState.Loading
            try {
                val entries = AnswerRepository.getUserJournalEntries(uid)
                _uiState.value = JournalUiState.Ready(entries)
            } catch (e: Exception) {
                _uiState.value = JournalUiState.Error(e.message ?: "Failed to load journal")
            }
        }
    }
}
