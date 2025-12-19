package com.mohol.ecobin.data

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.Order
import kotlinx.coroutines.tasks.await

class OrderRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ordersCollection = db.collection("orders")

    suspend fun getUserOrders(userId: String): List<Order> {
        return try {
            val snapshot = ordersCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.toObjects(Order::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun saveOrder(order: Order): Boolean {
        return try {
            ordersCollection.document(order.id).set(order).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun cancelOrder(orderId: String): Boolean {
        return try {
            ordersCollection.document(orderId).update("status", "cancelled").await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
