package com.example.bioflocapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class HistoryFragment : Fragment(R.layout.fragment_history) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        
        // Updated path and query according to requirement
        val database = FirebaseDatabase.getInstance().getReference("biofloc/data")

        database.limitToLast(50).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<BioflocData>()
                for (child in snapshot.children) {
                    val data = child.getValue(BioflocData::class.java)
                    data?.let { list.add(it) }
                }
                list.reverse() // Newest first
                
                if (isAdded) {
                    val adapter = HistoryAdapter(list)
                    recyclerView.adapter = adapter
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}