package com.mohol.ecobin.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.Product
import kotlinx.coroutines.tasks.await

class ShopRepository {
    private val db = FirebaseFirestore.getInstance()
    private val productsCollection = db.collection("products")

    suspend fun getProducts(): List<Product> {
        return try {
            val snapshot = productsCollection.get().await()
            snapshot.toObjects(Product::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
