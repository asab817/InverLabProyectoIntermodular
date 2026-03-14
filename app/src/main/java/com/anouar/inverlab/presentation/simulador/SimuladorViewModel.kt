package com.anouar.inverlab.presentation.simulador

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SimuladorViewModel : ViewModel() {

    // Variables para mostrar el resultado en la pantalla
    private val _capitalFinal = MutableStateFlow(0.0)
    val capitalFinal: StateFlow<Double> = _capitalFinal

    private val _totalInvertido = MutableStateFlow(0.0)
    val totalInvertido: StateFlow<Double> = _totalInvertido

    private val _beneficio = MutableStateFlow(0.0)
    val beneficio: StateFlow<Double> = _beneficio

    fun calcularInteresCompuesto(
        capitalInicialStr: String,
        aportacionMensualStr: String,
        tasaInteresAnualStr: String,
        aniosStr: String
    ) {
        val capitalInicial = capitalInicialStr.toDoubleOrNull() ?: 0.0
        val aportacionMensual = aportacionMensualStr.toDoubleOrNull() ?: 0.0
        val tasaInteresAnual = tasaInteresAnualStr.toDoubleOrNull() ?: 0.0
        val anios = aniosStr.toIntOrNull() ?: 0

        if (anios <= 0) return

        val mesesTotal = anios * 12
        val interesMensual = (tasaInteresAnual / 100) / 12

        var saldo = capitalInicial
        var invertidoRoto = capitalInicial

        // Bucle mes a mes para el interés compuesto
        for (i in 1..mesesTotal) {
            saldo += aportacionMensual
            invertidoRoto += aportacionMensual
            saldo += saldo * interesMensual
        }

        _capitalFinal.value = saldo
        _totalInvertido.value = invertidoRoto
        _beneficio.value = saldo - invertidoRoto
    }

    fun resetSimulador() {
        _capitalFinal.value = 0.0
        _totalInvertido.value = 0.0
        _beneficio.value = 0.0
    }
}