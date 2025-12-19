package com.mohol.ecobin.admin.repository

import com.mohol.ecobin.admin.model.PickupRequest

interface AdminRequestsRepository {
    suspend fun getRequests(): List<PickupRequest>
    suspend fun updateRequestStatus(requestId: String, status: String): Boolean
    suspend fun getRequestById(requestId: String): PickupRequest?
}
