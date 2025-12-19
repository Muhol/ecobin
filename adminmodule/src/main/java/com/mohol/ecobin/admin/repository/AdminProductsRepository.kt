package com.mohol.ecobin.admin.repository

import android.net.Uri
import com.mohol.ecobin.admin.model.Product

interface AdminProductsRepository {
    suspend fun getProducts(): List<Product>
    suspend fun getProductById(productId: String): Product?
    suspend fun addProduct(product: Product): Boolean
    suspend fun updateProduct(product: Product): Boolean
    suspend fun deleteProduct(productId: String): Boolean
    suspend fun uploadImage(fileUri: Uri, context: android.content.Context): String?
}
