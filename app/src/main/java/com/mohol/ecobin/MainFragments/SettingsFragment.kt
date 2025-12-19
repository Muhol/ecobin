package com.mohol.ecobin.MainFragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.mohol.ecobin.R
import com.mohol.ecobin.utils.ProfilePhotoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsFragment: Fragment() {
    
    private lateinit var profilePhotoImage: ImageView
    private var isUploading = false
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                uploadProfilePhoto(uri)
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container , false)
        
        // Set user email from Firebase Auth
        val userEmailTextView = view.findViewById<android.widget.TextView>(R.id.settingsUserEmail)
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        userEmailTextView.text = currentUser?.email ?: "Guest User"
        
        // Initialize profile photo
        profilePhotoImage = view.findViewById(R.id.profilePhotoImage)
        loadProfilePhoto()
        
        // Set click listener for profile photo
        view.findViewById<androidx.cardview.widget.CardView>(R.id.profilePhotoCard).setOnClickListener {
            if (!isUploading) {
                openImagePicker()
            }
        }
        
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val logoutBtn = view.findViewById<android.widget.LinearLayout>(R.id.settingsLogoutBtn)
        val backBtn = view.findViewById<android.widget.ImageButton>(R.id.settingsBackBtn)

        // Apply window insets to the header layout to avoid status bar overlap
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.frameLayout)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        logoutBtn.setOnClickListener {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            val intent = android.content.Intent(requireActivity(), com.mohol.ecobin.OnboardingActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        backBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
    
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
        }
        imagePickerLauncher.launch(intent)
    }
    
    private fun uploadProfilePhoto(uri: Uri) {
        isUploading = true
        Toast.makeText(requireContext(), "Uploading photo...", Toast.LENGTH_SHORT).show()
        
        CoroutineScope(Dispatchers.IO).launch {
            val photoUrl = ProfilePhotoManager.uploadProfilePhoto(uri, requireContext())
            
            if (photoUrl != null) {
                val saved = ProfilePhotoManager.saveProfilePhotoUrl(photoUrl)
                
                withContext(Dispatchers.Main) {
                    if (saved) {
                        Toast.makeText(requireContext(), "Profile photo updated!", Toast.LENGTH_SHORT).show()
                        loadProfilePhoto()
                    } else {
                        Toast.makeText(requireContext(), "Failed to save photo", Toast.LENGTH_SHORT).show()
                    }
                    isUploading = false
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Failed to upload photo", Toast.LENGTH_SHORT).show()
                    isUploading = false
                }
            }
        }
    }
    
    private fun loadProfilePhoto() {
        CoroutineScope(Dispatchers.IO).launch {
            val photoUrl = ProfilePhotoManager.getProfilePhotoUrl()
            
            withContext(Dispatchers.Main) {
                if (photoUrl != null && photoUrl.isNotEmpty()) {
                    Glide.with(this@SettingsFragment)
                        .load(photoUrl)
                        .placeholder(R.drawable.profile)
                        .error(R.drawable.profile)
                        .into(profilePhotoImage)
                } else {
                    profilePhotoImage.setImageResource(R.drawable.profile)
                }
            }
        }
    }
}