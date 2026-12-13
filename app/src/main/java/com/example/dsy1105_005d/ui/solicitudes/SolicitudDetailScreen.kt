package com.example.dsy1105_005d.ui.solicitudes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_005d.data.local.entity.ComentarioEntity
import com.example.dsy1105_005d.data.model.UserRole
import com.example.dsy1105_005d.ui.dashboard.BadgeEstado
import com.example.dsy1105_005d.ui.util.WhatsAppHelper
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudDetailScreen(
    viewModel: SolicitudesViewModel,
    solicitudId: Long,
    currentUserRole: UserRole = UserRole.COORDINADOR,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val solicitud = viewModel.selectedSolicitud
    val comentarios = viewModel.comentarios

    var nuevoComentarioText by remember { mutableStateOf("") }
    var nuevoEstadoSelected by remember { mutableStateOf(solicitud?.estado ?: "Recibida") }
    var expandedEstado by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    var editTitulo by remember { mutableStateOf("") }
    var editDescripcion by remember { mutableStateOf("") }
    var editPrioridad by remember { mutableStateOf("Media") }
    var expandedPrioridad by remember { mutableStateOf(false) }

    val tecnicosDisponibles = listOf(
        Pair("trabajador", "Trabajador 1"),
        Pair("trabajador2", "Trabajador 2")
    )
    var nuevoTecnicoIdSelected by remember { mutableStateOf(solicitud?.tecnicoAsignadoId ?: "trabajador") }
    var nuevoTecnicoNombreSelected by remember { mutableStateOf(solicitud?.nombreTecnico ?: "Trabajador 1") }
    var expandedTecnico by remember { mutableStateOf(false) }

    val estadosPosibles = listOf("Recibida", "En revisión", "Pendiente de información", "En proceso", "Resuelta", "Cerrada")
    val prioridades = listOf("Baja", "Media", "Alta")

    LaunchedEffect(solicitudId) {
        viewModel.seleccionarSolicitud(solicitudId)
    }

    LaunchedEffect(solicitud) {
        if (solicitud != null) {
            nuevoEstadoSelected = solicitud.estado
            editTitulo = solicitud.titulo
            editDescripcion = solicitud.descripcion
            editPrioridad = solicitud.prioridad
            nuevoTecnicoIdSelected = solicitud.tecnicoAsignadoId ?: "trabajador"
            nuevoTecnicoNombreSelected = solicitud.nombreTecnico ?: "Trabajador 1"
        }
    }

    // Diálogo de confirmación para eliminar solicitud (Solo Coordinador)
    if (showDeleteDialog && solicitud != null && currentUserRole == UserRole.COORDINADOR) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Solicitud") },
            text = { Text("¿Estás seguro de que deseas eliminar la solicitud ${solicitud.codigoSeguimiento}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.eliminarSolicitud(solicitud.id) {
                            onBack()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para editar solicitud (Solo Coordinador)
    if (showEditDialog && solicitud != null && currentUserRole == UserRole.COORDINADOR) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Modificar Solicitud") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = editTitulo,
                        onValueChange = { editTitulo = it },
                        label = { Text("Título") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = expandedPrioridad,
                        onExpandedChange = { expandedPrioridad = !expandedPrioridad }
                    ) {
                        OutlinedTextField(
                            value = editPrioridad,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Prioridad") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedPrioridad,
                            onDismissRequest = { expandedPrioridad = false }
                        ) {
                            prioridades.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p) },
                                    onClick = {
                                        editPrioridad = p
                                        expandedPrioridad = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editDescripcion,
                        onValueChange = { editDescripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitulo.isNotBlank() && editDescripcion.isNotBlank()) {
                            showEditDialog = false
                            viewModel.actualizarSolicitud(
                                id = solicitud.id,
                                titulo = editTitulo,
                                descripcion = editDescripcion,
                                prioridad = editPrioridad,
                                onSuccess = {}
                            )
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle y Seguimiento", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (solicitud != null) {
                        IconButton(onClick = {
                            WhatsAppHelper.compartirSolicitudWhatsApp(
                                context = context,
                                codigoSeguimiento = solicitud.codigoSeguimiento,
                                titulo = solicitud.titulo,
                                categoria = solicitud.categoriaNombre,
                                descripcion = solicitud.descripcion
                            )
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Compartir WhatsApp")
                        }
                        // Solo el Coordinador puede modificar o eliminar solicitudes
                        if (currentUserRole == UserRole.COORDINADOR) {
                            IconButton(onClick = { showEditDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Modificar Solicitud")
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar Solicitud", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        if (solicitud == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tarjeta Principal
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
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
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                BadgeEstado(estado = solicitud.estado)
                            }

                            Text(
                                text = solicitud.titulo,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            Text(text = "Categoría: ${solicitud.categoriaNombre}", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Prioridad: ${solicitud.prioridad}", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Cliente: ${solicitud.nombreCliente}", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Técnico Asignado: ${solicitud.nombreTecnico ?: "Sin asignar"}", style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Descripción:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(text = solicitud.descripcion, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // Panel de Cliente (Confirmar Cierre / Reabrir Caso / Añadir comentario)
                if (currentUserRole == UserRole.CLIENTE) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Validación y Comentarios del Cliente",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = nuevoComentarioText,
                                    onValueChange = { nuevoComentarioText = it },
                                    label = { Text("Escribe un mensaje o comentario adicional...") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (nuevoComentarioText.isNotBlank()) {
                                                viewModel.actualizarEstado(
                                                    solicitudId = solicitud.id,
                                                    nuevoEstado = solicitud.estado,
                                                    nuevoTecnicoId = solicitud.tecnicoAsignadoId,
                                                    nuevoTecnicoNombre = solicitud.nombreTecnico,
                                                    nuevaPrioridad = null,
                                                    autorNombre = solicitud.nombreCliente,
                                                    autorRol = "CLIENTE",
                                                    mensaje = nuevoComentarioText
                                                )
                                                nuevoComentarioText = ""
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Enviar Comentario")
                                    }
                                }

                                if (solicitud.estado.equals("Resuelta", ignoreCase = true) || solicitud.estado.equals("Cerrada", ignoreCase = true)) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel.actualizarEstado(
                                                    solicitudId = solicitud.id,
                                                    nuevoEstado = "Cerrada",
                                                    nuevoTecnicoId = solicitud.tecnicoAsignadoId,
                                                    nuevoTecnicoNombre = solicitud.nombreTecnico,
                                                    nuevaPrioridad = null,
                                                    autorNombre = solicitud.nombreCliente,
                                                    autorRol = "CLIENTE",
                                                    mensaje = "Cliente confirmó la resolución y cerró el caso formalmente."
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Confirmar Cierre")
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.actualizarEstado(
                                                    solicitudId = solicitud.id,
                                                    nuevoEstado = "En proceso",
                                                    nuevoTecnicoId = solicitud.tecnicoAsignadoId,
                                                    nuevoTecnicoNombre = solicitud.nombreTecnico,
                                                    nuevaPrioridad = null,
                                                    autorNombre = solicitud.nombreCliente,
                                                    autorRol = "CLIENTE",
                                                    mensaje = "Cliente solicitó la reapertura del caso por revisión pendiente."
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Reabrir Caso")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Panel de Actualización de Estado (Solo Coordinador o Técnico)
                if (currentUserRole == UserRole.COORDINADOR || currentUserRole == UserRole.TECNICO) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (currentUserRole == UserRole.COORDINADOR) "Asignar Trabajador y Actualizar Estado" else "Registrar Avance / Completar Solicitud",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                // Solo el Coordinador puede asignar técnicos
                                if (currentUserRole == UserRole.COORDINADOR) {
                                    ExposedDropdownMenuBox(
                                        expanded = expandedTecnico,
                                        onExpandedChange = { expandedTecnico = !expandedTecnico }
                                    ) {
                                        OutlinedTextField(
                                            value = nuevoTecnicoNombreSelected,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Asignar Trabajador") },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expandedTecnico,
                                            onDismissRequest = { expandedTecnico = false }
                                        ) {
                                            tecnicosDisponibles.forEach { (id, nombre) ->
                                                DropdownMenuItem(
                                                    text = { Text(nombre) },
                                                    onClick = {
                                                        nuevoTecnicoIdSelected = id
                                                        nuevoTecnicoNombreSelected = nombre
                                                        expandedTecnico = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Selector de Estado
                                ExposedDropdownMenuBox(
                                    expanded = expandedEstado,
                                    onExpandedChange = { expandedEstado = !expandedEstado }
                                ) {
                                    OutlinedTextField(
                                        value = nuevoEstadoSelected,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Nuevo Estado") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expandedEstado,
                                        onDismissRequest = { expandedEstado = false }
                                    ) {
                                        estadosPosibles.forEach { est ->
                                            DropdownMenuItem(
                                                text = { Text(est) },
                                                onClick = {
                                                    nuevoEstadoSelected = est
                                                    expandedEstado = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = nuevoComentarioText,
                                    onValueChange = { nuevoComentarioText = it },
                                    label = { Text("Comentario / Avance técnico") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Botón rápido para marcar como completada (Resuelta) si es Técnico
                                    if (currentUserRole == UserRole.TECNICO) {
                                        Button(
                                            onClick = {
                                                viewModel.actualizarEstado(
                                                    solicitudId = solicitud.id,
                                                    nuevoEstado = "Resuelta",
                                                    nuevoTecnicoId = solicitud.tecnicoAsignadoId,
                                                    nuevoTecnicoNombre = solicitud.nombreTecnico,
                                                    nuevaPrioridad = null,
                                                    autorNombre = "Trabajador",
                                                    autorRol = "TECNICO",
                                                    mensaje = if (nuevoComentarioText.isNotBlank()) nuevoComentarioText else "Trabajo completado y marcado como resuelto"
                                                )
                                                nuevoComentarioText = ""
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Marcar Completada")
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            val mensajeFinal = if (nuevoComentarioText.isNotBlank()) {
                                                nuevoComentarioText
                                            } else {
                                                "Estado actualizado a $nuevoEstadoSelected"
                                            }
                                            viewModel.actualizarEstado(
                                                solicitudId = solicitud.id,
                                                nuevoEstado = nuevoEstadoSelected,
                                                nuevoTecnicoId = nuevoTecnicoIdSelected,
                                                nuevoTecnicoNombre = nuevoTecnicoNombreSelected,
                                                nuevaPrioridad = null,
                                                autorNombre = if (currentUserRole == UserRole.COORDINADOR) "Coordinador" else "Trabajador",
                                                autorRol = if (currentUserRole == UserRole.COORDINADOR) "COORDINADOR" else "TECNICO",
                                                mensaje = mensajeFinal
                                            )
                                            nuevoComentarioText = ""
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(if (currentUserRole == UserRole.COORDINADOR) "Guardar Asignación" else "Guardar Avance")
                                    }
                                }
                            }
                        }
                    }
                }

                // Historial / Comentarios
                item {
                    Text(
                        text = "Historial de Actividad",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(comentarios) { comentario ->
                    ComentarioItemCard(comentario = comentario)
                }
            }
        }
    }
}

@Composable
fun ComentarioItemCard(comentario: ComentarioEntity) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val fechaStr = dateFormat.format(Date(comentario.fecha))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${comentario.autorNombre} (${comentario.autorRol})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = fechaStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = comentario.mensaje, style = MaterialTheme.typography.bodyMedium)
            if (!comentario.estadoNuevo.isNullOrBlank()) {
                Text(
                    text = "Estado: ${comentario.estadoNuevo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
