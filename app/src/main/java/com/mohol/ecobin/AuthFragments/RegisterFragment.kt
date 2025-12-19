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

class RegisterFragment : Fragment() {
    
    private val LOCATION_PERMISSION_REQUEST_CODE = 1002
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_register, container, false)

        val register = view.findViewById<Button>(R.id.authButton)
        val phoneEt = view.findViewById<EditText>(R.id.registerPhone)
        val emailEt = view.findViewById<EditText>(R.id.registerEmail)
        val passwordEt = view.findViewById<EditText>(R.id.registerPassword)
        val confirmPasswordEt = view.findViewById<EditText>(R.id.registerConfirmPassword)

        register.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val phone = phoneEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()
            val confirmPassword = confirmPasswordEt.text.toString().trim()

            if (email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                 Toast.makeText(context, "Please enter all fields", Toast.LENGTH_SHORT).show()
                 return@setOnClickListener
            }
            if (password != confirmPassword) {
                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = task.result?.user
                        if (user != null) {
                            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            
                            // Check if any users exist to assign superadmin
                            db.collection("users").get().addOnSuccessListener { snapshot ->
                                val role = if (snapshot.isEmpty) "superadmin" else "user"
                                
                                // Capture location and create user
                                lifecycleScope.launch(Dispatchers.IO) {
                                    val locationData = LocationHelper.getCurrentLocation(requireContext())
                                    
                                    val newUser = com.mohol.ecobin.admin.model.User(
                                        userId = user.uid,
                                        name = "", // Name field not in UI yet, using empty
                                        email = email,
                                        phoneNumber = phone,
                                        role = role,
                                        latitude = locationData?.latitude ?: 0.0,
                                        longitude = locationData?.longitude ?: 0.0,
                                        address = locationData?.address ?: ""
                                    )
                                    
                                    withContext(Dispatchers.Main) {
                                        db.collection("users").document(user.uid).set(newUser)
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Registered as $role", Toast.LENGTH_SHORT).show()
                                                if (role == "admin" || role == "superadmin") {
                                                    val intent = Intent(requireContext(), com.mohol.ecobin.admin.ui.AdminDashboardActivity::class.java)
                                                    startActivity(intent)
                                                } else {
                                                    val intent = Intent(requireContext(), MainActivity::class.java)
                                                    startActivity(intent)
                                                }
                                                requireActivity().finish()
                                            }
                                            .addOnFailureListener {
                                                Toast.makeText(context, "Failed to save user data", Toast.LENGTH_SHORT).show()
                                            }
                                    }
                                }
                            }
                        }
                    } else {
                        Toast.makeText(context, "Registration failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        val GoToLogin = view.findViewById<TextView>(R.id.GoToLogin)
        GoToLogin.setOnClickListener {
            (activity as AuthActivity).switchToLogin()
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
}
