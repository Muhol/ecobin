package com.mohol.ecobin.MainFragments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.auth.FirebaseAuth
import com.mohol.ecobin.R
import com.mohol.ecobin.admin.model.PickupRequest
import com.mohol.ecobin.data.repository.PickupRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class RequestPickupBottomSheet : BottomSheetDialogFragment() {

    private var selectedDate: String = ""
    private var selectedTime: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.requestpickup_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dateEditText = view.findViewById<EditText>(R.id.editTextDate)
        val timeTextView = view.findViewById<TextView>(R.id.textViewTime)
        val locationTextView = view.findViewById<TextView>(R.id.textViewLocation)
        val requestBtn = view.findViewById<Button>(R.id.RequestPickupBtn)

        dateEditText.setOnClickListener {
            showDatePicker(dateEditText)
        }

        view.findViewById<View>(R.id.timeLayout)?.setOnClickListener {
            showTimePicker(timeTextView)
        }

        view.findViewById<View>(R.id.locationLayout)?.setOnClickListener {
            showLocationPicker(locationTextView)
        }

        requestBtn.setOnClickListener {
            submitRequest(selectedLocation)
        }
    }

    private var selectedLocation: String = ""

    private fun showLocationPicker(textView: TextView) {
        val locations = arrayOf("Area A", "Area B", "Area C", "Other")
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Location")
            .setItems(locations) { _, which ->
                selectedLocation = locations[which]
                textView.text = selectedLocation
            }
            .show()
    }

    private fun showDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(requireContext(), { _, y, m, d ->
            selectedDate = "$d/${m + 1}/$y"
            editText.setText(selectedDate)
        }, year, month, day)
        datePickerDialog.show()
    }

    private fun showTimePicker(textView: TextView?) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(requireContext(), { _, h, min ->
            selectedTime = String.format("%02d:%02d", h, min)
            textView?.text = selectedTime
        }, hour, minute, true)
        timePickerDialog.show()
    }

    private fun submitRequest(location: String) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(requireContext(), "Please login first.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(requireContext(), "Please select date and time.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = PickupRequest(
            userId = user.uid,
            requestType = "Pickup Request",
            location = location,
            scheduledDate = selectedDate,
            scheduledTime = selectedTime,
            status = "pending"
        )

        CoroutineScope(Dispatchers.IO).launch {
            val success = PickupRepository().submitRequest(request)
            withContext(Dispatchers.Main) {
                if (success) {
                    Toast.makeText(requireContext(), "Pickup Request Sent!", Toast.LENGTH_SHORT).show()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed to send request.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
