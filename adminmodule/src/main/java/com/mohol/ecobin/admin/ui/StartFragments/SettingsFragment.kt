package com.mohol.ecobin.admin.ui.StartFragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.utils.ProfilePhotoManager
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsFragment : Fragment() {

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
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_settings, container, false)
        
        val blurViewTop = view.findViewById<eightbitlab.com.blurview.BlurView>(R.id.blurViewTop)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewTop.setupWith(rootView)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        // Set admin email
        val adminEmailText = view.findViewById<TextView>(R.id.adminEmailText)
        val currentUser = FirebaseAuth.getInstance().currentUser
        adminEmailText.text = currentUser?.email ?: "Admin"
        
        // Initialize profile photo
        profilePhotoImage = view.findViewById(R.id.profilePhotoImage)
        loadProfilePhoto()
        
        // Set click listener for profile photo
        view.findViewById<androidx.cardview.widget.CardView>(R.id.profilePhotoCard).setOnClickListener {
            if (!isUploading) {
                openImagePicker()
            }
        }

        // Logout Logic
        val logoutButton = view.findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            requireActivity().finish()
        }

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.titleBar)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        return view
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
