package com.mohol.ecobin.admin.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.model.User

class UpdateRoleBottomSheet(
    private val user: User,
    private val currentUserRole: String,
    private val onRoleUpdated: (String) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_update_role, container, false)

        // Check if current user is super admin
        if (currentUserRole != "superadmin") {
            Toast.makeText(requireContext(), "Only super admins can update roles", Toast.LENGTH_SHORT).show()
            dismiss()
            return view
        }

        // User Info
        view.findViewById<TextView>(R.id.userNameText).text = user.name.ifEmpty { "Unknown User" }
        view.findViewById<TextView>(R.id.userEmailText).text = user.email
        view.findViewById<TextView>(R.id.currentRoleText).text = "Current Role: ${user.role.uppercase()}"

        // Role Selection
        val roleGroup = view.findViewById<RadioGroup>(R.id.roleRadioGroup)
        val radioUser = view.findViewById<RadioButton>(R.id.radioUser)
        val radioAdmin = view.findViewById<RadioButton>(R.id.radioAdmin)

        // Pre-select current role
        when (user.role.lowercase()) {
            "user" -> radioUser.isChecked = true
            "admin" -> radioAdmin.isChecked = true
            "superadmin" -> {
                // Super admin cannot be changed
                Toast.makeText(requireContext(), "Cannot modify super admin role", Toast.LENGTH_SHORT).show()
                dismiss()
                return view
            }
        }

        // Update Button
        view.findViewById<Button>(R.id.updateRoleButton).setOnClickListener {
            val selectedRole = when (roleGroup.checkedRadioButtonId) {
                R.id.radioUser -> "user"
                R.id.radioAdmin -> "admin"
                else -> user.role
            }

            if (selectedRole != user.role) {
                onRoleUpdated(selectedRole)
            }
            dismiss()
        }

        // Cancel Button
        view.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dismiss()
        }

        return view
    }
}
