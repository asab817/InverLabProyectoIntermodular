package com.anouar.inverlab.presentation.deudas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anouar.inverlab.data.local.InverLabDatabase
import com.anouar.inverlab.domain.model.Deuda

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeudasScreen(
    viewModel: DeudasViewModel,
    onNavigateBack: () -> Unit
) {
    val deudas by viewModel.deudas.collectAsState()

    var mostrarDialogo by remember { mutableStateOf(false) }
    var nombreNuevo by remember { mutableStateOf("") }
    var cantidadNueva by remember { mutableStateOf("") }

    val context = LocalContext.current
    val dao = remember { InverLabDatabase.getDatabase(context).deudaDao() }

    LaunchedEffect(Unit) {
        viewModel.cargarDeudas(dao)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Deudas y Préstamos") },
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    titleContentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = MaterialTheme.colorScheme.errorContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Deuda")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (deudas.isEmpty()) {
                Text("¡Enhorabuena! No tienes deudas registradas.", color = Color.Gray, modifier = Modifier.padding(top = 32.dp))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(deudas) { deuda ->
                        DeudaItem(deuda = deuda)
                    }
                }
            }
        }

        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Registrar Deuda") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = nombreNuevo,
                            onValueChange = { nombreNuevo = it },
                            label = { Text("Ej: Hipoteca, Coche...") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = cantidadNueva,
                            onValueChange = { cantidadNueva = it },
                            label = { Text("Total a deber (€)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.guardarDeuda(dao, nombreNuevo, cantidadNueva)
                        mostrarDialogo = false
                        nombreNuevo = ""
                        cantidadNueva = ""
                    }) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogo = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun DeudaItem(deuda: Deuda) {
    val progreso = if (deuda.cantidad_total > 0) {
        (deuda.cantidad_pagada / deuda.cantidad_total).toFloat()
    } else 0f

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = deuda.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            // Barra de progreso (Verde lo pagado, Rojo lo que falta)
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = Color(0xFF4CAF50),       // Verde: Pagado
                trackColor = Color(0xFFFFCDD2),  // Rojo clarito: Falta por pagar
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Pagado: ${String.format("%.2f", deuda.cantidad_pagada)}€", color = Color(0xFF4CAF50))
                Text(text = "Total: ${String.format("%.2f", deuda.cantidad_total)}€", fontWeight = FontWeight.Medium)
            }
        }
    }
}