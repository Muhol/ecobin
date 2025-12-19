package com.mohol.ecobin.admin.ui.StartFragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mohol.ecobin.admin.R
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UsersFragment : Fragment() {

    private lateinit var usersRecyclerView: androidx.recyclerview.widget.RecyclerView
    private lateinit var loadingProgressBar: android.widget.ProgressBar
    private lateinit var emptyStateText: android.widget.TextView
    private lateinit var adapter: com.mohol.ecobin.admin.adapters.AdminUsersAdapter
    private val repository = com.mohol.ecobin.admin.repository.AdminUsersRepositoryImpl()
    private var currentUserRole: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_users, container, false)
        
        val blurViewTop = view.findViewById<BlurView>(R.id.blurViewTop)
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = decorView.background

        blurViewTop.setupWith(rootView)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(20f)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.titleBar)) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        // Initialize Views
        usersRecyclerView = view.findViewById(R.id.usersRecyclerView)
        loadingProgressBar = view.findViewById(R.id.loadingProgressBar)
        emptyStateText = view.findViewById(R.id.emptyStateText)

        // Get current user role
        getCurrentUserRole()

        // Setup Adapter with click listener
        adapter = com.mohol.ecobin.admin.adapters.AdminUsersAdapter(emptyList()) { user ->
            showUpdateRoleDialog(user)
        }
        usersRecyclerView.adapter = adapter

        loadUsers()

        return view
    }

    private fun getCurrentUserRole() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        lifecycleScope.launch {
            try {
                val userDoc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(currentUserId)
                    .get()
                    .await()
                currentUserRole = userDoc.getString("role") ?: "user"
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showUpdateRoleDialog(user: com.mohol.ecobin.admin.model.User) {
        if (currentUserRole != "superadmin") {
            Toast.makeText(requireContext(), "Only super admins can update roles", Toast.LENGTH_SHORT).show()
            return
        }

        val bottomSheet = com.mohol.ecobin.admin.ui.UpdateRoleBottomSheet(
            user = user,
            currentUserRole = currentUserRole,
            onRoleUpdated = { newRole ->
                updateUserRole(user.userId, newRole)
            }
        )
        bottomSheet.show(parentFragmentManager, "UpdateRoleBottomSheet")
    }

    private fun updateUserRole(userId: String, newRole: String) {
        lifecycleScope.launch {
            val success = repository.updateUserRole(userId, newRole)
            if (success) {
                Toast.makeText(requireContext(), "Role updated successfully", Toast.LENGTH_SHORT).show()
                loadUsers() // Reload to show updated role
            } else {
                Toast.makeText(requireContext(), "Failed to update role", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadUsers() {
        loadingProgressBar.visibility = View.VISIBLE
        usersRecyclerView.visibility = View.GONE
        emptyStateText.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val users = repository.getUsers()
                adapter.updateData(users)

                if (users.isEmpty()) {
                    emptyStateText.visibility = View.VISIBLE
                    usersRecyclerView.visibility = View.GONE
                } else {
                    emptyStateText.visibility = View.GONE
                    usersRecyclerView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Show error state if needed
            } finally {
                loadingProgressBar.visibility = View.GONE
            }
        }
    }
}
