package com.mohol.ecobin.admin.ui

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
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.model.Order
import com.mohol.ecobin.admin.model.OrderItem
import com.mohol.ecobin.admin.repository.AdminOrdersRepositoryImpl
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class OrderDetailsBottomSheet(
    private val order: Order,
    private val onStatusUpdated: () -> Unit = {}
) : BottomSheetDialogFragment() {

    private val repository = AdminOrdersRepositoryImpl()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_order_details, container, false)

        // Order Info
        view.findViewById<TextView>(R.id.orderIdText).text = "Order #${order.id.take(8)}"
        val statusText = view.findViewById<TextView>(R.id.orderStatusText)
        statusText.text = order.status.uppercase()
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

        // Status Update Buttons
        val statusButtonsLayout = view.findViewById<View>(R.id.statusButtonsLayout)
        val btnPending = view.findViewById<Button>(R.id.btnStatusPending)
        val btnProcessing = view.findViewById<Button>(R.id.btnStatusProcessing)
        val btnCompleted = view.findViewById<Button>(R.id.btnStatusCompleted)
        val btnCancelled = view.findViewById<Button>(R.id.btnStatusCancelled)

        // Show/hide status buttons based on current status
        if (order.status.equals("completed", ignoreCase = true) || 
            order.status.equals("cancelled", ignoreCase = true)) {
            statusButtonsLayout.visibility = View.GONE
        }

        btnPending.setOnClickListener { updateStatus("pending") }
        btnProcessing.setOnClickListener { updateStatus("processing") }
        btnCompleted.setOnClickListener { updateStatus("completed") }
        btnCancelled.setOnClickListener { updateStatus("cancelled") }

        // Close Button
        view.findViewById<Button>(R.id.closeButton).setOnClickListener {
            dismiss()
        }

        return view
    }

    private fun updateStatus(newStatus: String) {
        lifecycleScope.launch {
            val success = repository.updateOrderStatus(order.id, newStatus)
            if (success) {
                Toast.makeText(requireContext(), "Status updated to ${newStatus.uppercase()}", Toast.LENGTH_SHORT).show()
                onStatusUpdated()
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Failed to update status", Toast.LENGTH_SHORT).show()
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
