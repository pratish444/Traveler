package com.example.traveler.owner.domain.model


import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Location(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val imageUrl: String = "",
    val pricePerPerson: Int = 0
) : Parcelable