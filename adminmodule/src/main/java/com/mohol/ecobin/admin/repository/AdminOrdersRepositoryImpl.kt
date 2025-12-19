package com.mohol.ecobin.admin.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.Order
import kotlinx.coroutines.tasks.await

class AdminOrdersRepositoryImpl : AdminOrdersRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ordersCollection = db.collection("orders")

    override suspend fun getOrders(): List<Order> {
        return try {
            val snapshot = ordersCollection.get().await()
            snapshot.toObjects(Order::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String): Boolean {
        return try {
            ordersCollection.document(orderId).update("status", status).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun getOrderById(orderId: String): Order? {
        return try {
            val snapshot = ordersCollection.document(orderId).get().await()
            snapshot.toObject(Order::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
