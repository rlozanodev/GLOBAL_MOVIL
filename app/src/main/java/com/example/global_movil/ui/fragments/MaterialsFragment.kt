package com.example.global_movil.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.global_movil.data.local.AppDatabase
import com.example.global_movil.data.model.Material
import com.example.global_movil.data.repository.MaterialRepository
import com.example.global_movil.databinding.FragmentMaterialsBinding
import com.example.global_movil.ui.adapter.MaterialAdapter
import com.example.global_movil.ui.viewmodel.MaterialViewModel
import com.example.global_movil.ui.viewmodel.MaterialViewModelFactory

class MaterialsFragment : Fragment() {

    private var _binding: FragmentMaterialsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MaterialViewModel by viewModels {
        val repository = MaterialRepository(AppDatabase.getDatabase(requireContext()).materialDao())
        MaterialViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMaterialsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = MaterialAdapter(
            onItemClicked = { material ->
                navigateToEditScreen(material)
            },
            onItemLongClicked = { material ->
                showDeleteConfirmationDialog(material)
            }
        )

        binding.rvMaterials.adapter = adapter

        viewModel.allMaterials.observe(viewLifecycleOwner) { materials ->
            materials?.let { adapter.submitList(it) }
        }

        binding.fabAddMaterial.setOnClickListener {
            val action = HomeFragmentDirections.actionHomeFragmentToAddEditMaterialFragment("Añadir Material")
            findNavController().navigate(action)
        }
    }

    private fun navigateToEditScreen(material: Material) {
        val action = HomeFragmentDirections.actionHomeFragmentToAddEditMaterialFragment("Editar Material", material.id)
        findNavController().navigate(action)
    }

    private fun showDeleteConfirmationDialog(material: Material) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Material")
            .setMessage("¿Estás seguro de que quieres eliminar '${material.name}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.delete(material)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
