package com.example.bioflocapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val items: List<BioflocData>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateText: TextView = view.findViewById(R.id.historyDate)
        val dataText: TextView = view.findViewById(R.id.historyData)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val sdf = SimpleDateFormat("[dd/MM/yyyy hh:mm a]", Locale.getDefault())
        holder.dateText.text = sdf.format(Date(item.timestamp))
        
        holder.dataText.text = "pH=${String.format("%.2f", item.ph)}, " +
                "TDS=${String.format("%.2f", item.tds)}, " +
                "Ammonia=${String.format("%.2f", item.ammonia)}, " +
                "Temp=${String.format("%.2f", item.waterTemp)}"
    }

    override fun getItemCount() = items.size
}