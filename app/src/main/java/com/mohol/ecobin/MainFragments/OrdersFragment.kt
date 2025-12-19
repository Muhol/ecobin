package com.mohol.ecobin.MainFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.mohol.ecobin.R
import com.mohol.ecobin.adapters.UserOrdersAdapter
import com.mohol.ecobin.data.OrderRepository
import eightbitlab.com.blurview.BlurView
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private lateinit var ordersRecyclerView: RecyclerView
    private lateinit var loadingProgressBar: ProgressBar
    private lateinit var emptyStateText: TextView
    private lateinit var adapter: UserOrdersAdapter
    private val repository = OrderRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_orders, container, false)

        // Setup BlurView
        val blurViewTop = view.findViewById<BlurView>(R.id.blurViewTop)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewTop.setupWith(rootView)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.titleBar)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        // Initialize Views
        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView)
        loadingProgressBar = view.findViewById(R.id.loadingProgressBar)
        emptyStateText = view.findViewById(R.id.emptyStateText)

        // Setup RecyclerView
        ordersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = UserOrdersAdapter(emptyList()) { order ->
            // Show order details bottom sheet
            val bottomSheet = com.mohol.ecobin.ui.UserOrderDetailsBottomSheet(
                order = order,
                onOrderUpdated = {
                    loadOrders() // Reload orders after cancellation
                }
            )
            bottomSheet.show(parentFragmentManager, "UserOrderDetailsBottomSheet")
        }
        ordersRecyclerView.adapter = adapter

        loadOrders()

        return view
    }

    private fun loadOrders() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            emptyStateText.text = "Please log in to view orders"
            emptyStateText.visibility = View.VISIBLE
            return
        }

        loadingProgressBar.visibility = View.VISIBLE
        ordersRecyclerView.visibility = View.GONE
        emptyStateText.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val orders = repository.getUserOrders(userId)
                adapter.updateData(orders)

                if (orders.isEmpty()) {
                    emptyStateText.text = "No orders yet"
                    emptyStateText.visibility = View.VISIBLE
                    ordersRecyclerView.visibility = View.GONE
                } else {
                    emptyStateText.visibility = View.GONE
                    ordersRecyclerView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to load orders", Toast.LENGTH_SHORT).show()
            } finally {
                loadingProgressBar.visibility = View.GONE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadOrders() // Refresh orders when fragment becomes visible
    }
}
