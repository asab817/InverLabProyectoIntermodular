package com.anouar.inverlab.presentation.plan

import android.widget.Toast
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
    val objetivoDao = remember { db.objetivoDao() } // ¡CORREGIDO AQUÍ! Ya no dará error
    val deudaDao = remember { db.deudaDao() }
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var mostrarDialogoObjetivo by remember { mutableStateOf(false) }
    var mostrarDialogoDeuda by remember { mutableStateOf(false) }

    var inputNombre by remember { mutableStateOf("") }
    var inputCantidad by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        objetivosViewModel.cargarObjetivos(objetivoDao)
        deudasViewModel.cargarDeudas(deudaDao)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Text("Plan Financiero", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("Gestiona tus metas y deudas", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(32.dp))
            }

            // =====================================
            // SECCIÓN: OBJETIVOS
            // =====================================
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mis Objetivos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    IconButton(onClick = {
                        inputNombre = ""
                        inputCantidad = ""
                        mostrarDialogoObjetivo = true
                    }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Añadir", tint = Color(0xFF2665C4))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (objetivos.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Text("No tienes objetivos de ahorro activos.", modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                items(objetivos) { obj ->
                    val progreso = if (obj.cantidad_objetivo > 0) (obj.cantidad_actual / obj.cantidad_objetivo).toFloat().coerceIn(0f, 1f) else 0f
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(obj.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("€${obj.cantidad_objetivo}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2665C4))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { progreso },
                                modifier = Modifier.fillMaxWidth().height(10.dp),
                                color = Color(0xFF10B981),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Ahorrado: €${obj.cantidad_actual} (${(progreso * 100).toInt()}%)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // =====================================
            // SECCIÓN: DEUDAS
            // =====================================
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Préstamos y Deudas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    IconButton(onClick = {
                        inputNombre = ""
                        inputCantidad = ""
                        mostrarDialogoDeuda = true
                    }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Añadir", tint = Color(0xFFE53935))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (deudas.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Text("No tienes deudas registradas.", modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            } else {
                items(deudas) { deuda ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFEBEE),
                                contentColor = Color(0xFFE53935)
                            ) {
                                Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.padding(12.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(deuda.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Pagado: €${deuda.cantidad_pagada}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            Text("€${deuda.cantidad_total}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE53935))
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    // =====================================
    // DIÁLOGO FORMULARIO: NUEVO OBJETIVO
    // =====================================
    if (mostrarDialogoObjetivo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoObjetivo = false },
            title = { Text("Nuevo Objetivo de Ahorro", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = inputNombre, onValueChange = { inputNombre = it }, label = { Text("¿Para qué quieres ahorrar?") }, placeholder = { Text("Ej: Coche, Viaje...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = inputCantidad, onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*\$"))) inputCantidad = it }, label = { Text("¿Cuánto necesitas? (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = inputCantidad.toDoubleOrNull()
                    if (inputNombre.isNotBlank() && cantidad != null && cantidad > 0) {
                        val nuevoObj = ObjetivoAhorro(id_usuario = uid, nombre = inputNombre, cantidad_objetivo = cantidad, cantidad_actual = 0.0)
                        objetivosViewModel.insertarObjetivo(objetivoDao, nuevoObj)
                        mostrarDialogoObjetivo = false
                    } else {
                        Toast.makeText(context, "Rellena los campos correctamente", Toast.LENGTH_SHORT).show()
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2665C4))) { Text("Guardar", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogoObjetivo = false }) { Text("Cancelar") } }
        )
    }

    // =====================================
    // DIÁLOGO FORMULARIO: NUEVA DEUDA
    // =====================================
    if (mostrarDialogoDeuda) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoDeuda = false },
            title = { Text("Registrar Préstamo o Deuda", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = inputNombre, onValueChange = { inputNombre = it }, label = { Text("Concepto o Acreedor") }, placeholder = { Text("Ej: Banco, Hipoteca...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = inputCantidad, onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*\$"))) inputCantidad = it }, label = { Text("Total adeudado (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = inputCantidad.toDoubleOrNull()
                    if (inputNombre.isNotBlank() && cantidad != null && cantidad > 0) {
                        val nuevaDeuda = Deuda(id_usuario = uid, nombre = inputNombre, cantidad_total = cantidad, cantidad_pagada = 0.0)
                        deudasViewModel.insertarDeuda(deudaDao, nuevaDeuda)
                        mostrarDialogoDeuda = false
                    } else {
                        Toast.makeText(context, "Rellena los campos correctamente", Toast.LENGTH_SHORT).show()
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))) { Text("Guardar Deuda", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogoDeuda = false }) { Text("Cancelar") } }
        )
    }
}