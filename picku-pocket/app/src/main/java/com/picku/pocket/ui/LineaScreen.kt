package com.picku.pocket.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.picku.pocket.ServiceLocator
import kotlinx.coroutines.launch

/** Paso 1: el pickeador arranca bloqueado y escanea la LÍNEA para desbloquearse. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineaScreen(
    navController: NavController,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onUnlocked: () -> Unit,
    onScan: () -> Unit,
    onLogout: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()

    var codigo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun desbloquear(valor: String) {
        val v = valor.trim()
        if (v.isBlank()) return
        loading = true
        error = null
        scope.launch {
            try {
                repo.escanearLinea(v)
                onUnlocked()
            } catch (e: Exception) {
                error = "Línea no reconocida o no es de tu empresa."
            } finally {
                loading = false
            }
        }
    }

    // Código proveniente del escáner.
    val savedState = navController.currentBackStackEntry?.savedStateHandle
    val scanned = savedState?.getStateFlow<String?>("barcode", null)?.collectAsState()
    LaunchedEffect(scanned?.value) {
        val code = scanned?.value
        if (!code.isNullOrBlank()) {
            codigo = code
            savedState.set("barcode", null)
            desbloquear(code)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PickU · Pickeador") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Tema",
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Salir")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(20.dp)) {
            Text("🔒 Bloqueado", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(6.dp))
            Text("Escanea la línea para empezar.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código de la línea") },
                singleLine = true,
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onDone = { desbloquear(codigo) },
                ),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onScan,
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Escanear línea")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { desbloquear(codigo) },
                enabled = !loading && codigo.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (loading) "Desbloqueando…" else "Desbloquear") }
        }
    }
}
