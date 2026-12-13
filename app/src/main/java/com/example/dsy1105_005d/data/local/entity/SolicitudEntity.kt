package com.example.dsy1105_005d.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Solicitud o Ticket según el caso DSY1105.
 * Representa una solicitud de cliente originada por WhatsApp o la app móvil.
 */
@Entity(tableName = "solicitudes")
data class SolicitudEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val codigoSeguimiento: String, // Ej: SOL-2023-001
    val titulo: String,
    val descripcion: String,
    val categoriaId: Long,
    val categoriaNombre: String,
    val estado: String = "Recibida", // Recibida, En revisión, Pendiente de información, Asignada, En proceso, Resuelta, Cerrada, Cancelada
    val prioridad: String = "Media", // Baja, Media, Alta
    val clienteId: String,
    val nombreCliente: String,
    val tecnicoAsignadoId: String? = null,
    val nombreTecnico: String? = null,
    val evidenciaUri: String? = null,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = System.currentTimeMillis()
)
