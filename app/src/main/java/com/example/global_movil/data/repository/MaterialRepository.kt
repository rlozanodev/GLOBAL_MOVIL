package com.example.global_movil.data.repository

import androidx.lifecycle.LiveData
import com.example.global_movil.data.local.MaterialDao
import com.example.global_movil.data.model.Material

class MaterialRepository(private val materialDao: MaterialDao) {

    val allMaterials: LiveData<List<Material>> = materialDao.getAllMaterials()

    suspend fun insert(material: Material) {
        materialDao.insertMaterial(material)
    }

    suspend fun update(material: Material) {
        materialDao.updateMaterial(material)
    }

    suspend fun delete(material: Material) {
        materialDao.deleteMaterial(material)
    }
}
