package com.example.global_movil.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.global_movil.R
import com.example.global_movil.data.local.AppDatabase
import com.example.global_movil.data.model.Artwork
import com.example.global_movil.data.repository.ArtworkRepository
import com.example.global_movil.databinding.FragmentArtworksBinding
import com.example.global_movil.ui.adapter.ArtworkAdapter
import com.example.global_movil.ui.viewmodel.ArtworkViewModel
import com.example.global_movil.ui.viewmodel.ArtworkViewModelFactory

class ArtworksFragment : Fragment() {

    private var _binding: FragmentArtworksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArtworkViewModel by viewModels {
        val repository = ArtworkRepository(AppDatabase.getDatabase(requireContext()).artworkDao())
        ArtworkViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArtworksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ArtworkAdapter(
            onItemClicked = { artwork -> navigateToEditScreen(artwork) },
            onItemLongClicked = { artwork -> showDeleteConfirmationDialog(artwork) },
            onStatusClicked = { artwork, anchorView -> showStatusPopupMenu(artwork, anchorView) }
        )
        binding.rvArtworks.adapter = adapter

        viewModel.allArtworks.observe(viewLifecycleOwner, Observer { artworks ->
            artworks?.let { adapter.submitList(it) }
        })

        binding.fabAddArtwork.setOnClickListener {
            val action = HomeFragmentDirections.actionHomeFragmentToAddEditArtworkFragment("Añadir Obra")
            findNavController().navigate(action)
        }
    }

    private fun navigateToEditScreen(artwork: Artwork) {
        val action = HomeFragmentDirections.actionHomeFragmentToAddEditArtworkFragment("Editar Obra", artwork.id)
        findNavController().navigate(action)
    }

    private fun showDeleteConfirmationDialog(artwork: Artwork) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Obra")
            .setMessage("¿Estás seguro de que quieres eliminar '${artwork.title}'? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.delete(artwork)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showStatusPopupMenu(artwork: Artwork, anchorView: View) {
        val popup = PopupMenu(requireContext(), anchorView)
        popup.menuInflater.inflate(R.menu.popup_menu_status, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            val newStatus = when (item.itemId) {
                R.id.status_in_progress -> "En progreso"
                R.id.status_finished -> "Terminada"
                R.id.status_varnished -> "Barnizada"
                else -> null
            }
            newStatus?.let {
                val updatedArtwork = artwork.copy(status = it)
                viewModel.update(updatedArtwork)
            }
            true
        }
        popup.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
