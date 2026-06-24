package com.simpleq.ui.screens.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.Answer
import com.simpleq.data.repository.AnswerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class CommunityUiState {
    object Loading : CommunityUiState()
    data class Ready(val answers: List<Answer>, val count: Int) : CommunityUiState()
    data class Error(val message: String) : CommunityUiState()
}

class CommunityViewModel : ViewModel() {

    private val auth = Firebase.auth

    private val _uiState = MutableStateFlow<CommunityUiState>(CommunityUiState.Loading)
    val uiState: StateFlow<CommunityUiState> = _uiState

    fun load(questionId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = CommunityUiState.Loading
            val answers = AnswerRepository.getCommunityAnswers(questionId, uid)
            _uiState.value = CommunityUiState.Ready(answers, answers.size)
        }
    }
}
