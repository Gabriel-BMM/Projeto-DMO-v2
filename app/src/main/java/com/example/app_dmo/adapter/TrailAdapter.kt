package com.example.app_dmo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_dmo.R
import com.example.app_dmo.databinding.ItemTrailBinding
import com.example.app_dmo.model.Trail
import com.example.app_dmo.ui.showActivityType
import com.example.app_dmo.util.ImageHelper

// Adapter: ensina o RecyclerView a transformar cada Trail em uma linha da lista (item_trail.xml)
class TrailAdapter(
    private var trails: List<Trail>,
    private val onItemClick: (Trail) -> Unit
) : RecyclerView.Adapter<TrailAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemTrailBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTrailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val trail = trails[position]
        val context = holder.itemView.context

        holder.binding.textViewNameTrailCard.text = trail.name
        holder.binding.textViewLocationCard.text = trail.location
        holder.binding.textViewDistanceCard.text =
            context.getString(R.string.trail_distance_format, trail.distanceKm)
        holder.binding.textViewTypeCard.showActivityType(trail.activityType)
        ImageHelper.showImage(holder.binding.imageViewTrailCard, trail.imageUri)

        holder.itemView.setOnClickListener {
            onItemClick(trail)
        }
    }

    override fun getItemCount(): Int {
        return trails.size
    }

    // Troca a lista exibida e atualiza a tela
    fun updateList(newTrails: List<Trail>) {
        trails = newTrails
        notifyDataSetChanged()
    }
}
