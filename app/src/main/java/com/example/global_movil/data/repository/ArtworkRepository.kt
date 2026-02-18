package com.example.global_movil.data.repository

import androidx.lifecycle.LiveData
import com.example.global_movil.data.local.ArtworkDao
import com.example.global_movil.data.model.Artwork

class ArtworkRepository(private val artworkDao: ArtworkDao) {

    val allArtworks: LiveData<List<Artwork>> = artworkDao.getAllArtworks()

    fun getArtworkById(id: Int): LiveData<Artwork> {
        return artworkDao.getArtworkById(id)
    }

    suspend fun insert(artwork: Artwork) {
        artworkDao.insertArtwork(artwork)
    }

    suspend fun update(artwork: Artwork) {
        artworkDao.updateArtwork(artwork)
    }

    suspend fun delete(artwork: Artwork) {
        artworkDao.deleteArtwork(artwork)
    }
}
