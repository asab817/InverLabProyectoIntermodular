package com.anouar.inverlab.presentation.asesor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anouar.inverlab.data.local.InverLabDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsesorScreen(viewModel: AsesorViewModel) {
    val mensajes by viewModel.mensajes.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    var textoInput by remember { mutableStateOf("") }

    // Obtenemos la BD para pasársela a la IA
    val context = LocalContext.current
    val db = remember { InverLabDatabase.getDatabase(context) }
    val dao = remember { db.movimientoDao() }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Text(
            text = "Asesor Inteligente (Gemini AI)",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(20.dp)
        )

        // Chat
        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(mensajes) { mensaje ->
                val alineacion = if (mensaje.esUsuario) Alignment.CenterEnd else Alignment.CenterStart
                val colorFondo = if (mensaje.esUsuario) Color(0xFF2665C4) else MaterialTheme.colorScheme.surfaceVariant
                val colorTexto = if (mensaje.esUsuario) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = alineacion) {
                    Text(
                        text = mensaje.texto,
                        color = colorTexto,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(colorFondo)
                            .padding(12.dp)
                            .widthIn(max = 280.dp)
                    )
                }
            }
            if (cargando) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Barra inferior de texto
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textoInput,
                onValueChange = { textoInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Pregunta sobre tu dinero...") },
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = {
                    if (!cargando) {
                        viewModel.enviarMensaje(textoInput, dao)
                        textoInput = ""
                    }
                },
                containerColor = Color(0xFF2665C4),
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Enviar")
            }
        }
    }
}