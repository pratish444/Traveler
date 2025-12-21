package com.example.traveler.customer.domain.usecase

import com.example.traveler.customer.domain.model.BookingRequest
import com.example.traveler.customer.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveBookingStatusUseCase @Inject constructor(
    private val repository: CustomerRepository
) {
    operator fun invoke(requestId: String): Flow<BookingRequest?> {
        return repository.observeBookingStatus(requestId)
    }
}