package com.mohol.ecobin.admin.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.mohol.ecobin.admin.model.PickupRequest
import kotlinx.coroutines.tasks.await

class AdminPickupRepositoryImpl : AdminPickupRepository {

    private val db = FirebaseFirestore.getInstance()
    private val pickupsCollection = db.collection("pickup_requests")

    override suspend fun getPickupRequests(): List<PickupRequest> {
        return try {
            val snapshot = pickupsCollection
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.toObjects(PickupRequest::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun updatePickupStatus(requestId: String, status: String): Boolean {
        return try {
            pickupsCollection.document(requestId)
                .update("status", status)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun getPickupById(requestId: String): PickupRequest? {
        return try {
            val snapshot = pickupsCollection.document(requestId).get().await()
            snapshot.toObject(PickupRequest::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
