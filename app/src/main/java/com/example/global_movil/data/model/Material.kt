package com.example.global_movil.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa un material o suministro de arte en la base de datos.
 *
 * @param id El identificador único del material, generado automáticamente.
 * @param name El nombre del material (ej. "Pincel plano #6", "Lienzo 50x70cm").
 * @param type El tipo de material (ej. "Pincel", "Lienzo", "Pintura"). Se podría usar en un Spinner.
 * @param quantity La cantidad disponible de este material.
 */
@Entity(tableName = "materials")
data class Material(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String,
    val quantity: Int
)
