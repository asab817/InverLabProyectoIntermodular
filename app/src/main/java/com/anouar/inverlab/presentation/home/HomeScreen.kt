package com.anouar.inverlab.presentation.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anouar.inverlab.data.local.InverLabDatabase
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSignOut: () -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val nombreUsuario by viewModel.nombreUsuario.collectAsState()
    val saldoTotal by viewModel.saldoTotal.collectAsState()
    val ultimosMovimientos by viewModel.ultimosMovimientos.collectAsState()
    val gastosAgrupados by viewModel.gastosPorCategoria.collectAsState()

    val context = LocalContext.current
    val db = remember { InverLabDatabase.getDatabase(context) }
    val usuarioDao = remember { db.usuarioDao() }
    val movimientoDao = remember { db.movimientoDao() }

    LaunchedEffect(Unit) {
        viewModel.cargarNombreUsuario(usuarioDao)
        viewModel.cargarDatosFinancieros(movimientoDao)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumen de tu cuenta", fontWeight = FontWeight.Medium) },
                actions = {
                    IconButton(onClick = { viewModel.cerrarSesion(); onSignOut() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNavigateToAdd() },
                icon = { Icon(Icons.Filled.Add, contentDescription = "Añadir") },
                text = { Text("Movimiento") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "¡Hola, $nombreUsuario!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                TarjetaCreditoPremium(saldo = saldoTotal)
                Spacer(modifier = Modifier.height(32.dp))
            }

            if (gastosAgrupados.isNotEmpty()) {
                item {
                    Text(text = "Análisis de Gastos", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                    GraficoGastos(gastos = gastosAgrupados)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            item {
                Text(text = "Últimos Movimientos", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Desliza a la izquierda para borrar", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))

                if (ultimosMovimientos.isEmpty()) {
                    Text("Aún no tienes movimientos registrados.", color = Color.Gray, modifier = Modifier.padding(top = 16.dp))
                }
            }

            items(ultimosMovimientos, key = { it.id.toString() + it.tipo }) { mov ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { dismissValue ->
                        if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                            viewModel.borrarMovimiento(movimientoDao, mov)
                            true
                        } else {
                            false
                        }
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = {
                        val color = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) Color(0xFFE53935) else Color.Transparent

                        // EL SECRETO DEL DISEÑO ESTÁ AQUÍ: fillMaxSize() y padding calculado
                        Box(
                            modifier = Modifier
                                .fillMaxSize() // Obliga al fondo a ser igual de alto que la tarjeta
                                .padding(vertical = 6.dp) // Mismo margen vertical que la tarjeta
                                .clip(RoundedCornerShape(16.dp))
                                .background(color)
                                .padding(end = 28.dp), // Empuja la papelera 28 píxeles hacia la izquierda
                            contentAlignment = Alignment.CenterEnd // Centrado perfecto verticalmente y a la derecha
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp) // Un tamaño de icono más elegante
                            )
                        }
                    },
                    content = {
                        MovimientoItem(movimiento = mov)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

// -------------------------------------------------------------
// COMPONENTE: GRÁFICO CIRCULAR ANIMADO
// -------------------------------------------------------------
@Composable
fun GraficoGastos(gastos: List<GastoCategoria>) {
    val totalGastos = gastos.sumOf { it.total.toDouble() }.toFloat()
    var iniciarAnimacion by remember { mutableStateOf(false) }
    val progresoAnimacion by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "AnimacionGrafico"
    )

    LaunchedEffect(Unit) { iniciarAnimacion = true }
    val colores = listOf(Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFF00897B), Color(0xFFF4511E))

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Row(modifier = Modifier.padding(24.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(120.dp)) {
                    var anguloInicio = -90f
                    gastos.forEachIndexed { index, gasto ->
                        val sweepAngle = ((gasto.total / totalGastos) * 360f) * progresoAnimacion
                        val color = colores[index % colores.size]
                        drawArc(color = color, startAngle = anguloInicio, sweepAngle = sweepAngle, useCenter = false, style = Stroke(width = 40f, cap = StrokeCap.Butt))
                        anguloInicio += ((gasto.total / totalGastos) * 360f)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total", fontSize = 12.sp, color = Color.Gray)
                    Text("€${(totalGastos * progresoAnimacion).toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(modifier = Modifier.padding(start = 24.dp)) {
                gastos.take(4).forEachIndexed { index, gasto ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(50)).background(colores[index % colores.size]))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = gasto.nombre, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = "€${String.format(Locale.getDefault(), "%.2f", gasto.total)}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// COMPONENTE: TARJETA DE CRÉDITO ANIMADA
// -------------------------------------------------------------
@Composable
fun TarjetaCreditoPremium(saldo: Double) {
    val degradado = Brush.linearGradient(colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)))
    val saldoAnimado by animateFloatAsState(targetValue = saldo.toFloat(), animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing), label = "AnimacionSaldo")

    Card(modifier = Modifier.fillMaxWidth().height(220.dp).shadow(16.dp, RoundedCornerShape(24.dp)), shape = RoundedCornerShape(24.dp)) {
        Box(modifier = Modifier.fillMaxSize().background(degradado).padding(24.dp)) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(45.dp, 30.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFFFFD700).copy(alpha = 0.8f)))
                    Text(text = "InverLab", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, fontStyle = FontStyle.Italic)
                }
                Column {
                    Text(text = "Saldo Disponible", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "€ ${String.format(Locale.getDefault(), "%.2f", saldoAnimado)}", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text(text = "**** **** **** 4092", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp, letterSpacing = 2.sp)
                    Text(text = "12/28", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// COMPONENTE: FILA DE MOVIMIENTO
// -------------------------------------------------------------
@Composable
fun MovimientoItem(movimiento: MovimientoUI) {
    val esIngreso = movimiento.tipo == "Ingreso"
    val color = if (esIngreso) Color(0xFF4CAF50) else Color(0xFFE53935)
    val signo = if (esIngreso) "+" else "-"
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(50)).background(color))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = movimiento.titulo, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(text = "$signo €${String.format(Locale.getDefault(), "%.2f", movimiento.importe)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
    }
}