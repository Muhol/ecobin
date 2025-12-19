package com.mohol.ecobin.data.model

import com.mohol.ecobin.admin.model.Product

data class Cart(
    val items: MutableList<Product> = mutableListOf(),
    var totalPrice: Double = 0.0
)
