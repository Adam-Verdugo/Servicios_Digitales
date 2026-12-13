package com.example.dsy1105_005d.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudDao {
    @Query("SELECT * FROM solicitudes ORDER BY fechaCreacion DESC")
    fun getAllSolicitudes(): Flow<List<SolicitudEntity>>

    @Query("SELECT * FROM solicitudes WHERE id = :id")
    suspend fun getSolicitudById(id: Long): SolicitudEntity?

    @Query("SELECT * FROM solicitudes WHERE codigoSeguimiento = :codigo")
    suspend fun getSolicitudByCodigo(codigo: String): SolicitudEntity?

    @Query("SELECT * FROM solicitudes WHERE clienteId = :clienteId ORDER BY fechaCreacion DESC")
    fun getSolicitudesByCliente(clienteId: String): Flow<List<SolicitudEntity>>

    @Query("SELECT * FROM solicitudes WHERE tecnicoAsignadoId = :tecnicoId ORDER BY fechaCreacion DESC")
    fun getSolicitudesByTecnico(tecnicoId: String): Flow<List<SolicitudEntity>>

    @Query("SELECT * FROM solicitudes WHERE estado = :estado ORDER BY fechaCreacion DESC")
    fun getSolicitudesByEstado(estado: String): Flow<List<SolicitudEntity>>

    @Query("SELECT COUNT(*) FROM solicitudes")
    suspend fun getSolicitudesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSolicitud(solicitud: SolicitudEntity): Long

    @Update
    suspend fun updateSolicitud(solicitud: SolicitudEntity)

    @Query("DELETE FROM solicitudes WHERE id = :id")
    suspend fun deleteSolicitud(id: Long)
}
