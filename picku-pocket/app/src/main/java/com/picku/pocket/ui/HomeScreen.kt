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
import com.picku.pocket.data.LineaAsignada
import com.picku.pocket.data.Notificacion
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenLinea: (Long) -> Unit,
    onLogout: () -> Unit,
) {
    val repo = ServiceLocator.repository
    val scope = rememberCoroutineScope()

    var lineas by remember { mutableStateOf<List<LineaAsignada>>(emptyList()) }
    var notifs by remember { mutableStateOf<List<Notificacion>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    fun reload() {
        scope.launch {
            loading = true
            try {
                lineas = repo.lineasAsignadas()
                notifs = repo.notificaciones()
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
                title = { Text("Mis líneas") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Cambiar tema",
                        )
                    }
                    IconButton(onClick = { repo.logout(); onLogout() }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Salir")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {

            if (notifs.isNotEmpty()) {
                Text("Notificaciones", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                notifs.take(5).forEach { n ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(n.titulo, fontWeight = FontWeight.Bold)
                            Text(n.mensaje, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Líneas asignadas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { reload() }) { Text("Actualizar") }
            }
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            if (loading) {
                Spacer(Modifier.height(8.dp))
                CircularProgressIndicator()
            }

            LazyColumn {
                items(lineas) { l ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onOpenLinea(l.id) },
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Línea ${l.numero} · ${l.tipo}", fontWeight = FontWeight.Bold)
                            Text(
                                "Ola ${l.olaCodigo} · ${l.totalOrdenes} órdenes · ${l.estado}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            if (!loading && lineas.isEmpty()) {
                Text("No tienes líneas asignadas todavía.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
