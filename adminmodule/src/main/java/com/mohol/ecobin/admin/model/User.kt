package com.mohol.ecobin.admin.model

import com.google.firebase.Timestamp

data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val image: String = "",
    val role: String = "user", // "admin" or "user"
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
