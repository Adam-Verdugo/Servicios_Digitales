package com.example.dsy1105_005d.ui.solicitudes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import com.example.dsy1105_005d.data.model.UserRole
import com.example.dsy1105_005d.ui.dashboard.BadgeEstado
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudesScreen(
    viewModel: SolicitudesViewModel,
    initialFiltro: String = "Todas",
    currentUserRole: UserRole = UserRole.COORDINADOR,
    currentUsername: String = "admin",
    onNavigateToNueva: () -> Unit,
    onSolicitudClick: (Long) -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFiltroEstado by remember { mutableStateOf(initialFiltro) }

    val estadosFiltro = listOf("Todas", "Recibida", "En revisión", "En proceso", "Resuelta", "Cerrada")

    // Regla de negocio: El trabajador (TECNICO) solo ve los trabajos disponibles (Recibida/Sin asignar)
    // o aquellos a los que está específicamente asignado.
    val solicitudesPorRol = when (currentUserRole) {
        UserRole.COORDINADOR -> viewModel.solicitudes
        UserRole.TECNICO -> viewModel.solicitudes.filter { sol ->
            val esDisponible = sol.estado.equals("Recibida", ignoreCase = true) || sol.tecnicoAsignadoId.isNullOrBlank()
            val estaAsignado = sol.tecnicoAsignadoId == currentUsername ||
                    sol.nombreTecnico?.contains(currentUsername, ignoreCase = true) == true ||
                    sol.tecnicoAsignadoId == "trabajador"
            esDisponible || estaAsignado
        }
        UserRole.CLIENTE -> viewModel.solicitudes.filter { sol ->
            sol.clienteId.equals(currentUsername, ignoreCase = true)
        }
    }

    val solicitudesFiltradas = solicitudesPorRol.filter { sol ->
        val matchesSearch = sol.codigoSeguimiento.contains(searchQuery, ignoreCase = true) ||
                sol.titulo.contains(searchQuery, ignoreCase = true) ||
                sol.nombreCliente.contains(searchQuery, ignoreCase = true) ||
                sol.categoriaNombre.contains(searchQuery, ignoreCase = true)

        val matchesEstado = selectedFiltroEstado == "Todas" || sol.estado.equals(selectedFiltroEstado, ignoreCase = true)

        matchesSearch && matchesEstado
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listado de Solicitudes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToDashboard) {
                        Icon(Icons.Default.Home, contentDescription = "Menú Principal (Dashboard)")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToNueva,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Solicitud")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Buscador
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por código, título o cliente...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Filtros por Estado
            ScrollableTabRow(
                selectedTabIndex = estadosFiltro.indexOf(selectedFiltroEstado).coerceAtLeast(0),
                edgePadding = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                estadosFiltro.forEach { estado ->
                    Tab(
                        selected = selectedFiltroEstado == estado,
                        onClick = { selectedFiltroEstado = estado },
                        text = { Text(estado) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Lista de Solicitudes
            if (solicitudesFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No se encontraron solicitudes disponibles.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(solicitudesFiltradas) { solicitud ->
                        SolicitudItemCard(solicitud = solicitud, onClick = { onSolicitudClick(solicitud.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun SolicitudItemCard(solicitud: SolicitudEntity, onClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val fechaStr = dateFormat.format(Date(solicitud.fechaCreacion))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = solicitud.codigoSeguimiento,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                BadgeEstado(estado = solicitud.estado)
            }

            Text(
                text = solicitud.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Categoría: ${solicitud.categoriaNombre} | Prioridad: ${solicitud.prioridad}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cliente: ${solicitud.nombreCliente}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = fechaStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
