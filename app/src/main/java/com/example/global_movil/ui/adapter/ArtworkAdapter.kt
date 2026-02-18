package com.example.global_movil.ui.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.global_movil.data.model.Artwork
import com.example.global_movil.databinding.ItemArtworkBinding

class ArtworkAdapter(
    private val onItemClicked: (Artwork) -> Unit,
    private val onItemLongClicked: (Artwork) -> Unit,
    private val onStatusClicked: (Artwork, View) -> Unit
) : ListAdapter<Artwork, ArtworkAdapter.ArtworkViewHolder>(ArtworkDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtworkViewHolder {
        val binding = ItemArtworkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArtworkViewHolder(binding, onStatusClicked)
    }

    override fun onBindViewHolder(holder: ArtworkViewHolder, position: Int) {
        val currentArtwork = getItem(position)
        holder.itemView.setOnClickListener {
            onItemClicked(currentArtwork)
        }
        holder.itemView.setOnLongClickListener {
            onItemLongClicked(currentArtwork)
            true // Consume the long click
        }
        holder.bind(currentArtwork)
    }

    class ArtworkViewHolder(
        private val binding: ItemArtworkBinding,
        private val onStatusClicked: (Artwork, View) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(artwork: Artwork) {
            binding.tvArtworkTitle.text = artwork.title
            binding.tvArtworkTechnique.text = artwork.technique
            binding.tvArtworkStatus.text = artwork.status

            if (artwork.photoUri.isNotBlank()) {
                binding.ivArtworkPhoto.setImageURI(Uri.parse(artwork.photoUri))
            }
            
            binding.tvArtworkStatus.setOnClickListener {
                onStatusClicked(artwork, it)
            }
        }
    }

    class ArtworkDiffCallback : DiffUtil.ItemCallback<Artwork>() {
        override fun areItemsTheSame(oldItem: Artwork, newItem: Artwork): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Artwork, newItem: Artwork): Boolean {
            return oldItem == newItem
        }
    }
}
