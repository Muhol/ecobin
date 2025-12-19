package com.mohol.ecobin.admin.repository

import com.mohol.ecobin.admin.model.Order

interface AdminOrdersRepository {
    suspend fun getOrders(): List<Order>
    suspend fun updateOrderStatus(orderId: String, status: String): Boolean
    suspend fun getOrderById(orderId: String): Order?
}
