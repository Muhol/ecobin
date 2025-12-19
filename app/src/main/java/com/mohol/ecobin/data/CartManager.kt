package com.mohol.ecobin.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.model.OrderItem
import com.mohol.ecobin.admin.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

object CartManager {
    private val _cartItems = MutableStateFlow<List<OrderItem>>(emptyList())
    val cartItems: StateFlow<List<OrderItem>> = _cartItems.asStateFlow()
    
    private val db = FirebaseFirestore.getInstance()
    private var currentUserId: String? = null

    suspend fun initialize(userId: String) {
        currentUserId = userId
        loadCartFromFirebase()
    }

    private suspend fun loadCartFromFirebase() {
        val userId = currentUserId ?: return
        try {
            val snapshot = db.collection("carts")
                .document(userId)
                .collection("items")
                .get()
                .await()
            
            val items = snapshot.documents.mapNotNull { doc ->
                doc.toObject(OrderItem::class.java)
            }
            _cartItems.value = items
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun saveCartToFirebase() {
        val userId = currentUserId ?: return
        try {
            val cartRef = db.collection("carts").document(userId).collection("items")
            
            // Delete all existing items
            val existingDocs = cartRef.get().await()
            existingDocs.documents.forEach { it.reference.delete() }
            
            // Add current items
            _cartItems.value.forEach { item ->
                cartRef.document(item.productId).set(item).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun addToCart(product: Product) {
        val currentItems = _cartItems.value.toMutableList()
        val existingItem = currentItems.find { it.productId == product.id }
        
        if (existingItem != null) {
            val index = currentItems.indexOf(existingItem)
            currentItems[index] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentItems.add(
                OrderItem(
                    productId = product.id,
                    productName = product.name,
                    productPrice = product.price,
                    productImageUrl = product.imageUrl,
                    quantity = 1
                )
            )
        }
        _cartItems.value = currentItems
        saveCartToFirebase()
    }

    suspend fun updateQuantity(productId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
            return
        }
        
        val currentItems = _cartItems.value.toMutableList()
        val index = currentItems.indexOfFirst { it.productId == productId }
        if (index != -1) {
            currentItems[index] = currentItems[index].copy(quantity = newQuantity)
            _cartItems.value = currentItems
            saveCartToFirebase()
        }
    }

    suspend fun removeFromCart(productId: String) {
        _cartItems.value = _cartItems.value.filter { it.productId != productId }
        saveCartToFirebase()
    }

    suspend fun clearCart() {
        _cartItems.value = emptyList()
        saveCartToFirebase()
    }

    fun getTotalAmount(): Double {
        return _cartItems.value.sumOf { it.productPrice * it.quantity }
    }
}
