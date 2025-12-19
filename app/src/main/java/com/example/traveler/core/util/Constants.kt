package com.example.traveler.core.util

object Constants {
    // Firebase Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_BOOKING_REQUESTS = "booking_requests"
    const val COLLECTION_ACTIVE_LOCATIONS = "active_locations"
    const val COLLECTION_DESTINATIONS = "destinations"

    // Request Status
    const val STATUS_PENDING = "pending"
    const val STATUS_ACCEPTED = "accepted"
    const val STATUS_REJECTED = "rejected"

    // Notification
    const val NOTIFICATION_CHANNEL_ID = "booking_requests"
    const val NOTIFICATION_CHANNEL_NAME = "Booking Requests"

    // Shared Preferences
    const val PREFS_NAME = "traveler_prefs"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_IS_OWNER = "is_owner"
}