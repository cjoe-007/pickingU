package com.picku.pocket.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
import com.picku.pocket.data.WizardResponse
import kotlinx.coroutines.launch

/** Paso 3: productos matriculados de la factura; se confirman por escaneo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(
    pedidoId: Long,
    navController: NavController,
    onScan: () -> Unit,
    onSiguienteFactura: () -> Unit,
    onCambiarLinea: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()

    var wizard by remember { mutableStateOf<WizardResponse?>(null) }
    var loading by remember { mutableStateOf(true) }
    var info by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun reload() {
        scope.launch {
            loading = true
            try {
                wizard = repo.items(pedidoId)
                error = null
            } catch (e: Exception) {
                error = "Error al cargar la factura."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { reload() }

    val terminado = wizard?.estado == "PICKEADO" || wizard?.estado == "INCOMPLETO"

    // Código del escáner → confirmar producto.
    val savedState = navController.currentBackStackEntry?.savedStateHandle
    val scanned = savedState?.getStateFlow<String?>("barcode", null)?.collectAsState()
    LaunchedEffect(scanned?.value) {
        val code = scanned?.value
        if (!code.isNullOrBlank()) {
            savedState.set("barcode", null)
            scope.launch {
                try {
                    repo.pick(pedidoId, code)
                    info = "Confirmado"
                    reload()
                } catch (e: Exception) {
                    info = e.message ?: "El código no corresponde."
                }
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Factura ${wizard?.numeroFactura ?: ""}") }) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            val w = wizard
            if (w != null) {
                Text(
                    "${w.cliente ?: "sin cliente"} · Caja: ${w.cajaNombre ?: "sin caja"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (w.noMatriculados > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${w.noMatriculados} producto(s) no matriculados no se muestran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            info?.let { Spacer(Modifier.height(6.dp)); Text(it, color = MaterialTheme.colorScheme.primary) }
            error?.let { Spacer(Modifier.height(6.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(10.dp))

            if (!terminado) {
                Button(onClick = onScan, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Escanear producto")
                }
            } else {
                val incompleto = w?.estado == "INCOMPLETO"
                Text(
                    if (incompleto) "⚠️ Factura INCOMPLETA (con faltantes)." else "✅ Factura completa.",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (incompleto) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onSiguienteFactura, modifier = Modifier.fillMaxWidth()) {
                    Text("Siguiente factura")
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onCambiarLinea, modifier = Modifier.fillMaxWidth()) {
                    Text("Cambiar línea")
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(6.dp))

            LazyColumn(Modifier.weight(1f)) {
                items(w?.items ?: emptyList()) { it2 ->
                    ItemRow(
                        item = it2,
                        permitirFaltante = !terminado,
                        onFaltante = {
                            scope.launch {
                                try {
                                    repo.faltante(it2.pedidoDetalleId, null)
                                    info = "Marcado faltante: ${it2.nombre}"
                                    reload()
                                } catch (e: Exception) {
                                    info = e.message ?: "Error al marcar faltante."
                                }
                            }
                        },
                        onDeshacer = {
                            scope.launch {
                                try {
                                    repo.deshacer(it2.pedidoDetalleId)
                                    info = "Deshecho: ${it2.nombre}"
                                    reload()
                                } catch (e: Exception) {
                                    info = e.message ?: "Error al deshacer."
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemRow(
    item: WizardItem,
    permitirFaltante: Boolean,
    onFaltante: () -> Unit,
    onDeshacer: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                item.posicionNumero?.let { "Pos $it · ${item.nombre}" } ?: "s/p · ${item.nombre}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                "${item.codigoBarras} · ${item.cantidadPickeada}/${item.cantidad} · ${item.estado}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (!item.pickeable) {
            Text("no pickeable", style = MaterialTheme.typography.labelMedium)
        } else {
            val conAvance = item.cantidadPickeada > 0 || item.estado == "PICKEADO" || item.estado == "FALTANTE"
            if (conAvance) {
                TextButton(onClick = onDeshacer) { Text("Deshacer") }
            } else if (permitirFaltante) {
                TextButton(onClick = onFaltante) { Text("Faltante") }
            }
        }
    }
}
