package com.simpleq.ui.screens.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.User
import com.simpleq.data.repository.UserRepository
import com.simpleq.notification.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object PrefKeys {
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
    val NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
}

data class SettingsUiState(
    val user: User? = null,
    val notificationsEnabled: Boolean = true,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0,
    val isLoading: Boolean = true
)

class SettingsViewModel : ViewModel() {

    private val auth = Firebase.auth

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    fun load(context: Context) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val user = UserRepository.getUser(uid)
            val prefs = context.dataStore.data.first()
            _uiState.value = SettingsUiState(
                user = user,
                notificationsEnabled = prefs[PrefKeys.NOTIFICATIONS_ENABLED] ?: true,
                notificationHour = prefs[PrefKeys.NOTIFICATION_HOUR] ?: 9,
                notificationMinute = prefs[PrefKeys.NOTIFICATION_MINUTE] ?: 0,
                isLoading = false
            )
        }
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[PrefKeys.NOTIFICATIONS_ENABLED] = enabled
            }
            _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
            if (enabled) {
                NotificationScheduler.schedule(
                    context,
                    _uiState.value.notificationHour,
                    _uiState.value.notificationMinute
                )
            } else {
                NotificationScheduler.cancel(context)
            }
        }
    }

    fun setNotificationTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[PrefKeys.NOTIFICATION_HOUR] = hour
                prefs[PrefKeys.NOTIFICATION_MINUTE] = minute
            }
            _uiState.value = _uiState.value.copy(notificationHour = hour, notificationMinute = minute)
            if (_uiState.value.notificationsEnabled) {
                NotificationScheduler.schedule(context, hour, minute)
            }
        }
    }

    fun setDefaultPublic(defaultPublic: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            UserRepository.updateDefaultPublic(uid, defaultPublic)
            _uiState.value = _uiState.value.copy(
                user = _uiState.value.user?.copy(defaultPublic = defaultPublic)
            )
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
