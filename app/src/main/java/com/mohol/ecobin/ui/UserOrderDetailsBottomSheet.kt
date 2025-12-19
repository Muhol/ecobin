package com.mohol.ecobin.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mohol.ecobin.R
import com.mohol.ecobin.admin.model.Order
import com.mohol.ecobin.admin.model.OrderItem
import com.mohol.ecobin.data.OrderRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class UserOrderDetailsBottomSheet(
    private val order: Order,
    private val onOrderUpdated: () -> Unit = {}
) : BottomSheetDialogFragment() {

    private val repository = OrderRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_user_order_details, container, false)

        // Order Info
        view.findViewById<TextView>(R.id.orderIdText).text = "Order #${order.id.take(8)}"
        view.findViewById<TextView>(R.id.orderStatusText).text = order.status.uppercase()
        view.findViewById<TextView>(R.id.orderTotalText).text = "KES ${order.totalAmount}"
        
        // Delivery Address
        val addressText = if (order.deliveryAddress.isNotEmpty()) {
            order.deliveryAddress
        } else {
            "Lat: ${order.latitude}, Lng: ${order.longitude}"
        }
        view.findViewById<TextView>(R.id.deliveryAddressText).text = addressText
        
        // Timestamp
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        val dateString = dateFormat.format(order.timestamp.toDate())
        view.findViewById<TextView>(R.id.orderDateText).text = dateString

        // Items RecyclerView
        val itemsRecyclerView = view.findViewById<RecyclerView>(R.id.orderItemsRecyclerView)
        itemsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        itemsRecyclerView.adapter = OrderItemsAdapter(order.items)

        // Cancel Button - only show if order can be cancelled
        val cancelButton = view.findViewById<Button>(R.id.cancelOrderButton)
        if (canCancelOrder(order)) {
            cancelButton.visibility = View.VISIBLE
            cancelButton.setOnClickListener {
                showCancelConfirmation()
            }
        } else {
            cancelButton.visibility = View.GONE
        }

        // Close Button
        view.findViewById<Button>(R.id.closeButton).setOnClickListener {
            dismiss()
        }

        return view
    }

    private fun canCancelOrder(order: Order): Boolean {
        // Can only cancel if status is pending or processing
        return order.status.equals("pending", ignoreCase = true) ||
               order.status.equals("processing", ignoreCase = true)
    }

    private fun showCancelConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Cancel Order")
            .setMessage("Are you sure you want to cancel this order?")
            .setPositiveButton("Yes, Cancel") { _, _ ->
                cancelOrder()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun cancelOrder() {
        lifecycleScope.launch {
            val success = repository.cancelOrder(order.id)
            if (success) {
                Toast.makeText(requireContext(), "Order cancelled successfully", Toast.LENGTH_SHORT).show()
                onOrderUpdated()
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Failed to cancel order", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Inner adapter for order items
    private class OrderItemsAdapter(private val items: List<OrderItem>) :
        RecyclerView.Adapter<OrderItemsAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val productName: TextView = view.findViewById(R.id.productNameText)
            val productPrice: TextView = view.findViewById(R.id.productPriceText)
            val productQuantity: TextView = view.findViewById(R.id.productQuantityText)
            val productTotal: TextView = view.findViewById(R.id.productTotalText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_order_detail, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.productName.text = item.productName
            holder.productPrice.text = "KES ${item.productPrice}"
            holder.productQuantity.text = "x${item.quantity}"
            val total = item.productPrice * item.quantity
            holder.productTotal.text = "KES $total"
        }

        override fun getItemCount() = items.size
    }
}
