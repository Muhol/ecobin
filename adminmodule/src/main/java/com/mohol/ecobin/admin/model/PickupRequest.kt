package com.mohol.ecobin.admin.model

import com.google.firebase.Timestamp

data class PickupRequest(
    val id: String = "",
    val userId: String = "",
    val location: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val requestType: String = "",
    val status: String = "pending",
    val scheduledDate: String = "",
    val scheduledTime: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
