package com.mohol.ecobin.admin

class AdminRepositoryImpl : AdminRepository {
    override fun <T> create(item: T) {
        // Implementation for create
        println("Created item: \$item")
    }

    override fun <T> read(id: String): T? {
        // Implementation for read
        println("Reading item with id: \$id")
        return null
    }

    override fun <T> update(id: String, item: T) {
        // Implementation for update
        println("Updated item with id: \$id to \$item")
    }

    override fun <T> delete(id: String) {
        // Implementation for delete
        println("Deleted item with id: \$id")
    }
}
