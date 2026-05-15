package com.anouar.inverlab.presentation.login

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoginSuccess by viewModel.isLoginSuccess.collectAsState()

    val context = LocalContext.current
    val webClientId = "784220680774-g2nerupkd1h0ft3hlmq3npn3f6kubtnm.apps.googleusercontent.com"

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { token ->
                viewModel.loginConGoogle(token)
            } ?: run {
                viewModel.mostrarErrorPersonalizado("Error: Google no devolvió ningún Token.")
            }
        } catch (e: ApiException) {
            // AQUÍ ESTABA EL PROBLEMA SILENCIOSO. AHORA LO VEREMOS EN ROJO.
            viewModel.mostrarErrorPersonalizado("Fallo de Google (Código ${e.statusCode}): ${e.message}")
        } catch (e: Exception) {
            viewModel.mostrarErrorPersonalizado("Fallo desconocido: ${e.message}")
        }
    }

    LaunchedEffect(isLoginSuccess) {
        if (isLoginSuccess) { onNavigateToHome() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)), contentAlignment = Alignment.Center) {
        Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("InverLab", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Tus finanzas bajo control", fontSize = 16.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(40.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 10.dp), shape = RoundedCornerShape(28.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {

                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo Electrónico") }, leadingIcon = { Icon(Icons.Default.Email, null, tint = Color.Gray) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.Gray) }, trailingIcon = { TextButton(onClick = { passwordVisible = !passwordVisible }) { Text(if (passwordVisible) "Ocultar" else "Ver", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) } }, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true)
                    Spacer(modifier = Modifier.height(24.dp))

                    // EL ERROR SE MOSTRARÁ AQUÍ
                    if (error != null) {
                        Text(text = error!!, color = Color.Red, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Button(onClick = { viewModel.iniciarSesion(email, password) }, modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(16.dp), enabled = !isLoading && email.isNotBlank() && password.isNotBlank()) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp)) else Text("Iniciar Sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
                        Text("  o  ", color = Color.Gray)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth().height(55.dp).clickable {
                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestIdToken(webClientId).requestEmail().build()
                            val googleSignInClient = GoogleSignIn.getClient(context, gso)
                            // Fuerza a desloguear antes para evitar bloqueos
                            googleSignInClient.signOut().addOnCompleteListener {
                                googleSignInLauncher.launch(googleSignInClient.signInIntent)
                            }
                        },
                        shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray), color = Color.White
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color(0xFFDB4437))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Continuar con Google", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row {
                Text("¿No tienes cuenta? ", color = Color.Gray)
                Text("Regístrate", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onNavigateToRegister() })
            }
        }
    }
}