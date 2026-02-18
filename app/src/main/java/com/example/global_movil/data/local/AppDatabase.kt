package com.example.global_movil.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.global_movil.data.model.Artwork
import com.example.global_movil.data.model.Material

@Database(entities = [Artwork::class, Material::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun artworkDao(): ArtworkDao
    abstract fun materialDao(): MaterialDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "art_catalog_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
