package com.example.global_movil.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa una obra de arte en la base de datos.
 *
 * @param id El identificador único de la obra, generado automáticamente.
 * @param title El título de la obra de arte.
 * @param technique La técnica utilizada (ej. "Óleo", "Acrílico"). Se usará en un Spinner.
 * @param status El estado actual de la obra (ej. "En progreso", "Terminada", "Barnizada"). Se usará con un Spinner o RadioGroup.
 * @param creationDate La fecha de creación/inicio de la obra, en milisegundos. Se usará con un DatePickerDialog.
 * @param isVarnished Indica si la obra está barnizada. Se usará con un CheckBox.
 * @param photoUri La URI de la foto de la obra, almacenada como String. Se usará con un ImageView y Pickers.
 * @param notes Notas adicionales sobre la obra.
 */
@Entity(tableName = "artworks")
data class Artwork(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val technique: String,
    val status: String,
    val creationDate: Long,
    val isVarnished: Boolean,
    val photoUri: String,
    val notes: String?
)
