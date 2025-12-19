package com.mohol.ecobin.admin.utils

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume

object ProfilePhotoManager {
    
    private val db = FirebaseFirestore.getInstance()
    private var isCloudinaryInitialized = false
    
    private fun initCloudinary(context: Context) {
        if (!isCloudinaryInitialized) {
            try {
                MediaManager.get()
            } catch (e: IllegalStateException) {
                val config = HashMap<String, String>()
                config["cloud_name"] = "dn5f0jksu"
                config["api_key"] = "492418738687453"
                MediaManager.init(context, config)
                isCloudinaryInitialized = true
            }
        }
    }
    
    suspend fun uploadProfilePhoto(fileUri: Uri, context: Context): String? {
        try {
            initCloudinary(context)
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
    
    suspend fun saveProfilePhotoUrl(photoUrl: String): Boolean {
        return try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return false
            db.collection("users").document(userId)
                .update("profilePhotoUrl", photoUrl)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    suspend fun getProfilePhotoUrl(): String? {
        return try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return null
            val document = db.collection("users").document(userId).get().await()
            document.getString("profilePhotoUrl")
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
