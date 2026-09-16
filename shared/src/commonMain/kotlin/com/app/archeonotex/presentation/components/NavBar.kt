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
import androidx.compose.material.icons.outlined.Explore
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
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.nav_dashboard
import archeonotex.shared.generated.resources.nav_projects
import archeonotex.shared.generated.resources.nav_settings
import com.app.archeonotex.navigation.Route
import org.jetbrains.compose.resources.stringResource


@Composable
fun NavBar(
    currentRoute: Route?,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier
)
{
    val navItemColors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )


    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        windowInsets = NavigationBarDefaults.windowInsets
    ){

        // -- DASHBOARD ITEM --
        val isDashboardSelected = currentRoute == Route.DashboardScreen
        NavigationBarItem(
            selected = isDashboardSelected,
            onClick = {onNavigate(Route.DashboardScreen)},
            icon = {
                Icon(
                    imageVector = if (isDashboardSelected) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(Res.string.nav_dashboard)
                )
            },
            label = {Text(stringResource(Res.string.nav_dashboard))},
            colors = navItemColors
        )

        // -- PROJECT ITEM --
        val isProjectsSelected = currentRoute == Route.ProjectScreen
        NavigationBarItem(
            selected = isProjectsSelected,
            onClick = { onNavigate(Route.ProjectScreen) },
            icon = {
                Icon(
                    imageVector = if (isProjectsSelected) Icons.Filled.Explore else Icons.Outlined.Explore,
                    contentDescription = stringResource(Res.string.nav_projects)
                )
            },
            label = { Text(stringResource(Res.string.nav_projects)) },
            colors = navItemColors
        )

        // -- SETTINGS ITEM --
        val isSettingsSelected = currentRoute == Route.SettingsScreen
        NavigationBarItem(
            selected = isSettingsSelected,
            onClick = { onNavigate(Route.SettingsScreen) },
            icon = {
                Icon(
                    imageVector = if (isSettingsSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = stringResource(Res.string.nav_settings)
                )
            },
            label = { Text(stringResource(Res.string.nav_settings)) },
            colors = navItemColors
        )


    }



}