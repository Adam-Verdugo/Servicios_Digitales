package com.example.dsy1105_005d.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Categoría de servicio digital según el caso DSY1105.
 * Ej: Desarrollo Web, Mantenimiento Web, Incidente Técnico, Hosting, Soporte de Correo, Marketing Digital, Solicitud de Cambio.
 */
@Entity(tableName = "categorias")
data class CategoriaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nombre: String,
    val descripcion: String
)
