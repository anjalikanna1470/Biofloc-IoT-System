package com.example.bioflocapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private lateinit var database: DatabaseReference

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val phText = view.findViewById<TextView>(R.id.phValue)
        val ammoniaText = view.findViewById<TextView>(R.id.ammoniaValue)
        val tdsText = view.findViewById<TextView>(R.id.tdsValue)
        val tempText = view.findViewById<TextView>(R.id.tempValue)
        val turbidityText = view.findViewById<TextView>(R.id.turbidityValue)
        val coText = view.findViewById<TextView>(R.id.coValue)
        val humidityText = view.findViewById<TextView>(R.id.humidityValue)
        val extTempText = view.findViewById<TextView>(R.id.extTempValue)
        
        val statusText = view.findViewById<TextView>(R.id.statusText)
        val statusBg = view.findViewById<LinearLayout>(R.id.statusBg)
        val timeText = view.findViewById<TextView>(R.id.timeText)
        val btnRefresh = view.findViewById<Button>(R.id.btnRefresh)

        btnRefresh.setOnClickListener {
            // Force refresh logic here
        }

        database = FirebaseDatabase.getInstance().getReference("biofloc/latest")

        // Listen for the most recent entry
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data = snapshot.getValue(BioflocData::class.java)
                data?.let {
                    phText.text = it.ph.toString()
                    ammoniaText.text = "${it.ammonia} mg/L"
                    tdsText.text = "${it.tds} ppm"
                    tempText.text = "${it.waterTemp}°C"
                    turbidityText.text = "${it.turbidity} NTU"
                    coText.text = "${it.co} ppm"
                    humidityText.text = "${it.humidity}%"
                    extTempText.text = "${it.externalTemp}°C"

                    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                    timeText.text = "Last updated: ${sdf.format(Date(it.timestamp))}"

                    // Logic for Critical Risk
                    if (it.ammonia > 1.0 || it.ph < 6.5 || it.ph > 8.5) {
                        statusText.text = "CRITICAL RISK"
                        statusText.setTextColor(Color.WHITE)
                        statusBg.setBackgroundColor(Color.parseColor("#D32F2F"))
                    } else {
                        statusText.text = "SYSTEM SAFE"
                        statusText.setTextColor(Color.parseColor("#2E7D32"))
                        statusBg.setBackgroundColor(Color.parseColor("#E8F5E9"))
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}