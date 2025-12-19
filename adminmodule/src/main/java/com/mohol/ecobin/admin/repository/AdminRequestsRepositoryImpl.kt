package com.mohol.ecobin.admin.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.PickupRequest
import kotlinx.coroutines.tasks.await

class AdminRequestsRepositoryImpl : AdminRequestsRepository {
    private val db = FirebaseFirestore.getInstance()
    private val requestsCollection = db.collection("pickup_requests")

    override suspend fun getRequests(): List<PickupRequest> {
        return try {
            val snapshot = requestsCollection.get().await()
            snapshot.toObjects(PickupRequest::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun updateRequestStatus(requestId: String, status: String): Boolean {
        return try {
            requestsCollection.document(requestId).update("status", status).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun getRequestById(requestId: String): PickupRequest? {
        return try {
            val snapshot = requestsCollection.document(requestId).get().await()
            snapshot.toObject(PickupRequest::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
