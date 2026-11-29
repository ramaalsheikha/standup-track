package com.example.standuptrackapp.presentation.users

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.data.repository.UserRepository
import com.example.standuptrackapp.domain.model.Role
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDetailsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider
) : ViewModel() {

    private val _userState = MutableLiveData<Resource<UserResponse>>()
    val userState: LiveData<Resource<UserResponse>> = _userState

    private val _updateRoleState = MutableLiveData<Resource<Unit>>()
    val updateRoleState: LiveData<Resource<Unit>> = _updateRoleState

    private val _deleteState = MutableLiveData<Resource<Unit>>()
    val deleteState: LiveData<Resource<Unit>> = _deleteState

    private val _updateInfoState = MutableLiveData<Resource<UserResponse>?>()
    val updateInfoState: LiveData<Resource<UserResponse>?> = _updateInfoState

    /**
     * Pre-populate the state from the bundle immediately (no network wait for initial display).
     * Then refresh from API in background to get the latest joinedAt and other fields.
     */
    fun setUserFromBundle(id: String, name: String, email: String, role: String) {
        _userState.value = Resource.Success(
            UserResponse(
                id = id,
                name = name,
                email = email,
                role = role,
                organizationId = "",
                avatarUrl = null,
                joinedAt = null   // Will be filled by the API refresh below
            )
        )
        loadUser(id)
    }

    fun loadUser(userId: String) {
        viewModelScope.launch {
            userRepository.getUserById(userId).collect { result: Resource<UserResponse> ->
                _userState.value = result
            }
        }
    }

    /**
     * Update user role.
     *
     * Permission rules (mirrored from backend):
     *   OWNER     → can change role of TEAM_LEAD and TEAM_MEMBER (not OWNER)
     *   TEAM_LEAD → can change role of TEAM_LEAD and TEAM_MEMBER (not OWNER)
     *   TEAM_MEMBER → forbidden
     *
     * Neither role can assign OWNER.
     */
    fun updateUserRole(userId: String, newRole: String) {
        viewModelScope.launch {
            userRepository.updateUserRole(userId, newRole)
                .collect { result: Resource<Unit> ->
                    _updateRoleState.value = result
                    if (result is Resource.Success) {
                        loadUser(userId)
                    }
                }
        }
    }

    /**
     * Delete user.
     *
     * Permission rules (enforced on the backend, mirrored here for UX):
     *   OWNER     → can remove TEAM_LEAD and TEAM_MEMBER (not another OWNER)
     *   TEAM_LEAD → can remove TEAM_LEAD and TEAM_MEMBER (not OWNER)
     *   TEAM_MEMBER → forbidden
     *
     * @param callerRole  the role of the currently logged-in user
     * @param targetRole  the role of the user being deleted
     */
    fun deleteUser(userId: String, callerRole: Role, targetRole: Role): Boolean {
        val allowed = when (callerRole) {
            Role.OWNER     -> true
            Role.TEAM_LEAD -> targetRole != Role.OWNER
            Role.TEAM_MEMBER -> false
        }
        if (!allowed) {
            _deleteState.value = Resource.Error(
                resourceProvider.getString(R.string.no_permission_to_remove_user)
            )
            return false
        }
        viewModelScope.launch {
            userRepository.deleteUser(userId).collect { result: Resource<Unit> ->
                _deleteState.value = result
            }
        }
        return true
    }

    fun updateUserInfo(userId: String, name: String, email: String) {
        viewModelScope.launch {
            userRepository.updateUserInfo(userId, name, email).collect { result ->
                _updateInfoState.value = result
                if (result is Resource.Success) {
                    loadUser(userId)
                }
            }
        }
    }

    fun resetUpdateInfoState() {
        _updateInfoState.value = null
    }

    fun deleteOwnerByOwner(targetUserId: String, callerUserId: String?): Boolean {
        if (callerUserId == null || callerUserId == targetUserId) {
            _deleteState.value = Resource.Error(
                resourceProvider.getString(R.string.error_cannot_delete_self_owner_flow)
            )
            return false
        }
        viewModelScope.launch {
            userRepository.deleteOwnerByOwner(targetUserId).collect { result: Resource<Unit> ->
                _deleteState.value = result
            }
        }
        return true
    }
}