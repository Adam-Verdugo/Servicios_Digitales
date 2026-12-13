package com.example.dsy1105_005d.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Comentario / Avance o Historial de cambios de una solicitud.
 */
@Entity(tableName = "comentarios")
data class ComentarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val solicitudId: Long,
    val autorNombre: String,
    val autorRol: String, // CLIENTE, COORDINADOR, TECNICO
    val mensaje: String,
    val estadoAnterior: String? = null,
    val estadoNuevo: String? = null,
    val fecha: Long = System.currentTimeMillis()
)
