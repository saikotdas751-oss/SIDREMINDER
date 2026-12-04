package com.sids.reminder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/** Things only the Activity can do (permission prompts and system settings screens). */
class DeviceActions(
    val requestNotifications: () -> Unit,
    val openNotificationSettings: () -> Unit,
    val openExactAlarmSettings: () -> Unit,
    val openBatterySettings: () -> Unit,
    val openVoiceInstall: () -> Unit
)

private class Tab(val label: String, val icon: ImageVector)

@Composable
fun AppRoot(vm: MainViewModel, actions: DeviceActions) {
    val tabs = listOf(
        Tab("Home", Icons.Filled.Home),
        Tab("Routine", Icons.AutoMirrored.Filled.List),
        Tab("Progress", Icons.Filled.CheckCircle),
        Tab("Settings", Icons.Filled.Settings)
    )
    var selected by rememberSaveable { mutableStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = Navy,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = NavySurface) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Navy,
                            selectedTextColor = Neon,
                            indicatorColor = Neon,
                            unselectedIconColor = TextDim,
                            unselectedTextColor = TextDim
                        )
                    )
                }
            }
        }
    ) { padding ->
        val modifier = Modifier.padding(padding).background(Navy)
        when (selected) {
            0 -> HomeScreen(vm, actions, modifier)
            1 -> RoutineScreen(vm, modifier)
            2 -> ProgressScreen(vm, modifier)
            else -> SettingsScreen(vm, actions, modifier)
        }
    }
}
