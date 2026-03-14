package com.anouar.inverlab.presentation.objetivos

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
import com.anouar.inverlab.domain.model.ObjetivoAhorro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjetivosScreen(
    viewModel: ObjetivosViewModel,
    onNavigateBack: () -> Unit
) {
    val objetivos by viewModel.objetivos.collectAsState()

    // Variables para mostrar el diálogo emergente
    var mostrarDialogo by remember { mutableStateOf(false) }
    var nombreNuevo by remember { mutableStateOf("") }
    var cantidadNueva by remember { mutableStateOf("") }

    val context = LocalContext.current
    val dao = remember { InverLabDatabase.getDatabase(context).objetivoDao() }

    LaunchedEffect(Unit) {
        viewModel.cargarObjetivos(dao)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Objetivos de Ahorro") },
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        // Botón flotante abajo a la derecha para añadir objetivos
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Objetivo")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (objetivos.isEmpty()) {
                Text("No tienes ningún objetivo todavía.", color = Color.Gray, modifier = Modifier.padding(top = 32.dp))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(objetivos) { obj ->
                        ObjetivoItem(objetivo = obj)
                    }
                }
            }
        }

        // VENTANA EMERGENTE PARA CREAR EL OBJETIVO
        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Nuevo Objetivo") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = nombreNuevo,
                            onValueChange = { nombreNuevo = it },
                            label = { Text("¿Para qué estás ahorrando?") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = cantidadNueva,
                            onValueChange = { cantidadNueva = it },
                            label = { Text("Cantidad necesaria (€)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.guardarObjetivo(dao, nombreNuevo, cantidadNueva)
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

// DISEÑO DE CADA TARJETA DE OBJETIVO
@Composable
fun ObjetivoItem(objetivo: ObjetivoAhorro) {
    // Calculamos el porcentaje para la barra de progreso
    val progreso = if (objetivo.cantidad_objetivo > 0) {
        (objetivo.cantidad_actual / objetivo.cantidad_objetivo).toFloat()
    } else 0f

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = objetivo.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            // Barra de progreso visual
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Ahorrado: ${String.format("%.2f", objetivo.cantidad_actual)}€", color = Color.Gray)
                Text(text = "Meta: ${String.format("%.2f", objetivo.cantidad_objetivo)}€", fontWeight = FontWeight.Medium)
            }
        }
    }
}