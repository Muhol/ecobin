package com.mohol.ecobin.admin.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.model.PickupRequest
import java.text.SimpleDateFormat
import java.util.Locale

class AdminPickupAdapter(
    private var pickups: List<PickupRequest>,
    private val onActionClick: (PickupRequest) -> Unit
) : RecyclerView.Adapter<AdminPickupAdapter.PickupViewHolder>() {

    inner class PickupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val pickupType: TextView = itemView.findViewById(R.id.pickupTypeText)
        val pickupLocation: TextView = itemView.findViewById(R.id.pickupLocationText)
        val pickupStatus: TextView = itemView.findViewById(R.id.pickupStatusBadge)
        val pickupDate: TextView = itemView.findViewById(R.id.pickupDateText)
        val actionAccept: TextView = itemView.findViewById(R.id.actionAccept)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PickupViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_pickup, parent, false)
        return PickupViewHolder(view)
    }

    override fun onBindViewHolder(holder: PickupViewHolder, position: Int) {
        val pickup = pickups[position]
        holder.pickupType.text = pickup.requestType.ifEmpty { "General Pickup" }
        holder.pickupLocation.text = pickup.location
        
        val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
        holder.pickupDate.text = dateFormat.format(pickup.timestamp.toDate())
        
        holder.pickupStatus.text = pickup.status.uppercase()
        
        // Status logic
        if (pickup.status.equals("completed", ignoreCase = true) || pickup.status.equals("accepted", ignoreCase = true)) {
             holder.pickupStatus.setBackgroundResource(R.drawable.badge_bg_admin)
             holder.actionAccept.visibility = View.GONE // Hide action if already done
        } else {
             holder.pickupStatus.setBackgroundResource(R.drawable.badge_bg)
             holder.actionAccept.visibility = View.VISIBLE
        }

        holder.actionAccept.setOnClickListener { onActionClick(pickup) }
    }

    override fun getItemCount(): Int = pickups.size

    fun updateData(newPickups: List<PickupRequest>) {
        pickups = newPickups
        notifyDataSetChanged()
    }
}
