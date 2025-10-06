package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.TemperatureActivity
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

// rutas para identificar cada pantalla
private object Routes {
    const val HOME = "home"
    const val REGISTER = "register"
    const val CATALOG = "catalog"
    const val DISPATCH = "dispatch"
    const val TEMP = "temperature"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                DrawerScaffold(navController)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerScaffold(navController: NavHostController) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val items = listOf(
        "Inicio" to Routes.HOME,
        "Registro" to Routes.REGISTER,
        "Catálogo" to Routes.CATALOG,
        "Despacho" to Routes.DISPATCH,
        "Temperatura" to Routes.TEMP
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    "Menú",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                items.forEach { (title, route) ->
                    NavigationDrawerItem(
                        label = { Text(title) },
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(titleForRoute(currentRoute)) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isOpen) drawerState.close() else drawerState.open()
                            }
                        }) { Icon(Icons.Filled.Menu, contentDescription = "Menú") }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.padding(innerPadding)
            ) {
                // 🔹 Aquí llamas a tus pantallas REALES
                composable(Routes.HOME) { MainActivity() }              // Bienvenida
                composable(Routes.REGISTER) { RegisterScreen() }      // tu registro real
                composable(Routes.CATALOG) { CatalogScreen() }        // tu catálogo real
                composable(Routes.DISPATCH) { DispatchScreen() }      // tu cálculo de despacho real
                composable(Routes.TEMP) { TemperatureActivity() }       // tu control de temperatura real
            }
        }
    }
}

// título dinámico según la ruta
private fun titleForRoute(route: String?): String = when (route) {
    Routes.REGISTER -> "Registro"
    Routes.CATALOG -> "Catálogo"
    Routes.DISPATCH -> "Despacho"
    Routes.TEMP -> "Temperatura"
    else -> "Inicio"
}
