package dev.dongeeo.milibreria.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.dongeeo.milibreria.R

/**
 * Barra de navegación inferior con 3 secciones principales
 * - Inicio (lista de libros)
 * - Favoritos
 * - Carrito
 */
@Composable
fun BottomNavigationBar(
    navController: NavController,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val items = listOf(
        BottomNavItem(
            route = "home",
            title = "Inicio",
            icon = Icons.Default.Home
        ),
        BottomNavItem(
            route = "favorites",
            title = "Favoritos", 
            icon = Icons.Default.Favorite
        ),
        BottomNavItem(
            route = "cart",
            title = "Carrito",
            icon = Icons.Default.ShoppingCart
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier,
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    ) {
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) },
                selected = currentRoute?.startsWith(item.route) == true,
                onClick = {
                    if (currentRoute != item.route) {
                        if (item.route == "home") {
                            // Para el botón inicio, siempre navegar limpiando el stack
                            navController.navigate("home") {
                                popUpTo(0) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        } else {
                            // Para otros botones, navegar normalmente
                            navController.navigate(item.route) {
                                popUpTo("home") {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                }
            )
        }
    }
}

/**
 * Data class que representa un item de la navegación inferior
 */
data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

