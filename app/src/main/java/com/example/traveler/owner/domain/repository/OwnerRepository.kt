package com.example.traveler.owner.domain.repository

import com.example.traveler.core.util.Resource
import com.example.traveler.owner.domain.model.BookingRequestOwner
import com.example.traveler.owner.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface OwnerRepository {
    suspend fun getLocations(): Flow<Resource<List<Location>>>
    suspend fun setActiveLocation(ownerId: String, locationId: String): Resource<Unit>
    fun observeBookingRequests(ownerId: String): Flow<List<BookingRequestOwner>>
    suspend fun respondToRequest(requestId: String, accept: Boolean): Resource<Unit>
    suspend fun updateFCMToken(ownerId: String, token: String): Resource<Unit>
}