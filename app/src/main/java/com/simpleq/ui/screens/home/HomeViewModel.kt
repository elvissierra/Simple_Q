package com.simpleq.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.Question
import com.simpleq.data.repository.AnswerRepository
import com.simpleq.data.repository.QuestionRepository
import com.simpleq.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class QuestionReady(
        val question: Question,
        val questionDate: String,
        val hasAnswered: Boolean,
        val userAnswerText: String?,
        val streak: Int
    ) : HomeUiState()
    data class NoQuestion(val message: String) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

sealed class SubmitState {
    object Idle : SubmitState()
    object Submitting : SubmitState()
    data class Success(val questionId: String) : SubmitState()
    data class Error(val message: String) : SubmitState()
}

class HomeViewModel : ViewModel() {

    private val auth = Firebase.auth

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _submitState = MutableStateFlow<SubmitState>(SubmitState.Idle)
    val submitState: StateFlow<SubmitState> = _submitState

    init {
        loadDailyQuestion()
    }

    fun loadDailyQuestion() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            val pair = QuestionRepository.getTodaysQuestion()
            if (pair == null) {
                _uiState.value = HomeUiState.NoQuestion(
                    "No question scheduled for today. Check back soon!"
                )
                return@launch
            }
            val (date, question) = pair
            val existingAnswer = AnswerRepository.getUserAnswerForQuestion(uid, question.id)
            val user = UserRepository.getUser(uid)
            _uiState.value = HomeUiState.QuestionReady(
                question = question,
                questionDate = date,
                hasAnswered = existingAnswer != null,
                userAnswerText = existingAnswer?.text,
                streak = user?.streak ?: 0
            )
        }
    }

    fun loadRandomQuestion() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            val pair = QuestionRepository.getRandomUnaskedQuestion(uid)
            if (pair == null) {
                _uiState.value = HomeUiState.NoQuestion(
                    "You've answered every question — impressive! New ones coming soon."
                )
                return@launch
            }
            val (date, question) = pair
            _uiState.value = HomeUiState.QuestionReady(
                question = question,
                questionDate = date,
                hasAnswered = false,
                userAnswerText = null,
                streak = ((_uiState.value as? HomeUiState.QuestionReady)?.streak) ?: 0
            )
        }
    }

    fun submitAnswer(text: String) {
        val uid = auth.currentUser?.uid ?: return
        val state = _uiState.value as? HomeUiState.QuestionReady ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            _submitState.value = SubmitState.Submitting
            val user = UserRepository.getUser(uid)
            val result = AnswerRepository.submitAnswer(
                userId = uid,
                displayName = user?.displayName ?: "Anonymous",
                questionId = state.question.id,
                questionDate = state.questionDate,
                text = text.trim(),
                isPublic = user?.defaultPublic ?: true
            )
            if (result.isSuccess) {
                val updatedUser = UserRepository.recordAnswerAndUpdateStreak(uid)
                _uiState.value = state.copy(
                    hasAnswered = true,
                    userAnswerText = text.trim(),
                    streak = updatedUser?.streak ?: state.streak
                )
                _submitState.value = SubmitState.Success(state.question.id)
            } else {
                _submitState.value = SubmitState.Error(
                    result.exceptionOrNull()?.message ?: "Failed to submit answer"
                )
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = SubmitState.Idle
    }
}
