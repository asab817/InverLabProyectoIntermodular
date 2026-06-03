package com.anouar.inverlab.presentation.simulador

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// NUEVO: Clase de datos para el desglose exacto
data class PuntoProyeccion(
    val anio: Int,
    val totalAportado: Float, // Dinero que salió de tu bolsillo
    val capitalTotal: Float   // Dinero aportado + Intereses generados
)

class SimuladorViewModel : ViewModel() {
    private val _capitalInicial = MutableStateFlow(1000f)
    val capitalInicial: StateFlow<Float> = _capitalInicial

    private val _aportacionMensual = MutableStateFlow(150f)
    val aportacionMensual: StateFlow<Float> = _aportacionMensual

    private val _anios = MutableStateFlow(10f)
    val anios: StateFlow<Float> = _anios

    private val _rentabilidad = MutableStateFlow(8f)
    val rentabilidad: StateFlow<Float> = _rentabilidad

    fun actualizarCapital(valor: Float) { _capitalInicial.value = valor }
    fun actualizarAportacion(valor: Float) { _aportacionMensual.value = valor }
    fun actualizarAnios(valor: Float) { _anios.value = valor }
    fun actualizarRentabilidad(valor: Float) { _rentabilidad.value = valor }

    fun calcularProyeccionDetallada(): List<PuntoProyeccion> {
        val puntos = mutableListOf<PuntoProyeccion>()
        var capitalAcumulado = _capitalInicial.value
        var totalAportado = _capitalInicial.value
        val tasaMensual = (_rentabilidad.value / 100) / 12
        val mesesTotal = (_anios.value * 12).toInt()

        puntos.add(PuntoProyeccion(0, totalAportado, capitalAcumulado))

        for (i in 1..mesesTotal) {
            capitalAcumulado += _aportacionMensual.value
            capitalAcumulado *= (1 + tasaMensual)
            totalAportado += _aportacionMensual.value

            // Guardamos el punto exacto cada vez que pasa un año (12 meses)
            if (i % 12 == 0) {
                puntos.add(PuntoProyeccion(i / 12, totalAportado, capitalAcumulado))
            }
        }
        return puntos
    }
}