package com.mohol.ecobin.admin.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mohol.ecobin.admin.ui.StartFragments.*

class AdminViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DashboardFragment()
            1 -> TasksFragment()
            2 -> UsersFragment()
            3 -> ProductsFragment()
            4 -> SettingsFragment()
            else -> DashboardFragment()
        }
    }
}
