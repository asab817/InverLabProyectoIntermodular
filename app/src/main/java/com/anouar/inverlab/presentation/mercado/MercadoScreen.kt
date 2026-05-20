package com.anouar.inverlab.presentation.mercado

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class MarketAsset(
    val nombre: String,
    val simbolo: String,
    val precio: Double,
    val cambio: Double,
    val historicoGrafico: List<Float>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MercadoScreen(viewModel: MercadoViewModel) {
    val listaActivos = remember {
        listOf(
            MarketAsset("Bitcoin", "BTC", 62450.0, 3.4, listOf(0.2f, 0.4f, 0.3f, 0.6f, 0.5f, 0.8f, 0.7f, 0.95f)),
            MarketAsset("Ethereum", "ETH", 3420.5, -1.2, listOf(0.8f, 0.85f, 0.7f, 0.75f, 0.5f, 0.6f, 0.4f, 0.35f)),
            MarketAsset("Apple Inc.", "AAPL", 175.3, 0.8, listOf(0.4f, 0.45f, 0.42f, 0.5f, 0.48f, 0.55f, 0.53f, 0.6f)),
            MarketAsset("NVIDIA Corp.", "NVDA", 875.2, 5.6, listOf(0.1f, 0.2f, 0.4f, 0.35f, 0.6f, 0.75f, 0.7f, 0.98f)),
            MarketAsset("Google LLC", "GOOGL", 152.4, -0.4, listOf(0.6f, 0.62f, 0.55f, 0.58f, 0.5f, 0.54f, 0.48f, 0.46f)),
            MarketAsset("Tesla Inc.", "TSLA", 195.2, -2.1, listOf(0.7f, 0.65f, 0.58f, 0.62f, 0.45f, 0.5f, 0.38f, 0.32f)),
            MarketAsset("Amazon.com Inc.", "AMZN", 180.5, 1.2, listOf(0.3f, 0.35f, 0.4f, 0.38f, 0.45f, 0.5f, 0.48f, 0.55f)),
            MarketAsset("Meta Platforms", "META", 495.1, 2.5, listOf(0.2f, 0.3f, 0.28f, 0.45f, 0.5f, 0.65f, 0.6f, 0.78f)),
            MarketAsset("Microsoft Corp.", "MSFT", 420.3, 0.5, listOf(0.5f, 0.52f, 0.51f, 0.55f, 0.53f, 0.58f, 0.56f, 0.62f)),
            MarketAsset("Netflix Inc.", "NFLX", 610.8, -0.8, listOf(0.7f, 0.72f, 0.65f, 0.68f, 0.62f, 0.64f, 0.58f, 0.55f)),
            MarketAsset("Advanced Micro Devices", "AMD", 160.4, 4.2, listOf(0.3f, 0.4f, 0.35f, 0.55f, 0.5f, 0.7f, 0.65f, 0.85f)),
            MarketAsset("Spotify Technology", "SPOT", 300.2, 1.1, listOf(0.4f, 0.42f, 0.45f, 0.43f, 0.48f, 0.52f, 0.5f, 0.56f)),
            MarketAsset("Solana", "SOL", 145.2, 8.7, listOf(0.15f, 0.25f, 0.3f, 0.5f, 0.45f, 0.7f, 0.65f, 0.92f)),
            MarketAsset("Cardano", "ADA", 0.48, -3.5, listOf(0.6f, 0.55f, 0.58f, 0.45f, 0.48f, 0.35f, 0.38f, 0.25f)),
            MarketAsset("Walt Disney Co.", "DIS", 112.4, 0.3, listOf(0.48f, 0.5f, 0.49f, 0.52f, 0.51f, 0.54f, 0.52f, 0.55f)),
            MarketAsset("Nike Inc.", "NKE", 94.6, -1.5, listOf(0.55f, 0.52f, 0.54f, 0.48f, 0.5f, 0.44f, 0.46f, 0.42f)),
            MarketAsset("Coca-Cola Co.", "KO", 61.2, 0.1, listOf(0.5f, 0.51f, 0.5f, 0.52f, 0.51f, 0.53f, 0.52f, 0.54f)),
            MarketAsset("PepsiCo Inc.", "PEP", 168.4, -0.2, listOf(0.54f, 0.53f, 0.55f, 0.52f, 0.53f, 0.51f, 0.52f, 0.50f)),
            MarketAsset("Visa Inc.", "V", 275.8, 1.4, listOf(0.35f, 0.38f, 0.42f, 0.45f, 0.43f, 0.48f, 0.52f, 0.56f)),
            MarketAsset("McDonald's Corp.", "MCD", 267.3, -0.9, listOf(0.65f, 0.62f, 0.64f, 0.58f, 0.6f, 0.55f, 0.57f, 0.53f))
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var seleccionado by remember { mutableStateOf<MarketAsset?>(null) }

    val activosFiltrados = listaActivos.filter {
        it.nombre.contains(searchQuery, ignoreCase = true) ||
                it.simbolo.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {

        if (seleccionado == null) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = { Text("Mercado de Valores", fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        placeholder = { Text("Buscar por nombre o símbolo...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpiar", tint = Color.Gray)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    if (activosFiltrados.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("No se encontraron empresas con ese nombre.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(activosFiltrados) { activo ->
                                AssetRowItem(asset = activo, onSelect = { seleccionado = activo })
                            }
                            item { Spacer(modifier = Modifier.height(80.dp)) }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = seleccionado != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            seleccionado?.let { asset ->
                VentanaDetalleActivo(asset = asset, onBack = { seleccionado = null })
            }
        }
    }
}

@Composable
fun AssetRowItem(asset: MarketAsset, onSelect: () -> Unit) {
    val esPositivo = asset.cambio >= 0
    val colorCambio = if (esPositivo) Color(0xFF10B981) else Color(0xFFEF4444)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(colorCambio.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (esPositivo) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = colorCambio
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    // ¡AQUÍ ESTABA EL ERROR! Cambiado "nobility" por "fontWeight"
                    Text(text = asset.nombre, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = asset.simbolo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "€${String.format(Locale.getDefault(), "%,.2f", asset.precio)}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "${if (esPositivo) "+" else ""}${asset.cambio}%",
                    color = colorCambio,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentanaDetalleActivo(asset: MarketAsset, onBack: () -> Unit) {
    val esPositivo = asset.cambio >= 0
    val colorCambio = if (esPositivo) Color(0xFF10B981) else Color(0xFFEF4444)
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(asset.nombre, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al buscador")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = asset.simbolo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "€${String.format(Locale.getDefault(), "%,.2f", asset.precio)}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colorCambio.copy(alpha = 0.15f),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "${if (esPositivo) "Tendencia Alcista +" else "Tendencia Bajista "}${asset.cambio}%",
                    color = colorCambio,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    CanvasGraficoPremium(puntos = asset.historicoGrafico, esPositivo = esPositivo)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "Operación exitosa: Has invertido en ${asset.nombre}", Toast.LENGTH_LONG).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Invertir en ${asset.simbolo}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CanvasGraficoPremium(puntos: List<Float>, esPositivo: Boolean) {
    val colorEjes = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val colorLinea = if (esPositivo) Color(0xFF10B981) else Color(0xFFEF4444)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val lineas = 4
        for (i in 0..lineas) {
            val y = (height / lineas) * i
            drawLine(color = colorEjes, start = Offset(0f, y), end = Offset(width, y), strokeWidth = 1.5f)
        }

        val path = Path()
        puntos.forEachIndexed { index, porcentaje ->
            val x = (width / (puntos.size - 1)) * index
            val y = height - (height * porcentaje)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        val gradienteRelleno = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = gradienteRelleno,
            brush = Brush.verticalGradient(
                colors = listOf(colorLinea.copy(alpha = 0.3f), Color.Transparent)
            )
        )

        drawPath(
            path = path,
            color = colorLinea,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }
}