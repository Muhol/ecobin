package com.mohol.ecobin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.R
import com.mohol.ecobin.admin.model.Order
import java.text.SimpleDateFormat
import java.util.Locale

class UserOrdersAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<UserOrdersAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val orderId: TextView = itemView.findViewById(R.id.orderIdText)
        val orderDate: TextView = itemView.findViewById(R.id.orderDateText)
        val orderTotal: TextView = itemView.findViewById(R.id.orderTotalText)
        val orderStatus: TextView = itemView.findViewById(R.id.orderStatusText)
        val itemCount: TextView = itemView.findViewById(R.id.itemCountText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.orderId.text = "Order #${order.id.take(8).uppercase()}"
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.orderDate.text = dateFormat.format(order.timestamp.toDate())
        
        holder.orderTotal.text = "KES ${order.totalAmount}"
        holder.orderStatus.text = order.status.uppercase()
        
        // Set status color
        when (order.status.lowercase()) {
            "pending" -> holder.orderStatus.setTextColor(holder.itemView.context.getColor(R.color.gray))
            "processing" -> holder.orderStatus.setTextColor(holder.itemView.context.getColor(R.color.secondary))
            "completed" -> holder.orderStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_light))
            "cancelled" -> holder.orderStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_light))
        }
        
        holder.itemCount.text = "${order.items.size} items"

        holder.itemView.setOnClickListener { onOrderClick(order) }
    }

    override fun getItemCount(): Int = orders.size

    fun updateData(newOrders: List<Order>) {
        orders = newOrders.sortedByDescending { it.timestamp }
        notifyDataSetChanged()
    }
}
