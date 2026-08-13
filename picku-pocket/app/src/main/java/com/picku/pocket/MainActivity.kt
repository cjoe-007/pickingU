package com.picku.pocket

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import com.picku.pocket.ui.HomeScreen
import com.picku.pocket.ui.LineaScreen
import com.picku.pocket.ui.LoginScreen
import com.picku.pocket.ui.ScanScreen
import com.picku.pocket.ui.theme.PickuTheme

class MainActivity : ComponentActivity() {

    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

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
    val start = if (ServiceLocator.session.isLoggedIn) "home" else "login"

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen(onLoggedIn = {
                nav.navigate("home") { popUpTo("login") { inclusive = true } }
            })
        }
        composable("home") {
            HomeScreen(
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onOpenLinea = { id -> nav.navigate("linea/$id") },
                onLogout = { nav.navigate("login") { popUpTo(0) } },
            )
        }
        composable(
            "linea/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            LineaScreen(
                lineaId = id,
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
