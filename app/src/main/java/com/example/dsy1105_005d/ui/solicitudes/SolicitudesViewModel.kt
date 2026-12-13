package com.example.dsy1105_005d.ui.solicitudes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d.data.local.entity.CategoriaEntity
import com.example.dsy1105_005d.data.local.entity.ComentarioEntity
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import com.example.dsy1105_005d.data.repository.SolicitudRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SolicitudesViewModel(private val repository: SolicitudRepository) : ViewModel() {

    var solicitudes by mutableStateOf<List<SolicitudEntity>>(emptyList())
        private set

    var categorias by mutableStateOf<List<CategoriaEntity>>(emptyList())
        private set

    var selectedSolicitud by mutableStateOf<SolicitudEntity?>(null)
        private set

    var comentarios by mutableStateOf<List<ComentarioEntity>>(emptyList())
        private set

    var filtroEstado by mutableStateOf<String?>(null)
        private set

    init {
        loadSolicitudes()
        loadCategorias()
    }

    private fun loadSolicitudes() {
        viewModelScope.launch {
            repository.allSolicitudes.collectLatest { list ->
                solicitudes = list
            }
        }
    }

    private fun loadCategorias() {
        viewModelScope.launch {
            repository.allCategorias.collectLatest { list ->
                categorias = list
            }
        }
    }

    fun seleccionarSolicitud(id: Long) {
        viewModelScope.launch {
            selectedSolicitud = repository.getSolicitudById(id)
            selectedSolicitud?.let { sol ->
                repository.getComentariosBySolicitud(sol.id).collectLatest { coms ->
                    comentarios = coms
                }
            }
        }
    }

    fun crearSolicitud(
        titulo: String,
        descripcion: String,
        categoriaId: Long,
        categoriaNombre: String,
        prioridad: String,
        clienteId: String,
        nombreCliente: String,
        evidenciaUri: String?,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = repository.createSolicitud(
                titulo = titulo,
                descripcion = descripcion,
                categoriaId = categoriaId,
                categoriaNombre = categoriaNombre,
                prioridad = prioridad,
                clienteId = clienteId,
                nombreCliente = nombreCliente,
                evidenciaUri = evidenciaUri
            )
            onSuccess(id)
        }
    }

    fun actualizarEstado(
        solicitudId: Long,
        nuevoEstado: String,
        nuevoTecnicoId: String?,
        nuevoTecnicoNombre: String?,
        nuevaPrioridad: String?,
        autorNombre: String,
        autorRol: String,
        mensaje: String
    ) {
        viewModelScope.launch {
            repository.updateEstadoYAsignacion(
                solicitudId = solicitudId,
                nuevoEstado = nuevoEstado,
                nuevoTecnicoId = nuevoTecnicoId,
                nuevoTecnicoNombre = nuevoTecnicoNombre,
                nuevaPrioridad = nuevaPrioridad,
                autorNombre = autorNombre,
                autorRol = autorRol,
                mensajeComentario = mensaje
            )
            seleccionarSolicitud(solicitudId)
        }
    }

    fun actualizarSolicitud(
        id: Long,
        titulo: String,
        descripcion: String,
        prioridad: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val current = repository.getSolicitudById(id)
            if (current != null) {
                val updated = current.copy(
                    titulo = titulo,
                    descripcion = descripcion,
                    prioridad = prioridad,
                    fechaActualizacion = System.currentTimeMillis()
                )
                repository.updateSolicitud(updated)
                selectedSolicitud = updated
                onSuccess()
            }
        }
    }

    fun eliminarSolicitud(id: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteSolicitud(id)
            onSuccess()
        }
    }

    class Factory(private val repository: SolicitudRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SolicitudesViewModel(repository) as T
        }
    }
}
