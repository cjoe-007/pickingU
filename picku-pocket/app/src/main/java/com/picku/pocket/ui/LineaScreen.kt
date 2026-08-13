package com.picku.pocket.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.picku.pocket.ServiceLocator
import com.picku.pocket.data.PickRequest
import com.picku.pocket.data.PickingItem
import com.picku.pocket.data.Repository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LineaScreen(
    lineaId: Long,
    navController: NavController,
    onBack: () -> Unit,
    onScan: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()

    var pickItems by remember { mutableStateOf<List<PickingItem>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var dialogItem by remember { mutableStateOf<PickingItem?>(null) }

    fun reload() {
        scope.launch {
            loading = true
            try {
                pickItems = repo.picking(lineaId)
                error = null
            } catch (e: Exception) {
                error = "Error al cargar la lista de picking."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { reload() }

    // Resultado del escáner (código de barras) devuelto por ScanScreen.
    val savedState = navController.currentBackStackEntry?.savedStateHandle
    val scanned = savedState?.getStateFlow<String?>("barcode", null)?.collectAsState()
    LaunchedEffect(scanned?.value) {
        val code = scanned?.value
        if (!code.isNullOrBlank()) {
            val match = pickItems.firstOrNull { it.codigoBarras == code || it.sku == code }
            if (match != null) {
                dialogItem = match
                info = null
            } else {
                info = "El código $code no está en esta línea."
            }
            savedState.set("barcode", null)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Picking · Línea $lineaId") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onScan,
                icon = { Icon(Icons.Filled.QrCodeScanner, contentDescription = null) },
                text = { Text("Escanear") },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            info?.let { Text(it, color = MaterialTheme.colorScheme.primary); Spacer(Modifier.height(8.dp)) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error); Spacer(Modifier.height(8.dp)) }
            if (loading) { CircularProgressIndicator(); Spacer(Modifier.height(8.dp)) }

            LazyColumn {
                items(pickItems) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { dialogItem = item },
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(item.descripcion, fontWeight = FontWeight.Bold)
                            Text(
                                "SKU ${item.sku}" + (item.codigoBarras?.let { " · $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                "Pendiente ${fmt(item.cantidadPendiente)} de ${fmt(item.cantidadTotal)}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            if (!loading && pickItems.isEmpty()) {
                Text("Esta línea no tiene productos por sacar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    dialogItem?.let { item ->
        PickDialog(
            item = item,
            onDismiss = { dialogItem = null },
            onPickComplete = { pesoGr ->
                scope.launch {
                    try {
                        aplicarPick(repo, item, faltante = false, pesoTotalGr = pesoGr)
                        info = "Producto pickeado."
                    } catch (e: Exception) {
                        info = "Error al registrar: ${e.message}"
                    } finally {
                        dialogItem = null
                        reload()
                    }
                }
            },
            onFaltante = {
                scope.launch {
                    try {
                        aplicarPick(repo, item, faltante = true, pesoTotalGr = null)
                        info = "Marcado como faltante."
                    } catch (e: Exception) {
                        info = "Error al registrar: ${e.message}"
                    } finally {
                        dialogItem = null
                        reload()
                    }
                }
            },
        )
    }
}

@Composable
private fun PickDialog(
    item: PickingItem,
    onDismiss: () -> Unit,
    onPickComplete: (Double?) -> Unit,
    onFaltante: () -> Unit,
) {
    var peso by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.descripcion) },
        text = {
            Column {
                Text("Pendiente total: ${fmt(item.cantidadPendiente)}")
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = peso,
                    onValueChange = { peso = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Peso físico (g) — opcional") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text("Reparto por orden:", style = MaterialTheme.typography.labelMedium)
                item.ordenes.forEach { o ->
                    Text(
                        "• P${o.numeroPosicion} · ${o.numeroOrden}: ${fmt(o.cantidadPickeada)}/${fmt(o.cantidadSolicitada)} (${o.estado})",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPickComplete(peso.toDoubleOrNull()) }) { Text("Pickear completo") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onFaltante) { Text("Faltante") }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        },
    )
}

/**
 * v1: saca (o marca faltante) el pendiente de cada orden del producto.
 * Si se ingresó peso físico total, se reparte proporcionalmente por orden
 * para que la validación por peso (esperado vs balanza) sea coherente.
 */
private suspend fun aplicarPick(repo: Repository, item: PickingItem, faltante: Boolean, pesoTotalGr: Double?) {
    val totalPend = item.ordenes.sumOf { (it.cantidadSolicitada - it.cantidadPickeada).coerceAtLeast(0.0) }
    for (orden in item.ordenes) {
        val pendiente = orden.cantidadSolicitada - orden.cantidadPickeada
        if (pendiente <= 0) continue
        val pesoOrden = if (!faltante && pesoTotalGr != null && totalPend > 0) {
            pesoTotalGr * (pendiente / totalPend)
        } else {
            null
        }
        repo.pick(
            PickRequest(
                pedidoDetalleId = orden.pedidoDetalleId,
                cantidad = if (faltante) 0.0 else pendiente,
                pesoFisicoGr = pesoOrden,
                estado = if (faltante) "FALTANTE" else null,
            ),
        )
    }
}

private fun fmt(d: Double): String =
    if (d == d.toLong().toDouble()) d.toLong().toString() else d.toString()
