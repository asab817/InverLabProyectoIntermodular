package com.anouar.inverlab.presentation.simulador

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimuladorScreen(
    viewModel: SimuladorViewModel,
    onNavigateBack: () -> Unit
) {
    val capitalFinal by viewModel.capitalFinal.collectAsState()
    val totalInvertido by viewModel.totalInvertido.collectAsState()
    val beneficio by viewModel.beneficio.collectAsState()

    var capitalInicial by remember { mutableStateOf("") }
    var aportacionMensual by remember { mutableStateOf("") }
    var interesAnual by remember { mutableStateOf("7") } // 7% por defecto (media de la bolsa)
    var anios by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Simulador de Inversión") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetSimulador()
                        onNavigateBack()
                    }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Calcula tu futuro financiero", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = capitalInicial, onValueChange = { capitalInicial = it },
                label = { Text("Capital Inicial (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = aportacionMensual, onValueChange = { aportacionMensual = it },
                label = { Text("Aportación Mensual (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = interesAnual, onValueChange = { interesAnual = it },
                label = { Text("Interés Anual Estimado (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = anios, onValueChange = { anios = it },
                label = { Text("Años de Inversión") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.calcularInteresCompuesto(capitalInicial, aportacionMensual, interesAnual, anios) },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Calcular Interés Compuesto", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // RESULTADOS
            if (capitalFinal > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Al final de $anios años tendrás:", fontSize = 16.sp)
                        Text("€ ${String.format("%.2f", capitalFinal)}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Invertido:", color = Color.Gray)
                            Text("€ ${String.format("%.2f", totalInvertido)}")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Beneficio (Intereses):", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                            Text("+ € ${String.format("%.2f", beneficio)}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}