package com.example.dsy1105_005d.ui.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import com.example.dsy1105_005d.data.model.UserRole
import com.example.dsy1105_005d.data.repository.SolicitudRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalSolicitudes: Int = 0,
    val enProcesoCount: Int = 0,
    val pendientesCount: Int = 0,
    val resueltasCount: Int = 0,
    val recentSolicitudes: List<SolicitudEntity> = emptyList()
)

class DashboardViewModel(private val repository: SolicitudRepository) : ViewModel() {

    var uiState by mutableStateOf(DashboardUiState())
        private set

    fun loadDashboardData(currentUserRole: UserRole, currentUsername: String) {
        viewModelScope.launch {
            repository.allSolicitudes.collectLatest { allSolicitudes ->
                val solicitudes = when (currentUserRole) {
                    UserRole.COORDINADOR -> allSolicitudes
                    UserRole.TECNICO -> allSolicitudes.filter { sol ->
                        val esDisponible = sol.estado.equals("Recibida", ignoreCase = true) || sol.tecnicoAsignadoId.isNullOrBlank()
                        val estaAsignado = sol.tecnicoAsignadoId == currentUsername ||
                                sol.nombreTecnico?.contains(currentUsername, ignoreCase = true) == true ||
                                sol.tecnicoAsignadoId == "trabajador"
                        esDisponible || estaAsignado
                    }
                    UserRole.CLIENTE -> allSolicitudes.filter { sol ->
                        sol.clienteId.equals(currentUsername, ignoreCase = true)
                    }
                }

                val total = solicitudes.size
                val enProceso = solicitudes.count { it.estado.equals("En proceso", ignoreCase = true) }
                val pendientes = solicitudes.count { it.estado.equals("Recibida", ignoreCase = true) || it.estado.equals("En revisión", ignoreCase = true) || it.estado.equals("Pendiente de información", ignoreCase = true) }
                val resueltas = solicitudes.count { it.estado.equals("Resuelta", ignoreCase = true) || it.estado.equals("Cerrada", ignoreCase = true) }
                val recent = solicitudes.take(5)

                uiState = DashboardUiState(
                    totalSolicitudes = total,
                    enProcesoCount = enProceso,
                    pendientesCount = pendientes,
                    resueltasCount = resueltas,
                    recentSolicitudes = recent
                )
            }
        }
    }

    class Factory(private val repository: SolicitudRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
