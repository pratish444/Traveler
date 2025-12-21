package com.example.traveler.customer.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    // Additional Firebase services specific to customer app
    // Most functionality is already in repositories
}