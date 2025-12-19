package com.mohol.ecobin.admin.repository

import com.mohol.ecobin.admin.model.PickupRequest

interface AdminPickupRepository {
    suspend fun getPickupRequests(): List<PickupRequest>
    suspend fun updatePickupStatus(requestId: String, status: String): Boolean
    suspend fun getPickupById(requestId: String): PickupRequest?
}
