package com.example.todoapp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.todoapp.ui.dailychores.DailyChoresScreen
import com.example.todoapp.ui.dailychores.DailyChoresViewModel
import com.example.todoapp.ui.specialtasks.SpecialTasksScreen
import com.example.todoapp.ui.specialtasks.SpecialTasksViewModel
import com.example.todoapp.ui.weather.WeatherScreen
import com.example.todoapp.ui.weather.WeatherViewModel

private data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val index: Int
)

private val bottomNavItems = listOf(
    BottomNavItem("Daily",    Icons.Filled.Home,        Icons.Outlined.Home,        0),
    BottomNavItem("Tasks",    Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle, 1),
    BottomNavItem("Weather",  Icons.Filled.WbSunny,     Icons.Outlined.WbSunny,     2),
)

@Composable
fun MainNavigation(
    specialTasksVm: SpecialTasksViewModel,
    dailyChoresVm: DailyChoresViewModel,
    weatherVm: WeatherViewModel
) {
    var selectedIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = NavigationBarDefaults.Elevation
            ) {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        selected     = selectedIndex == item.index,
                        onClick      = { selectedIndex = item.index },
                        icon = {
                            Icon(
                                imageVector = if (selectedIndex == item.index)
                                    item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = MaterialTheme.colorScheme.primary,
                            selectedTextColor   = MaterialTheme.colorScheme.primary,
                            indicatorColor      = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            when (selectedIndex) {
                0 -> DailyChoresScreen(viewModel = dailyChoresVm)
                1 -> SpecialTasksScreen(viewModel = specialTasksVm)
                2 -> WeatherScreen(viewModel = weatherVm)
            }
        }
    }
}
