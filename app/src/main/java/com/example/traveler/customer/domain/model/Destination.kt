package com.example.traveler.customer.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Destination(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val city: String = "",
    val imageUrl: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val pricePerPerson: Int = 0,
    val description: String = "",
    val amenities: List<String> = emptyList(),
    val ownerId: String = ""
) : Parcelable