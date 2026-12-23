package com.smartutilityhub.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null
) {
    data object Home : AppDestination(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    )

    data object Calculator : AppDestination(
        route = "calculator",
        label = "Calc",
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    )

    data object Clock : AppDestination(
        route = "clock",
        label = "Clock",
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule
    )

    data object Notes : AppDestination(
        route = "notes",
        label = "Notes",
        selectedIcon = Icons.AutoMirrored.Rounded.StickyNote2,
        unselectedIcon = Icons.AutoMirrored.Outlined.StickyNote2
    )

    data object Todos : AppDestination(
        route = "todos",
        label = "Tasks",
        selectedIcon = Icons.Rounded.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle
    )

    data object Settings : AppDestination(
        route = "settings",
        label = "Settings"
    )

    companion object {
        val bottomNavItems = listOf(Home, Calculator, Clock, Notes, Todos)
    }
}
