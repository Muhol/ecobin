package com.mohol.ecobin.admin

interface AdminRepository {
    // Generic CRUD operations or specific ones depending on requirements.
    // Starting with generic placeholders.

    fun <T> create(item: T)
    fun <T> read(id: String): T?
    fun <T> update(id: String, item: T)
    fun <T> delete(id: String)
}
