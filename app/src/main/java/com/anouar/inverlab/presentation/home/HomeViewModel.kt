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
import java.util.Calendar

// DEFINICIÓN DE CLASES DE UI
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

    private val _nombreUsuario = MutableStateFlow("Cargando...")
    val nombreUsuario: StateFlow<String> = _nombreUsuario

    private val _saldoTotal = MutableStateFlow(0.0)
    val saldoTotal: StateFlow<Double> = _saldoTotal

    private val _ultimosMovimientos = MutableStateFlow(emptyList<MovimientoUI>())
    val ultimosMovimientos: StateFlow<List<MovimientoUI>> = _ultimosMovimientos

    private val _gastosPorCategoria = MutableStateFlow(emptyList<GastoCategoria>())
    val gastosPorCategoria: StateFlow<List<GastoCategoria>> = _gastosPorCategoria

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

                val calendar = Calendar.getInstance()
                val mesActual = calendar.get(Calendar.MONTH)
                val anioActual = calendar.get(Calendar.YEAR)

                val ingresosMes = ingresos.filter {
                    val cal = Calendar.getInstance().apply { timeInMillis = it.fecha }
                    cal.get(Calendar.MONTH) == mesActual && cal.get(Calendar.YEAR) == anioActual
                }

                val gastosMes = gastos.filter {
                    val cal = Calendar.getInstance().apply { timeInMillis = it.fecha }
                    cal.get(Calendar.MONTH) == mesActual && cal.get(Calendar.YEAR) == anioActual
                }

                val listaMes = mutableListOf<MovimientoUI>()
                ingresosMes.forEach { listaMes.add(MovimientoUI(it.id_ingreso, it.categoria, it.importe, "Ingreso", it.fecha)) }
                gastosMes.forEach { listaMes.add(MovimientoUI(it.id_gasto, it.categoria, it.importe, "Gasto", it.fecha)) }
                listaMes.sortByDescending { it.fecha }

                val agrupadosMes = gastosMes.groupBy { it.categoria }
                    .map { GastoCategoria(it.key, it.value.sumOf { g -> g.importe }.toFloat()) }
                    .sortedByDescending { it.total }

                Triple(saldoCalculado, listaMes, agrupadosMes)

            }.collect { (saldo, listaMes, agrupadosMes) ->
                _saldoTotal.value = saldo
                _ultimosMovimientos.value = listaMes
                _gastosPorCategoria.value = agrupadosMes
            }
        }
    }

    // NUEVA FUNCIÓN: ACTUALIZAR MOVIMIENTO
    fun actualizarMovimiento(dao: MovimientoDao, movimiento: MovimientoUI, nuevoTitulo: String, nuevoImporte: Double) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                if (movimiento.tipo == "Ingreso") {
                    val ingreso = Ingreso(
                        id_ingreso = movimiento.id,
                        id_usuario = uid,
                        importe = nuevoImporte,
                        categoria = nuevoTitulo,
                        descripcion = "",
                        fecha = movimiento.fecha
                    )
                    dao.actualizarIngreso(ingreso)
                } else {
                    val gasto = Gasto(
                        id_gasto = movimiento.id,
                        id_usuario = uid,
                        importe = nuevoImporte,
                        categoria = nuevoTitulo,
                        tipo = "Fijo",
                        descripcion = "",
                        fecha = movimiento.fecha
                    )
                    dao.actualizarGasto(gasto)
                }
            } catch (_: Exception) {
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
                        categoria = movimiento.titulo,
                        descripcion = "",
                        fecha = movimiento.fecha
                    )
                    dao.borrarIngreso(ingreso)
                } else {
                    val gasto = Gasto(
                        id_gasto = movimiento.id,
                        id_usuario = uid,
                        importe = movimiento.importe,
                        categoria = movimiento.titulo,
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