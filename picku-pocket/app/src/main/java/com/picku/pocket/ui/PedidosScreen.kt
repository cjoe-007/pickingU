package com.picku.pocket.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picku.pocket.ServiceLocator
import com.picku.pocket.data.PickeadorPedido
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenPedido: (Long) -> Unit,
    onLogout: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()

    var pedidos by remember { mutableStateOf<List<PickeadorPedido>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    fun reload() {
        scope.launch {
            loading = true
            try {
                pedidos = repo.pedidos()
                error = null
            } catch (e: Exception) {
                error = "Error al cargar. ¿Conexión con el servidor?"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { reload() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis pedidos") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode, contentDescription = "Tema")
                    }
                    IconButton(onClick = { repo.logout(); onLogout() }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Salir")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pedidos asignados", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { reload() }) { Text("Actualizar") }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (loading) { Spacer(Modifier.height(8.dp)); CircularProgressIndicator() }

            LazyColumn {
                items(pedidos) { p ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onOpenPedido(p.pedidoId) },
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(p.numeroFactura, fontWeight = FontWeight.Bold)
                            Text("Cliente: ${p.cliente ?: "—"}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${p.pendientes}/${p.items} pendientes · ${p.estado}" +
                                    (p.cajaNombre?.let { " · Caja $it" } ?: ""),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            if (!loading && pedidos.isEmpty()) {
                Text("No tienes pedidos asignados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
