package com.anouar.inverlab.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.MovimientoDao
import com.anouar.inverlab.data.local.UsuarioDao
import com.anouar.inverlab.domain.model.Gasto
import com.anouar.inverlab.domain.model.Ingreso
import com.anouar.inverlab.domain.model.Usuario
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// DEFINICIÓN DE TUS CLASES DE UI (Las mismas de tu proyecto base)
data class MovimientoUI(
    val id: Int,
    val titulo: String,
    val importe: Double,
    val tipo: String, // "Ingreso" o "Gasto"
    val fecha: Long
)

data class GastoCategoria(
    val nombre: String,
    val total: Float
)

class HomeViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    // TUS VARIABLES REALES DEL PROYECTO
    private val _nombreUsuario = MutableStateFlow("Cargando...")
    val nombreUsuario: StateFlow<String> = _nombreUsuario

    private val _saldoTotal = MutableStateFlow(0.0)
    val saldoTotal: StateFlow<Double> = _saldoTotal

    private val _ultimosMovimientos = MutableStateFlow(emptyList<MovimientoUI>())
    val ultimosMovimientos: StateFlow<List<MovimientoUI>> = _ultimosMovimientos

    private val _gastosPorCategoria = MutableStateFlow(emptyList<GastoCategoria>())
    val gastosPorCategoria: StateFlow<List<GastoCategoria>> = _gastosPorCategoria

    // TUS FUNCIONES REALES DEL PROYECTO
    fun cargarNombreUsuario(dao: UsuarioDao) {
        val user = auth.currentUser
        if (user != null) {
            viewModelScope.launch {
                val usuarioLocal = dao.obtenerUsuario(user.uid)
                if (usuarioLocal != null) {
                    _nombreUsuario.value = usuarioLocal.nombre
                } else {
                    val email = user.email ?: ""
                    val nombreExtraido = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                    val nombreFinal = nombreExtraido.ifEmpty { "Usuario" }

                    _nombreUsuario.value = nombreFinal
                    dao.insertarUsuario(Usuario(id_usuario = user.uid, email = email, nombre = nombreFinal))
                }
            }
        } else {
            _nombreUsuario.value = "Invitado"
        }
    }

    fun cargarDatosFinancieros(dao: MovimientoDao) {
        val uid = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            combine(dao.obtenerIngresosUsuario(uid), dao.obtenerGastosUsuario(uid)) { ingresos, gastos ->

                val totalIngresos = ingresos.sumOf { it.importe }
                val totalGastos = gastos.sumOf { it.importe }
                val saldoCalculado = totalIngresos - totalGastos

                val lista = mutableListOf<MovimientoUI>()
                ingresos.forEach { lista.add(MovimientoUI(it.id_ingreso, it.categoria, it.importe, "Ingreso", it.fecha)) }
                gastos.forEach { lista.add(MovimientoUI(it.id_gasto, it.categoria, it.importe, "Gasto", it.fecha)) }
                lista.sortByDescending { it.fecha }

                // Agrupamos gastos reales de tu base de datos
                val agrupados = gastos.groupBy { it.categoria }
                    .map { GastoCategoria(it.key, it.value.sumOf { g -> g.importe }.toFloat()) }
                    .sortedByDescending { it.total }

                Triple(saldoCalculado, lista, agrupados)

            }.collect { (saldo, lista, agrupados) ->
                _saldoTotal.value = saldo
                _ultimosMovimientos.value = lista
                _gastosPorCategoria.value = agrupados
            }
        }
    }

    fun borrarMovimiento(dao: MovimientoDao, movimiento: MovimientoUI) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                if (movimiento.tipo == "Ingreso") {
                    val ingreso = Ingreso(
                        id_ingreso = movimiento.id,
                        id_usuario = uid,
                        importe = movimiento.importe,
                        categoria = movimiento.titulo, // Usando 'titulo' como categoría
                        descripcion = "",
                        fecha = movimiento.fecha
                    )
                    dao.borrarIngreso(ingreso)
                } else {
                    val gasto = Gasto(
                        id_gasto = movimiento.id,
                        id_usuario = uid,
                        importe = movimiento.importe,
                        categoria = movimiento.titulo, // Usando 'titulo' como categoría
                        tipo = "Fijo",
                        descripcion = "",
                        fecha = movimiento.fecha
                    )
                    dao.borrarGasto(gasto)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
    }
}