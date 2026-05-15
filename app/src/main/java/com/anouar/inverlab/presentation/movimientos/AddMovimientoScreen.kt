package com.anouar.inverlab.presentation.movimientos

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMovimientoScreen(
    viewModel: AddMovimientoViewModel,
    onNavigateBack: () -> Unit
) {
    val guardadoExitoso by viewModel.guardadoExitoso.collectAsState()

    // Estados visuales de la pantalla
    var isIncome by remember { mutableStateOf(false) } // false = Gasto, true = Ingreso
    var importe by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var desplegableExpandido by remember { mutableStateOf(false) }

    // Listas de categorías predefinidas
    val categoriasIngreso = listOf("Nómina", "Bizum", "Ventas", "Inversiones", "Otros Ingresos")
    val categoriasGasto = listOf("Supermercado", "Ocio", "Transporte", "Hogar", "Facturas", "Otros Gastos")
    val currentCategories = if (isIncome) categoriasIngreso else categoriasGasto

    var selectedCategory by remember(isIncome) { mutableStateOf("") }

    val context = LocalContext.current
    val dao = remember { InverLabDatabase.getDatabase(context).movimientoDao() }

    // Reaccionar cuando se guarda con éxito
    LaunchedEffect(guardadoExitoso) {
        if (guardadoExitoso) {
            Toast.makeText(context, "Movimiento guardado con éxito", Toast.LENGTH_SHORT).show()
            viewModel.resetEstado()
            onNavigateBack() // Vuelve al Home (y como Room es reactivo, verás el saldo actualizarse solo)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Movimiento", fontWeight = FontWeight.Bold, color = Color(0xFF2D2D3A)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color(0xFF2D2D3A))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF9F9FF))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F9FF))
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            // 1. SELECTOR GASTO / INGRESO (Rojo y Verde)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f).height(50.dp).clickable { isIncome = false },
                    shape = RoundedCornerShape(12.dp),
                    color = if (!isIncome) Color(0xFFEF4444).copy(alpha = 0.15f) else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (!isIncome) Color(0xFFEF4444) else Color.LightGray)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("Gasto", color = if (!isIncome) Color(0xFFEF4444) else Color.Gray, fontWeight = FontWeight.Bold) }
                }

                Surface(
                    modifier = Modifier.weight(1f).height(50.dp).clickable { isIncome = true },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isIncome) Color(0xFF10B981).copy(alpha = 0.15f) else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isIncome) Color(0xFF10B981) else Color.LightGray)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("Ingreso", color = if (isIncome) Color(0xFF10B981) else Color.Gray, fontWeight = FontWeight.Bold) }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 2. CAMPO IMPORTE
            OutlinedTextField(
                value = importe,
                onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*\$"))) importe = it },
                label = { Text("Importe (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF5E35B1), unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 3. MENÚ DESPLEGABLE INTELIGENTE (Concepto/Categoría)
            ExposedDropdownMenuBox(
                expanded = desplegableExpandido,
                onExpandedChange = { desplegableExpandido = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true, // Fuerza a que tengan que pulsar para ver el menú
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = desplegableExpandido) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF5E35B1), unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                )

                ExposedDropdownMenu(
                    expanded = desplegableExpandido,
                    onDismissRequest = { desplegableExpandido = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    currentCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category, color = Color(0xFF2D2D3A)) },
                            onClick = {
                                selectedCategory = category
                                desplegableExpandido = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. CAMPO DESCRIPCIÓN (Tu modelo de BD lo usa)
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF5E35B1), unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
            )

            Spacer(modifier = Modifier.weight(1f))

            // 5. BOTÓN GUARDAR (Bloqueado hasta que estén los datos)
            val isFormValid = importe.isNotBlank() && selectedCategory.isNotBlank()

            Button(
                onClick = {
                    if (isFormValid) {
                        val tipo = if (isIncome) "Ingreso" else "Gasto"
                        // LLAMADA A TU FUNCIÓN REAL
                        viewModel.guardarMovimiento(dao, tipo, importe, selectedCategory, descripcion)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E35B1), disabledContainerColor = Color.LightGray)
            ) {
                Text("Guardar Movimiento", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isFormValid) Color.White else Color.DarkGray)
            }
        }
    }
}