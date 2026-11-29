package com.example.standuptrackapp.presentation.settings

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.ThemePreferences
import com.example.standuptrackapp.data.remote.dto.ProfileResponse
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.utils.LanguageManager
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider,
    private val languageManager: LanguageManager,
    private val themePreferences: ThemePreferences,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _logoutState = MutableLiveData<Resource<String>>()
    val logoutState: LiveData<Resource<String>> = _logoutState

    private val _deleteAccountState = MutableLiveData<Resource<String>>()
    val deleteAccountState: LiveData<Resource<String>> = _deleteAccountState

    private val _updateProfileState = MutableLiveData<Resource<ProfileResponse>?>()
    val updateProfileState: LiveData<Resource<ProfileResponse>?> = _updateProfileState

    // ✅ _languageChanged removed — Fragment handles recreate() directly

    fun logout() {
        viewModelScope.launch {
            try {
                _logoutState.value = Resource.Loading()
                authRepository.logout().collect { result ->
                    _logoutState.value = result
                }
            } catch (e: Exception) {
                _logoutState.value = Resource.Error(
                    e.message ?: resourceProvider.getString(R.string.logout_failed)
                )
            }
        }
    }

    fun deleteAccount(userId: String) {
        if (userId.isBlank()) {
            _deleteAccountState.value =
                Resource.Error(resourceProvider.getString(R.string.invalid_user_id))
            return
        }
        viewModelScope.launch {
            try {
                _deleteAccountState.value = Resource.Loading()
                authRepository.deleteAccount(userId).collect { result ->
                    _deleteAccountState.value = result
                }
            } catch (e: Exception) {
                _deleteAccountState.value = Resource.Error(
                    e.message ?: resourceProvider.getString(R.string.failed_to_delete_account)
                )
            }
        }
    }

    /**
     * Only persists to DataStore (async). SharedPreferences cache
     * is already written synchronously by the Fragment before recreate().
     */
    fun changeLanguage(langCode: String) {
        viewModelScope.launch {
            languageManager.setLanguage(appContext, langCode)
        }
    }

    fun changeTheme(themeValue: String) {
        viewModelScope.launch {
            themePreferences.setTheme(themeValue)
            themePreferences.persistThemeSync(themeValue)
        }
    }

    fun updateProfile(name: String?, organizationName: String?) {
        viewModelScope.launch {
            authRepository.updateProfile(name, organizationName).collect { result ->
                _updateProfileState.value = result
            }
        }
    }

    fun resetUpdateProfileState() {
        _updateProfileState.value = null
    }
}