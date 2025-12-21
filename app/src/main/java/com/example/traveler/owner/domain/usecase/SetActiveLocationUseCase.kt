package com.example.traveler.owner.domain.usecase

import com.example.traveler.core.util.Resource
import com.example.traveler.owner.domain.repository.OwnerRepository
import javax.inject.Inject

class SetActiveLocationUseCase @Inject constructor(
    private val repository: OwnerRepository
) {
    suspend operator fun invoke(ownerId: String, locationId: String): Resource<Unit> {
        return repository.setActiveLocation(ownerId, locationId)
    }
}