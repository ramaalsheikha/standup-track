package com.example.standuptrackapp.domain.usecase

import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.ProfileResponse
import com.example.standuptrackapp.data.repository.UserRepository
import com.example.standuptrackapp.domain.model.User
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider
) {
    operator fun invoke(): Flow<Resource<User>> {
        return userRepository.getProfile().map { result ->
            when (result) {
                is Resource.Success -> {
                    result.data?.let { profile ->
                        Resource.Success(profile.toDomainModel())
                    } ?: Resource.Error(resourceProvider.getString(R.string.profile_data_is_null))
                }
                is Resource.Error -> Resource.Error(result.message ?: resourceProvider.getString(R.string.unknown_error))
                is Resource.Loading -> Resource.Loading()
            }
        }
    }

    private fun ProfileResponse.toDomainModel(): User {
        return User(
            id = this.id,
            email = this.email,
            name = this.name,
            role = com.example.standuptrackapp.domain.model.Role.fromString(this.role),
            organizationId = this.organizationId,
            avatarUrl = this.avatarUrl
        )
    }
}