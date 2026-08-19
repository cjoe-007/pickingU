package com.picku.pocket.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.picku.pocket.ServiceLocator
import com.picku.pocket.data.WizardItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(
    pedidoId: Long,
    navController: NavController,
    onBack: () -> Unit,
    onScan: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()

    var wizardItems by remember { mutableStateOf<List<WizardItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var info by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun reload() {
        scope.launch {
            loading = true
            try {
                wizardItems = repo.items(pedidoId)
                error = null
            } catch (e: Exception) {
                error = "Error al cargar el recorrido."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { reload() }

    val current = wizardItems.firstOrNull { it.estado == "PENDIENTE" }
    val total = wizardItems.size
    val hechos = wizardItems.count { it.estado != "PENDIENTE" }

    // Resultado del escáner
    val savedState = navController.currentBackStackEntry?.savedStateHandle
    val scanned = savedState?.getStateFlow<String?>("barcode", null)?.collectAsState()
    LaunchedEffect(scanned?.value) {
        val code = scanned?.value
        if (!code.isNullOrBlank()) {
            val actual = current
            if (actual != null) {
                scope.launch {
                    try {
                        repo.pick(actual.pedidoDetalleId, code)
                        info = "Pickeado: ${actual.nombre}"
                        reload()
                    } catch (e: Exception) {
                        info = e.message ?: "El código no corresponde al producto."
                    }
                }
            }
            savedState.set("barcode", null)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recorrido de picking") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Avance: $hechos / $total", style = MaterialTheme.typography.labelLarge)
            info?.let { Spacer(Modifier.height(6.dp)); Text(it, color = MaterialTheme.colorScheme.primary) }
            error?.let { Spacer(Modifier.height(6.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(10.dp))

            if (current != null) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(current.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Ubicación: Línea ${current.lineaNumero ?: "—"} · Posición ${current.posicionNumero ?: "—"}",
                            style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Cantidad: ${fmt(current.cantidad)}", style = MaterialTheme.typography.bodyLarge)
                        Text("Código: ${current.codigoBarras}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onScan, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Escanear para confirmar")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            try {
                                repo.faltante(current.pedidoDetalleId, 0.0)
                                info = "Marcado como faltante: ${current.nombre}"
                                reload()
                            } catch (e: Exception) {
                                info = e.message ?: "Error al marcar faltante."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Marcar faltante") }
            } else if (!loading) {
                val incompleto = wizardItems.any { it.estado == "FALTANTE" }
                Text(
                    if (incompleto) "Pedido INCOMPLETO (con faltantes)." else "¡Pedido COMPLETO!",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (incompleto) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text("Detalle", style = MaterialTheme.typography.labelLarge)

            LazyColumn(Modifier.weight(1f)) {
                items(wizardItems) { it2 ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(it2.nombre, style = MaterialTheme.typography.bodyMedium)
                            Text("L${it2.lineaNumero ?: "-"}·P${it2.posicionNumero ?: "-"} · x${fmt(it2.cantidad)}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text(it2.estado, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

private fun fmt(d: Double): String =
    if (d == d.toLong().toDouble()) d.toLong().toString() else d.toString()
