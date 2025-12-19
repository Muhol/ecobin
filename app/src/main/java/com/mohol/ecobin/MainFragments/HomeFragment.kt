package com.mohol.ecobin.MainFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.mohol.ecobin.utils.ProfilePhotoManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mohol.ecobin.R
import com.mohol.ecobin.admin.model.PickupRequest
import com.mohol.ecobin.data.repository.PickupRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import com.mohol.ecobin.MainActivity

class HomeFragment: Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_home, container , false)

        // Set user email from Firebase Auth
        val userEmailTextView = view.findViewById<TextView>(R.id.userEmailText)
        val currentUser = FirebaseAuth.getInstance().currentUser
        userEmailTextView.text = "Welcome ${currentUser?.email ?: "Guest"}"
        
        // Load profile photo
        val profileImage = view.findViewById<ImageView>(R.id.userProfileImage)
        CoroutineScope(Dispatchers.IO).launch {
            val photoUrl = ProfilePhotoManager.getProfilePhotoUrl()
            withContext(Dispatchers.Main) {
                if (photoUrl != null && photoUrl.isNotEmpty()) {
                    Glide.with(this@HomeFragment)
                        .load(photoUrl)
                        .placeholder(R.drawable.profile)
                        .error(R.drawable.profile)
                        .into(profileImage)
                } else {
                    profileImage.setImageResource(R.drawable.profile)
                }
            }
        }

        val showRequestPickupButton = view.findViewById<Button>(R.id.btnQuickRequest)
        showRequestPickupButton.setOnClickListener {
            val bottomSheet = RequestPickupBottomSheet()
            bottomSheet.show(parentFragmentManager, "RequestPickupBottomSheet")
        }

        view.findViewById<Button>(R.id.btnRequestReminder).setOnClickListener {
            Toast.makeText(requireContext(), "Reminder set for tomorrow!", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<Button>(R.id.btnBuyBins).setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(2) // Shop is index 2
        }

        view.findViewById<Button>(R.id.btnRequestBags).setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val request = PickupRequest(
                    userId = user.uid,
                    requestType = "Bag Request",
                    location = "Default Location", // User can change this in specialized UI if needed
                    scheduledDate = "ASAP",
                    scheduledTime = "Anytime",
                    status = "pending"
                )
                
                CoroutineScope(Dispatchers.IO).launch {
                    val success = PickupRepository().submitRequest(request)
                    withContext(Dispatchers.Main) {
                        if (success) {
                            Toast.makeText(requireContext(), "Bags requested! We'll deliver them soon.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Failed to request bags.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(requireContext(), "Please login first.", Toast.LENGTH_SHORT).show()
            }
        }

        // Apply window insets to the main layout to avoid status bar overlap
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.mainlayout)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        return view
    }

}