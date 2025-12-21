package com.example.traveler.customer.domain.repository

import com.example.traveler.core.util.Resource
import com.example.traveler.customer.domain.model.BookingRequest
import com.example.traveler.customer.domain.model.Destination
import kotlinx.coroutines.flow.Flow

interface CustomerRepository {
    // Email OTP methods
    suspend fun sendEmailOTP(email: String): Resource<Unit>
    suspend fun verifyEmailOTP(email: String, otp: String): Resource<Pair<String, String>>
    suspend fun resendOTP(email: String): Resource<Unit>

    // Destination methods
    suspend fun getDestinations(): Flow<Resource<List<Destination>>>

    // Booking methods
    suspend fun sendBookingRequest(
        customerId: String,
        customerEmail: String,
        destination: Destination
    ): Resource<String>

    fun observeBookingStatus(requestId: String): Flow<BookingRequest?>
}