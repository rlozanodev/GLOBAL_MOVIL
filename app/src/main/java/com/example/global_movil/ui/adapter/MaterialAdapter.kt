package com.example.global_movil.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.global_movil.data.model.Material
import com.example.global_movil.databinding.ItemMaterialBinding

class MaterialAdapter(
    private val onItemClicked: (Material) -> Unit,
    private val onItemLongClicked: (Material) -> Unit
) : ListAdapter<Material, MaterialAdapter.MaterialViewHolder>(MaterialDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaterialViewHolder {
        val binding = ItemMaterialBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MaterialViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MaterialViewHolder, position: Int) {
        val currentMaterial = getItem(position)
        holder.itemView.setOnClickListener {
            onItemClicked(currentMaterial)
        }
        holder.itemView.setOnLongClickListener {
            onItemLongClicked(currentMaterial)
            true // Consume the long click
        }
        holder.bind(currentMaterial)
    }

    class MaterialViewHolder(private val binding: ItemMaterialBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(material: Material) {
            binding.tvMaterialName.text = material.name
            binding.tvMaterialType.text = material.type
            binding.tvMaterialQuantity.text = material.quantity.toString()
        }
    }

    class MaterialDiffCallback : DiffUtil.ItemCallback<Material>() {
        override fun areItemsTheSame(oldItem: Material, newItem: Material): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Material, newItem: Material): Boolean {
            return oldItem == newItem
        }
    }
}
