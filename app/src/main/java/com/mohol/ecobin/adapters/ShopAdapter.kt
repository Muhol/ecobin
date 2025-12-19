package com.mohol.ecobin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.R
import com.mohol.ecobin.admin.model.Product
import com.bumptech.glide.Glide
import com.mohol.ecobin.data.CartManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopAdapter(private val items: List<Product>) :
    RecyclerView.Adapter<ShopAdapter.ShopViewHolder>() {

    class ShopViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val itemImage: ImageView = view.findViewById(R.id.itemImage)
        val itemName: TextView = view.findViewById(R.id.itemName)
        val itemPrice: TextView = view.findViewById(R.id.itemPrice)
        val addToCartBtn: Button = view.findViewById(R.id.btnRequestReminder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShopViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.shop_item_layout, parent, false)
        return ShopViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShopViewHolder, position: Int) {
        val item = items[position]
        Glide.with(holder.itemView.context)
             .load(item.imageUrl)
             .placeholder(R.drawable.ecobin_logo)
             .into(holder.itemImage)
        holder.itemName.text = item.name
        holder.itemPrice.text = "KES ${item.price}"
        
        holder.addToCartBtn.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                CartManager.addToCart(item)
                withContext(Dispatchers.Main) {
                    Toast.makeText(holder.itemView.context, "${item.name} added to cart", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun getItemCount() = items.size
}
