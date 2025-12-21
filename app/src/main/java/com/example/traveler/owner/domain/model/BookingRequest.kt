package com.example.traveler.owner.domain.model

import com.google.firebase.Timestamp

data class BookingRequestOwner(
    val id: String = "",
    val customerId: String = "",
    val customerEmail: String = "",
    val destinationId: String = "",
    val destinationName: String = "",
    val ownerId: String = "",
    val status: String = "pending",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)