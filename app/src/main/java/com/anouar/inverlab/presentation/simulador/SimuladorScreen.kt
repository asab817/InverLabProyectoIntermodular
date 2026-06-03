package com.anouar.inverlab.presentation.simulador

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun SimuladorScreen(
    viewModel: SimuladorViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val capital by viewModel.capitalInicial.collectAsState()
    val aportacion by viewModel.aportacionMensual.collectAsState()
    val anios by viewModel.anios.collectAsState()
    val rentabilidad by viewModel.rentabilidad.collectAsState()

    val proyeccion = viewModel.calcularProyeccionDetallada()
    val ultimoPunto = proyeccion.lastOrNull() ?: PuntoProyeccion(0, 0f, 0f)

    val saldoFinal = ultimoPunto.capitalTotal
    val aportadoTotal = ultimoPunto.totalAportado
    val interesesGenerados = saldoFinal - aportadoTotal

    // Variables de estado para los campos de texto
    var capitalStr by remember { mutableStateOf(capital.toInt().toString()) }
    var aportacionStr by remember { mutableStateOf(aportacion.toInt().toString()) }
    var aniosStr by remember { mutableStateOf(anios.toInt().toString()) }
    var rentabilidadStr by remember { mutableStateOf(rentabilidad.toInt().toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Simulador Avanzado", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text("Descubre la magia del interés compuesto.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

        Spacer(modifier = Modifier.height(24.dp))

        // TARJETA DE RESUMEN PREMIUM
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Patrimonio Final Estimado", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Text(
                    text = "€ ${String.format(Locale.getDefault(), "%,.2f", saldoFinal)}",
                    fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF10B981)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // DESGLOSE (Aportaciones vs Intereses)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.Gray.copy(alpha = 0.5f)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tu esfuerzo", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                        Text("€${String.format(Locale.getDefault(), "%,.0f", aportadoTotal)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Intereses", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF10B981)))
                        }
                        Text("+ €${String.format(Locale.getDefault(), "%,.0f", interesesGenerados)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF10B981))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // GRÁFICO CANVAS DUAL (Se mantiene idéntico)
                GraficoSimuladorPremium(puntos = proyeccion)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // CONTROLES MANUALES (Campos de Texto)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = capitalStr,
                onValueChange = {
                    capitalStr = it
                    it.toFloatOrNull()?.let { valor -> viewModel.actualizarCapital(valor) }
                },
                label = { Text("Capital Inicial (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = aportacionStr,
                onValueChange = {
                    aportacionStr = it
                    it.toFloatOrNull()?.let { valor -> viewModel.actualizarAportacion(valor) }
                },
                label = { Text("Aportación Mensual (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = aniosStr,
                onValueChange = {
                    aniosStr = it
                    it.toFloatOrNull()?.let { valor -> viewModel.actualizarAnios(valor) }
                },
                label = { Text("Años de Inversión") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = rentabilidadStr,
                onValueChange = {
                    rentabilidadStr = it
                    it.toFloatOrNull()?.let { valor -> viewModel.actualizarRentabilidad(valor) }
                },
                label = { Text("Rentabilidad Anual (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun GraficoSimuladorPremium(puntos: List<PuntoProyeccion>) {
    if (puntos.isEmpty()) return

    Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxValor = puntos.maxOfOrNull { it.capitalTotal } ?: 1f
            val anchoPaso = size.width / (puntos.size - 1).coerceAtLeast(1)

            val pathTotal = Path()
            val pathAportado = Path()

            puntos.forEachIndexed { index, punto ->
                val x = index * anchoPaso
                val yTotal = size.height - ((punto.capitalTotal / maxValor) * size.height)
                val yAportado = size.height - ((punto.totalAportado / maxValor) * size.height)

                if (index == 0) {
                    pathTotal.moveTo(x, yTotal)
                    pathAportado.moveTo(x, yAportado)
                } else {
                    pathTotal.lineTo(x, yTotal)
                    pathAportado.lineTo(x, yAportado)
                }
            }

            // 1. DIBUJAR SOMBREADO DEGRADADO DEBAJO DE LA CURVA TOTAL
            val fillPath = Path().apply {
                addPath(pathTotal)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF10B981).copy(alpha = 0.3f), Color.Transparent)
                )
            )

            // 2. LÍNEA PUNTEADA PARA EL ESFUERZO REAL (Aportaciones)
            drawPath(
                path = pathAportado,
                color = Color.Gray.copy(alpha = 0.5f),
                style = Stroke(
                    width = 4f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)
                )
            )

            // 3. LÍNEA SÓLIDA VERDE PARA EL CRECIMIENTO TOTAL
            drawPath(
                path = pathTotal,
                color = Color(0xFF10B981),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
        }
    }
}