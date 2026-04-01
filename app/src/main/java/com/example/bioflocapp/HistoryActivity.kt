package com.example.bioflocapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class HistoryActivity : AppCompatActivity() {

    // Using private for better encapsulation
    private lateinit var listView: ListView
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        listView = findViewById(R.id.listView)

        // Initialize database reference to the specific path
        database = FirebaseDatabase.getInstance().reference.child("biofloc/data")

        fetchHistoryData()
    }

    private fun fetchHistoryData() {
        // Updated to limit to last 50 entries
        database.limitToLast(50).get().addOnSuccessListener { snapshot ->
            val list = mutableListOf<String>()

            // Loop through children and safely handle null values
            // Firebase returns items in ascending order of keys, so last 50 are at the end
            val children = snapshot.children.reversed()
            for (item in children) {
                val data = item.getValue(BioflocData::class.java)
                data?.let {
                    list.add("pH: ${it.ph}, Ammonia: ${it.ammonia}, Temp: ${it.waterTemp}°C")
                }
            }

            if (list.isEmpty()) {
                Toast.makeText(this, "No history found", Toast.LENGTH_SHORT).show()
            }

            // Use this@HistoryActivity to be explicit about context
            listView.adapter = ArrayAdapter(
                this@HistoryActivity,
                android.R.layout.simple_list_item_1,
                list
            )
        }.addOnFailureListener { exception ->
            // Added error handling (essential for Firebase)
            Toast.makeText(
                this,
                "Failed to load data: ${exception.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}