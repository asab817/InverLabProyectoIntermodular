package com.anouar.inverlab.presentation.mercado

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MercadoScreen(
    viewModel: MercadoViewModel,
    onNavigateBack: () -> Unit
) {
    val mercadoState by viewModel.mercadoState.collectAsState()
    var symbolBuscado by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bolsa Mundial") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (mercadoState !is MercadoState.Idle) {
                            viewModel.limpiarBusqueda()
                        } else {
                            onNavigateBack()
                        }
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
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // BUSCADOR
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = symbolBuscado,
                    onValueChange = { symbolBuscado = it.uppercase() },
                    label = { Text("Buscar símbolo (Ej: AAPL)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.buscarAccion(symbolBuscado) },
                    modifier = Modifier.height(56.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "Buscar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (mercadoState) {
                is MercadoState.Idle -> {
                    Text("Acciones Principales", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))

                    // LA LISTA LARGA
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(viewModel.empresasPopulares) { empresa ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        symbolBuscado = empresa.simbolo
                                        viewModel.buscarAccion(empresa.simbolo)
                                    },
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = empresa.nombre, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                        Text(text = empresa.sector, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Text(text = empresa.simbolo, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                is MercadoState.Loading -> {
                    Spacer(modifier = Modifier.height(32.dp))
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Conectando con Wall Street...")
                }

                is MercadoState.Success -> {
                    val data = (mercadoState as MercadoState.Success)
                    val quote = data.quote
                    val symbol = data.symbol

                    // CORRECCIÓN: Los datos de Finnhub ya son números (Double), no hace falta convertirlos
                    val precio = quote.price
                    val cambio = quote.changePercent

                    val colorCambio = if (cambio >= 0) Color(0xFF4CAF50) else Color(0xFFE53935)
                    val signo = if (cambio >= 0) "+" else ""

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = symbol, fontSize = 28.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = "$${String.format("%.2f", precio)}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(text = "$signo${String.format("%.2f", cambio)}%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colorCambio)

                            Spacer(modifier = Modifier.height(24.dp))

                            // GRÁFICO ANIMADO
                            GraficoBolsa(colorLinea = colorCambio)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    OutlinedButton(onClick = { viewModel.limpiarBusqueda() }) {
                        Text("Volver a la lista")
                    }
                }

                is MercadoState.Error -> {
                    val error = (mercadoState as MercadoState.Error).message
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(text = error, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(onClick = { viewModel.limpiarBusqueda() }) {
                        Text("Volver")
                    }
                }
            }
        }
    }
}

@Composable
fun GraficoBolsa(colorLinea: Color) {
    val puntosAleatorios = remember { List(20) { Random.nextFloat() * 100f } }

    Canvas(
        modifier = Modifier.fillMaxWidth().height(120.dp).padding(horizontal = 8.dp)
    ) {
        val anchoPaso = size.width / (puntosAleatorios.size - 1)
        val maxValor = puntosAleatorios.maxOrNull() ?: 100f
        val minValor = puntosAleatorios.minOrNull() ?: 0f
        val rango = maxValor - minValor

        val path = Path()

        puntosAleatorios.forEachIndexed { index, valor ->
            val x = index * anchoPaso
            val y = size.height - ((valor - minValor) / rango) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(path = path, color = colorLinea, style = Stroke(width = 6f))
    }
}