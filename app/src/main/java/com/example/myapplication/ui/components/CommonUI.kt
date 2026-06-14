package com.example.myapplication.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.myapplication.ui.theme.DarkGreen
import com.example.myapplication.ui.theme.White

@Composable
fun BotanocanBottomBar(navController: NavController, modifier: Modifier = Modifier) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier,
        containerColor = DarkGreen,
        contentColor = White
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = { navController.navigate("home") },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = White, unselectedIconColor = White.copy(alpha = 0.5f))
        )
        NavigationBarItem(
            selected = currentRoute == "discover",
            onClick = { navController.navigate("discover") },
            icon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = White, unselectedIconColor = White.copy(alpha = 0.5f))
        )
        NavigationBarItem(
            selected = currentRoute == "camera",
            onClick = { navController.navigate("camera") },
            icon = { Icon(Icons.Default.Search, contentDescription = null) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = White, unselectedIconColor = White.copy(alpha = 0.5f))
        )
    }
}
