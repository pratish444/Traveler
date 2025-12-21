package com.example.traveler.owner.domain.usecase

import com.example.traveler.owner.domain.model.BookingRequestOwner
import com.example.traveler.owner.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRequestsUseCase @Inject constructor(
    private val repository: OwnerRepository
) {
    operator fun invoke(ownerId: String): Flow<List<BookingRequestOwner>> {
        return repository.observeBookingRequests(ownerId)
    }
}