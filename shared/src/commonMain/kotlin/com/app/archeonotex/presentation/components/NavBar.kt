package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.archeonotex.navigation.Route


@Composable
fun NavBar(
    currentRoute: Route?,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier
)
{

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        contentColor = MaterialTheme.colorScheme.background,
        tonalElevation = 3.dp,
        windowInsets = NavigationBarDefaults.windowInsets

    ) {
        NavigationBar(modifier = modifier) {
            NavigationBarItem(
                selected = currentRoute == Route.DashboardScreen,
                onClick = { onNavigate(Route.DashboardScreen) },
                icon = {Icon(Icons.Filled.Home, contentDescription = "Pulpit")},
                label = {Text("Pulpit")}
            )
            NavigationBarItem(
                selected = currentRoute == Route.ProjectScreen,
                onClick = {onNavigate(Route.ProjectScreen)},
                icon = {Icon(Icons.Filled.Explore, contentDescription = "Projekty")},
                label = {Text("Projekty")}
            )
            NavigationBarItem(
                selected = currentRoute == Route.SettingsScreen,
                onClick = {onNavigate(Route.SettingsScreen)},
                icon = {Icon(Icons.Filled.Settings, contentDescription = "Ustawienia")},
                label = {Text("Ustawienia")}
            )

        }
    }

}