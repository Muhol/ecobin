package com.mohol.ecobin.admin.ui.StartFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.mohol.ecobin.admin.R
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import kotlinx.coroutines.launch

class ProductsFragment : Fragment() {

    private lateinit var productsRecyclerView: androidx.recyclerview.widget.RecyclerView
    private lateinit var fabAddProduct: com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
     private lateinit var emptyStateText: android.widget.TextView
     private lateinit var adapter: com.mohol.ecobin.admin.adapters.AdminProductsAdapter
     private val repository = com.mohol.ecobin.admin.repository.AdminProductsRepositoryImpl()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_products, container, false)
        
        val blurView = view.findViewById<BlurView>(R.id.blurViewTop)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurView.setupWith(rootView as ViewGroup)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        productsRecyclerView = view.findViewById(R.id.productsRecyclerView)
        fabAddProduct = view.findViewById(R.id.fabAddProduct)
        emptyStateText = view.findViewById(R.id.emptyStateText)

        adapter = com.mohol.ecobin.admin.adapters.AdminProductsAdapter(emptyList()) { product ->
             // Edit Product
             val bottomSheet = com.mohol.ecobin.admin.ui.AddProductBottomSheet(product) {
                 loadProducts()
             }
             bottomSheet.show(parentFragmentManager, "EditProduct")
        }
        
        productsRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        productsRecyclerView.adapter = adapter

        fabAddProduct.setOnClickListener {
            val bottomSheet = com.mohol.ecobin.admin.ui.AddProductBottomSheet(null) {
                loadProducts()
            }
            bottomSheet.show(parentFragmentManager, "AddProduct")
        }

        loadProducts()

        // Apply window insets to the header layout to avoid status bar overlap
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.titleBar)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        return view
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            try {
                val products = repository.getProducts()
                adapter.updateData(products)
                
                if (products.isEmpty()) {
                    emptyStateText.visibility = View.VISIBLE
                    productsRecyclerView.visibility = View.GONE
                } else {
                    emptyStateText.visibility = View.GONE
                    productsRecyclerView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
