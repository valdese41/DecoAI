package com.example.decoai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    // Pantallas principales con Bottom Nav
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Create : Screen("create", "Crear", Icons.Default.AddCircle)
    object History : Screen("history", "Historial", Icons.Default.History)
    object Favorites : Screen("favorites", "Favoritos", Icons.Default.Favorite)
    object Profile : Screen("profile", "Perfil", Icons.Default.Person)
    
    // Auth
    object Login : Screen("login")
    object Register : Screen("register")
    
    // Rutas internas del flujo de creación
    object StyleSelection : Screen("style_selection")
    object Processing : Screen("processing")
    object Result : Screen("result")
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Create,
    Screen.History,
    Screen.Favorites,
    Screen.Profile
)
