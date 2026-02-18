package com.example.global_movil.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.global_movil.data.model.Material
import com.example.global_movil.data.repository.MaterialRepository
import kotlinx.coroutines.launch

class MaterialViewModel(private val repository: MaterialRepository) : ViewModel() {

    val allMaterials: LiveData<List<Material>> = repository.allMaterials

    fun insert(material: Material) = viewModelScope.launch {
        repository.insert(material)
    }

    fun update(material: Material) = viewModelScope.launch {
        repository.update(material)
    }

    fun delete(material: Material) = viewModelScope.launch {
        repository.delete(material)
    }
}

class MaterialViewModelFactory(private val repository: MaterialRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MaterialViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MaterialViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
