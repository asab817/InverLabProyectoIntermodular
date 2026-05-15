package com.anouar.inverlab.presentation.mercado

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colores Premium
private val TextDark = Color(0xFF1F2937)
private val TextGray = Color(0xFF6B7280)
private val PositiveGreen = Color(0xFF10B981)
private val NegativeRed = Color(0xFFEF4444)
private val BgColor = Color(0xFFF9F9FF)

// Estructura de la acción con datos reales para el gráfico
data class ModernStock(
    val id: Int, val ticker: String, val name: String, val price: String,
    val change: String, val isPositive: Boolean, val historyData: List<Float>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MercadoScreen(viewModel: MercadoViewModel) {
    // 📊 BASE DE DATOS MASIVA DE EMPRESAS CON DATOS PARA SUS GRÁFICOS
    val stocks = listOf(
        ModernStock(1, "NVDA", "NVIDIA Corp.", "$1,105.50", "+25.10 (+2.32%)", true, listOf(900f, 950f, 1020f, 1005f, 1080f, 1105.5f)),
        ModernStock(2, "AAPL", "Apple Inc.", "$189.20", "+1.20 (+0.64%)", true, listOf(175f, 178f, 182f, 180f, 185f, 189.2f)),
        ModernStock(3, "MSFT", "Microsoft Corp.", "$412.66", "-2.46 (-0.59%)", false, listOf(430f, 425f, 428f, 415f, 418f, 412.66f)),
        ModernStock(4, "TSLA", "Tesla Inc.", "$175.00", "-5.40 (-2.99%)", false, listOf(200f, 195f, 185f, 188f, 180f, 175.0f)),
        ModernStock(5, "AMZN", "Amazon.com", "$185.99", "+3.15 (+1.72%)", true, listOf(170f, 172f, 178f, 180f, 182f, 185.99f)),
        ModernStock(6, "GOOGL", "Alphabet Inc.", "$170.64", "-1.16 (-0.68%)", false, listOf(175f, 174f, 176f, 172f, 173f, 170.64f)),
        ModernStock(7, "META", "Meta Platforms", "$475.20", "+12.10 (+2.61%)", true, listOf(430f, 440f, 455f, 460f, 470f, 475.2f)),
        ModernStock(8, "NFLX", "Netflix Inc.", "$648.33", "+3.10 (+0.48%)", true, listOf(620f, 625f, 630f, 640f, 645f, 648.33f)),
        ModernStock(9, "AMD", "Adv. Micro Devices", "$165.20", "-4.50 (-2.65%)", false, listOf(185f, 180f, 175f, 170f, 168f, 165.2f)),
        ModernStock(10, "INTC", "Intel Corp.", "$31.40", "-0.80 (-2.48%)", false, listOf(36f, 35f, 34f, 32f, 32.5f, 31.4f)),
        ModernStock(11, "DIS", "Walt Disney Co.", "$105.10", "+1.05 (+1.01%)", true, listOf(98f, 100f, 102f, 101f, 104f, 105.1f)),
        ModernStock(12, "PEP", "PepsiCo Inc.", "$178.40", "+0.50 (+0.28%)", true, listOf(170f, 172f, 175f, 176f, 177f, 178.4f)),
        ModernStock(13, "KO", "Coca-Cola Co.", "$62.30", "-0.15 (-0.24%)", false, listOf(64f, 63.5f, 63f, 62.8f, 62.5f, 62.3f)),
        ModernStock(14, "NKE", "NIKE Inc.", "$92.15", "-1.20 (-1.29%)", false, listOf(100f, 98f, 95f, 94f, 93f, 92.15f)),
        ModernStock(15, "MCD", "McDonald's", "$270.50", "+2.30 (+0.86%)", true, listOf(260f, 262f, 265f, 264f, 268f, 270.5f))
    )

    // ESTADO: Guarda qué acción hemos tocado (si es null, muestra la lista)
    var selectedStock by remember { mutableStateOf<ModernStock?>(null) }

    // Si hay una acción seleccionada, mostramos su gráfico. Si no, la lista.
    if (selectedStock != null) {
        StockDetailScreen(stock = selectedStock!!, onBack = { selectedStock = null })
    } else {
        StockListScreen(stocks = stocks, onStockClick = { selectedStock = it })
    }
}

// ---------------------------------------------------------
// PANTALLA 1: LISTA SCROLLABLE DE COMPAÑÍAS
// ---------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockListScreen(stocks: List<ModernStock>, onStockClick: (ModernStock) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(BgColor).padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Mercados", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = "", onValueChange = {},
            leadingIcon = { Icon(Icons.Default.Search, null, tint = TextGray) },
            placeholder = { Text("Buscar AAPL, TSLA...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = Color(0xFF5E35B1), unfocusedBorderColor = Color.LightGray)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(stocks) { stock ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onStockClick(stock) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(if (stock.isPositive) PositiveGreen.copy(alpha = 0.1f) else NegativeRed.copy(alpha = 0.1f)), contentColor = if (stock.isPositive) PositiveGreen else NegativeRed) {
                                Icon(if (stock.isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown, contentDescription = null, modifier = Modifier.padding(12.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(stock.ticker, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
                                Text(stock.name, fontSize = 13.sp, color = TextGray)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(stock.price, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                            Text(stock.change, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = if (stock.isPositive) PositiveGreen else NegativeRed)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ---------------------------------------------------------
// PANTALLA 2: DETALLE Y GRÁFICO DIBUJADO A MANO (CANVAS)
// ---------------------------------------------------------
@Composable
fun StockDetailScreen(stock: ModernStock, onBack: () -> Unit) {
    val chartColor = if (stock.isPositive) PositiveGreen else NegativeRed
    val gradientColor = chartColor.copy(alpha = 0.2f)

    Column(modifier = Modifier.fillMaxSize().background(BgColor)) {
        // Top Bar
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Atrás") }
            Spacer(modifier = Modifier.width(8.dp))
            Text(stock.ticker, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }

        // Info de cabecera
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(stock.name, fontSize = 16.sp, color = TextGray)
            Text(stock.price, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Text(stock.change, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = chartColor)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 📈 EL GRÁFICO (CANVAS)
        Box(modifier = Modifier.fillMaxWidth().height(250.dp).padding(horizontal = 16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val data = stock.historyData
                val maxVal = data.maxOrNull() ?: 1f
                val minVal = data.minOrNull() ?: 0f
                val range = maxVal - minVal

                val width = size.width
                val height = size.height
                val stepX = width / (data.size - 1)

                val path = Path()
                val fillPath = Path() // Para el coloreado de debajo de la línea

                data.forEachIndexed { index, value ->
                    val x = index * stepX
                    // Calculamos la altura invertida (en Canvas el Y=0 está arriba)
                    val y = height - ((value - minVal) / range * height)

                    if (index == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, height) // Empezamos desde abajo
                        fillPath.lineTo(x, y)
                    } else {
                        // Podríamos usar cubicTo para curvar, pero lineTo da el toque "Bolsa"
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }

                    if (index == data.size - 1) {
                        fillPath.lineTo(x, height) // Cerramos el path por abajo
                        fillPath.close()
                    }
                }

                // 1. Dibujamos el degradado inferior
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(listOf(gradientColor, Color.Transparent))
                )

                // 2. Dibujamos la línea de la gráfica
                drawPath(
                    path = path,
                    color = chartColor,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botones de tiempo (Solo visuales)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("1D", "1S", "1M", "3M", "1A", "ALL").forEachIndexed { index, text ->
                val isSelected = index == 2 // 1M seleccionado por defecto
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) chartColor else Color.Transparent
                ) {
                    Text(text, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = if (isSelected) Color.White else TextGray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botón de Comprar
        Button(
            onClick = { /* TODO */ },
            modifier = Modifier.fillMaxWidth().padding(24.dp).height(55.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = chartColor)
        ) {
            Text("Comprar ${stock.ticker}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}