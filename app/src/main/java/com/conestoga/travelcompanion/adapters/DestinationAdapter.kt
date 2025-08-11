package com.conestoga.travelcompanion.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.conestoga.travelcompanion.R
import com.conestoga.travelcompanion.database.Destination

class DestinationAdapter(
    private var items: MutableList<Destination> = mutableListOf(),
    private val onClick: (Destination) -> Unit
) : RecyclerView.Adapter<DestinationAdapter.VH>() {

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName = itemView.findViewById<TextView>(R.id.tvDestinationName)
        val tvCountry = itemView.findViewById<TextView>(R.id.tvDestinationCountry)
        val tvDate = itemView.findViewById<TextView>(R.id.tvDateAdded)
        init {
            itemView.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) onClick(items[pos])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_destination, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvName.text = d.name
        holder.tvCountry.text = d.country
        holder.tvDate.text = d.date ?: ""
    }

    override fun getItemCount(): Int = items.size

    fun setData(newList: List<Destination>) {
        items = newList.toMutableList()
        notifyDataSetChanged()
    }

    fun removeAt(position: Int): Destination {
        val removed = items.removeAt(position)
        notifyItemRemoved(position)
        return removed
    }
}
