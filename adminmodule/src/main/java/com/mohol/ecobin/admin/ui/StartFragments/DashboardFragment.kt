package com.mohol.ecobin.admin.ui.StartFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.mohol.ecobin.admin.R
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private lateinit var totalUsersCount: TextView
    private lateinit var totalOrdersCount: TextView
    private lateinit var pendingRequestsCount: TextView
    private lateinit var totalRevenueCount: TextView
    private lateinit var recentActivityRecyclerView: androidx.recyclerview.widget.RecyclerView

    private val usersRepository = com.mohol.ecobin.admin.repository.AdminUsersRepositoryImpl()
    private val ordersRepository = com.mohol.ecobin.admin.repository.AdminOrdersRepositoryImpl()
    private val requestsRepository = com.mohol.ecobin.admin.repository.AdminRequestsRepositoryImpl()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false)
        
        // Setup BlurView and apply insets
        val blurViewTop = view.findViewById<eightbitlab.com.blurview.BlurView>(R.id.blurViewTop)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewTop.setupWith(rootView as ViewGroup)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        // Initialize Views
        totalUsersCount = view.findViewById(R.id.totalUsersCount)
        totalOrdersCount = view.findViewById(R.id.totalOrdersCount)
        pendingRequestsCount = view.findViewById(R.id.pendingRequestsCount)
        totalRevenueCount = view.findViewById(R.id.totalRevenueCount)
        recentActivityRecyclerView = view.findViewById(R.id.recentActivityRecyclerView)
        
        // Set welcome text with user email
        val welcomeText = view.findViewById<TextView>(R.id.welcomeText)
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        welcomeText.text = "Welcome ${currentUser?.email ?: "Admin"}"
        
        recentActivityRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        val adapter = com.mohol.ecobin.admin.adapters.RecentActivityAdapter(emptyList())
        recentActivityRecyclerView.adapter = adapter

        loadDashboardData(adapter)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.titleBar)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        return view
    }

    private fun loadDashboardData(adapter: com.mohol.ecobin.admin.adapters.RecentActivityAdapter) {
        lifecycleScope.launch {
            try {
                // Fetch Users Count
                val users = usersRepository.getUsers()
                totalUsersCount.text = users.size.toString()

                // Fetch Orders Count & Revenue
                val orders = ordersRepository.getOrders()
                totalOrdersCount.text = orders.size.toString()
                // Placeholder for revenue calculation - explicit type handling would be needed here
                // val revenue = orders.sumOf { it.totalPrice ?: 0.0 }
                // totalRevenueCount.text = String.format("$%.2f", revenue)

                // Fetch Requests Count
                val requests = requestsRepository.getRequests()
                val pending = requests.filter { it.status.equals("pending", ignoreCase = true) }.size
                pendingRequestsCount.text = pending.toString()
                
                // Update Recent Activity (using requests for now)
                adapter.updateData(requests.take(5)) // Show top 5

            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error (e.g., show toast)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // Setup BlurView
////        val blurView = view.findViewById<LinearLayout>(R.id.blurViewTop)
//        val TitleBar = view.findViewById<eightbitlab.com.blurview.BlurView>(R.id.blurViewTop)
//        val decorView = requireActivity().window.decorView
//        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
//        val windowBackground = decorView.background
//
//        TitleBar.setupWith(rootView)
//            .setFrameClearDrawable(windowBackground)
//            .setBlurRadius(20f)
////

//        top padding for blur view
//        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(TitleBar) { v, insets ->
//            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
//            val content = v.findViewById<android.widget.LinearLayout>(R.id.blurViewTop)
//            content?.setPadding(content.paddingLeft, systemBars.top, content.paddingRight, content.paddingBottom)
//            insets
//        }
    }
}
