package com.example.traveler.owner.domain.usecase

import com.example.traveler.core.util.Resource
import com.example.traveler.owner.domain.repository.OwnerRepository
import javax.inject.Inject

class RespondToRequestUseCase @Inject constructor(
    private val repository: OwnerRepository
) {
    suspend operator fun invoke(requestId: String, accept: Boolean): Resource<Unit> {
        return repository.respondToRequest(requestId, accept)
    }
}