package com.example.bioflocapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.firebase.database.*

class GraphActivity : AppCompatActivity() {

    private lateinit var chart: LineChart
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_graph)

        chart = findViewById(R.id.lineChart)
        setupChart()

        database = FirebaseDatabase.getInstance().reference.child("biofloc/data")
        loadGraphData()
    }

    private fun setupChart() {
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.setPinchZoom(true)
        chart.setBackgroundColor(Color.WHITE)
    }

    private fun loadGraphData() {
        database.limitToLast(20).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val entries = ArrayList<Entry>()
                var index = 0f

                for (data in snapshot.children) {
                    val value = data.getValue(BioflocData::class.java)
                    if (value != null) {
                        entries.add(Entry(index, value.ph))
                        index++
                    }
                }

                if (entries.isNotEmpty()) {
                    val dataSet = LineDataSet(entries, "pH Levels")
                    dataSet.color = Color.BLUE
                    dataSet.setCircleColor(Color.BLUE)
                    dataSet.lineWidth = 2f
                    dataSet.circleRadius = 4f
                    dataSet.setDrawValues(false)

                    val lineData = LineData(dataSet)
                    chart.data = lineData
                    chart.invalidate() // Refresh chart
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun finishActivity(view: View) {
        finish()
    }
}
