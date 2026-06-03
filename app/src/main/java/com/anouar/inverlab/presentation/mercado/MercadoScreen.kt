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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MercadoScreen(viewModel: MercadoViewModel) {
    val listaActivos by viewModel.activos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todos") }
    var seleccionado by remember { mutableStateOf<MarketAsset?>(null) }

    val categorias = listOf("Todos", "Favoritos", "Tecnología", "Cripto", "Consumo", "Finanzas", "Salud", "Automoción", "Ocio", "Energía")

    val activosFiltrados = listaActivos.filter { asset ->
        val coincideTexto = asset.nombre.contains(searchQuery, ignoreCase = true) || asset.simbolo.contains(searchQuery, ignoreCase = true)
        val coincideCategoria = when (categoriaSeleccionada) {
            "Todos" -> true
            "Favoritos" -> asset.esFavorito
            else -> asset.categoria == categoriaSeleccionada
        }
        coincideTexto && coincideCategoria
    }

    val topTendencias = listaActivos.sortedByDescending { it.cambio }.take(5)

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (seleccionado == null) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = { Text("Mercado Global", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp) },
                        actions = {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.padding(end = 16.dp).size(24.dp), strokeWidth = 2.dp)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            ) { paddingValues ->
                Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        placeholder = { Text("Buscar empresa o símbolo...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "Limpiar") }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        items(categorias) { categoria ->
                            FilterChip(
                                selected = categoriaSeleccionada == categoria,
                                onClick = { categoriaSeleccionada = categoria },
                                label = { Text(categoria, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp)) {

                        if (searchQuery.isEmpty() && categoriaSeleccionada == "Todos") {
                            item {
                                Text("Top Tendencias de Hoy", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                Spacer(modifier = Modifier.height(12.dp))

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    items(topTendencias) { tendencia ->
                                        TopTendenciaCard(asset = tendencia, onClick = { seleccionado = tendencia })
                                    }
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                                Text("Listado general", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        if (activosFiltrados.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                    Text("No se encontraron activos.", color = Color.Gray)
                                }
                            }
                        } else {
                            items(activosFiltrados, key = { it.simbolo }) { activo ->
                                AssetRowItemPremium(
                                    asset = activo,
                                    onSelect = { seleccionado = activo },
                                    onToggleFavorite = { viewModel.toggleFavorito(activo.simbolo) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(80.dp)) }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = seleccionado != null, enter = fadeIn(), exit = fadeOut()) {
            seleccionado?.let { asset -> VentanaDetalleActivo(asset = asset, onBack = { seleccionado = null }) }
        }
    }
}

@Composable
fun TopTendenciaCard(asset: MarketAsset, onClick: () -> Unit) {
    val colorLinea = Color(0xFF10B981)

    Card(
        modifier = Modifier.width(160.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(asset.simbolo, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Surface(color = colorLinea.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                    Text("+${asset.cambio}%", color = colorLinea, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("€${String.format(Locale.getDefault(), "%,.2f", asset.precio)}", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Box(modifier = Modifier.fillMaxWidth().height(40.dp).padding(top = 8.dp)) {
                CanvasGraficoPremium(puntos = asset.historicoGrafico, esPositivo = true, strokeWidth = 3f)
            }
        }
    }
}

@Composable
fun AssetRowItemPremium(asset: MarketAsset, onSelect: () -> Unit, onToggleFavorite: () -> Unit) {
    val esPositivo = asset.cambio >= 0
    val colorCambio = if (esPositivo) Color(0xFF10B981) else Color(0xFFEF4444)

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colorCambio.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = if (esPositivo) Icons.Default.TrendingUp else Icons.Default.TrendingDown, contentDescription = null, tint = colorCambio)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = asset.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    Text(text = "${asset.simbolo} • ${asset.categoria}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(text = "€${String.format(Locale.getDefault(), "%,.2f", asset.precio)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "${if (esPositivo) "+" else ""}${asset.cambio}%", color = colorCambio, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.padding(start = 8.dp)) {
                Icon(
                    imageVector = if (asset.esFavorito) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (asset.esFavorito) Color(0xFFE5C058) else Color.Gray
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
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al buscador") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "${asset.simbolo} • ${asset.categoria}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "€${String.format(Locale.getDefault(), "%,.2f", asset.precio)}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)

            Surface(shape = RoundedCornerShape(12.dp), color = colorCambio.copy(alpha = 0.15f), modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "${if (esPositivo) "Tendencia Alcista +" else "Tendencia Bajista "}${asset.cambio}%",
                    color = colorCambio, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f).shadow(4.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    CanvasGraficoPremium(puntos = asset.historicoGrafico, esPositivo = esPositivo, strokeWidth = 6f)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { Toast.makeText(context, "Operación simulada: Has invertido en ${asset.nombre}", Toast.LENGTH_LONG).show() },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Simular Inversión en ${asset.simbolo}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CanvasGraficoPremium(puntos: List<Float>, esPositivo: Boolean, strokeWidth: Float = 6f) {
    val colorEjes = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val colorLinea = if (esPositivo) Color(0xFF10B981) else Color(0xFFEF4444)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        if (strokeWidth > 3f) {
            val lineas = 4
            for (i in 0..lineas) {
                val y = (height / lineas) * i
                drawLine(color = colorEjes, start = Offset(0f, y), end = Offset(width, y), strokeWidth = 1.5f)
            }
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
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}