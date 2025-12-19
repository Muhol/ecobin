package com.mohol.ecobin.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.Order
import kotlinx.coroutines.tasks.await

class OrderRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ordersCollection = db.collection("orders")

    suspend fun createOrder(order: Order): Boolean {
        return try {
            val docRef = ordersCollection.document()
            val orderWithId = order.copy(id = docRef.id)
            docRef.set(orderWithId).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
