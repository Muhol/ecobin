package com.mohol.ecobin

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mohol.ecobin.MainFragments.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
//import eightbitlab.com.blurview.BlurTarget
//import eightbitlab.com.blurview.BlurView

class MainActivity : AppCompatActivity() {
//    lateinit var blurView: BlurView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Handle edge-to-edge system insets
        // Handle edge-to-edge system insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Only apply left/right padding, let content flow behind top (status bar) and bottom (nav bar)
            v.setPadding(systemBars.left, 0, systemBars.right, 0)
            
            // Adjust status bar blur view height
//            val blurViewStatusBar = findViewById<eightbitlab.com.blurview.BlurView>(R.id.blurViewStatusBar)
//            val params = blurViewStatusBar.layoutParams
//            params.height = systemBars.top
//            blurViewStatusBar.layoutParams = params
            
            insets
        }



        // Initialize BottomNavigationView and ViewPager2
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        val viewPager = findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewPager)

        // Set adapter for ViewPager2
        val adapter = com.mohol.ecobin.adapters.ViewPagerAdapter(this)
        viewPager.adapter = adapter

        // Sync ViewPager2 with BottomNavigationView
        viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> bottomNavigationView.selectedItemId = R.id.nav_home
                    1 -> bottomNavigationView.selectedItemId = R.id.nav_cart
                    2 -> bottomNavigationView.selectedItemId = R.id.nav_shop
                    3 -> bottomNavigationView.selectedItemId = R.id.nav_orders
                    4 -> bottomNavigationView.selectedItemId = R.id.nav_settings
                }
            }
        })

        // Set item selection listener
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> viewPager.currentItem = 0
                R.id.nav_cart -> viewPager.currentItem = 1
                R.id.nav_shop -> viewPager.currentItem = 2
                R.id.nav_orders -> viewPager.currentItem = 3
                R.id.nav_settings -> viewPager.currentItem = 4
            }
            true
        }

        // Initialize BlurView for Bottom Navigation
        val blurViewBottomNav = findViewById<eightbitlab.com.blurview.BlurView>(R.id.blurViewBottomNav)
        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewBottomNav.setupWith(rootView)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        // Initialize CartManager and observe for badge updates
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user != null) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                com.mohol.ecobin.data.CartManager.initialize(user.uid)
            }
            
            // Observe cart items for badge update
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                com.mohol.ecobin.data.CartManager.cartItems.collect { items ->
                    val badge = bottomNavigationView.getOrCreateBadge(R.id.nav_cart)
                    if (items.isEmpty()) {
                        badge.isVisible = false
                    } else {
                        badge.isVisible = true
                        badge.number = items.size
                        badge.backgroundColor = getColor(R.color.secondary)
                        badge.badgeTextColor = getColor(R.color.primary)
                    }
                }
            }
        }

    }

    fun navigateToTab(index: Int) {
        val viewPager = findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewPager)
        viewPager.currentItem = index
    }

//    load fragment function
//    fun loadFragment(fragment: Fragment){
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.container, fragment)
//            .commit()
//    }

}
