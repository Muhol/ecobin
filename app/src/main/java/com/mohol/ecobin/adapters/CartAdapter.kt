package com.mohol.ecobin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mohol.ecobin.R
import com.mohol.ecobin.admin.model.OrderItem

class CartAdapter(
    private val items: List<OrderItem>,
    private val onQuantityChanged: (String, Int) -> Unit,
    private val onItemRemoved: (String) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val itemImage: ImageView = view.findViewById(R.id.itemImage)
        val itemName: TextView = view.findViewById(R.id.itemName)
        val itemPrice: TextView = view.findViewById(R.id.itemPrice)
        val quantityText: TextView = view.findViewById(R.id.quantityText)
        val minusBtn: ImageButton = view.findViewById(R.id.minusBtn)
        val plusBtn: ImageButton = view.findViewById(R.id.plusBtn)
        val deleteBtn: ImageButton = view.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cart_item_layout, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        
        Glide.with(holder.itemView.context)
            .load(item.productImageUrl)
            .placeholder(R.drawable.ecobin_logo)
            .into(holder.itemImage)
            
        holder.itemName.text = item.productName
        holder.itemPrice.text = "KES ${item.productPrice}"
        holder.quantityText.text = item.quantity.toString()
        
        holder.minusBtn.setOnClickListener {
            onQuantityChanged(item.productId, item.quantity - 1)
        }
        
        holder.plusBtn.setOnClickListener {
            onQuantityChanged(item.productId, item.quantity + 1)
        }
        
        holder.deleteBtn.setOnClickListener {
            onItemRemoved(item.productId)
        }
    }

    override fun getItemCount() = items.size
}
