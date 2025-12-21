package com.example.traveler.customer.domain.model

import com.google.firebase.Timestamp

data class BookingRequest(
    val id: String = "",
    val customerId: String = "",
    val customerEmail: String = "",
    val destinationId: String = "",
    val destinationName: String = "",
    val ownerId: String = "",
    val status: String = "pending", // pending, accepted, rejected
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)