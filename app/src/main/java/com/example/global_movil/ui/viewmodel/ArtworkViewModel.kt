package com.example.global_movil.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.global_movil.data.model.Artwork
import com.example.global_movil.data.repository.ArtworkRepository
import kotlinx.coroutines.launch

class ArtworkViewModel(private val repository: ArtworkRepository) : ViewModel() {

    val allArtworks: LiveData<List<Artwork>> = repository.allArtworks

    fun getArtworkById(id: Int): LiveData<Artwork> {
        return repository.getArtworkById(id)
    }

    fun insert(artwork: Artwork) = viewModelScope.launch {
        repository.insert(artwork)
    }

    fun update(artwork: Artwork) = viewModelScope.launch {
        repository.update(artwork)
    }

    fun delete(artwork: Artwork) = viewModelScope.launch {
        repository.delete(artwork)
    }
}

class ArtworkViewModelFactory(private val repository: ArtworkRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArtworkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ArtworkViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
