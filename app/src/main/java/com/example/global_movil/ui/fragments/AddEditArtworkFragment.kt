package com.example.global_movil.ui.fragments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.global_movil.R
import com.example.global_movil.data.local.AppDatabase
import com.example.global_movil.data.model.Artwork
import com.example.global_movil.data.repository.ArtworkRepository
import com.example.global_movil.databinding.FragmentAddEditArtworkBinding
import com.example.global_movil.ui.viewmodel.ArtworkViewModel
import com.example.global_movil.ui.viewmodel.ArtworkViewModelFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditArtworkFragment : Fragment() {

    private var _binding: FragmentAddEditArtworkBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArtworkViewModel by viewModels {
        val repository = ArtworkRepository(AppDatabase.getDatabase(requireContext()).artworkDao())
        ArtworkViewModelFactory(repository)
    }

    private val args: AddEditArtworkFragmentArgs by navArgs()
    private var currentArtwork: Artwork? = null
    private val calendar: Calendar = Calendar.getInstance()
    private var imageUri: Uri? = null

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            imageUri = it
            binding.ivArtworkPreview.setImageURI(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditArtworkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinner()
        loadArtworkData()
        updateDateInView()

        binding.btnSelectImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.btnCreationDate.setOnClickListener {
            showDatePickerDialog()
        }

        binding.btnCreationTime.setOnClickListener {
            showTimePickerDialog()
        }

        binding.btnSave.setOnClickListener {
            saveArtwork()
        }
    }

    private fun loadArtworkData() {
        if (args.artworkId != -1) {
            viewModel.getArtworkById(args.artworkId).observe(viewLifecycleOwner) { artwork ->
                artwork?.let {
                    currentArtwork = it
                    populateForm(it)
                }
            }
        }
    }

    private fun populateForm(artwork: Artwork) {
        binding.etTitle.setText(artwork.title)
        if (artwork.photoUri.isNotBlank()) {
            imageUri = Uri.parse(artwork.photoUri)
            binding.ivArtworkPreview.setImageURI(imageUri)
        }
        binding.switchIsVarnished.isChecked = artwork.isVarnished
        calendar.timeInMillis = artwork.creationDate
        updateDateInView()

        val techniquesAdapter = binding.spinnerTechnique.adapter as ArrayAdapter<String>
        val position = techniquesAdapter.getPosition(artwork.technique)
        binding.spinnerTechnique.setSelection(position)
    }

    private fun setupSpinner() {
        val techniques = resources.getStringArray(R.array.art_techniques)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, techniques)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTechnique.adapter = adapter
    }

    private fun saveArtwork() {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            showCustomToast("El título no puede estar vacío")
            return
        }

        val technique = binding.spinnerTechnique.selectedItem.toString()
        val creationDate = calendar.timeInMillis
        val isVarnished = binding.switchIsVarnished.isChecked
        val photoUriString = imageUri?.toString() ?: ""

        val artworkToSave = currentArtwork?.copy(
            title = title,
            technique = technique,
            creationDate = creationDate,
            isVarnished = isVarnished,
            photoUri = photoUriString
        ) ?: Artwork(
            title = title,
            technique = technique,
            status = "En progreso",
            creationDate = creationDate,
            isVarnished = isVarnished,
            photoUri = photoUriString,
            notes = ""
        )

        if (currentArtwork == null) {
            viewModel.insert(artworkToSave)
            showCustomToast("Obra guardada")
        } else {
            viewModel.update(artworkToSave)
            showCustomToast("Obra actualizada")
        }

        findNavController().popBackStack()
    }

    private fun showDatePickerDialog() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateInView()
        }

        DatePickerDialog(
            requireContext(),
            dateSetListener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePickerDialog() {
        val timeSetListener = TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            updateDateInView()
        }

        TimePickerDialog(
            requireContext(),
            timeSetListener,
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateDateInView() {
        val dateFormat = "dd/MM/yyyy"
        val timeFormat = "HH:mm"
        val sdfDate = SimpleDateFormat(dateFormat, Locale.getDefault())
        val sdfTime = SimpleDateFormat(timeFormat, Locale.getDefault())
        binding.btnCreationDate.text = sdfDate.format(calendar.time)
        binding.btnCreationTime.text = sdfTime.format(calendar.time)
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
