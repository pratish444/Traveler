package com.example.traveler.customer.domain.usecase

import com.example.traveler.core.util.Resource
import com.example.traveler.customer.domain.model.Destination
import com.example.traveler.customer.domain.repository.CustomerRepository
import javax.inject.Inject

class SendBookingUseCase @Inject constructor(
    private val repository: CustomerRepository
) {
    suspend operator fun invoke(
        customerId: String,
        customerEmail: String,
        destination: Destination
    ): Resource<String> {
        return repository.sendBookingRequest(customerId, customerEmail, destination)
    }
}