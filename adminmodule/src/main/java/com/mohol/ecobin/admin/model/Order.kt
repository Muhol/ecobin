package com.mohol.ecobin.admin.model

import com.google.firebase.Timestamp

data class Order(
    val id: String = "",
    val userId: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val deliveryAddress: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "pending",
    val timestamp: Timestamp = Timestamp.now(),
    val paymentMethod: String = "Cash on Delivery"
)
