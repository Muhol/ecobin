package com.mohol.ecobin.admin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.model.User

class AdminUsersAdapter(
    private var users: List<User>,
    private val onUserClick: (User) -> Unit = {}
) : RecyclerView.Adapter<AdminUsersAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userName: TextView = itemView.findViewById(R.id.userNameText)
        val userEmail: TextView = itemView.findViewById(R.id.userEmailText)
        val userRole: TextView = itemView.findViewById(R.id.userRoleBadge)
        val userPhone: TextView = itemView.findViewById(R.id.userPhoneText)
        val userImage: android.widget.ImageView = itemView.findViewById(R.id.userImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.userName.text = user.name.ifEmpty { "Unknown User" }
        holder.userEmail.text = user.email
        holder.userPhone.text = user.phoneNumber.ifEmpty { "No Phone" }

        holder.userRole.text = user.role.replaceFirstChar { it.uppercase() }
        
        // Dynamic styling for role badge
        if (user.role.equals("admin", ignoreCase = true)) {
            holder.userRole.setBackgroundResource(R.drawable.badge_bg_admin) // Assuming an admin specific bg, or reuse
        } else {
             holder.userRole.setBackgroundResource(R.drawable.badge_bg)
        }

        com.bumptech.glide.Glide.with(holder.itemView.context)
            .load(user.image.ifEmpty { R.drawable.profile })
            .placeholder(R.drawable.profile)
            .error(R.drawable.profile)
            .circleCrop()
            .into(holder.userImage)
        
        holder.itemView.setOnClickListener {
            onUserClick(user)
        }
    }

    override fun getItemCount(): Int = users.size

    fun updateData(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
