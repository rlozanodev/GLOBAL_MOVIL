package com.example.global_movil.ui.fragments

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.global_movil.R
import com.example.global_movil.data.local.AppDatabase
import com.example.global_movil.data.model.Material
import com.example.global_movil.data.repository.MaterialRepository
import com.example.global_movil.databinding.FragmentAddEditMaterialBinding
import com.example.global_movil.ui.viewmodel.MaterialViewModel
import com.example.global_movil.ui.viewmodel.MaterialViewModelFactory

class AddEditMaterialFragment : Fragment() {

    private var _binding: FragmentAddEditMaterialBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MaterialViewModel by viewModels {
        val repository = MaterialRepository(AppDatabase.getDatabase(requireContext()).materialDao())
        MaterialViewModelFactory(repository)
    }

    private val args: AddEditMaterialFragmentArgs by navArgs()
    private var currentMaterial: Material? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditMaterialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadMaterialData()

        binding.btnSaveMaterial.setOnClickListener {
            saveMaterial()
        }
    }

    private fun loadMaterialData() {
        if (args.materialId != -1) {
            viewModel.allMaterials.observe(viewLifecycleOwner) { materials ->
                currentMaterial = materials.find { it.id == args.materialId }
                currentMaterial?.let { populateForm(it) }
            }
        }
    }

    private fun populateForm(material: Material) {
        binding.etMaterialName.setText(material.name)
        binding.etMaterialQuantity.setText(material.quantity.toString())
        when (material.type) {
            "Pintura" -> binding.rbTypePaint.isChecked = true
            "Lienzo" -> binding.rbTypeCanvas.isChecked = true
            "Pincel" -> binding.rbTypeBrush.isChecked = true
            else -> binding.rbTypeOther.isChecked = true
        }
    }

    private fun saveMaterial() {
        val name = binding.etMaterialName.text.toString().trim()
        val quantityString = binding.etMaterialQuantity.text.toString().trim()

        if (name.isEmpty() || quantityString.isEmpty()) {
            showCustomToast("Nombre y cantidad son obligatorios")
            return
        }

        val selectedRadioButtonId = binding.rgMaterialType.checkedRadioButtonId
        if (selectedRadioButtonId == -1) {
            showCustomToast("Selecciona un tipo de material")
            return
        }
        val type = view?.findViewById<RadioButton>(selectedRadioButtonId)?.text.toString()

        val materialToSave = currentMaterial?.copy(
            name = name,
            type = type,
            quantity = quantityString.toInt()
        ) ?: Material(
            name = name,
            type = type,
            quantity = quantityString.toInt()
        )

        if (currentMaterial == null) {
            viewModel.insert(materialToSave)
            showCustomToast("Material guardado")
        } else {
            viewModel.update(materialToSave)
            showCustomToast("Material actualizado")
        }

        findNavController().popBackStack()
    }
    
    private fun showCustomToast(message: String) {
        val inflater = LayoutInflater.from(requireContext())
        val layout = inflater.inflate(R.layout.custom_toast_layout, view?.findViewById(R.id.custom_toast_container))

        val textView = layout.findViewById<TextView>(R.id.tvToastMessage)
        textView.text = message

        with(Toast(requireContext())) {
            setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, 200)
            duration = Toast.LENGTH_SHORT
            view = layout
            show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
