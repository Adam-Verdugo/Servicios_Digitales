package com.example.dsy1105_005d.ui.solicitudes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dsy1105_005d.ui.util.WhatsAppHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudFormScreen(
    viewModel: SolicitudesViewModel,
    currentUsername: String = "cliente",
    onBack: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onSuccess: (Long) -> Unit
) {
    val context = LocalContext.current
    val categorias = viewModel.categorias

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var selectedCategoriaId by remember { mutableStateOf(0L) }
    var selectedCategoriaNombre by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf("Media") }
    var nombreCliente by remember { mutableStateOf(if (currentUsername == "cliente2") "Carlos Soto (Cliente 2)" else "Juan Pérez (Cliente 1)") }

    var expandedCategoria by remember { mutableStateOf(false) }
    var expandedPrioridad by remember { mutableStateOf(false) }
    val prioridades = listOf("Baja", "Media", "Alta")

    LaunchedEffect(categorias) {
        if (categorias.isNotEmpty() && (selectedCategoriaId == 0L || !categorias.any { it.id == selectedCategoriaId })) {
            selectedCategoriaId = categorias.first().id
            selectedCategoriaNombre = categorias.first().nombre
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Solicitud de Servicio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToDashboard) {
                        Icon(Icons.Default.Home, contentDescription = "Menú Principal")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombreCliente,
                onValueChange = { nombreCliente = it },
                label = { Text("Nombre del Cliente / Solicitante") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título de la Solicitud") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Dropdown Categoría
            ExposedDropdownMenuBox(
                expanded = expandedCategoria,
                onExpandedChange = { expandedCategoria = !expandedCategoria }
            ) {
                OutlinedTextField(
                    value = selectedCategoriaNombre,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría de Servicio") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedCategoria,
                    onDismissRequest = { expandedCategoria = false }
                ) {
                    categorias.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.nombre) },
                            onClick = {
                                selectedCategoriaId = cat.id
                                selectedCategoriaNombre = cat.nombre
                                expandedCategoria = false
                            }
                        )
                    }
                }
            }

            // Dropdown Prioridad
            ExposedDropdownMenuBox(
                expanded = expandedPrioridad,
                onExpandedChange = { expandedPrioridad = !expandedPrioridad }
            ) {
                OutlinedTextField(
                    value = prioridad,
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
                                prioridad = p
                                expandedPrioridad = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción Detallada del Requerimiento") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (titulo.isNotBlank() && descripcion.isNotBlank() && selectedCategoriaId > 0L) {
                        viewModel.crearSolicitud(
                            titulo = titulo,
                            descripcion = descripcion,
                            categoriaId = selectedCategoriaId,
                            categoriaNombre = selectedCategoriaNombre,
                            prioridad = prioridad,
                            clienteId = currentUsername,
                            nombreCliente = nombreCliente,
                            evidenciaUri = null,
                            onSuccess = { newId ->
                                WhatsAppHelper.compartirSolicitudWhatsApp(
                                    context = context,
                                    codigoSeguimiento = "SOL-2023-$newId",
                                    titulo = titulo,
                                    categoria = selectedCategoriaNombre,
                                    descripcion = descripcion
                                )
                                onSuccess(newId)
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Registrar y Enviar por WhatsApp", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
