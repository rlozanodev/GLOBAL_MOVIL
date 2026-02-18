package com.example.global_movil.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.global_movil.data.model.Artwork

@Dao
interface ArtworkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtwork(artwork: Artwork)

    @Update
    suspend fun updateArtwork(artwork: Artwork)

    @Delete
    suspend fun deleteArtwork(artwork: Artwork)

    @Query("SELECT * FROM artworks ORDER BY id DESC")
    fun getAllArtworks(): LiveData<List<Artwork>>

    @Query("SELECT * FROM artworks WHERE id = :artworkId")
    fun getArtworkById(artworkId: Int): LiveData<Artwork>
}
