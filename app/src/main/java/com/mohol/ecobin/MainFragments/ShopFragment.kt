package com.mohol.ecobin.MainFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.mohol.ecobin.data.repository.ShopRepository
import com.mohol.ecobin.admin.model.Product
import com.mohol.ecobin.adapters.ShopAdapter
import android.widget.Toast
import eightbitlab.com.blurview.BlurView

class ShopFragment: Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_shop, container , false)



        val blurViewTop = view.findViewById<BlurView>(R.id.titleBarBlurView)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewTop.setupWith(rootView)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)


        val recyclerView = view.findViewById<RecyclerView>(R.id.productRV)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)


        // Fetch products
        CoroutineScope(Dispatchers.IO).launch {
            val repository = ShopRepository()
            val products = repository.getProducts()
            
            withContext(Dispatchers.Main) {
                if (products.isEmpty()) {
                    // Optional: Show empty state or dummy data for demo
                     val dummyProducts = listOf(
                        Product("1", "Eco Bin Small", 350.0, "", "Small bin"),
                        Product("2", "Eco Bin Medium", 450.0, "", "Medium bin")
                    )
                     recyclerView.adapter = ShopAdapter(dummyProducts)
                } else {
                    recyclerView.adapter = ShopAdapter(products)
                }
            }
        }


        // Apply window insets to the header layout to avoid status bar overlap
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.frameLayout)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        return view
    }
}