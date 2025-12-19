package com.mohol.ecobin.admin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.model.PickupRequest

class RecentActivityAdapter(private var requests: List<PickupRequest>) : 
    RecyclerView.Adapter<RecentActivityAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.activityTitle)
        val subtitle: TextView = view.findViewById(R.id.activitySubtitle)
        val time: TextView = view.findViewById(R.id.activityTime)
        val icon: ImageView = view.findViewById(R.id.activityIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_activity_placeholder, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requests[position]
        holder.title.text = "New ${request.requestType} Request"
        holder.subtitle.text = "Location: ${request.location}"
        // formatting timestamp would be better, but sticking to simple string for now
        holder.time.text = "Status: ${request.status}"
        
        // Simple icon logic
        if (request.status.equals("pending", ignoreCase = true)) {
             holder.icon.setBackgroundResource(R.drawable.circle_bg_gray) // Or green if we had it
        }
    }

    override fun getItemCount() = requests.size

    fun updateData(newRequests: List<PickupRequest>) {
        requests = newRequests
        notifyDataSetChanged()
    }
}
