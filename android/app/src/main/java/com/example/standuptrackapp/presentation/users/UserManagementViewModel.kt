package com.example.standuptrackapp.presentation.users

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.CreateUserRequest
import com.example.standuptrackapp.data.remote.dto.SendCredentialsRequest
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.data.repository.UserRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import com.example.standuptrackapp.utils.ValidationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserManagementViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _usersState = MutableLiveData<Resource<List<UserResponse>>>()
    val usersState: LiveData<Resource<List<UserResponse>>> = _usersState

    private val _filteredUsers = MutableLiveData<List<UserResponse>>()
    val filteredUsers: LiveData<List<UserResponse>> = _filteredUsers

    private val _createUserState = MutableLiveData<Resource<UserResponse>?>()
    val createUserState: LiveData<Resource<UserResponse>?> = _createUserState

    private var allUsers: List<UserResponse> = emptyList()
    private var currentQuery: String = ""

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            Log.d("UserManagementVM", "Loading users...")
            userRepository.getUsers().collect { result ->
                _usersState.value = result
                when (result) {
                    is Resource.Success -> {
                        allUsers = result.data ?: emptyList()
                        Log.d("UserManagementVM", "Loaded ${allUsers.size} users")
                        applyFilter(currentQuery)
                    }
                    is Resource.Error -> {
                        Log.e("UserManagementVM", "Error: ${result.message}")
                        _filteredUsers.value = emptyList()
                    }
                    is Resource.Loading -> Unit
                }
            }
        }
    }

    fun createUser(name: String, email: String, password: String, role: String, teamLeadId: String? = null) {
        viewModelScope.launch {
            val request = CreateUserRequest(
                name       = name,
                email      = email,
                role       = role,
                password   = password,
                teamLeadId = teamLeadId
            )
            userRepository.createUser(request).collect { result ->
                _createUserState.value = result
                if (result is Resource.Success) {
                    loadUsers()
                    val createdUser = result.data
                    if (createdUser != null) {
                        sendCredentialsToNewUser(
                            recipientEmail    = createdUser.email,
                            recipientName     = createdUser.name,
                            temporaryPassword = password
                        )
                    }
                }
            }
        }
    }

    /** Returns all team leads from the currently loaded user list. */
    fun getAllUsers(): List<UserResponse> = allUsers

    /** Call after the Success/Error has been consumed to prevent re-delivery on back navigation */
    fun resetCreateUserState() {
        _createUserState.value = null
    }

    fun searchUsers(query: String) {
        currentQuery = query
        applyFilter(query)
    }

    private fun applyFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allUsers
        } else {
            allUsers.filter { user ->
                user.name.contains(query, ignoreCase = true) ||
                        user.email.contains(query, ignoreCase = true) ||
                        user.role.contains(query, ignoreCase = true)
            }
        }
        _filteredUsers.value = filtered
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            userRepository.deleteUser(userId).collect { result ->
                if (result is Resource.Success) {
                    allUsers = allUsers.filter { it.id != userId }
                    applyFilter(currentQuery)
                }
            }
        }
    }

    fun validateUserInput(name: String, email: String, role: String): String? {
        val nameValidation = ValidationUtils.validateUserName(name, resourceProvider)
        if (nameValidation != null) return nameValidation

        return when {
            email.isBlank() -> resourceProvider.getString(R.string.email_cannot_be_empty)
            email.length > 70 -> resourceProvider.getString(R.string.error_email_too_long)
            role.isBlank()  -> resourceProvider.getString(R.string.role_cannot_be_empty)
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                resourceProvider.getString(R.string.invalid_email_format)
            else -> null
        }
    }

    private fun sendCredentialsToNewUser(
        recipientEmail: String,
        recipientName: String,
        temporaryPassword: String
    ) {
        viewModelScope.launch {
            val request = SendCredentialsRequest(
                recipientEmail = recipientEmail,
                recipientName = recipientName,
                temporaryPassword = temporaryPassword
            )
            userRepository.sendCredentials(request).collect { result ->
                if (result is Resource.Error) {
                    Log.e("UserManagementVM", "Failed to send credentials: ${result.message}")
                }
            }
        }
    }
}