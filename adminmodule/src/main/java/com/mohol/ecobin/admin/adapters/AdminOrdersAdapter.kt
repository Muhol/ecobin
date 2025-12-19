package com.mohol.ecobin.admin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.model.Order
import java.text.SimpleDateFormat
import java.util.Locale

class AdminOrdersAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<AdminOrdersAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val orderId: TextView = itemView.findViewById(R.id.orderIdText)
        val orderDate: TextView = itemView.findViewById(R.id.orderDateText)
        val orderTotal: TextView = itemView.findViewById(R.id.orderTotalText)
        val orderStatus: TextView = itemView.findViewById(R.id.orderStatusBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.orderId.text = "Order #${order.id.takeLast(6).uppercase()}"
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.orderDate.text = dateFormat.format(order.timestamp.toDate())
        
        holder.orderTotal.text = "$${String.format("%.2f", order.totalAmount)}"
        
        holder.orderStatus.text = order.status.uppercase()
        // Simple status color logic (can be expanded)
        if (order.status.equals("completed", ignoreCase = true)) {
             holder.orderStatus.setBackgroundResource(R.drawable.badge_bg_admin) // Greenish/Admin color
        } else {
             holder.orderStatus.setBackgroundResource(R.drawable.badge_bg) // Default/Blue
        }

        holder.itemView.setOnClickListener { onOrderClick(order) }
    }

    override fun getItemCount(): Int = orders.size

    fun updateData(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
