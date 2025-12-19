package com.mohol.ecobin.MainFragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.mohol.ecobin.R
import com.mohol.ecobin.adapters.CartAdapter
import com.mohol.ecobin.admin.model.Order
import com.mohol.ecobin.data.CartManager
import com.mohol.ecobin.data.repository.OrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartFragment: Fragment() {

    private lateinit var adapter: CartAdapter
    private lateinit var itemCountText: TextView
    private lateinit var checkoutBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container , false)

        val recyclerView = view.findViewById<RecyclerView>(R.id.cartRV)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 1)
        
        itemCountText = view.findViewById(R.id.itemCountText)
        checkoutBtn = view.findViewById(R.id.CheckoutBtn)
        
        // Initialize CartManager with current user
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                CartManager.initialize(user.uid)
            }
        }
        
        // Observe cart items
        lifecycleScope.launch {
            CartManager.cartItems.collect { items ->
                adapter = CartAdapter(
                    items = items,
                    onQuantityChanged = { productId, newQuantity ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            CartManager.updateQuantity(productId, newQuantity)
                        }
                    },
                    onItemRemoved = { productId ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            CartManager.removeFromCart(productId)
                        }
                    }
                )
                recyclerView.adapter = adapter
                
                // Update item count and total
                itemCountText.text = "${items.size} Item(s)"
                val total = CartManager.getTotalAmount()
                checkoutBtn.text = "Checkout (KES $total)"
            }
        }
        
        // Clear cart button
        view.findViewById<View>(R.id.clearCartBtn)?.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                CartManager.clearCart()
            }
        }
        
        // Checkout button
        checkoutBtn.setOnClickListener {
            showPaymentMethodDialog()
        }
        
        return view
    }

    private fun showPaymentMethodDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_payment_method, null)
        val radioGroup = dialogView.findViewById<RadioGroup>(R.id.paymentMethodGroup)
        val radioCOD = dialogView.findViewById<RadioButton>(R.id.radioCOD)
        val radioMpesa = dialogView.findViewById<RadioButton>(R.id.radioMpesa)
        
        // Set default to Cash on Delivery
        radioCOD.isChecked = true
        
        AlertDialog.Builder(requireContext())
            .setTitle("Select Payment Method")
            .setView(dialogView)
            .setPositiveButton("Proceed") { _, _ ->
                val selectedPaymentMethod = when (radioGroup.checkedRadioButtonId) {
                    R.id.radioCOD -> "Cash on Delivery"
                    R.id.radioMpesa -> "M-Pesa"
                    else -> "Cash on Delivery"
                }
                handleCheckout(selectedPaymentMethod)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleCheckout(paymentMethod: String) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(requireContext(), "Please login first.", Toast.LENGTH_SHORT).show()
            return
        }
        
        val items = CartManager.cartItems.value
        if (items.isEmpty()) {
            Toast.makeText(requireContext(), "Cart is empty.", Toast.LENGTH_SHORT).show()
            return
        }
        
        val order = Order(
            userId = user.uid,
            items = items,
            totalAmount = CartManager.getTotalAmount(),
            status = "pending",
            paymentMethod = paymentMethod
        )
        
        lifecycleScope.launch(Dispatchers.IO) {
            val success = OrderRepository().createOrder(order)
            withContext(Dispatchers.Main) {
                if (success) {
                    Toast.makeText(requireContext(), "Order placed successfully via $paymentMethod!", Toast.LENGTH_LONG).show()
                    lifecycleScope.launch(Dispatchers.IO) {
                        CartManager.clearCart()
                    }
                } else {
                    Toast.makeText(requireContext(), "Failed to place order.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val blurView = view.findViewById<LinearLayout>(R.id.blurView)
        val cartTitleBar = view.findViewById<eightbitlab.com.blurview.BlurView>(R.id.cartTitleBar)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        cartTitleBar.setupWith(rootView)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(cartTitleBar) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            val content = v.findViewById<android.widget.LinearLayout>(R.id.linearLayout)
            content?.setPadding(content.paddingLeft, systemBars.top, content.paddingRight, content.paddingBottom)
            insets
        }

        val bottomNavigationView = requireActivity().findViewById<View>(R.id.bottomNavigationView)
        bottomNavigationView.post {
            val height = bottomNavigationView.height
            val params = blurView.layoutParams as ViewGroup.MarginLayoutParams
            params.bottomMargin = height
            blurView.layoutParams = params
        }
    }
}