package com.example.dsy1105_005d.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Usuario registrado en la base de datos Room para soportar registro de cuentas de clientes.
 */
@Entity(tableName = "usuarios")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val username: String,
    val password: String,
    val nombreCompleto: String,
    val role: String = "CLIENTE" // CLIENTE, COORDINADOR, TECNICO
)
