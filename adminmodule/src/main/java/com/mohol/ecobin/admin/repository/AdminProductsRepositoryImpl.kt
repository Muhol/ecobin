package com.mohol.ecobin.admin.repository

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.Product
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume

class AdminProductsRepositoryImpl : AdminProductsRepository {

    private val db = FirebaseFirestore.getInstance()
    private val productsCollection = db.collection("products")
    private var isCloudinaryInitialized = false

    private fun initCloudinary(context: Context) {
        if (!isCloudinaryInitialized) {
            val config = HashMap<String, String>()
            config["cloud_name"] = "dn5f0jksu"
            config["api_key"] = "492418738687453"
            MediaManager.init(context, config)
            isCloudinaryInitialized = true
        }
    }

    override suspend fun getProducts(): List<Product> {
        return try {
            val snapshot = productsCollection.get().await()
            snapshot.toObjects(Product::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getProductById(productId: String): Product? {
        return try {
            val snapshot = productsCollection.document(productId).get().await()
            snapshot.toObject(Product::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun addProduct(product: Product): Boolean {
        return try {
            val id = if (product.id.isEmpty()) productsCollection.document().id else product.id
            val newProduct = product.copy(id = id)
            productsCollection.document(id).set(newProduct).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun updateProduct(product: Product): Boolean {
         return try {
            productsCollection.document(product.id).set(product).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteProduct(productId: String): Boolean {
        return try {
            productsCollection.document(productId).delete().await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun uploadImage(fileUri: Uri, context: Context): String? {
        try {
             try { MediaManager.get() } catch (e: IllegalStateException) { initCloudinary(context) }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

        return suspendCancellableCoroutine { continuation ->
            MediaManager.get().upload(fileUri)
                .unsigned("ecobin_preset")
                .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    if (continuation.isActive) {
                        continuation.resume(resultData["secure_url"] as? String)
                    }
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            }).dispatch()
        }
    }
}
