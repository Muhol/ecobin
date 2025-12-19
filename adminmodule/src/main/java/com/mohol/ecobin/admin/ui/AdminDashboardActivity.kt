package com.mohol.ecobin.admin.ui

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.adapters.AdminViewPagerAdapter
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class AdminDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Only apply left/right padding, let content flow behind top (status bar) and bottom (nav bar)
            v.setPadding(systemBars.left, 0, systemBars.right, 0)
            insets
        }

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)

//        System bars


        // Set adapter
        val adapter = AdminViewPagerAdapter(this)
        viewPager.adapter = adapter

        // Sync ViewPager2 with BottomNavigationView
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> bottomNavigationView.selectedItemId = R.id.nav_dashboard
                    1 -> bottomNavigationView.selectedItemId = R.id.nav_tasks
                    2 -> bottomNavigationView.selectedItemId = R.id.nav_users
                    3 -> bottomNavigationView.selectedItemId = R.id.nav_products
                    4 -> bottomNavigationView.selectedItemId = R.id.nav_settings
                }
            }
        })

        // Set item selection listener
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> viewPager.currentItem = 0
                R.id.nav_tasks -> viewPager.currentItem = 1
                R.id.nav_users -> viewPager.currentItem = 2
                R.id.nav_products -> viewPager.currentItem = 3
                R.id.nav_settings -> viewPager.currentItem = 4
            }
            true
        }

        // Initialize BlurView for Bottom Navigation
        val blurViewBottomNav = findViewById<BlurView>(R.id.blurViewBottomNav)
        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewBottomNav.setupWith(rootView as ViewGroup)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)


    }
}
