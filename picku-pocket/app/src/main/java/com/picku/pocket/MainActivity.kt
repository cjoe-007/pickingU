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
import com.picku.pocket.ui.LoginScreen
import com.picku.pocket.ui.PedidosScreen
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
    val start = if (ServiceLocator.session.isLoggedIn) "pedidos" else "login"

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen(onLoggedIn = {
                nav.navigate("pedidos") { popUpTo("login") { inclusive = true } }
            })
        }
        composable("pedidos") {
            PedidosScreen(
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onOpenPedido = { id -> nav.navigate("wizard/$id") },
                onLogout = { nav.navigate("login") { popUpTo(0) } },
            )
        }
        composable(
            "wizard/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            WizardScreen(
                pedidoId = id,
                navController = nav,
                onBack = { nav.popBackStack() },
                onScan = { nav.navigate("scan") },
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
