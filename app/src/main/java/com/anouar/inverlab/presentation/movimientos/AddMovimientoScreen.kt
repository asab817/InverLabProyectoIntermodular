package com.anouar.inverlab.presentation.movimientos

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.anouar.inverlab.data.local.InverLabDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMovimientoScreen(
    viewModel: AddMovimientoViewModel,
    onNavigateBack: () -> Unit
) {
    val guardadoExitoso by viewModel.guardadoExitoso.collectAsState()

    var tipoMovimiento by remember { mutableStateOf("Gasto") }
    var importe by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    // NUEVO: Variables para controlar el desplegable
    var desplegableExpandido by remember { mutableStateOf(false) }

    // NUEVO: Listas de categorías predefinidas
    val categoriasIngreso = listOf("Nómina", "Bizum", "Ventas", "Regalos", "Otros Ingresos")
    val categoriasGasto = listOf("Alimentación", "Ocio", "Transporte", "Hogar", "Facturas", "Otros Gastos")

    // Calculamos qué lista mostrar según el tipo seleccionado
    val opcionesCategoria = if (tipoMovimiento == "Ingreso") categoriasIngreso else categoriasGasto

    val context = LocalContext.current
    val dao = remember { InverLabDatabase.getDatabase(context).movimientoDao() }

    // Efecto para vaciar la categoría elegida si el usuario cambia de Ingreso a Gasto
    LaunchedEffect(tipoMovimiento) {
        categoria = ""
        desplegableExpandido = false
    }

    LaunchedEffect(guardadoExitoso) {
        if (guardadoExitoso) {
            Toast.makeText(context, "Movimiento guardado", Toast.LENGTH_SHORT).show()
            viewModel.resetEstado()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Movimiento") },
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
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
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                FilterChip(selected = tipoMovimiento == "Ingreso", onClick = { tipoMovimiento = "Ingreso" }, label = { Text("Ingreso") })
                Spacer(modifier = Modifier.width(16.dp))
                FilterChip(selected = tipoMovimiento == "Gasto", onClick = { tipoMovimiento = "Gasto" }, label = { Text("Gasto") })
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = importe,
                onValueChange = { importe = it },
                label = { Text("Importe (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // NUEVO: Menú Desplegable (Dropdown) de Categorías
            ExposedDropdownMenuBox(
                expanded = desplegableExpandido,
                onExpandedChange = { desplegableExpandido = !desplegableExpandido }
            ) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = {}, // No dejamos que escriba a mano
                    readOnly = true,    // Solo lectura para forzar el menú
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = desplegableExpandido) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = desplegableExpandido,
                    onDismissRequest = { desplegableExpandido = false }
                ) {
                    opcionesCategoria.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                categoria = opcion
                                desplegableExpandido = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.guardarMovimiento(dao, tipoMovimiento, importe, categoria, descripcion) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar $tipoMovimiento")
            }
        }
    }
}