package com.example.traveler.owner.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.example.traveler.core.util.Constants
import com.example.traveler.core.util.Resource
import com.example.traveler.owner.domain.model.BookingRequestOwner
import com.example.traveler.owner.domain.model.Location
import com.example.traveler.owner.domain.repository.OwnerRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class OwnerRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OwnerRepository {

    override suspend fun getLocations(): Flow<Resource<List<Location>>> = flow {
        emit(Resource.Loading())

        val locationsSnapshot = firestore
            .collection(Constants.COLLECTION_DESTINATIONS)
            .get()
            .await()

        val locations = locationsSnapshot.documents.mapNotNull { doc ->
            Location(
                id = doc.id,
                name = doc.getString("name") ?: "",
                city = doc.getString("city") ?: "",
                imageUrl = doc.getString("imageUrl") ?: "",
                pricePerPerson = doc.getLong("pricePerPerson")?.toInt() ?: 0
            )
        }

        emit(Resource.Success(locations))
    }.catch { e ->
        emit(Resource.Error(e.message ?: "Failed to fetch locations"))
    }

    override suspend fun setActiveLocation(ownerId: String, locationId: String): Resource<Unit> {
        return try {
            val activeLocationData = hashMapOf(
                "ownerId" to ownerId,
                "locationId" to locationId,
                "activatedAt" to Timestamp.now()
            )

            // Remove previous active location for this owner
            val existingDocs = firestore
                .collection(Constants.COLLECTION_ACTIVE_LOCATIONS)
                .whereEqualTo("ownerId", ownerId)
                .get()
                .await()

            existingDocs.documents.forEach { it.reference.delete().await() }

            // Add new active location
            firestore
                .collection(Constants.COLLECTION_ACTIVE_LOCATIONS)
                .add(activeLocationData)
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to set active location")
        }
    }

    override fun observeBookingRequests(ownerId: String): Flow<List<BookingRequestOwner>> = callbackFlow {
        val listenerRegistration = firestore
            .collection(Constants.COLLECTION_BOOKING_REQUESTS)
            .whereEqualTo("ownerId", ownerId)
            .whereEqualTo("status", Constants.STATUS_PENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val requests = snapshot?.documents?.mapNotNull { doc ->
                    BookingRequestOwner(
                        id = doc.id,
                        customerId = doc.getString("customerId") ?: "",
                        customerEmail = doc.getString("customerEmail") ?: "",
                        destinationId = doc.getString("destinationId") ?: "",
                        destinationName = doc.getString("destinationName") ?: "",
                        ownerId = doc.getString("ownerId") ?: "",
                        status = doc.getString("status") ?: "",
                        createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                        updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now()
                    )
                } ?: emptyList()

                trySend(requests)
            }

        awaitClose { listenerRegistration.remove() }
    }

    override suspend fun respondToRequest(requestId: String, accept: Boolean): Resource<Unit> {
        return try {
            val status = if (accept) Constants.STATUS_ACCEPTED else Constants.STATUS_REJECTED

            firestore
                .collection(Constants.COLLECTION_BOOKING_REQUESTS)
                .document(requestId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to Timestamp.now()
                    )
                )
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to respond to request")
        }
    }

    override suspend fun updateFCMToken(ownerId: String, token: String): Resource<Unit> {
        return try {
            firestore
                .collection(Constants.COLLECTION_USERS)
                .document(ownerId)
                .update("fcmToken", token)
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update FCM token")
        }
    }
}