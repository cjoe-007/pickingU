package com.picku.pocket.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.picku.pocket.ServiceLocator
import kotlinx.coroutines.launch

/** Paso 2: con la línea escaneada, el pickeador escanea la FACTURA. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacturaScreen(
    navController: NavController,
    onWizard: (Long) -> Unit,
    onScan: () -> Unit,
    onCambiarLinea: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()
    val linea = repo.lineaActual

    var factura by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun buscar(valor: String) {
        val v = valor.trim()
        if (v.isBlank()) return
        loading = true
        error = null
        scope.launch {
            try {
                val w = repo.escanearFactura(v)
                onWizard(w.pedidoId)
            } catch (e: Exception) {
                error = e.message ?: "No se pudo abrir la factura."
            } finally {
                loading = false
            }
        }
    }

    val savedState = navController.currentBackStackEntry?.savedStateHandle
    val scanned = savedState?.getStateFlow<String?>("barcode", null)?.collectAsState()
    LaunchedEffect(scanned?.value) {
        val code = scanned?.value
        if (!code.isNullOrBlank()) {
            factura = code
            savedState.set("barcode", null)
            buscar(code)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear factura") },
                navigationIcon = {
                    IconButton(onClick = onCambiarLinea) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cambiar línea")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(20.dp)) {
            if (linea != null) {
                Text("🔓 ${linea.empresaNombre}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${linea.sedeNombre} · Línea ${linea.numero} (${linea.tipo})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = factura,
                onValueChange = { factura = it },
                label = { Text("Número de factura") },
                singleLine = true,
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { buscar(factura) }),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))

            Button(onClick = onScan, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Escanear factura")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { buscar(factura) },
                enabled = !loading && factura.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (loading) "Buscando…" else "Buscar factura") }
        }
    }
}
