package com.example.traveler.customer.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.example.traveler.core.network.FirebaseManager
import com.example.traveler.core.util.Constants
import com.example.traveler.core.util.Resource
import com.example.traveler.customer.domain.model.BookingRequest
import com.example.traveler.customer.domain.model.Destination
import com.example.traveler.customer.domain.repository.CustomerRepository
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CustomerRepositoryImpl @Inject constructor(
    private val firebaseManager: FirebaseManager,
    private val firestore: FirebaseFirestore
) : CustomerRepository {


    override suspend fun sendEmailOTP(email: String): Resource<Unit> {
        return try {
            firebaseManager.sendEmailLink(email)
                .fold(
                    onSuccess = { Resource.Success(Unit) },
                    onFailure = { Resource.Error(it.message ?: "Failed to send email link") }
                )
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error occurred")
        }
    }

    override suspend fun verifyEmailOTP(
        email: String,
        otp: String
    ): Resource<Pair<String, String>> {
        // NOTE:
        // OTP is not used anymore.
        // Verification happens when user clicks email link and app receives intent.
        return Resource.Error("OTP verification is handled via email link")
    }

    override suspend fun resendOTP(email: String): Resource<Unit> {
        // Resend = send link again
        return sendEmailOTP(email)
    }

    suspend fun completeEmailLinkSignIn(
        email: String,
        emailLink: String
    ): Resource<Pair<String, String>> {
        return try {
            firebaseManager.signInWithEmailLink(email, emailLink)
                .fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Sign-in failed") }
                )
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error occurred")
        }
    }

    /* ---------------------------------------------------
       DESTINATIONS
       --------------------------------------------------- */

    override suspend fun getDestinations(): Flow<Resource<List<Destination>>> = flow {
        emit(Resource.Loading())

        val snapshot = firestore
            .collection(Constants.COLLECTION_DESTINATIONS)
            .get()
            .await()

        val destinations = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Destination::class.java)?.copy(id = doc.id)
        }

        emit(Resource.Success(destinations))
    }.catch { e ->
        emit(Resource.Error(e.message ?: "Failed to fetch destinations"))
    }

    /* ---------------------------------------------------
       BOOKINGS
       --------------------------------------------------- */

    override suspend fun sendBookingRequest(
        customerId: String,
        customerEmail: String,
        destination: Destination
    ): Resource<String> {
        return try {
            val bookingRequest = hashMapOf(
                "customerId" to customerId,
                "customerEmail" to customerEmail,
                "destinationId" to destination.id,
                "destinationName" to destination.name,
                "ownerId" to destination.ownerId,
                "status" to Constants.STATUS_PENDING,
                "createdAt" to Timestamp.now(),
                "updatedAt" to Timestamp.now()
            )

            val docRef = firestore
                .collection(Constants.COLLECTION_BOOKING_REQUESTS)
                .add(bookingRequest)
                .await()

            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to send booking request")
        }
    }

    override fun observeBookingStatus(requestId: String): Flow<BookingRequest?> {
        return firestore
            .collection(Constants.COLLECTION_BOOKING_REQUESTS)
            .document(requestId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(BookingRequest::class.java)?.copy(id = snapshot.id)
            }
            .catch {
                emit(null)
            }
    }
}