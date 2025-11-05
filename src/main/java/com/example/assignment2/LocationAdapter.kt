package com.example.assignment2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LocationAdapter(
    private var locations: List<MyLocation>,
    private val onClick: (MyLocation) -> Unit
): RecyclerView.Adapter<LocationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val address: TextView = view.findViewById(R.id.addressText)
        val coords: TextView = view.findViewById(R.id.coordsText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_location, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = locations.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val loc = locations[position]
        holder.address.text = loc.address
        holder.coords.text = "(${loc.latitude}, ${loc.longitude})"
        holder.itemView.setOnClickListener { onClick(loc) }
    }

    fun updateList(newList: List<MyLocation>) {
        locations = newList
        notifyDataSetChanged()
    }
}
