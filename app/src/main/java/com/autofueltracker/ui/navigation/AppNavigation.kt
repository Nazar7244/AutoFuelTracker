package com.autofueltracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Dashboard("dashboard", "Басты бет", Icons.Default.Home),
    Refuels("refuels", "Жанармай", Icons.Default.LocalGasStation),
    Maintenance("maintenance", "ТҚ журналы", Icons.Default.Build),
    Profile("profile", "Бағалар", Icons.Default.DirectionsCar)
}
