package com.reviseme.app.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import cafe.adriel.voyager.core.screen.Screen
import com.reviseme.app.presentation.screens.history.HistoryScreen
import com.reviseme.app.presentation.screens.home.HomeScreen
import com.reviseme.app.presentation.screens.profile.ProfileScreen

private data class BottomNavItem(val title: String, val icon: ImageVector)

private val navItems = listOf(
    BottomNavItem("Home", Icons.Default.Home),
    BottomNavItem("History", Icons.Default.List),
    BottomNavItem("Profile", Icons.Default.Person),
)

class MainScreen : Screen {
    @Composable
    override fun Content() {
        var selectedIndex by remember { mutableIntStateOf(0) }

        Scaffold(
            bottomBar = {
                NavigationBar {
                    navItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedIndex == index,
                            onClick = { selectedIndex = index },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (selectedIndex) {
                    0 -> HomeScreen().Content()
                    1 -> HistoryScreen().Content()
                    2 -> ProfileScreen().Content()
                }
            }
        }
    }
}
