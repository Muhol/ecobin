package com.mohol.ecobin.admin.repository

import com.mohol.ecobin.admin.model.User

interface AdminUsersRepository {
    suspend fun getUsers(): List<User>
    suspend fun getUserById(userId: String): User?
    suspend fun updateUserRole(userId: String, newRole: String): Boolean
    // Add more methods as needed, e.g., banUser, makeAdmin, etc.
}
