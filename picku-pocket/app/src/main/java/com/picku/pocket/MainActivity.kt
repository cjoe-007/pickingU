package com.picku.pocket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.picku.pocket.ui.FacturaScreen
import com.picku.pocket.ui.LineaScreen
import com.picku.pocket.ui.LoginScreen
import com.picku.pocket.ui.ScanScreen
import com.picku.pocket.ui.WizardScreen
import com.picku.pocket.ui.theme.PickuTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val session = ServiceLocator.session
            val systemDark = isSystemInDarkTheme()
            var darkPref by remember { mutableStateOf(session.darkTheme) }
            val effectiveDark = darkPref ?: systemDark

            PickuTheme(darkTheme = effectiveDark) {
                AppNav(
                    isDark = effectiveDark,
                    onToggleTheme = {
                        val nuevo = !effectiveDark
                        darkPref = nuevo
                        session.darkTheme = nuevo
                    },
                )
            }
        }
    }
}

@Composable
fun AppNav(isDark: Boolean, onToggleTheme: () -> Unit) {
    val nav = rememberNavController()
    val start = if (ServiceLocator.session.isLoggedIn) "linea" else "login"

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen(onLoggedIn = {
                nav.navigate("linea") { popUpTo("login") { inclusive = true } }
            })
        }
        // Paso 1: escanear línea.
        composable("linea") {
            LineaScreen(
                navController = nav,
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onUnlocked = { nav.navigate("factura") },
                onScan = { nav.navigate("scan") },
                onLogout = {
                    ServiceLocator.repository.logout()
                    nav.navigate("login") { popUpTo(0) }
                },
            )
        }
        // Paso 2: escanear factura.
        composable("factura") {
            FacturaScreen(
                navController = nav,
                onWizard = { id -> nav.navigate("wizard/$id") },
                onScan = { nav.navigate("scan") },
                onCambiarLinea = { nav.popBackStack() },
            )
        }
        // Paso 3: productos de la factura.
        composable(
            "wizard/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            WizardScreen(
                pedidoId = id,
                navController = nav,
                onScan = { nav.navigate("scan") },
                onSiguienteFactura = { nav.popBackStack() },
                onCambiarLinea = { nav.navigate("linea") { popUpTo("linea") { inclusive = true } } },
            )
        }
        composable("scan") {
            ScanScreen(
                onResult = { code ->
                    nav.previousBackStackEntry?.savedStateHandle?.set("barcode", code)
                    nav.popBackStack()
                },
                onCancel = { nav.popBackStack() },
            )
        }
    }
}
