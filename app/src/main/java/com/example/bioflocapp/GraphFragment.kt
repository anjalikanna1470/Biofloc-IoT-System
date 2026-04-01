package com.example.bioflocapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.firebase.database.*

class GraphFragment : Fragment(R.layout.fragment_graph) {

    private lateinit var database: DatabaseReference
    private lateinit var chart: LineChart
    private var currentSensor = "ph"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        chart = view.findViewById(R.id.chart)
        database = FirebaseDatabase.getInstance().reference.child("biofloc/data")

        setupButtons(view)
        fetchGraphData()
    }

    private fun setupButtons(view: View) {
        view.findViewById<Button>(R.id.btnPh).setOnClickListener { updateChart("ph", "pH Level Trend") }
        view.findViewById<Button>(R.id.btnAmmonia).setOnClickListener { updateChart("ammonia", "Ammonia Level Trend") }
        view.findViewById<Button>(R.id.btnTds).setOnClickListener { updateChart("tds", "TDS Level Trend") }
        view.findViewById<Button>(R.id.btnWaterTemp).setOnClickListener { updateChart("waterTemp", "Water Temp Trend") }
        view.findViewById<Button>(R.id.btnTurbidity).setOnClickListener { updateChart("turbidity", "Turbidity Trend") }
        view.findViewById<Button>(R.id.btnCo).setOnClickListener { updateChart("co", "CO Trend") }
        view.findViewById<Button>(R.id.btnHumidity).setOnClickListener { updateChart("humidity", "Humidity Trend") }
        view.findViewById<Button>(R.id.btnExtTemp).setOnClickListener { updateChart("externalTemp", "Ext Temp Trend") }
    }

    private fun updateChart(sensor: String, label: String) {
        currentSensor = sensor
        fetchGraphData(label)
    }

    private fun fetchGraphData(label: String = "pH Level Trend") {
        database.limitToLast(20).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val entries = ArrayList<Entry>()
                var x = 0f
                for (child in snapshot.children) {
                    val data = child.getValue(BioflocData::class.java)
                    data?.let {
                        val value = when (currentSensor) {
                            "ph" -> it.ph
                            "ammonia" -> it.ammonia
                            "tds" -> it.tds
                            "waterTemp" -> it.waterTemp
                            "turbidity" -> it.turbidity
                            "co" -> it.co
                            "humidity" -> it.humidity
                            "externalTemp" -> it.externalTemp
                            else -> 0f
                        }
                        entries.add(Entry(x++, value))
                    }
                }

                if (entries.isNotEmpty()) {
                    val dataSet = LineDataSet(entries, label)
                    dataSet.setDrawFilled(true)
                    dataSet.color = Color.BLUE
                    dataSet.setCircleColor(Color.BLUE)
                    dataSet.lineWidth = 2f
                    chart.data = LineData(dataSet)
                    chart.animateY(500)
                    chart.invalidate()
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}