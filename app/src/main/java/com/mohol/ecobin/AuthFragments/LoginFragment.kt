package com.mohol.ecobin.AuthFragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.mohol.ecobin.AuthActivity
import com.mohol.ecobin.MainActivity
import com.mohol.ecobin.R
import com.mohol.ecobin.utils.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginFragment : Fragment() {
    
    private val LOCATION_PERMISSION_REQUEST_CODE = 1001
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        val loginBtn = view.findViewById<Button>(R.id.authButton)
        val emailEt = view.findViewById<EditText>(R.id.loginEmail)
        val passwordEt = view.findViewById<EditText>(R.id.loginPassword)

        loginBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = task.result?.user
                        if (user != null) {
                            // Update user location
                            updateUserLocation(user.uid)
                            
                            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            db.collection("users").document(user.uid).get()
                                .addOnSuccessListener { document ->
                                    if (document.exists()) {
                                        val role = document.getString("role")
                                        if (role == "admin" || role == "superadmin") {
                                            val intent = Intent(requireContext(), com.mohol.ecobin.admin.ui.AdminDashboardActivity::class.java)
                                            startActivity(intent)
                                        } else {
                                            val intent = Intent(requireContext(), MainActivity::class.java)
                                            startActivity(intent)
                                        }
                                    } else {
                                        val intent = Intent(requireContext(), MainActivity::class.java)
                                        startActivity(intent)
                                    }
                                    requireActivity().finish()
                                }
                                .addOnFailureListener {
                                    val intent = Intent(requireContext(), MainActivity::class.java)
                                    startActivity(intent)
                                    requireActivity().finish()
                                }
                        }
                    } else {
                        Toast.makeText(context, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        val GoToRegister = view.findViewById<TextView>(R.id.GoToRegister)
        GoToRegister.setOnClickListener {
            (activity as AuthActivity).switchToRegister()
        }

        // Request location permission if not granted
        requestLocationPermissionIfNeeded()

        return view
    }
    
    private fun requestLocationPermissionIfNeeded() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }
    
    private fun updateUserLocation(userId: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val locationData = LocationHelper.getCurrentLocation(requireContext())
            if (locationData != null) {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                val updates = hashMapOf<String, Any>(
                    "latitude" to locationData.latitude,
                    "longitude" to locationData.longitude,
                    "address" to locationData.address
                )
                db.collection("users").document(userId).update(updates)
            }
        }
    }
}
