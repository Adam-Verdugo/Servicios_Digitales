package com.example.dsy1105_005d.data.repository

import com.example.dsy1105_005d.data.local.dao.CategoriaDao
import com.example.dsy1105_005d.data.local.dao.ComentarioDao
import com.example.dsy1105_005d.data.local.dao.SolicitudDao
import com.example.dsy1105_005d.data.local.entity.CategoriaEntity
import com.example.dsy1105_005d.data.local.entity.ComentarioEntity
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import com.example.dsy1105_005d.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SolicitudRepository(
    private val solicitudDao: SolicitudDao,
    private val comentarioDao: ComentarioDao,
    private val categoriaDao: CategoriaDao
) {
    val allSolicitudes: Flow<List<SolicitudEntity>> = solicitudDao.getAllSolicitudes()
    val allCategorias: Flow<List<CategoriaEntity>> = categoriaDao.getAllCategorias()

    suspend fun getSolicitudById(id: Long): SolicitudEntity? = solicitudDao.getSolicitudById(id)

    suspend fun getSolicitudByCodigo(codigo: String): SolicitudEntity? = solicitudDao.getSolicitudByCodigo(codigo)

    fun getSolicitudesByCliente(clienteId: String): Flow<List<SolicitudEntity>> =
        solicitudDao.getSolicitudesByCliente(clienteId)

    fun getSolicitudesByTecnico(tecnicoId: String): Flow<List<SolicitudEntity>> =
        solicitudDao.getSolicitudesByTecnico(tecnicoId)

    fun getSolicitudesByEstado(estado: String): Flow<List<SolicitudEntity>> =
        solicitudDao.getSolicitudesByEstado(estado)

    fun getComentariosBySolicitud(solicitudId: Long): Flow<List<ComentarioEntity>> =
        comentarioDao.getComentariosBySolicitud(solicitudId)

    suspend fun createSolicitud(
        titulo: String,
        descripcion: String,
        categoriaId: Long,
        categoriaNombre: String,
        prioridad: String,
        clienteId: String,
        nombreCliente: String,
        evidenciaUri: String?
    ): Long {
        val randomCode = "SOL-" + (1000..9999).random()
        val solicitud = SolicitudEntity(
            codigoSeguimiento = randomCode,
            titulo = titulo,
            descripcion = descripcion,
            categoriaId = categoriaId,
            categoriaNombre = categoriaNombre,
            estado = "Recibida",
            prioridad = prioridad,
            clienteId = clienteId,
            nombreCliente = nombreCliente,
            evidenciaUri = evidenciaUri
        )
        val id = solicitudDao.insertSolicitud(solicitud)
        
        // Registrar comentario inicial de creación
        comentarioDao.insertComentario(
            ComentarioEntity(
                solicitudId = id,
                autorNombre = nombreCliente,
                autorRol = "CLIENTE",
                mensaje = "Solicitud creada exitosamente con código $randomCode",
                estadoNuevo = "Recibida"
            )
        )

        // Sincronización opcional REST (Offline-First)
        withContext(Dispatchers.IO) {
            try {
                RetrofitClient.solicitudApiService.createSolicitud(solicitud.copy(id = id))
            } catch (e: Exception) {
                // Modo offline: guardado exitoso en Room local
            }
        }

        return id
    }

    suspend fun updateEstadoYAsignacion(
        solicitudId: Long,
        nuevoEstado: String,
        nuevoTecnicoId: String?,
        nuevoTecnicoNombre: String?,
        nuevaPrioridad: String?,
        autorNombre: String,
        autorRol: String,
        mensajeComentario: String
    ) {
        val solicitud = solicitudDao.getSolicitudById(solicitudId) ?: return
        val estadoAnterior = solicitud.estado

        val actualizada = solicitud.copy(
            estado = nuevoEstado,
            tecnicoAsignadoId = nuevoTecnicoId ?: solicitud.tecnicoAsignadoId,
            nombreTecnico = nuevoTecnicoNombre ?: solicitud.nombreTecnico,
            prioridad = nuevaPrioridad ?: solicitud.prioridad,
            fechaActualizacion = System.currentTimeMillis()
        )
        solicitudDao.updateSolicitud(actualizada)

        val comentario = ComentarioEntity(
            solicitudId = solicitudId,
            autorNombre = autorNombre,
            autorRol = autorRol,
            mensaje = mensajeComentario,
            estadoAnterior = estadoAnterior,
            estadoNuevo = nuevoEstado
        )
        comentarioDao.insertComentario(comentario)

        // Sincronización opcional REST
        withContext(Dispatchers.IO) {
            try {
                RetrofitClient.solicitudApiService.updateSolicitud(solicitudId, actualizada)
                RetrofitClient.solicitudApiService.createComentario(solicitudId, comentario)
            } catch (e: Exception) {
                // Modo offline
            }
        }
    }

    suspend fun updateSolicitud(solicitud: SolicitudEntity) {
        solicitudDao.updateSolicitud(solicitud)
        withContext(Dispatchers.IO) {
            try {
                RetrofitClient.solicitudApiService.updateSolicitud(solicitud.id, solicitud)
            } catch (e: Exception) {}
        }
    }

    suspend fun deleteSolicitud(id: Long) {
        solicitudDao.deleteSolicitud(id)
        withContext(Dispatchers.IO) {
            try {
                RetrofitClient.solicitudApiService.deleteSolicitud(id)
            } catch (e: Exception) {}
        }
    }
}
