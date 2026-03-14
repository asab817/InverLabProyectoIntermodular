package com.anouar.inverlab.presentation.splash

import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val scale = remember { Animatable(0f) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.2f,
            animationSpec = tween(
                durationMillis = 800,
                easing = { OvershootInterpolator(2f).getInterpolation(it) }
            )
        )

        delay(1000L)

        val usuarioActual = FirebaseAuth.getInstance().currentUser
        if (usuarioActual != null) {
            // ¡USUARIO DETECTADO! Pedimos la huella antes de dejarle ver el dinero
            val activity = context as? FragmentActivity
            if (activity != null) {
                mostrarLectorHuellas(
                    activity = activity,
                    onSuccess = { onNavigateToHome() },
                    onError = { onNavigateToLogin() } // Si falla o cancela, lo mandamos al Login
                )
            } else {
                onNavigateToHome() // Por si acaso falla la conversión de activity
            }
        } else {
            onNavigateToLogin()
        }
    }

    val degradado = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
    )

    Box(modifier = Modifier.fillMaxSize().background(degradado), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.Star, contentDescription = "Logo", tint = Color(0xFFFFD700), modifier = Modifier.size(100.dp).scale(scale.value))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "InverLab", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, modifier = Modifier.scale(scale.value))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Tu banco inteligente", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp, letterSpacing = 2.sp)
        }
    }
}

// ------------------------------------------------------------------
// FUNCIÓN PARA SACAR EL ESCÁNER DE HUELLAS O RECONOCIMIENTO FACIAL
// ------------------------------------------------------------------
fun mostrarLectorHuellas(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
    onError: () -> Unit
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val biometricPrompt = BiometricPrompt(activity, executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError() // Si el usuario le da a "Cancelar"
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess() // ¡HUELLA CORRECTA! Abre la app
            }
        })

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Desbloquea InverLab")
        .setSubtitle("Usa tu huella dactilar para acceder a tu dinero")
        .setNegativeButtonText("Cancelar")
        .build()

    biometricPrompt.authenticate(promptInfo)
}

class OvershootInterpolator(private val tension: Float = 2.0f) {
    fun getInterpolation(t: Float): Float {
        val t2 = t - 1.0f
        return t2 * t2 * ((tension + 1) * t2 + tension) + 1.0f
    }
}