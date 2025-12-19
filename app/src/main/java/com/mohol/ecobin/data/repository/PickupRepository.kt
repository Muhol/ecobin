package com.mohol.ecobin.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.PickupRequest
import kotlinx.coroutines.tasks.await

class PickupRepository {
    private val db = FirebaseFirestore.getInstance()
    private val requestsCollection = db.collection("pickup_requests")

    suspend fun submitRequest(request: PickupRequest): Boolean {
        return try {
            val docRef = requestsCollection.document()
            val requestWithId = request.copy(id = docRef.id)
            docRef.set(requestWithId).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
