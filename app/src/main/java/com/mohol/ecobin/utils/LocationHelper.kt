package com.mohol.ecobin.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

object LocationHelper {
    
    suspend fun getCurrentLocation(context: Context): LocationData? {
        if (!hasLocationPermission(context)) {
            return null
        }
        
        val fusedLocationClient: FusedLocationProviderClient = 
            LocationServices.getFusedLocationProviderClient(context)
        
        return try {
            val cancellationTokenSource = CancellationTokenSource()
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await()
            
            location?.let {
                LocationData(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    address = getAddressFromLocation(context, it)
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun hasLocationPermission(context: Context): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun getAddressFromLocation(context: Context, location: Location): String {
        return try {
            val geocoder = android.location.Geocoder(context)
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                buildString {
                    if (address.featureName != null) append(address.featureName).append(", ")
                    if (address.locality != null) append(address.locality).append(", ")
                    if (address.adminArea != null) append(address.adminArea)
                }.trim().trimEnd(',')
            } else {
                "${location.latitude}, ${location.longitude}"
            }
        } catch (e: Exception) {
            "${location.latitude}, ${location.longitude}"
        }
    }
}

data class LocationData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = ""
)
