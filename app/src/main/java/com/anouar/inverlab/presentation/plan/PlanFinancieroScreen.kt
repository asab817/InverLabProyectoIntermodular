package com.anouar.inverlab.presentation.plan

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anouar.inverlab.data.local.InverLabDatabase
import com.anouar.inverlab.domain.model.Deuda
import com.anouar.inverlab.domain.model.ObjetivoAhorro
import com.anouar.inverlab.presentation.deudas.DeudasViewModel
import com.anouar.inverlab.presentation.objetivos.ObjetivosViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanFinancieroScreen(
    objetivosViewModel: ObjetivosViewModel,
    deudasViewModel: DeudasViewModel
) {
    val objetivos by objetivosViewModel.objetivos.collectAsState()
    val deudas by deudasViewModel.deudas.collectAsState()

    val context = LocalContext.current
    val db = remember { InverLabDatabase.getDatabase(context) }
    val objetivoDao = remember { db.objetivoDao() }
    val deudaDao = remember { db.deudaDao() }
    val movimientoDao = remember { db.movimientoDao() } // NUEVO: Extraemos el DAO de movimientos
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var mostrarDialogoObjetivo by remember { mutableStateOf(false) }
    var mostrarDialogoDeuda by remember { mutableStateOf(false) }

    var objetivoAAportar by remember { mutableStateOf<ObjetivoAhorro?>(null) }
    var deudaAPagar by remember { mutableStateOf<Deuda?>(null) }

    var metaConseguida by remember { mutableStateOf<String?>(null) }
    var deudaLiquidada by remember { mutableStateOf<String?>(null) }

    var inputNombre by remember { mutableStateOf("") }
    var inputCantidad by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        objetivosViewModel.cargarObjetivos(objetivoDao)
        deudasViewModel.cargarDeudas(deudaDao)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 24.dp)) {
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Text("Plan Financiero", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("Gestiona tus metas y deudas", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(32.dp))
            }

            // ================= OBJETIVOS =================
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mis Objetivos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    IconButton(onClick = { inputNombre = ""; inputCantidad = ""; mostrarDialogoObjetivo = true }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Añadir", tint = Color(0xFF2665C4))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (objetivos.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Text("No tienes objetivos activos.", modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                items(objetivos) { obj ->
                    val progresoReal = if (obj.cantidad_objetivo > 0) (obj.cantidad_actual / obj.cantidad_objetivo).toFloat().coerceIn(0f, 1f) else 0f
                    val progresoAnimado by animateFloatAsState(targetValue = progresoReal, animationSpec = tween(1000), label = "ProgObj")
                    val yaConseguido = obj.cantidad_actual >= obj.cantidad_objetivo

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable(enabled = !yaConseguido) { objetivoAAportar = obj },
                        colors = CardDefaults.cardColors(containerColor = if (yaConseguido) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(obj.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("€${obj.cantidad_objetivo}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2665C4))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(progress = { progresoAnimado }, modifier = Modifier.fillMaxWidth().height(10.dp), color = Color(0xFF10B981), trackColor = MaterialTheme.colorScheme.surfaceVariant, strokeCap = StrokeCap.Round)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ahorrado: €${obj.cantidad_actual} (${(progresoAnimado * 100).toInt()}%)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                if (yaConseguido) Text("¡Completado! 🎉", fontSize = 12.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                                else Text("Toca para aportar", fontSize = 12.sp, color = Color(0xFF2665C4), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // ================= DEUDAS =================
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Préstamos y Deudas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    IconButton(onClick = { inputNombre = ""; inputCantidad = ""; mostrarDialogoDeuda = true }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Añadir", tint = Color(0xFFE53935))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (deudas.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Text("No tienes deudas.", modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            } else {
                items(deudas) { deuda ->
                    val progresoReal = if (deuda.cantidad_total > 0) (deuda.cantidad_pagada / deuda.cantidad_total).toFloat().coerceIn(0f, 1f) else 0f
                    val progresoAnimado by animateFloatAsState(targetValue = progresoReal, animationSpec = tween(1000), label = "ProgDeuda")
                    val yaPagado = deuda.cantidad_pagada >= deuda.cantidad_total

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable(enabled = !yaPagado) { deudaAPagar = deuda },
                        colors = CardDefaults.cardColors(containerColor = if (yaPagado) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(12.dp), color = if (yaPagado) Color(0xFFC8E6C9) else Color(0xFFFFEBEE), contentColor = if (yaPagado) Color(0xFF2E7D32) else Color(0xFFE53935)) {
                                        Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.padding(8.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(deuda.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("€${deuda.cantidad_total}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (yaPagado) Color(0xFF2E7D32) else Color(0xFFE53935))
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            LinearProgressIndicator(progress = { progresoAnimado }, modifier = Modifier.fillMaxWidth().height(10.dp), color = if (yaPagado) Color(0xFF10B981) else Color(0xFFE53935), trackColor = MaterialTheme.colorScheme.surfaceVariant, strokeCap = StrokeCap.Round)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Pagado: €${deuda.cantidad_pagada} (${(progresoAnimado * 100).toInt()}%)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                if (yaPagado) Text("¡Saldada! 💪", fontSize = 12.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                                else Text("Toca para amortizar", fontSize = 12.sp, color = Color(0xFFE53935), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    // ================= DIÁLOGOS DE PAGO/AHORRO =================
    objetivoAAportar?.let { objetivo ->
        var aportacionStr by remember { mutableStateOf("") }
        val restante = objetivo.cantidad_objetivo - objetivo.cantidad_actual

        AlertDialog(
            onDismissRequest = { objetivoAAportar = null },
            title = { Text(text = "Aportar a: ${objetivo.nombre}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Faltan: €$restante", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = aportacionStr, onValueChange = { aportacionStr = it }, label = { Text("Cantidad a inyectar (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = aportacionStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                    if (cantidad > 0) {
                        val nuevoTotal = objetivo.cantidad_actual + cantidad
                        if (nuevoTotal >= objetivo.cantidad_objetivo && objetivo.cantidad_actual < objetivo.cantidad_objetivo) metaConseguida = objetivo.nombre
                        // PASAMOS EL MOVIMIENTODAO AQUÍ
                        objetivosViewModel.aportarDinero(objetivoDao, movimientoDao, objetivo, cantidad)
                        objetivoAAportar = null
                    } else Toast.makeText(context, "Introduce una cantidad válida", Toast.LENGTH_SHORT).show()
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))) { Text("Aportar Dinero", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { objetivoAAportar = null }) { Text("Cancelar") } }
        )
    }

    deudaAPagar?.let { deuda ->
        var pagoStr by remember { mutableStateOf("") }
        val restante = deuda.cantidad_total - deuda.cantidad_pagada

        AlertDialog(
            onDismissRequest = { deudaAPagar = null },
            title = { Text(text = "Amortizar: ${deuda.nombre}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Deuda restante: €$restante", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = pagoStr, onValueChange = { pagoStr = it }, label = { Text("Cantidad a pagar (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = pagoStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                    if (cantidad > 0) {
                        val nuevoPagado = deuda.cantidad_pagada + cantidad
                        if (nuevoPagado >= deuda.cantidad_total && deuda.cantidad_pagada < deuda.cantidad_total) deudaLiquidada = deuda.nombre
                        // PASAMOS EL MOVIMIENTODAO AQUÍ
                        deudasViewModel.pagarDeuda(deudaDao, movimientoDao, deuda, cantidad)
                        deudaAPagar = null
                    } else Toast.makeText(context, "Introduce una cantidad válida", Toast.LENGTH_SHORT).show()
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))) { Text("Pagar Deuda", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { deudaAPagar = null }) { Text("Cancelar") } }
        )
    }

    // ================= CELEBRACIONES =================
    metaConseguida?.let { nombreMeta ->
        AlertDialog(
            onDismissRequest = { metaConseguida = null }, icon = { Text("🎉", fontSize = 48.sp) },
            title = { Text("¡Objetivo Alcanzado!", fontWeight = FontWeight.Bold, color = Color(0xFF10B981)) },
            text = { Text("¡Enhorabuena! Has ahorrado todo el dinero para: $nombreMeta.") },
            confirmButton = { Button(onClick = { metaConseguida = null }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))) { Text("¡Genial!", color = Color.White) } }
        )
    }

    deudaLiquidada?.let { nombreDeuda ->
        AlertDialog(
            onDismissRequest = { deudaLiquidada = null }, icon = { Text("💪", fontSize = 48.sp) },
            title = { Text("¡Deuda Liquidada!", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32)) },
            text = { Text("¡Te has librado de la deuda: $nombreDeuda!") },
            confirmButton = { Button(onClick = { deudaLiquidada = null }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) { Text("¡Qué alivio!", color = Color.White) } }
        )
    }

    // ================= CREACIÓN =================
    if (mostrarDialogoObjetivo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoObjetivo = false },
            title = { Text("Nuevo Objetivo de Ahorro", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = inputNombre, onValueChange = { inputNombre = it }, label = { Text("¿Para qué quieres ahorrar?") }, singleLine = true)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = inputCantidad, onValueChange = { inputCantidad = it }, label = { Text("¿Cuánto necesitas? (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = inputCantidad.toDoubleOrNull()
                    if (inputNombre.isNotBlank() && cantidad != null && cantidad > 0) {
                        objetivosViewModel.insertarObjetivo(objetivoDao, ObjetivoAhorro(id_usuario = uid, nombre = inputNombre, cantidad_objetivo = cantidad, cantidad_actual = 0.0))
                        mostrarDialogoObjetivo = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2665C4))) { Text("Guardar", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogoObjetivo = false }) { Text("Cancelar") } }
        )
    }

    if (mostrarDialogoDeuda) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoDeuda = false },
            title = { Text("Registrar Préstamo o Deuda", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = inputNombre, onValueChange = { inputNombre = it }, label = { Text("Concepto o Acreedor") }, singleLine = true)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = inputCantidad, onValueChange = { inputCantidad = it }, label = { Text("Total adeudado (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = inputCantidad.toDoubleOrNull()
                    if (inputNombre.isNotBlank() && cantidad != null && cantidad > 0) {
                        deudasViewModel.insertarDeuda(deudaDao, Deuda(id_usuario = uid, nombre = inputNombre, cantidad_total = cantidad, cantidad_pagada = 0.0))
                        mostrarDialogoDeuda = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))) { Text("Guardar Deuda", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogoDeuda = false }) { Text("Cancelar") } }
        )
    }
}