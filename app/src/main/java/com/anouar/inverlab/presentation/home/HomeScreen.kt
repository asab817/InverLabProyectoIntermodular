package com.anouar.inverlab.presentation.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anouar.inverlab.data.local.InverLabDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// COLORES PREMIUM
val BgColor = Color(0xFFF0F2F5)
val InverLabBlue = Color(0xFF0B214D)
val CardGradientStart = Color(0xFF143B7A)
val CardGradientEnd = Color(0xFF2665C4)
val GoldGradientStart = Color(0xFFE5C058)
val GoldGradientEnd = Color(0xFFF3E29F)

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

    val context = LocalContext.current
    val db = remember { InverLabDatabase.getDatabase(context) }
    val usuarioDao = remember { db.usuarioDao() }
    val movimientoDao = remember { db.movimientoDao() }

    LaunchedEffect(Unit) {
        viewModel.cargarNombreUsuario(usuarioDao)
        viewModel.cargarDatosFinancieros(movimientoDao)
    }

    Scaffold(
        containerColor = BgColor,
        // ELIMINADA LA BOTTOM BAR FALSA
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToAdd() },
                containerColor = CardGradientEnd,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("InverLab", color = InverLabBlue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    // Dejo solo la campanita, "Cerrar sesión" lo moveremos a Ajustes luego
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = InverLabBlue)
                    }
                }

                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp)) {
                    Text(text = "Hola, $nombreUsuario", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(text = "Tus Finanzas bajo control.", fontSize = 14.sp, color = Color.DarkGray)
                }

                TarjetaCreditoPremium(saldo = saldoTotal)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // GRÁFICO REAL: INGRESOS VS GASTOS
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Balance (Ingresos vs Gastos)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.height(16.dp))
                        GraficoBalancePremium(movimientos = ultimosMovimientos)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Últimos Movimientos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.height(16.dp))

                        if (ultimosMovimientos.isEmpty()) {
                            Text("No hay movimientos.", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                        } else {
                            ultimosMovimientos.take(10).forEachIndexed { index, mov ->
                                // TRUCO PARA QUE NO SE QUEDE PILLADO EL SWIPE
                                var isDismissed by remember(mov.id) { mutableStateOf(false) }

                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { dismissValue ->
                                        if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                            isDismissed = true // Lo ocultamos al instante
                                            viewModel.borrarMovimiento(movimientoDao, mov) // Lo borramos en base de datos
                                            true
                                        } else false
                                    }
                                )

                                if (!isDismissed) {
                                    SwipeToDismissBox(
                                        state = dismissState,
                                        enableDismissFromStartToEnd = false,
                                        backgroundContent = {
                                            val color = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) Color(0xFFE53935) else Color.Transparent
                                            Box(
                                                modifier = Modifier.fillMaxSize().padding(vertical = 8.dp).clip(RoundedCornerShape(12.dp)).background(color).padding(end = 16.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) { Icon(Icons.Default.Delete, "Borrar", tint = Color.White) }
                                        },
                                        content = { MovimientoItemPremium(movimiento = mov) }
                                    )
                                    if (index < ultimosMovimientos.take(10).size - 1) {
                                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun TarjetaCreditoPremium(saldo: Double) {
    val degradado = Brush.linearGradient(listOf(CardGradientStart, CardGradientEnd))
    val saldoAnimado by animateFloatAsState(targetValue = saldo.toFloat(), animationSpec = tween(1500, easing = FastOutSlowInEasing), label = "AnimSaldo")

    Card(
        modifier = Modifier.fillMaxWidth().height(210.dp).shadow(12.dp, RoundedCornerShape(24.dp), spotColor = CardGradientEnd),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(degradado).padding(24.dp)) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Balance total", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)

                Text(text = "€ ${String.format(Locale.getDefault(), "%,.2f", saldoAnimado)}", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column { Text(text = "**** 4092", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp) }
                    Column {
                        Text(text = "Vence", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Text(text = "12/28", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    Box(
                        modifier = Modifier.size(45.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(GoldGradientStart, GoldGradientEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun GraficoBalancePremium(movimientos: List<MovimientoUI>) {
    val totalIngresos = movimientos.filter { it.tipo == "Ingreso" }.sumOf { it.importe }.toFloat()
    val totalGastos = movimientos.filter { it.tipo == "Gasto" }.sumOf { it.importe }.toFloat()
    val totalOperaciones = totalIngresos + totalGastos

    var iniciarAnimacion by remember { mutableStateOf(false) }
    val progresoAnimacion by animateFloatAsState(targetValue = if (iniciarAnimacion) 1f else 0f, animationSpec = tween(1500, easing = FastOutSlowInEasing), label = "AnimGraf")
    LaunchedEffect(movimientos) { iniciarAnimacion = true } // Se reinicia si cambian los datos

    val colorIngreso = Color(0xFF4CAF50)
    val colorGasto = Color(0xFFE53935)

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceAround) {
        // GRAFICO DONUT
        Box(modifier = Modifier.size(130.dp), contentAlignment = Alignment.Center) {
            if (totalOperaciones == 0f) {
                // Si no hay nada, círculo gris
                Canvas(modifier = Modifier.size(130.dp)) {
                    drawArc(color = Color.LightGray, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 35f, cap = StrokeCap.Butt))
                }
                Text("0%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            } else {
                Canvas(modifier = Modifier.size(130.dp)) {
                    var anguloInicio = -90f

                    // Dibujar Ingresos
                    val sweepIngresos = (totalIngresos / totalOperaciones) * 360f * progresoAnimacion
                    drawArc(color = colorIngreso, startAngle = anguloInicio, sweepAngle = sweepIngresos, useCenter = false, style = Stroke(width = 35f, cap = StrokeCap.Butt))
                    anguloInicio += sweepIngresos

                    // Dibujar Gastos
                    val sweepGastos = (totalGastos / totalOperaciones) * 360f * progresoAnimacion
                    drawArc(color = colorGasto, startAngle = anguloInicio, sweepAngle = sweepGastos, useCenter = false, style = Stroke(width = 35f, cap = StrokeCap.Butt))
                }
                Text("100%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }

        // LEYENDA A LA DERECHA
        Column(modifier = Modifier.padding(start = 16.dp)) {
            val porcIngreso = if (totalOperaciones > 0) (totalIngresos / totalOperaciones * 100).toInt() else 0
            val porcGasto = if (totalOperaciones > 0) (totalGastos / totalOperaciones * 100).toInt() else 0

            // Leyenda Ingresos
            Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(colorIngreso))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ingresos ($porcIngreso%)\n€${String.format(Locale.getDefault(), "%.2f", totalIngresos)}", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            // Leyenda Gastos
            Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(colorGasto))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gastos ($porcGasto%)\n€${String.format(Locale.getDefault(), "%.2f", totalGastos)}", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun MovimientoItemPremium(movimiento: MovimientoUI) {
    val esIngreso = movimiento.tipo == "Ingreso"
    val colorIcono = if (esIngreso) Color(0xFF4CAF50) else Color(0xFFE53935)
    val colorBgIcono = if (esIngreso) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val signo = if (esIngreso) "+" else "-"

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Color.White),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colorBgIcono), contentColor = colorIcono) {
                val icon = when {
                    movimiento.titulo.contains("Nómina", ignoreCase = true) -> Icons.Default.Add
                    movimiento.titulo.contains("Super", ignoreCase = true) -> Icons.Default.ShoppingCart
                    else -> if (esIngreso) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown
                }
                Icon(icon, contentDescription = null, modifier = Modifier.padding(10.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = movimiento.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                val formatoFecha = SimpleDateFormat("dd MMM", Locale.getDefault())
                Text(text = formatoFecha.format(Date(movimiento.fecha)), fontSize = 12.sp, color = Color.Gray)
            }
        }
        Text(
            text = "$signo €${String.format(Locale.getDefault(), "%.2f", movimiento.importe)}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (esIngreso) Color(0xFF2E7D32) else Color(0xFFC62828)
        )
    }
}