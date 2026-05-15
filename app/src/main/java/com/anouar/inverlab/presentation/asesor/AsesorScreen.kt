package com.anouar.inverlab.presentation.asesor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anouar.inverlab.presentation.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsesorScreen(
    asesorViewModel: AsesorViewModel,
    homeViewModel: HomeViewModel
) {
    var textoInput by remember { mutableStateOf("") }
    val respuestaIA by asesorViewModel.respuesta.collectAsState()
    val isLoading by asesorViewModel.isLoading.collectAsState()
    val saldoActual by homeViewModel.saldoTotal.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF9F9FF)).padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Asesor Inteligente", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D3A), modifier = Modifier.padding(bottom = 16.dp, top = 16.dp))

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // Burbuja de bienvenida
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8E0FF)), shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Star, contentDescription = "IA", tint = Color(0xFF5E35B1))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("¡Hola! Soy la Inteligencia Artificial de InverLab. Veo que tienes un saldo de €$saldoActual. ¿En qué te puedo asesorar hoy?", color = Color(0xFF311B5E))
                }
            }

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp), color = Color(0xFF5E35B1))
            } else if (respuestaIA != null) {
                // Burbuja de respuesta
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp), shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)) {
                    Text(text = respuestaIA!!, modifier = Modifier.padding(16.dp), color = Color(0xFF2D2D3A), lineHeight = 22.sp)
                }
            }
        }

        // Barra inferior
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = textoInput, onValueChange = { textoInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ej: ¿Debería invertir en bolsa?") },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF5E35B1), unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (textoInput.isNotBlank()) {
                        asesorViewModel.enviarPregunta(textoInput, saldoActual)
                        textoInput = ""
                    }
                },
                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(25.dp)).background(Color(0xFF5E35B1))
            ) {
                Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color.White)
            }
        }
    }
}