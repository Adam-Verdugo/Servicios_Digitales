package com.example.dsy1105_005d.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.dsy1105_005d.data.local.entity.ComentarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComentarioDao {
    @Query("SELECT * FROM comentarios WHERE solicitudId = :solicitudId ORDER BY fecha ASC")
    fun getComentariosBySolicitud(solicitudId: Long): Flow<List<ComentarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComentario(comentario: ComentarioEntity): Long
}
