package com.mohol.ecobin.admin.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.User
import kotlinx.coroutines.tasks.await

class AdminUsersRepositoryImpl : AdminUsersRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    override suspend fun getUsers(): List<User> {
        return try {
            val snapshot = usersCollection.get().await()
            snapshot.toObjects(User::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getUserById(userId: String): User? {
        return try {
            val snapshot = usersCollection.document(userId).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun updateUserRole(userId: String, newRole: String): Boolean {
        return try {
            usersCollection.document(userId).update("role", newRole).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
