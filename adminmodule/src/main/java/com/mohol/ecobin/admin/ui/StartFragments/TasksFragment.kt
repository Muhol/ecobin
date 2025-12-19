package com.mohol.ecobin.admin.ui.StartFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.adapters.AdminOrdersAdapter
import com.mohol.ecobin.admin.adapters.AdminPickupAdapter
import com.mohol.ecobin.admin.repository.AdminOrdersRepositoryImpl
import com.mohol.ecobin.admin.repository.AdminPickupRepositoryImpl
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import kotlinx.coroutines.launch

class TasksFragment : Fragment() {

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var pickupsRecyclerView: androidx.recyclerview.widget.RecyclerView
    private lateinit var ordersRecyclerView: androidx.recyclerview.widget.RecyclerView
    private lateinit var emptyStateText: android.widget.TextView
    private lateinit var btnShowRequests: Button
    private lateinit var btnShowOrders: Button

    private lateinit var pickupAdapter: AdminPickupAdapter
    private lateinit var ordersAdapter: AdminOrdersAdapter

    private val pickupRepository = AdminPickupRepositoryImpl()
    private val ordersRepository = AdminOrdersRepositoryImpl()

    private var currentView = ViewType.REQUESTS

    enum class ViewType {
        REQUESTS, ORDERS
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_tasks, container, false)
        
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
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)
        pickupsRecyclerView = view.findViewById(R.id.pickupsRecyclerView)
        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView)
        emptyStateText = view.findViewById(R.id.emptyStateText)
        btnShowRequests = view.findViewById(R.id.btnShowRequests)
        btnShowOrders = view.findViewById(R.id.btnShowOrders)

        // Adjust SwipeRefreshLayout offset to appear below title bar
        swipeRefreshLayout.setProgressViewOffset(false, 100, 300) 

        setupAdapters()
        setupSwipeRefresh()
        setupToggleButtons()

        loadData()

        return view
    }

    private fun setupToggleButtons() {
        btnShowRequests.setOnClickListener {
            switchView(ViewType.REQUESTS)
        }

        btnShowOrders.setOnClickListener {
            switchView(ViewType.ORDERS)
        }
    }

    private fun switchView(viewType: ViewType) {
        currentView = viewType
        
        when (viewType) {
            ViewType.REQUESTS -> {
                pickupsRecyclerView.visibility = View.VISIBLE
                ordersRecyclerView.visibility = View.GONE
                
                // Update button styles
                btnShowRequests.backgroundTintList = requireContext().getColorStateList(R.color.secondary)
                btnShowRequests.setTextColor(requireContext().getColor(R.color.primary))
                btnShowOrders.backgroundTintList = requireContext().getColorStateList(R.color.gray_deep)
                btnShowOrders.setTextColor(requireContext().getColor(R.color.white))
                
                // Update empty state
                if (pickupAdapter.itemCount == 0) {
                    emptyStateText.text = "No pickup requests"
                    emptyStateText.visibility = View.VISIBLE
                } else {
                    emptyStateText.visibility = View.GONE
                }
            }
            ViewType.ORDERS -> {
                pickupsRecyclerView.visibility = View.GONE
                ordersRecyclerView.visibility = View.VISIBLE
                
                // Update button styles
                btnShowOrders.backgroundTintList = requireContext().getColorStateList(R.color.secondary)
                btnShowOrders.setTextColor(requireContext().getColor(R.color.primary))
                btnShowRequests.backgroundTintList = requireContext().getColorStateList(R.color.gray_deep)
                btnShowRequests.setTextColor(requireContext().getColor(R.color.white))
                
                // Update empty state
                if (ordersAdapter.itemCount == 0) {
                    emptyStateText.text = "No orders"
                    emptyStateText.visibility = View.VISIBLE
                } else {
                    emptyStateText.visibility = View.GONE
                }
            }
        }
    }

    private fun setupAdapters() {
        // Pickup Adapter
        pickupAdapter = AdminPickupAdapter(emptyList()) { pickup ->
            // Action Click (Accept/Complete)
            updatePickupStatus(pickup.id, "accepted")
        }
        pickupsRecyclerView.adapter = pickupAdapter

        // Orders Adapter
        ordersAdapter = AdminOrdersAdapter(emptyList()) { order ->
            // Show Order Details Bottom Sheet
            val bottomSheet = com.mohol.ecobin.admin.ui.OrderDetailsBottomSheet(
                order = order,
                onStatusUpdated = {
                    loadData() // Reload data after status update
                }
            )
            bottomSheet.show(parentFragmentManager, "OrderDetailsBottomSheet")
        }
        ordersRecyclerView.adapter = ordersAdapter
    }

    private fun setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            loadData()
        }
    }

    private fun loadData() {
        swipeRefreshLayout.isRefreshing = true
        lifecycleScope.launch {
            try {
                // Fetch in parallel
                val pickupsRequest = launch {
                    val pickups = pickupRepository.getPickupRequests()
                    pickupAdapter.updateData(pickups)
                }
                val ordersRequest = launch {
                    val orders = ordersRepository.getOrders()
                    ordersAdapter.updateData(orders)
                }

                pickupsRequest.join()
                ordersRequest.join()

                // Update view based on current selection
                switchView(currentView)

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to load tasks", Toast.LENGTH_SHORT).show()
            } finally {
                swipeRefreshLayout.isRefreshing = false
            }
        }
    }

    private fun updatePickupStatus(id: String, status: String) {
        lifecycleScope.launch {
            val success = pickupRepository.updatePickupStatus(id, status)
            if (success) {
                Toast.makeText(context, "Status updated", Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
